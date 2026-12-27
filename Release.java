package cn.local.intern;

final class Release {
    static final String PROJECT = "Azusa-323/intern-checkin-android";
    static final String HOME = "https://github.com/" + PROJECT;
    static final String API = "https://api.github.com/repos/" + PROJECT + "/releases/latest";

    static int[] parts(String version) {
        if (!version.matches("[0-9]{1,9}(\\.[0-9]{1,9}){1,2}"))
            throw new IllegalArgumentException("Invalid version");
        String[] fields = version.split("\\.");
        int[] numbers = new int[3];
        for (int i = 0; i < fields.length; i++) numbers[i] = Integer.parseInt(fields[i]);
        return numbers;
    }

    static boolean newer(String tag, String installed) {
        if (!tag.startsWith("v")) throw new IllegalArgumentException("Invalid release tag");
        int[] remote = parts(tag.substring(1)), local = parts(installed);
        for (int i = 0; i < remote.length; i++)
            if (remote[i] != local[i]) return remote[i] > local[i];
        return false;
    }

    final String tag, notes, link, digest;
    final long size;
    boolean downloadable() {
        return link.endsWith(".apk") && size > 0 && size <= 64L*1024*1024
            && digest.matches("sha256:[0-9a-f]{64}");
    }
    Release(String tag, String notes, String asset) {
        this(tag, notes, asset, 0, "");
    }
    Release(String tag, String notes, String asset, long size, String digest) {
        this.size = size;
        this.digest = digest;
        parts(tag.substring(1));
        this.tag = tag;
        this.notes = notes.length() > 600 ? notes.substring(0, 600) + "…" : notes;
        String page = HOME + "/releases/tag/" + tag;
        link = asset.matches("[A-Za-z0-9._-]+\\.apk")
                ? HOME + "/releases/download/" + tag + "/" + asset : page;
    }
}
