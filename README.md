# 默认应用增强 · DefaultAppPlus

在小米 HyperOS 上自定义应用类别、首选应用和备用顺序，让小爱同学按你的选择打开应用或控制音乐。支持从独立应用管理规则，也可以通过 LSPosed 在系统默认应用页面和小爱音乐设置中增加入口。

**0.5.10 测试版** · Android 13 及以上 · Xposed API 82 · 包名 `local.defaultplus`

**[下载安装包 ZIP（v0.5.10）](https://github.com/Pb-ctrl/DefaultAppPlus/releases/download/v0.5.10/DefaultAppPlus-v0.5.10-Android.zip)** · [查看发布说明和校验值](https://github.com/Pb-ctrl/DefaultAppPlus/releases/tag/v0.5.10)

手机上下载上面的 ZIP，解压后点开 `DefaultAppPlus-0.5.10.apk` 安装，无需编译。压缩包内附中文安装说明和 `SHA256SUMS.txt`。GitHub 自动生成的 “Source code” 压缩包只含源码。

独立界面可直接管理和启动类别。系统设置入口和小爱联动需要已配置的 LSPosed 环境。安装包仅含默认应用增强，手环转发和 KA Music 专用功能的依赖见[配套说明](#锁屏手环与-freeclip)。

### 安装与升级

- 建议先安装到测试设备。若系统提示安装权限，只为本次打开 APK 的文件管理器授权，完成后可关闭。
- 已安装同签名版本时可覆盖安装。若提示签名冲突，先记录现有规则，卸载会清除配置。本测试包使用 Android 调试签名。
- APK 的 SHA-256 为 `871e081b6ca44d98f258adbf086b1f6e40649d962ce16dde2a01ab191fe740a7`。校验不符时请停止安装，重新从发布页下载。

> 这是非官方实验项目。模块只处理能匹配到的启动请求和语音指令。Android 的浏览器、桌面等系统角色仍由系统管理，第三方应用写死的跳转目标也可能不受影响。

## 快速上手

1. 安装后打开「默认应用增强」，选择「音乐」或新建一个类别。
2. 点击「添加应用」，将常用播放器设为首选。其他播放器可以「加入备用末尾」，再用「备用上移」或「备用下移」调整顺序。
3. 先点「启动」检查首选应用能否打开。也可以用「添加到桌面」创建类别快捷方式。
4. 要接入小爱，在 LSPosed 启用模块，按需配置下表中的作用域。重启对应应用进程，或重启手机。
5. 回到模块首页打开「小爱语音联动」，进入音乐类别，启用此类别语音规则、普通听歌和播放控制。需要息屏操作时，再打开「锁屏时允许控制音乐会话」。

| LSPosed 作用域 | 提供的功能 |
| --- | --- |
| 超级小爱 `com.miui.voiceassist` | 手机语音控制、小爱音乐设置中的「自定义音乐源」、兼容的手环请求 |
| 设置 `com.android.settings` | 默认应用页面中的「默认应用增强」入口 |
| 权限控制器 `com.android.permissioncontroller` | 部分系统版本的默认应用页面入口 |

只使用独立界面管理和启动类别时，无需启用以上作用域。无需勾选系统框架或所有应用。

## 规则怎么用

内置音乐、视频、浏览器、地图导航、文件管理、应用商店、相机、相册、小说阅读、下载工具、笔记和扫一扫 12 个模板。可以增加、删除和恢复类别，编辑名称、图标及整句触发词。音乐与地图还提供可选的系统标准启动入口。

例如，新建「通勤」类别，添加两个地图应用，设定首选和备用，再把「我要出发」写入整句触发词。打开语音联动和类别开关后，在手机解锁状态下测试。自定义整句优先于音乐预设，建议避免把「暂停」等控制词设置为其他类别的触发词。

| 说法 | 对应行为 |
| --- | --- |
| 打开音乐 | 解锁时打开选中的播放器 |
| 播放音乐、继续播放 | 请求指定播放器播放已有队列 |
| 暂停播放、上一首、下一首 | 控制已建立的媒体会话 |
| 手环说「播放手机音乐」 | 需要下文所述的配套转发模块 |

普通听歌、指定歌曲、指定歌手、指定平台、播放控制可以分别开关。歌曲和歌手规则用于识别启动意图，未实现跨播放器搜索或保证点播指定歌曲。备用顺序用于选择可用应用，已经发送的音乐操作超时后不会自动换播放器重放。

## 锁屏、手环与 FreeClip

一般播放器需要先打开并播放一首歌，建立 Android 媒体会话。锁屏时模块不主动解锁或弹出播放器界面。部分播放器结束进程后需要手动恢复会话。

本仓库仅包含默认应用增强模块。以下配套组件不在仓库中。

- **手环转发**依赖 BandAiProbe 1.6.3 将手环识别文字通过小米运动健康交给手机小爱。安装本模块不会单独开启手环转发。
- **KA Music** 的后台队列恢复针对测试包 `com.hoilai.mm.music.autotest`。手环专用播放入口需要 Android 14 及以上。Build 7 支持明确请求手机外放，Build 8 增加耳机输出确认。普通发行版可能没有这些接口。
- **FreeClip** 是测试使用的蓝牙耳机。耳机唤醒小爱的监听功能由独立助手提供，本模块不负责持续收音。

**注意外放**  配套版本在未检测到外部音频设备时，手环明确要求播放可能从手机扬声器出声。收到耳机模式请求后，Build 8 会刷新输出状态，设备未就绪时最多检查 5 次，每次间隔 150 毫秒。只检查设备，不重复发送播放。输出不明、通话通道未就绪或请求过期时跳过。

## 兼容性与排查

开发环境为 REDMI K80、HyperOS 4、Android 17、超级小爱 8.2.65.4714。系统和小爱内部接口会随版本变化，最低安装版本不代表所有功能都兼容。

| 现象 | 优先检查 |
| --- | --- |
| 原生设置里没有入口 | 检查设置和权限控制器作用域，重启对应进程，也可先用独立界面 |
| 小爱提示找不到音乐软件 | 确认总开关、类别语音规则、普通听歌和首选播放器均已配置 |
| 锁屏时没有反应 | 检查锁屏开关，先在播放器中播放并暂停一首歌，确认存在媒体会话 |
| 手环能问天气但不能控制音乐 | 查看日志有没有「手环音乐请求」，再核对转发模块和播放器版本 |
| 显示指令已发送但没声音 | 区分指令提交与播放器确认，检查系统媒体输出、耳机连接和音频焦点 |

在「日志管理」中可搜索、复制、导出或清空模块事件。模块日志使用 UTC，保存在应用私有目录 `no_backup/events.log`，按 7 天和 256 KiB 限制。提交问题前请移除个人信息，仅提供版本、复现步骤、预期结果和相关脱敏事件。

停用时可先关闭语音联动和已启用的标准启动入口，再在 LSPosed 中禁用本模块并重启相应进程。

## 从源码构建

需要 Windows PowerShell、JDK 17、Android SDK Platform 35、Build Tools 37.0.0 和 Xposed API 82 的编译用 JAR。请使用自己的 Android 调试签名，切勿提交密钥。脚本默认使用用户目录下的 `.android/debug.keystore`，可先通过 Android Studio 构建一次调试项目来生成它。

在仓库根目录执行以下命令。将 SDK 和 API 文件位置替换为本机路径。

```powershell
$sdk = 'C:\Android\Sdk'
$xp = 'C:\Android\xposed\api-82.jar'
New-Item -ItemType Directory -Force outputs, work/module/bin | Out-Null
Push-Location work/module
try {
    .\build.ps1 -sdk $sdk -xp $xp
} finally {
    Pop-Location
}
```

产物位于 `outputs/DefaultAppPlus-0.5.10.apk`。不同签名的 APK 不能直接覆盖安装，卸载会丢失本地规则，操作前请先记录配置。

## 本地测试

规则和日志测试仅需 JDK。在仓库根目录运行，测试数据请使用独立目录。

```powershell
Push-Location work/module
try {
    New-Item -ItemType Directory -Force tests, test-data | Out-Null
    javac -encoding UTF-8 -d tests src/Rules.java src/Events.java LogTest.java
    java -cp tests local.defaultplus.LogTest test-data
} finally {
    Pop-Location
}
```

通过时输出 `Android log tests PASS`。覆盖指令匹配、版本判断、防重复发送、日志脱敏、容量限制、过期和写入异常隔离。手环识别、蓝牙实际出声、锁屏及系统更新兼容性仍需真机验证。

## 源码导航

- [Main.java](work/module/src/Main.java) 管理类别、候选应用和日志界面。
- [Rules.java](work/module/src/Rules.java) 定义语音预设和播放判断。
- [Hook.java](work/module/src/Hook.java) 接入系统设置、小爱和手环转发。
- [ColdPlay.java](work/module/src/ColdPlay.java) 等待媒体服务并检查播放状态。
- [Events.java](work/module/src/Events.java) 管理本地事件记录。
- [LogTest.java](work/module/LogTest.java) 提供无需手机的规则和日志测试。
