package cn.local.intern;

import java.io.*;
import java.net.*;
import org.json.*;

final class UpdateCheck {
    static Release latest(String installed) throws IOException, JSONException {
        HttpURLConnection c = (HttpURLConnection) new URL(Release.API).openConnection();
        try {
            c.setConnectTimeout(6000);
            c.setReadTimeout(8000);
            c.setUseCaches(false);
            c.setInstanceFollowRedirects(false);
            c.setRequestProperty("User-Agent", "InternCheckin/" + installed);
            c.setRequestProperty("Accept", "application/vnd.github+json");
            if (c.getResponseCode() != 200) throw new IOException("Release unavailable");
            try (InputStream in = c.getInputStream()) {
                ByteArrayOutputStream data = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                for (int n; (n = in.read(buffer)) != -1;) {
                    if (data.size() + n > 524288) throw new IOException("Release too large");
                    data.write(buffer, 0, n);
                }
                return parse(new JSONObject(data.toString("UTF-8")), installed);
            }
        } finally {
            c.disconnect();
        }
    }

    static Release parse(JSONObject json, String installed) throws JSONException {
        if (json.getBoolean("draft") || json.getBoolean("prerelease")) return null;
        String tag = json.getString("tag_name");
        if (!Release.newer(tag, installed)) return null;
        String apk = "Intern-" + tag.substring(1) + ".apk";
        JSONArray files = json.getJSONArray("assets");
        String notes = json.optString("body", "").trim();
        for (int i = 0; i < files.length(); i++) {
            JSONObject file = files.getJSONObject(i);
            if (apk.equals(file.getString("name")) && "uploaded".equals(file.optString("state"))
                    && file.optLong("size") > 0) return new Release(tag, notes, apk, file.optLong("size"), file.optString("digest"));
        }
        return new Release(tag, notes, "");
    }
}
