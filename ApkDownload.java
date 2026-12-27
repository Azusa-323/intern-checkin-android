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
            && (host.equals("github.com") || host.equals("release-assets.githubusercontent.com")
                || host.equals("objects.githubusercontent.com") || host.equals("github-releases.githubusercontent.com"));
    }

    static void fetch(Release release, File temp, Progress progress) throws IOException {
        if (!release.downloadable()) throw new IOException("Incomplete asset");
        URL url = new URL(release.link);
        for (int i = 0; i < 5 && allowed(url); i++) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
            HttpURLConnection c = (HttpURLConnection) url.openConnection();
            try {
                c.setInstanceFollowRedirects(false);
                c.setConnectTimeout(12000);
                c.setReadTimeout(20000);
                c.setRequestProperty("User-Agent", "InternCheckin");
                c.setRequestProperty("Accept-Encoding", "identity");
                int status = c.getResponseCode();
                if (status == 301 || status == 302 || status == 303 || status == 307 || status == 308) {
                    url = new URL(url, c.getHeaderField("Location"));
                    continue;
                }
                if (status != 200) throw new IOException("HTTP " + status);
                try (InputStream in = c.getInputStream(); OutputStream out = new FileOutputStream(temp)) {
                    copy(release, in, out, progress);
                }
                return;
            } finally {
                c.disconnect();
            }
        }
        throw new IOException("Invalid redirect");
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
            if (total > release.size) throw new IOException("Oversize asset");
            sha.update(buffer, 0, n);
            out.write(buffer, 0, n);
            int next = (int)(100 * total / release.size);
            if (next != percent) progress.percent(percent = next);
        }
        StringBuilder digest = new StringBuilder("sha256:");
        for (byte b : sha.digest()) digest.append(String.format(Locale.ROOT, "%02x", b & 255));
        if (total != release.size || !digest.toString().equals(release.digest))
            throw new IOException("Incomplete or invalid APK");
    }
}
