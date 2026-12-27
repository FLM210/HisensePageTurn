# 从源码构建 1.2

在 Windows x64 的 PowerShell 5.1 下验证。使用 Microsoft OpenJDK 17.0.21.1+2、Android SDK Platform 30 revision 3 和 Android SDK Build Tools 34.0.0。源码与资源均使用 UTF-8。无需 Gradle，脚本不下载依赖。

## 准备工具

使用 [Microsoft OpenJDK](https://learn.microsoft.com/java/openjdk/download) 的 JDK 17，使用 Android SDK Manager 安装 `platforms;android-30` 与 `build-tools;34.0.0`。也可将 Android 官方的 [平台包](https://dl.google.com/android/repository/platform-30_r03.zip) 和 [Windows 构建工具](https://dl.google.com/android/repository/build-tools_r34-windows.zip) 分开解压。分别选用含 android.jar 和 aapt.exe 的目录。验证所用压缩包的 SHA-256 见下表，其他 JDK 更新版本的摘要会不同。

| 文件 | SHA-256 |
| --- | --- |
| Microsoft JDK 17.0.21.1+2 Windows x64 ZIP | 364901796b376c427b4a0ff1caebc7ed37c0b055d6a1846b2e2258fc3b166683 |
| platform-30_r03.zip | f3f5b75744dbf6ee6ed3e8174a71e513bfee502d0bc3463ea97e517bff68d84e |
| build-tools_r34-windows.zip | 9be665ad74ef22bf0e489b37db465074484df79b95f26d759945d5c25a47b326 |

## 执行

从仓库根目录运行。已设置 JAVA_HOME 和 ANDROID_HOME 且采用标准 SDK 目录时可直接运行以下命令。

```powershell
.\build.ps1 -TestSign
```

也可在当前目录的 tools 文件夹内分别解压，按实际目录名传参。

```powershell
.\build.ps1 -Jdk '.\tools\jdk-17.0.21.1+2' -Platform '.\tools\android-11' -BuildTools '.\tools\android-14' -TestSign
```

脚本使用 aapt 打包、javac 编译、D8 转换和 zipalign 对齐。每次生成新的 build 子目录，输出路径及 SHA-256 会打印在终端。省略 -TestSign 时只生成未签名的 unsigned.apk。加入该开关还会生成 test.apk 并验证签名。测试密钥每次临时生成并在结束时删除，不可用于持续更新。不要提交 build 目录。测试包与发布版同包名而签名不同，建议在独立测试设备安装。

## 复核

```powershell
$bt = Join-Path $env:ANDROID_HOME 'build-tools\34.0.0'
& "$bt\apksigner.bat" verify --verbose --print-certs .\HisensePageTurn-1.2.apk
& "$bt\zipalign.exe" -c 4 .\HisensePageTurn-1.2.apk
```

发布私钥不随源码提供。临时签名、证书和打包时间会影响整个 APK 的哈希。可将两个 APK 分别作为 ZIP 解压，比较除 META-INF 签名文件以外的清单、classes.dex、resources.arsc 和两份 res XML。用上表环境重建时，五个条目的解压内容与发布包逐字节相同。
