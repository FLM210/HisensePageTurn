# 墨屏翻页 1.2

**简体中文** · [English](README.en.md)

海信 Touch Lite 上的离线翻页助手。单按墨智键，助手在勾选的前台应用内模拟一次右侧轻触。无需 Root。项目与海信及阅读应用厂商无关联。

## 安装和使用

1. 从对应版本的 Releases 下载 `HisensePageTurn-1.2.apk` 和 `SHA256SUMS`。在 PowerShell 运行 `Get-FileHash .\HisensePageTurn-1.2.apk -Algorithm SHA256`，核对摘要后安装。若系统要求，仅对本次使用的安装来源临时允许安装，完成后可关闭该许可。
2. 打开「墨屏翻页」，点「打开无障碍设置」，找到同名服务，阅读系统说明后手动开启。无需关闭其他服务。
3. 在「选择生效应用」按名称或包名搜索，勾选即保存。可全不选或恢复默认。可见列表限有桌面启动入口的应用，排除助手自身、桌面及系统界面。
4. 开启「AI 键单按翻页」，重新进入正文。先确认手指轻触屏幕右侧能翻到下一页。助手模拟的位置在宽度 88%、高度 50% 处。回到助手可查看本次运行的接收数和手势完成数。完成数不能证明实际翻过的页数。

默认勾选微信读书墨水屏版和番茄小说，仅匹配这两款应用已适配的正文窗口。**其他勾选应用的普通页面都可能触发右侧按钮**，请只选择合适的应用。助手仅监听短按，双击和长按仍由系统处理。停用可关闭总开关或关闭同名无障碍服务。卸载可在系统应用管理中完成。

## 适配和隐私

- 已测试海信 Touch Lite HITV205N，Android 11。最低 API 30。设备必须发送 `hmct.intent.action.aikey.shortpress`。同品牌其他机型、系统升级和应用改版均可能不兼容。
- 微信读书墨水屏版 2.1.2（`com.tencent.weread.eink`）和番茄小说 4.9.0.99（`com.dragon.read`）按正文 Activity 类名判断。其他应用依赖可识别的 Activity。使用最近的窗口状态事件判断前台，弹窗、切换过快、多窗口或服务重连可能造成误判。无响应时请退出正文再进入。切入窗口后 320 毫秒内忽略信号，450 毫秒内去重。
- 无障碍服务使用窗口状态事件的包名和类名，并可模拟轻触。未开启窗口内容读取能力，不获取正文节点或截图。应用不申请联网权限，选择仅在本机保存，系统日志记录诊断计数和状态。Android 11 下同名广播可能由其他应用发出。
- 1.2 真机使用定向模拟广播验证了两款正文的手势、重复信号过滤、勾选与取消、重启进程后保持、桌面和助手排除。之前的实按测试中，用户反馈本机短按值为 12 时翻页正常且无提示。1.2 未逐款实按或核对实际页数，未实测锁屏、整机重启或长期后台。代码在锁屏或息屏时拦截手势。

## 可选的系统提示处理

**安装和使用不要求修改系统设置。** 若短按时反复出现未设置墨智键的系统提示，在已测试固件上，短按原值为 0 时系统会自行弹出提示。助手不能取消该提示。

`12` 是该固件未分配的非官方值。写入后会影响全机短按，包括助手未开启或已卸载时。可能导致设置页无选中项、系统重置、其他功能被替换或固件升级后出现不同动作。没有明确需要、型号不符、原值不是 0 或无法记录原值时，请跳过。助手不会自动改写或恢复该值。

如自行决定测试，请在可信电脑上使用 ADB，仅连接目标设备，确认型号和序列号，按顺序在同一 PowerShell 会话执行。先把原值另行记在本地，以便以后恢复。

```powershell
adb devices
$device = Read-Host '输入目标设备序列号'
adb -s $device shell getprop ro.product.model
$before = adb -s $device shell settings get global eink_key_click
$before
```

仅在确认型号、原值和风险后执行以下可选操作。

```powershell
if ($before -ne '0') { throw '原值不是 0，停止修改' }
adb -s $device shell settings put global eink_key_click 12
adb -s $device shell settings get global eink_key_click
```

需要恢复时，先确认仍连接同一设备。重新打开 PowerShell 后需重新指定目标设备并从记录中填写原值，勿把修改后的当前值当作原值。卸载助手不会恢复系统设置。

```powershell
if ($before -ne '0') { throw '请先核对并填回此前记录的原值' }
adb -s $device shell settings put global eink_key_click $before
adb -s $device shell settings get global eink_key_click
```

核对读回值与记录一致后，可关闭 USB 调试。

## 构建

参见 [Windows 构建说明](BUILD.md) 和 [1.2 发布说明](RELEASE.md)。自行构建的测试包使用独立证书，不能直接覆盖发布版。
