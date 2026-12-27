param($Tools="$PSScriptRoot/../android-15",$Platform="$PSScriptRoot/../android-35")
$ErrorActionPreference="Stop"
Set-Location $PSScriptRoot
$android="$Platform/android.jar"
function Assert-BuildSuccess {if ($LASTEXITCODE -ne 0){throw "Build failed $LASTEXITCODE"}}
New-Item -ItemType Directory -Force build,build/classes | Out-Null
& "$Tools/aapt2.exe" compile --dir res -o build/res.zip
Assert-BuildSuccess
& "$Tools/aapt2.exe" link -I $android --manifest AndroidManifest.xml --java build -o build/base.apk build/res.zip
Assert-BuildSuccess
$src=(Get-ChildItem *.java).FullName
javac --release 8 -encoding UTF-8 -cp $android -d build/classes build/cn/local/intern/R.java $src
Assert-BuildSuccess
$jdk=((java -XshowSettings:properties -version 2>&1 | Select-String 'java.home = ').ToString().Split('=')[-1]).Trim()
& "$jdk/bin/jar.exe" cf build/classes.jar -C build/classes .
Assert-BuildSuccess
java -cp "$Tools/lib/d8.jar" com.android.tools.r8.D8 --min-api 30 --lib $android --output build build/classes.jar
Assert-BuildSuccess
& "$jdk/bin/jar.exe" uf build/base.apk -C build classes.dex
Assert-BuildSuccess
& "$Tools/zipalign.exe" -f 4 build/base.apk build/align.apk
Assert-BuildSuccess
if (!(Test-Path build/test.p12)){
& "$jdk/bin/keytool.exe" -genkeypair -keystore build/test.p12 -storepass android -keyalg RSA -keysize 2048 -validity 3650 -alias local -dname "CN=Local Test"
Assert-BuildSuccess
}
java -jar "$Tools/lib/apksigner.jar" sign --ks build/test.p12 --ks-pass pass:android --out build/Intern.apk build/align.apk
Assert-BuildSuccess
java -jar "$Tools/lib/apksigner.jar" verify --verbose build/Intern.apk
Assert-BuildSuccess
