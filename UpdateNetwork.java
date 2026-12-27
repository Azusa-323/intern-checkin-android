package cn.local.intern;

import java.io.*;
import java.net.*;
import javax.net.ssl.SSLException;

final class UpdateNetwork {
    static final String RAW = "https://raw.githubusercontent.com/" + Release.PROJECT + "/updates/";
    static final String CONTENTS = "https://api.github.com/repos/" + Release.PROJECT + "/contents/";

    static String[] sources(Release release) {
        if (release == null) return new String[]{Release.API, RAW + "latest.json",
            Release.HOME + "/releases/latest/download/latest.json"};
        String file = "Intern-" + release.tag.substring(1) + ".apk";
        return new String[]{release.link, CONTENTS + file + "?ref=updates", RAW + file};
    }

    static class Failure extends IOException {
        Failure(String message) { super(message); }
    }

    static String reason(Exception e) {
        if (e instanceof Failure) return e.getMessage();
        if (e instanceof UnknownHostException) return "域名解析失败";
        if (e instanceof SocketTimeoutException) return "连接或读取超时";
        if (e instanceof SSLException) return "安全连接失败";
        if (e instanceof ConnectException) return "无法连接服务器";
        if (e instanceof SocketException) return "网络连接中断";
        if (e instanceof FileNotFoundException) return "无法读写安装包";
        if (e instanceof IllegalArgumentException || e.getClass().getSimpleName().equals("JSONException"))
            return "版本信息格式不正确";
        return "请求失败（" + e.getClass().getSimpleName() + "）";
    }

    static Failure http(int status, String remaining) {
        if (status == 429 || status == 403 && "0".equals(remaining))
            return new Failure("请求次数受限（HTTP " + status + "）");
        return new Failure("HTTP " + status);
    }

    static void record(StringBuilder errors, String source, Exception e) throws IOException {
        if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
        if (errors.length() > 0) errors.append('\n');
        errors.append(new URL(source).getHost()).append(" · ").append(reason(e));
    }
}
