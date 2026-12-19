# ZD3 遥控 1.2

Android 原生 Java 应用，最低 Android 8.0。仅需 TRANSMIT_IR 权限。使用 Android ConsumerIrManager 调用硬件，按键在本机执行。

## 操作

圆盘上的 − 和 + 可单击或长按。盘面上滑增大音量，下滑减小，点中心静音。红外通信单向，界面只提示刚发出的命令。滚轮初次居中 USB，首次打开不会发送命令。滑动滚轮后在停稳时切换，点图标可直接发送，包括已居中的图标。桌面小组件使用点按快捷键，点 ZD3 打开应用。

## 小米桌面

添加请求发出后，应用会在回到前台时核对小组件实例数量。首次添加失败时，可从提示进入小米权限管理，在「其他权限」中允许「桌面快捷方式」并返回重试。当前页放不下 4 × 2 小组件时，系统可能将它放在后面的空白页。

## 红外码

采用社区实录的 Flipper-IRDB ZD3 码表，文件版本 Git blob 84224e24832ad1457830d8ec176a7bc662b05a79。

https://github.com/Lucaslhm/Flipper-IRDB/blob/main/Audio_and_Video_Receivers/Fosi_Audio/Fosi_Audio_ZD3.ir

NECext，38 kHz。每个字节低位先发，地址 FA 01，后接命令及反码。src/Key.java 定义波形，test/KeyTest.java 逐位解码并与全部 13 组记录比对。test/SlideTest.java 检查手势、限速、反向和松手行为。

## 离线构建

本版用 Windows、Python 3、JDK 25、Android SDK Platform 36 和 Build Tools 36.0.0 构建。通过 JAVA_HOME 和 ANDROID_SDK_ROOT 指定本机工具。脚本也会尝试 Android Studio 自带 JBR 和默认 SDK 路径。

在源码根目录执行 `python build.py` 运行测试、编译、对齐、调试签名和验签，产物为 build/ZD3.apk。优先使用本机标准 Android 调试签名，若缺失则在项目内生成调试密钥。覆盖安装需要相同签名。

实机测试建议先用显示屏开关验证遥控距离和方向，再单击音量减，最后验证各输入和连续调节。
