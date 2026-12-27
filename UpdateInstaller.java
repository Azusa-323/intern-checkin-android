package cn.local.intern;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.provider.Settings;
import android.widget.*;
import android.view.Gravity;
import android.content.res.ColorStateList;
import java.io.*;
import java.util.Arrays;

final class UpdateInstaller {
    static final int PERMISSION = 1708;
    private final Main activity;
    private Thread worker;
    private AlertDialog progress;
    private boolean ready;
    private boolean waiting;

    UpdateInstaller(Main activity) { this.activity = activity; }
    boolean active() { return worker != null || ready || waiting; }

    private void verify(File file, String tag) throws Exception {
        PackageManager pm = activity.getPackageManager();
        PackageInfo local = pm.getPackageInfo(activity.getPackageName(), PackageManager.GET_SIGNING_CERTIFICATES);
        PackageInfo next = pm.getPackageArchiveInfo(file.getAbsolutePath(), PackageManager.GET_SIGNING_CERTIFICATES);
        if (next == null || !local.packageName.equals(next.packageName)
                || !tag.equals("v" + next.versionName) || next.getLongVersionCode() <= local.getLongVersionCode()
                || next.signingInfo == null || local.signingInfo == null
                || !Arrays.equals(local.signingInfo.getApkContentsSigners(), next.signingInfo.getApkContentsSigners()))
            throw new SecurityException();
    }

    void download(Release release) {
        if (active()) return;
        int accent = Ui.dark(activity) ? 0xff99caff : 0xff185bc7;
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int margin = Ui.dp(activity, 24);
        content.setPadding(margin, Ui.dp(activity, 16), margin, Ui.dp(activity, 6));
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        content.addView(row, -1, -2);
        TextView status = new TextView(activity);
        status.setTextSize(15);
        status.setText("正在连接 GitHub…");
        row.addView(status, new LinearLayout.LayoutParams(0, -2, 1));
        TextView value = new TextView(activity);
        value.setTextSize(16);
        value.setTextColor(accent);
        value.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        row.addView(value, -2, -2);
        ProgressBar bar = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        bar.setProgressTintList(ColorStateList.valueOf(accent));
        bar.setIndeterminateTintList(ColorStateList.valueOf(accent));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(Ui.dark(activity) ? 0xff364861 : 0xffdce7f8));
        bar.setIndeterminate(true);
        LinearLayout.LayoutParams track = new LinearLayout.LayoutParams(-1, Ui.dp(activity, 16));
        track.topMargin = Ui.dp(activity, 10);
        content.addView(bar, track);
        progress = new AlertDialog.Builder(activity).setTitle("正在下载 " + release.tag)
            .setView(content).setCancelable(false)
            .setNegativeButton("取消", (d, i) -> cancel()).show();
        worker = new Thread(() -> {
            Thread task = Thread.currentThread();
            File temp = null;
            try {
                temp = File.createTempFile("update-", ".apk", activity.getCacheDir());
                ApkDownload.fetch(release, temp, percent -> activity.runOnUiThread(() -> {
                    if (worker != task) return;
                    if (percent < 0) {
                        bar.setIndeterminate(true);
                        value.setText("");
                        status.setText("正在连接备用地址 " + (-percent) + "…");
                    } else {
                        bar.setIndeterminate(false);
                        bar.setProgress(percent);
                        value.setText(percent + "%");
                        status.setText(percent == 100 ? "正在校验安装包…" : "正在下载安装包");
                    }
                }));
                verify(temp, release.tag);
                File verified = temp;
                activity.runOnUiThread(() -> {
                    if (worker != task) { verified.delete(); return; }
                    if (!verified.renameTo(ApkProvider.apk(activity))) {
                        verified.delete();
                        failure(task, release, "无法保存安装包，请检查剩余空间。");
                        return;
                    }
                    cancel();
                    ready = true;
                    if (activity.resumed) resume();
                });
            } catch (Exception e) {
                if (temp != null) temp.delete();
                String reason = e instanceof SecurityException ? "包名、版本或签名不匹配，已停止安装。"
                    : "无法完成下载。\n\n" + UpdateNetwork.reason(e);
                activity.runOnUiThread(() -> failure(task, release, reason));
            }
        }, "apk-download");
        worker.start();
    }

    private void failure(Thread task, Release release, String reason) {
        if (task != worker) return;
        cancel();
        if (!activity.resumed) { activity.pending = release; return; }
        new AlertDialog.Builder(activity).setTitle("更新失败").setMessage(reason)
            .setPositiveButton("重试", (d, i) -> download(release)).setNegativeButton("取消", null).show();
    }

    void cancel() {
        if (worker != null) worker.interrupt();
        worker = null;
        if (progress != null) progress.dismiss();
        progress = null;
    }

    void resume() {
        if (!ready || waiting) return;
        ready = false;
        if (!activity.getPackageManager().canRequestPackageInstalls()) {
            waiting = true;
            new AlertDialog.Builder(activity).setTitle("允许安装更新")
                .setMessage("安装包已校验。请在系统设置中允许「实习打卡助手」安装应用，返回后将继续安装。")
                .setCancelable(false).setNegativeButton("取消", (d, i) -> waiting = false)
                .setPositiveButton("去设置", (d, i) -> {
                    try {
                        activity.startActivityForResult(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:" + activity.getPackageName())), PERMISSION);
                    } catch (ActivityNotFoundException | SecurityException e) {
                        waiting = false;
                        activity.dialog("无法打开设置", "请在系统设置中允许本应用安装未知应用，然后重新检查更新。");
                    }
                }).show();
        } else install();
    }

    void permissionResult() {
        waiting = false;
        if (activity.getPackageManager().canRequestPackageInstalls()) ready = true;
        else Toast.makeText(activity, "未授权，已取消安装", Toast.LENGTH_SHORT).show();
    }

    private void install() {
        if (!ApkProvider.apk(activity).isFile()) {
            activity.dialog("安装包已失效", "请重新检查更新。");
            return;
        }
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(ApkProvider.URI, ApkProvider.MIME)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
        } catch (ActivityNotFoundException | SecurityException e) {
            activity.dialog("无法启动安装", "请检查系统安装器及本应用的安装权限。");
        }
    }
}
