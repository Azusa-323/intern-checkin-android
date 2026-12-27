package cn.local.intern;

import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

final class ApkDownload {
    interface Progress { void percent(int value); }

    static boolean allowed(URL url) {
        String host = url.getHost().toLowerCase(Locale.ROOT);
        return url.getProtocol().equals("https") && url.getUserInfo() == null
            && (url.getPort() == -1 || url.getPort() == 443)
            && (host.equals("api.github.com") || host.equals("raw.githubusercontent.com")
                || host.equals("github.com") || host.equals("release-assets.githubusercontent.com")
                || host.equals("objects.githubusercontent.com") || host.equals("github-releases.githubusercontent.com"));
    }

    static void fetch(Release release, File temp, Progress progress) throws IOException {
        fetchFrom(release, temp, progress, UpdateNetwork.sources(release));
    }

    static void fetchFrom(Release release, File temp, Progress progress, String[] sources) throws IOException {
        if (!release.downloadable()) throw new UpdateNetwork.Failure("安装包信息不完整");
        StringBuilder errors = new StringBuilder();
        for (int i = 0; i < sources.length; i++) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
            if (i > 0) progress.percent(-i);
            try (HttpURLConnectionStream source = open(sources[i]);
                 OutputStream out = new FileOutputStream(temp)) {
                copy(release, source, out, progress);
                return;
            } catch (IOException e) {
                UpdateNetwork.record(errors, sources[i], e);
            }
        }
        throw new UpdateNetwork.Failure(errors.toString());
    }

    static final class HttpURLConnectionStream extends FilterInputStream {
        private final HttpURLConnection connection;
        HttpURLConnectionStream(HttpURLConnection c) throws IOException {
            super(c.getInputStream());
            connection = c;
        }
        public void close() throws IOException {
            try { super.close(); } finally { connection.disconnect(); }
        }
    }

    static HttpURLConnectionStream open(String source) throws IOException {
        URL url = new URL(source);
        for (int i = 0; i < 5 && allowed(url); i++) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
            HttpURLConnection c = (HttpURLConnection) url.openConnection();
            boolean handedOff = false;
            try {
                c.setUseCaches(false);
                c.setInstanceFollowRedirects(false);
                c.setConnectTimeout(5500);
                c.setReadTimeout(10000);
                c.setRequestProperty("User-Agent", "InternCheckin");
                c.setRequestProperty("Accept-Encoding", "identity");
                if (url.toString().startsWith(UpdateNetwork.CONTENTS))
                    c.setRequestProperty("Accept", "application/vnd.github.raw+json");
                else if (url.toString().equals(Release.API))
                    c.setRequestProperty("Accept", "application/vnd.github+json");
                int status = c.getResponseCode();
                if (status == 301 || status == 302 || status == 303 || status == 307 || status == 308) {
                    String location = c.getHeaderField("Location");
                    if (location == null) throw new UpdateNetwork.Failure("服务器未返回跳转地址");
                    url = new URL(url, location);
                    continue;
                }
                if (status != 200) throw UpdateNetwork.http(status,c.getHeaderField("X-RateLimit-Remaining"));
                HttpURLConnectionStream stream = new HttpURLConnectionStream(c);
                handedOff = true;
                return stream;
            } finally {
                if (!handedOff) c.disconnect();
            }
        }
        throw new UpdateNetwork.Failure("下载地址跳转异常");
    }

    static void copy(Release release, InputStream in, OutputStream out, Progress progress) throws IOException {
        MessageDigest sha;
        try { sha = MessageDigest.getInstance("SHA-256"); }
        catch (NoSuchAlgorithmException e) { throw new AssertionError(e); }
        long total = 0;
        int percent = -1;
        byte[] buffer = new byte[16384];
        for (int n; (n = in.read(buffer)) != -1;) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
            total += n;
            if (total > release.size) throw new UpdateNetwork.Failure("安装包大小超出预期");
            sha.update(buffer, 0, n);
            out.write(buffer, 0, n);
            int next = (int)(100 * total / release.size);
            if (next != percent) progress.percent(percent = next);
        }
        StringBuilder digest = new StringBuilder("sha256:");
        for (byte b : sha.digest()) digest.append(String.format(Locale.ROOT, "%02x", b & 255));
        if (total != release.size) throw new UpdateNetwork.Failure("安装包下载不完整");
        if (!digest.toString().equals(release.digest)) throw new UpdateNetwork.Failure("安装包 SHA-256 校验失败");
    }
}
