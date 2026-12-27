package cn.local.intern;

import java.io.*;
import org.json.*;

final class UpdateCheck {
    static Release latest(String installed) throws IOException {
        return latestFrom(installed, UpdateNetwork.sources(null));
    }

    static Release latestFrom(String installed, String[] sources) throws IOException {
        StringBuilder errors = new StringBuilder();
        for (String source : sources) {
            try (InputStream in = ApkDownload.open(source)) {
                ByteArrayOutputStream data = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                for (int n; (n = in.read(buffer)) != -1;) {
                    if (data.size() + n > 524288) throw new UpdateNetwork.Failure("版本信息过大");
                    data.write(buffer, 0, n);
                }
                Release result = parse(new JSONObject(data.toString("UTF-8")), installed);
                if (result != null && !result.downloadable()) throw new UpdateNetwork.Failure("缺少安装包校验信息");
                return result;
            } catch (IOException | JSONException | IllegalArgumentException e) {
                UpdateNetwork.record(errors, source, e);
            }
        }
        throw new UpdateNetwork.Failure(errors.toString());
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
