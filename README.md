# 实习打卡助手 · Android

面向常州机电职业技术学院企业微信「学生实习」页面的个人项目。与学校、实习单位及企业微信无官方关联。

[下载最新安装包](https://github.com/Azusa-323/intern-checkin-android/releases/latest) · [安装及权限指南](GUIDE.md)

## v1.7 打卡成功通知

本次打卡成功后发出普通 Android 通知，无需确认。通知类别为「打卡成功」。倒计时和解锁确认保持原样。可在「识别与消息推送」点「测试通知」预览。

## v1.6 每周次数与状态提醒

「每日计划」中的「每周成功 2 次后自动跳过」默认开启，升级前本周的本机记录也计入。按周一到周日的成功日期去重，含手动、自动及人工核实成功。达到两次后，下次自动检查直接排到下周第一个勾选日。手动和模拟不受此开关影响。需要每天自动打卡时请关闭此开关并保存。

自动打卡开启且无障碍、通知、精确闹钟就绪时显示绿字和闪烁绿点。权限不全时状态及对应项目标红。厂商自启动和后台设置需要单独核对。

## v1.5 入口跳转与结果提示

「每日计划」「立即执行」和模拟共用入口验证。识别到稳定的「首页」「周志」和底部「打卡」后才尝试进入。若点击后仍停留在原首页，每次至少间隔 3 秒，最多补试两次。页面出现打卡页加载标志时停止重复导航。最终的「点击打卡」只尝试一次，结果不明确时暂停并提示核对。

在「打卡记录 → 运行日志」查看识别状态、点击次数、跳转和定位结果。日志不记录屏幕原文和截图。亮屏倒计时与解锁确认使用同款圆角卡片。仅本次提交后检测到企业微信成功提示才发送成功提醒。模拟测试或页面已有打卡记录时不会弹出。

## v1.0 每日计划互动教学

首次打开时阅读版本公告，再看一次每日计划教程。旧版仅记录整套教程的状态，升级后需确认新版练习页。练习区的保存只生成预览，不会修改原有计划。以后可在「权限与教程」中重看。历次版本说明在「关于与更新」→「更新公告」中离线查看。

## v0.10 更新备用地址

检查更新依次尝试 GitHub Releases API、updates 分支的 latest.json 和发布附件 latest.json。安装包按 Release 附件、GitHub Contents API、raw.githubusercontent.com 的顺序下载。若全部失败，弹窗会按来源显示错误。所有地址均依赖 GitHub 网络可达性。安装前仍检查文件、版本与签名。

维护备用地址时，在 updates 分支放入同一份签名 APK 和 latest.json，同时将这两个文件上传到正式 Release。latest.json 沿用 GitHub Release 字段，包括 tag_name、body、draft、prerelease 以及 assets 中 APK 的 name、size、state 和 digest（sha256 前缀）。请使用同一份 APK 计算摘要并发布，切勿上传签名密钥。

## v0.8 应用内更新

打开助手后先显示当前版本的公告，点「知道了」后不再自动弹出。新装、重装和覆盖升级都适用。公告随应用发布，无需联网。

从 v0.8 开始，发现新版本后点「下载并安装」。助手在私有缓存中下载 GitHub 的 APK，核对大小、SHA-256、包名、版本和签名，再向系统安装器临时授权读取安装包。首次使用可能需要允许本应用安装未知应用。系统会要求你确认安装。旧版本升级到 v0.8 仍需沿用原下载方式。

## v0.7 每日计划

- 新安装完成或跳过教程后，自动打卡默认开启，周一至周日全选，时段为 08:30–21:00。升级时沿用已保存的开关和时间，未保存过开关的用户默认开启。
- 展开「每日计划」，勾选每周打卡日后点「保存每日计划」。未选日期不安排自动任务，仍可手动执行。计划与推送设置分别保存。
- 首页各分组默认收起。升级后首次打开显示本版更新公告，可在底部「关于与更新」再次查看。

v0.6 起，打开主页会向 GitHub 查询最新正式版。发现新版时可查看更新说明并选择下载或「稍后再说」。也可点「检查更新」。查询不发送打卡记录、位置或 PushPlus 令牌。

v0.6 使用新的本地签名。若旧版签名不同，无法直接覆盖安装。卸载会清空本地记录和设置，请先保存需要的信息。

## 使用前

- 支持 Android 11 及以上。请先确认学校和实习单位允许使用此类辅助工具，并在真实到岗时使用。
- 打开应用，按教程设置无障碍、通知和精确闹钟。小米手机还需手动核对自启动、后台弹出界面和省电策略。
- 先在关闭自动执行的状态下运行模拟测试。模拟不会点击最终提交按钮。初次使用可在教程中先模拟，模拟本身不会开启自动任务。
- 亮屏解锁时按倒计时执行。锁屏到点时等待解锁确认。后台管控可能延迟或中断任务，请以企业微信的实际记录为准。

## 适用范围与隐私

助手不限制实习单位或打卡点名称。刷新位置后，页面须明确显示正常及距离，例如「正常(距离0.18km)」。助手按定位文字判断，不读取按钮颜色，也不修改定位。明细无法确认时需要人工核对。

无障碍服务会读取界面并模拟点击。可选的本地文字识别在内存中处理截图。配置 PushPlus 后，会向该服务发送令牌和任务摘要。令牌保存在本机应用私有文件中，未单独加密，请勿提交到仓库。

## 构建与测试

使用 Windows、PowerShell 7、JDK 21、Android SDK Platform 35 和 Build Tools 35.0.0。将路径换成本机 SDK 位置。

```powershell
./build.ps1 -Tools 'D:/Android/sdk/build-tools/35.0.0' -Platform 'D:/Android/sdk/platforms/android-35'
$tests = (Get-ChildItem tests/*.java).FullName
javac -encoding UTF-8 -d checks Plan.java CheckinEntry.java SectionTiming.java Practice.java Policy.java GuideFlow.java Release.java UpdateNetwork.java ApkDownload.java $tests
foreach ($name in 'PlanTest','PolicyTest','UnlockTest','GuideTest','ReleaseTest','WeekTest','DownloadTest','PracticeTest','SectionTimingTest','CheckinEntryTest','WeeklyLimitTest') {
    java -cp checks "cn.local.intern.$name"
    if ($LASTEXITCODE) { throw "Failed $name" }
}
```

构建输出为 `build/Intern.apk`。本地脚本生成测试密钥。自行编译的包无法覆盖安装签名不同的版本。仓库不包含原签名私钥。后续正式版请在 res/values/announcement.xml 的 history 数组开头成对添加版本标题和本版说明，递增 versionCode，使用 v主版本.次版本 或带补丁号的标签，上传同签名的 Intern-版本号.apk。自动化测试覆盖版本比较、时间、定位文本、解锁和教程状态判断，仍需真机验证页面交互。
