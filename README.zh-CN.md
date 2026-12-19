# ZD3 遥控

[![最新版本](https://img.shields.io/github/v/release/Jason3900/fosi-zd3-control?logo=github&color=1677D2)](https://github.com/Jason3900/fosi-zd3-control/releases/latest)
[![发布文件下载量](https://img.shields.io/github/downloads/Jason3900/fosi-zd3-control/total?color=00897B)](https://github.com/Jason3900/fosi-zd3-control/releases)
[![Android 8.0 及以上](https://img.shields.io/badge/Android-8.0%2B-27874B?logo=android&logoColor=white)](#安装与首次使用)
[![构建状态](https://img.shields.io/github/actions/workflow/status/Jason3900/fosi-zd3-control/universal.yml?branch=main&logo=githubactions&logoColor=white)](https://github.com/Jason3900/fosi-zd3-control/actions/workflows/universal.yml)
[![MIT 许可证](https://img.shields.io/github/license/Jason3900/fosi-zd3-control?color=7856BD)](LICENSE)
[![GitHub 星标](https://img.shields.io/github/stars/Jason3900/fosi-zd3-control?style=flat&color=E6A23C)](https://github.com/Jason3900/fosi-zd3-control)
[![待处理问题](https://img.shields.io/github/issues/Jason3900/fosi-zd3-control?color=DF6C32)](https://github.com/Jason3900/fosi-zd3-control/issues)

[English](README.md) · **简体中文**

用安卓手机的红外发射器控制 **Fosi Audio ZD3**。在圆盘上滑动调节音量，转动图标滚轮切换五路输入，也可以直接从桌面小组件操作。

**[下载最新版 APK](https://github.com/Jason3900/fosi-zd3-control/releases/latest)** · [所有版本](https://github.com/Jason3900/fosi-zd3-control/releases) · [反馈问题](https://github.com/Jason3900/fosi-zd3-control/issues)

<p align="center">
  <img src="docs/remote-zh.png" width="285" alt="ZD3 遥控主界面，包含音量圆盘、播放按键和五路输入滚轮">
  &nbsp;&nbsp;
  <img src="docs/widget.png" width="299" alt="Android 桌面上的 ZD3 遥控小组件，提供音量、电源和五路输入快捷键">
</p>

## 安装与首次使用

- **手机**需要运行 Android 8.0 或更高版本，配备红外发射器，并允许应用通过 Android 系统接口调用。已在 Xiaomi 17 上实测。
- **安装包**为 Universal APK。打开下载页，在 **Assets** 中选择以 `-universal.apk` 结尾的文件，各种 CPU 架构使用同一个安装包。
- **首次测试**时，将手机的红外发射端对准已开机的 ZD3，轻点右上方的显示屏图标。观察 ZD3 屏幕是否切换，即可确认方向和距离。

遥控通过红外完成，安装后即可离线使用。滚轮中的「蓝牙」用于将 ZD3 切换到蓝牙输入。

## 语言设置

点击右上角的**地球图标**，选择语言或「跟随系统」。应用会记住选择。Android 13 及以上版本也可在系统的应用语言设置中切换。

支持简体中文、繁體中文、英语、德语、西班牙语、法语、印尼语、意大利语、日语、韩语、葡萄牙语和俄语。

## 操作指南

| 功能 | 操作 |
| --- | --- |
| 调节音量 | 在圆盘上向上滑动增大音量，向下滑动减小音量。点按 − / + 微调，长按连续调节。 |
| 静音 | 轻点圆盘中心，再点一次恢复。 |
| 切换输入 | 左右滑动滚轮，停稳后切换到居中的输入。也可直接点按 USB、HDMI ARC、光纤、同轴或蓝牙图标。 |
| 控制播放 | 使用圆盘下方的上一曲、播放 / 暂停、下一曲。响应取决于当前输入和播放设备。 |
| 电源与显示 | 右上角的橙色按键切换电源，旁边的显示屏按键控制屏幕。 |

**音量和输入状态以 ZD3 为准。** 红外是单向通信，「已发送」表示手机已发出指令。首次打开时滚轮默认居中 USB，只有操作滚轮才会切换输入。

## 桌面小组件

在应用底部点「添加桌面小组件」，按桌面提示确认。也可以长按桌面空白处，在小组件列表中找到「ZD3 遥控」，拖到有空位的页面。

- **紧凑版（2 × 2）** — 右侧上下滚动查看五个输入图标，点按后切换。左侧控制电源、静音和音量。
- **宽版（4 × 2）** — 长按小组件并向两侧拉宽，五个输入图标会在下排展开，点按即可切换。

两种布局都可以点左上角的 **ZD3** 打开完整遥控器。实际占用格数和可调整范围取决于手机桌面。


## 常见问题

**小米手机点添加后没有弹窗？**

在应用提示中点「打开权限设置」，进入「其他权限」，将「桌面快捷方式」设为「始终允许」，返回后再试。若应用提示已添加，请查看其他桌面页。

**提示「未检测到红外发射器」？**

请先确认手机型号配有红外发射器。若厂商仅允许自带遥控应用访问硬件，系统也可能向本应用报告设备不可用。

**提示「已发送」，但 ZD3 没有响应？**

让手机红外发射端靠近并正对 ZD3 前面板，检查手机壳或其他物体是否遮挡发射端，再用显示屏按键测试。若仍有问题，请在 [Issues](https://github.com/Jason3900/fosi-zd3-control/issues) 中附上手机型号、系统版本、应用版本和出现问题的按键。

## 权限与隐私

应用仅声明 `android.permission.TRANSMIT_IR`，用于发送红外信号。所有按键和手势均在本机处理。应用无需联网或登录，不收集个人数据。小米桌面的快捷方式授权仅用于添加小组件。

## 红外协议与致谢

采用 **NECext** 协议，载波为 **38 kHz**，地址字节为 `FA 01`。13 个按键的指令值参考社区维护的 [Flipper-IRDB · Fosi Audio ZD3 码表](https://github.com/Lucaslhm/Flipper-IRDB/blob/main/Audio_and_Video_Receivers/Fosi_Audio/Fosi_Audio_ZD3.ir)，该项目采用 [CC0 1.0](https://github.com/Lucaslhm/Flipper-IRDB/blob/main/LICENSE)。

[构建与发布说明](docs/build.md) · [GitHub Actions](https://github.com/Jason3900/fosi-zd3-control/actions/workflows/universal.yml) · [按键定义](src/Key.java)

## 版权与许可

© 2026 Jason3900。本项目的原创代码及界面资源采用 [MIT 许可证](LICENSE)。你可以使用、修改和分发，包括用于商业项目。分发软件副本或其重要部分时，请保留版权声明和许可声明。

本项目由社区独立开发，与 Fosi Audio 无隶属关系。产品名称及商标归各自权利人所有。
