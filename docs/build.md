# 构建与发布

## 本地构建

准备 Python 3、JDK 25、Android SDK Platform 36 和 Build Tools 36.0.0。用 `JAVA_HOME` 和 `ANDROID_SDK_ROOT` 指定安装路径。Windows 下也可直接使用默认位置的 Android Studio JBR 和 SDK。

在仓库根目录执行 `python build.py`，脚本会运行 13 组红外波形测试和音量手势测试，再编译、对齐、签名和验签。产物为 `build/ZD3.apk`。默认使用本机 `~/.android/debug.keystore`，缺失时在项目目录生成调试密钥。不同签名的安装包无法互相覆盖。

执行 `python build.py --unsigned` 可仅构建到 `build/aligned.apk`。该文件用于比对，安装前需要签名。

红外测试依据的 [ZD3 码表](https://github.com/Lucaslhm/Flipper-IRDB/blob/main/Audio_and_Video_Receivers/Fosi_Audio/Fosi_Audio_ZD3.ir) 的 Git blob 为 `84224e24832ad1457830d8ec176a7bc662b05a79`。每帧依次发送地址字节 `FA 01`、命令及其反码，各字节低位先发。

## 维护者发布

`main` 的推送和面向 `main` 的拉取请求会在 GitHub 托管的 Ubuntu runner 上自动测试并编译。发布前在主分支更新 `AndroidManifest.xml` 的版本名和版本号，提交并推送。确认本地工作区干净，使用与 v1.2 相同的签名证书。

以下为 PowerShell 示例。版本号由清单读取。最后一条命令会触发公开发布。

```powershell
$version = ([xml](Get-Content -Raw AndroidManifest.xml)).manifest.versionName
$apk = "ZD3-$version-universal.apk"
python build.py
Copy-Item build/ZD3.apk $apk
python verify_release.py $apk
git switch -c "release/v$version"
git add -f -- $apk
git commit -m "Stage signed Universal APK v$version"
git push origin "release/v$version"
```

发布分支的最后一次提交只包含已签名的 APK。云端核对文件名、签名证书、对齐方式及包内文件，逐项比对源码重建的 DEX、清单和资源，并检查是否含有架构专用库。全部通过后，GitHub Actions 为该提交的父提交创建版本标签，在 Releases 发布 APK 和 SHA-256 校验文件。发布分支保留签名包，后续开发使用 `git switch main` 回到主分支。

v1.2 沿用原有的 Android 调试签名。请妥善保管本机密钥。云端只使用已签名的 APK 和公开证书指纹。
