# 构建与发布

## 本地构建

准备 Python 3、JDK 25、Android SDK Platform 36 和 Build Tools 36.0.0。用 `JAVA_HOME` 和 `ANDROID_SDK_ROOT` 指定安装路径。Windows 下也可直接使用默认位置的 Android Studio JBR 和 SDK。

在仓库根目录执行 `python build.py`，脚本会运行 13 组红外波形测试和音量手势测试，再编译、对齐、签名和验签。产物为 `build/ZD3.apk`。默认使用本机 `~/.android/debug.keystore`，缺失时在项目目录生成调试密钥。不同签名的安装包无法互相覆盖。

执行 `python build.py --unsigned` 可仅构建到 `build/aligned.apk`。该文件用于比对，安装前需要签名。

红外测试依据的 [ZD3 码表](https://github.com/Lucaslhm/Flipper-IRDB/blob/main/Audio_and_Video_Receivers/Fosi_Audio/Fosi_Audio_ZD3.ir) 的 Git blob 为 `84224e24832ad1457830d8ec176a7bc662b05a79`。每帧依次发送地址字节 `FA 01`、命令及其反码，各字节低位先发。

## 维护者发布

`main` 的推送和面向 `main` 的拉取请求会在 GitHub 托管的 Ubuntu runner 上自动测试并编译。发布前在主分支更新 `AndroidManifest.xml` 的版本名和版本号，提交并推送。确认本地工作区干净，使用与 v1.2 相同的签名证书。

以下 PowerShell 命令从清单读取版本号，在本机生成并校验签名包。

```powershell
$version = ([xml](Get-Content -Raw AndroidManifest.xml)).manifest.versionName
$apk = "build/ZD3-$version-universal.apk"
python build.py
Copy-Item -LiteralPath build/ZD3.apk -Destination $apk
python verify_release.py $apk
```

1. 在 GitHub Releases 中创建草稿，选择新标签（例如 `v1.4`），目标为 `main`。将上一步的 `build/ZD3-1.4-universal.apk` 作为附件上传，点击 **Save draft**。APK 仅作为 Release 附件分发，CI 会拒绝源码树中的 APK。
2. 在 **Actions → Universal APK → Run workflow** 选择 `main`，输入版本号（例如 `1.4`）并运行。此操作会在校验通过后公开发布。
3. 云端从源码重建，校验草稿中 APK 的文件名、签名证书、对齐方式、包内文件与 SHA-256，逐项比对 DEX、清单和资源。通过后，工作流上传校验文件，填入英文说明并将标签指向本次构建的提交。校验失败时可在草稿中更换附件后重试。

v1.2 沿用原有的 Android 调试签名。请妥善保管本机密钥。云端只使用已签名的 APK 和公开证书指纹。
