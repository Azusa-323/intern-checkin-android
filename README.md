# 实习打卡助手 · Android

面向常州机电职业技术学院企业微信「学生实习」页面的个人项目。与学校、实习单位及企业微信无官方关联。

[下载最新安装包](https://github.com/Azusa-323/intern-checkin-android/releases/latest) · [安装及权限指南](GUIDE.md)

从 v0.5 起，点应用主页的「GitHub 项目主页」即可打开本仓库，查看源码、使用指南和版本更新。

## 使用前

- 支持 Android 11 及以上。请先确认学校和实习单位允许使用此类辅助工具，并在真实到岗时使用。
- 打开应用，按教程设置无障碍、通知和精确闹钟。小米手机还需手动核对自启动、后台弹出界面和省电策略。
- 先在关闭自动执行的状态下运行模拟测试。模拟不会点击最终提交按钮。真实任务默认关闭，升级会保留原有设置。
- 亮屏解锁时按倒计时执行。锁屏到点时等待解锁确认。后台管控可能延迟或中断任务，请以企业微信的实际记录为准。

## 适用范围与隐私

当前版本在 Helper.java 中匹配指定实习单位及校名开头的「常州机电职业技」，以兼容页面省略显示。打卡点全称为常州机电职业技术学院。单位或页面变化后可能无法识别。程序检查企业微信显示的定位状态，不修改定位。明细无法确认时需要人工核对。

无障碍服务会读取界面并模拟点击。可选的本地文字识别在内存中处理截图。配置 PushPlus 后，会向该服务发送令牌和任务摘要。令牌保存在本机应用私有文件中，未单独加密，请勿提交到仓库。

## 构建与测试

使用 Windows、PowerShell 7、JDK 21、Android SDK Platform 35 和 Build Tools 35.0.0。将路径换成本机 SDK 位置。

```powershell
./build.ps1 -Tools 'D:/Android/sdk/build-tools/35.0.0' -Platform 'D:/Android/sdk/platforms/android-35'
$tests = (Get-ChildItem tests/*.java).FullName
javac -encoding UTF-8 -d checks Plan.java Policy.java GuideFlow.java $tests
foreach ($name in 'PlanTest','PolicyTest','UnlockTest','GuideTest') {
    java -cp checks "cn.local.intern.$name"
    if ($LASTEXITCODE) { throw "Failed $name" }
}
```

构建输出为 `build/Intern.apk`。本地脚本生成测试密钥。自行编译的包无法覆盖安装签名不同的版本。仓库不包含原签名私钥。自动化测试覆盖时间、定位文本、解锁和教程状态判断，仍需真机验证页面交互。
