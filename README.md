# F-Droid-MIUI-InstallerFix

针对 MIUI / HyperOS 的 F-Droid 客户端补丁版本。
A patched build of F-Droid Client for MIUI / HyperOS.

## 此补丁的作用

What this patch does

此补丁修复了 MIUI 和 HyperOS 上的一个问题：新版 F-Droid 在安装应用前需要关闭 MIUI 系统优化，且无法调用第三方安装器。
This patch fixes the issue on MIUI and HyperOS where the new version of F-Droid requires turning off MIUI System Optimization before installing apps, and cannot invoke third-party package installers.
该修复通过在发送安装意图时显式指定安装器包名来生效。
The fix works by explicitly specifying the installer package name when sending install intent.

> 理论上它适用于其他具有类似包安装器 / 系统优化限制的设备，但无法保证。
> Theoretically it works for other devices with similar package installer / system optimization restrictions, but there is no guarantee.

## 如何使用？

How to use?

- 要更改F-droid的安装模式，你需要转到设置更改默认的"安装方式"
- To change F-Droid's install mode, you need to go to Settings and change the default "Installation method"
![new](./Screenshot/Screenshot_2026-12-12-22-51-39-633_org.fdroid.fdroid.debug-edit.jpg)
- 然后，选择一个适合你的安装模式，"外部安装器"或"Root"
- Then, choose an installation mode that suits you, either "External Installer" or "Root"
  ![new](./Screenshot/Screenshot_2026-12-12-22-51-24-064_org.fdroid.fdroid.debug-edit.jpg)
使用root安装，安装来源仍会被记录为F-droid。
When installing with root, the installation source will still be recorded as F-droid.
- 使用"外部安装器"你需要指定一个安装器的包名，如InstallerX
- When using "External Installer", you need to specify the package name of an installer, such as InstallerX
  ![new](./Screenshot/Screenshot_2026-12-12-22-51-39-633_org.fdroid.fdroid.debug-edit.jpg)
 ![new](./Screenshot/Screenshot_2026-12-12-22-51-50-921_org.fdroid.fdroid.debug-edit.jpg)
![new](./Screenshot/Screenshot_2026-12-12-22-53-15-115_com.rosan.installer.x.revived.jpg)

## 上游源码

Upstream Source

原始 F-Droid 客户端：https://gitlab.com/fdroid/fdroidclient
Original F-Droid Client: https://gitlab.com/fdroid/fdroidclient
上游项目许可证：GNU GPL v3 或更高版本
License of upstream project: GNU GPL v3 or later

## 所做的更改

Changes made

- 添加了为包安装意图指定安装器包名的代码
- Added code to specify installer package name for package installation intent
- 未对上游源码做其他修改
- No other upstream source modifications

## 构建说明

Build instructions

```
$env:JAVA_HOME="X:\path\to\JDK17\jdk-17.0.11"
$env:ANDROID_SDK_ROOT="X:\path\to\Android\Sdk"
$env:ANDROID_HOME=$env:ANDROID_SDK_ROOT
$env:PATH="$env:JAVA_HOME\bin;X:\path\to\Git\cmd;$env:PATH"
cd X:\path\to\project\fdroidclient

.\gradlew.bat :app:assembleFullDefaultDebug --dependency-verification=off

.\gradlew.bat :app:testFullDefaultDebugUnitTest `--tests "org.fdroid.install.AppInstallManagerTest"`
--tests "org.fdroid.settings.SettingsManagerTest" `
--dependency-verification=off
```

## 许可证

License

本项目采用 **GNU 通用公共许可证第 3 版（GPLv3）** 许可。
This project is licensed under the **GNU General Public License Version 3 (GPLv3)**.
完整许可证文本请参见 `LICENSE` 文件。
See the `LICENSE` file for full license text.

如果你分发修改后的二进制文件（APK），你**必须**依据 GPLv3 提供相应的源代码。
If you distribute modified binaries (APK), you **MUST** provide the corresponding source code under GPLv3.

## 免责声明

Disclaimer

这是非官方的第三方补丁版本，与官方 F-Droid 项目无关。
This is an unofficial third-party patched version, NOT affiliated with the official F-Droid project.
请勿使用官方 F-Droid 标志和商标。
Do NOT use official F-Droid logo and trademarks.
