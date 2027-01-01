# 默认应用增强 · DefaultAppPlus

在小米 HyperOS 上自定义应用类别、首选应用和备用顺序，让小爱同学按你的选择打开应用或控制音乐。支持从独立应用管理规则，也可以通过 LSPosed 在系统默认应用页面和小爱音乐设置中增加入口。

**0.5.15 测试版** · Android 13 及以上 · Xposed API 82 · 包名 `local.defaultplus`

**[下载四件套 ZIP](https://github.com/Pb-ctrl/DefaultAppPlus/releases/download/v0.5.15/DefaultAppPlus-v0.5.15-Full.zip)** · [全部发布文件](https://github.com/Pb-ctrl/DefaultAppPlus/releases/tag/v0.5.15) · [SHA-256 校验清单](https://github.com/Pb-ctrl/DefaultAppPlus/releases/download/v0.5.15/SHA256SUMS.txt)

ZIP 内含 4 个 APK、中文离线指南和校验清单。解压后按需安装到**手机**，不要在 LSPosed、KernelSU 或 Magisk 中刷入 ZIP。单独下载下表的 APK 可直接打开安装。GitHub 的 Source code 只包含默认应用增强源码。

## 下载与选装

| 点击下载 APK | 功能 | 安装条件 |
| --- | --- | --- |
| [默认应用增强 0.5.15](https://github.com/Pb-ctrl/DefaultAppPlus/releases/download/v0.5.15/DefaultAppPlus-0.5.15.apk) | 自定义类别、首选与备用顺序，小爱整句识别后接管音乐指令 | Android 13+，构建号 20 |
| [KA Music 5.0.0 Build 9](https://github.com/Pb-ctrl/DefaultAppPlus/releases/download/v0.5.15/KA-Music-build9.apk) | 播放音乐、恢复队列、确认耳机或扬声器输出，保留自动切歌与断连保护 | Android 8+，仅 ARM64，专用恢复入口需 Android 14+ |
| [手环小爱转发 1.6.9](https://github.com/Pb-ctrl/DefaultAppPlus/releases/download/v0.5.15/BandAiProbe-1.6.9.apk) | 将手环识别文字交给手机小爱处理，把答复传回手环，支持音乐控制 | Android 11+，需支持小爱的手环及小米运动健康 |
| [FreeClip 小爱助手 0.11.0](https://github.com/Pb-ctrl/DefaultAppPlus/releases/download/v0.5.15/FreeClip-0.11.0.apk) | 华为 FreeClip 双击唤醒、息屏语音唤醒、麦克风切换和左右耳手势配置 | Android 12+，需配对 FreeClip |

- **只管理应用和桌面快捷方式**，只装默认应用增强，无需 LSPosed。
- **想让手机小爱播放音乐**，安装默认应用增强并配置 LSPosed。可以选已有播放器；想复现无会话恢复，推荐配套 KA Music Build 9。
- **想从手环或耳机唤醒**，按设备加装对应模块。手环与耳机助手互不依赖，不使用的组件可以不装。

## 安装顺序与 LSPosed 作用域

完整组合建议使用 Android 14 以上的 ARM64 小米手机。先确认 LSPosed 正常工作，并单独打开超级小爱，完成首次授权，测试「现在几点」。本包没有附带 Root、LSPosed、小米运动健康或超级小爱。

1. 先安装并打开播放器，再安装默认应用增强，最后按需安装手环和耳机模块。首次安装只给本次使用的文件管理器授予安装权限。
2. 打开 LSPosed 管理器 → 模块，分别点入已安装的模块，打开启用开关，按下表勾选。若列表中找不到系统应用，请先显示系统应用并按包名搜索。
3. 配好所有作用域后重启手机一次，或重启相应目标应用进程。升级模块后也需要重新加载。
4. 按下方顺序先验证手机，再测试手环和耳机，方便定位哪一步没有生效。

| 模块（包名） | LSPosed 勾选范围 |
| --- | --- |
| 默认应用增强 `local.defaultplus` | 语音联动选超级小爱 `com.miui.voiceassist`。需要原生设置入口时再选设置 `com.android.settings` 和权限控制器 `com.android.permissioncontroller` |
| KA Music `com.hoilai.mm.music.autotest` | 普通播放器，无需在 LSPosed 启用，也无需勾选为其他模块的作用域 |
| 手环小爱联调 `local.band.xiaoaitest` | 同时选小米运动健康 `com.mi.health` 和超级小爱 `com.miui.voiceassist` |
| FreeClip 小爱助手 `local.freeclip.assist` | 仅选超级小爱 `com.miui.voiceassist`，主进程和 core 子进程同属这个应用 |

三个模块分别配置。无需勾选系统框架或全部应用。手环模块没有桌面图标，安装后直接在 LSPosed 中管理。

## 四个应用怎么配置

### 1. KA Music

打开测试版，选择一首有权播放的歌曲，确认能正常出声，加入播放队列并暂停。使用本地歌曲时可在「我的 → 本地音乐」授权读取音频并扫描。若手机有多个同名播放器，按包名 `com.hoilai.mm.music.autotest` 区分。首次未建队列时，请先手动选歌。

这是基于 [KA Music 上游项目](https://github.com/umr-xiaomai/kgka_Music_hl) 的非官方修改测试版。遵循上游说明，仅供学习交流，请勿用于商业用途。默认应用增强和 KA Music 使用调试签名，请勿将此测试版视为上游正式发行包。

### 2. 默认应用增强

打开「音乐」→「添加应用」→ 选中 KA Music 测试版 →「设为首选」。需要备用时将其他播放器「加入备用末尾」，再用「备用上移 / 下移」调整。首页打开「小爱语音联动」，音乐页打开「启用此类别语音规则」「普通听歌」「播放控制」。按需启用「锁屏时允许控制音乐会话」。

先直接对手机小爱说「播放音乐」，再测试「暂停播放」「继续播放」「下一首」。需要锁屏控制时再锁屏重复测试。若只想打开界面，请解锁后说「打开音乐」。

### 3. 手环小爱转发

在手机小米运动健康中完成手环绑定并保持连接。确认手环能打开原生小爱，允许运动健康正常后台运行。当前适配代码检查小米运动健康 **3.59.2** 和超级小爱 **8.2.65.4714**，版本不同可能不加载。

在手环原生小爱入口先问「现在几点」，再说「播放手机音乐」。等答复后依次试「暂停」「继续播放」。手环说话内容会经运动健康转发给手机小爱。若显示执行结果未知，先检查手机播放状态，再决定是否重说，避免重复切歌。

### 4. FreeClip 小爱助手

先在系统蓝牙中配对并连接耳机，确认已开启媒体音频。打开助手，按提示授予附近设备、麦克风和通知权限，选择唤醒方式，点击「开启自动监听」。需要长期息屏使用时检查后台和省电限制。调整灵敏度后关闭再开启监听。

| 唤醒方式 | 使用场景 |
| --- | --- |
| 智能切换 | 单设备优先耳机，双设备优先手机；可选播放时优先音质 |
| 手机监听 | 待机时由手机收音，请让手机能听到唤醒词 |
| 耳机直听 | 待机用耳机，播放音乐时改用手机收音 |
| 仅双击唤醒 | 待机不录音，适合不需要持续语音监听的用户 |

佩戴后先试双击，听到两声提示再说指令。双击可在亮屏时使用，语音唤醒只在息屏时使用。双耳佩戴时检查左右耳手势预设并等待耳机回读。**更改手势会写入耳机，影响其他已连接设备**，建议先记下原配置。停用前可先恢复原手势，再关闭自动监听。排查时打开「日志与诊断」。

### v0.5.15 更新

- 手机小爱在整句识别完成后优先匹配精确规则，同轮请求去重。未匹配的问答交给小爱。
- 兼容手环转发的 `query7` 和 `query7.resume` 两种请求。手机和手环共用首选及备用顺序。
- 首选播放器没有会话时，优先尝试它支持的后台恢复入口。已发送的播放请求超时后不重复发送。
- 配套 KA Music Build 9 已验证手机及手环无会话恢复播放。其他播放器需要可用的媒体服务、媒体按键入口或既有会话，兼容性因应用而异。

独立界面可直接管理和启动类别。系统设置入口和小爱联动需要已配置的 LSPosed 环境。单独下载的默认应用增强 APK 只含该模块，手环转发和 KA Music 专用功能的依赖见[配套说明](#锁屏手环与-freeclip)。

### 安装与升级

- 建议先安装到测试设备。若系统提示安装权限，只为本次打开 APK 的文件管理器授权，完成后可关闭。
- 已安装同签名版本时可覆盖安装。若提示签名冲突，先记录现有规则，卸载会清除配置。本测试包使用 Android 调试签名。
- 默认应用增强 APK 的 SHA-256 为 `4768792d2e0e42c3b4373cd961b2e37ae8dba041557a437bc379a48d29209485`。校验不符时请停止安装，重新从发布页下载。

> 这是非官方实验项目。模块只处理能匹配到的启动请求和语音指令。Android 的浏览器、桌面等系统角色仍由系统管理，第三方应用写死的跳转目标也可能不受影响。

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

本仓库的源码对应默认应用增强，配套 APK 在本次 Release 中单独提供，也包含在四件套 ZIP 内。

- **手环转发**依赖 BandAiProbe（本次验证版本为 1.6.9） 将手环识别文字通过小米运动健康交给手机小爱。安装本模块不会单独开启手环转发。
- **KA Music** 的后台队列恢复针对测试包 `com.hoilai.mm.music.autotest`。手环专用播放入口需要 Android 14 及以上。Build 7 支持明确请求手机外放，Build 8 增加耳机输出确认。Build 9 增加冷启动时的扬声器就绪检查。普通发行版可能没有这些接口。
- **FreeClip** 是测试使用的蓝牙耳机。耳机唤醒小爱的监听功能由独立助手提供，本模块不负责持续收音。

**注意外放**  配套版本在未检测到外部音频设备时，手机或手环明确要求播放可能从手机扬声器出声。收到耳机模式请求后，Build 9 会刷新输出状态，设备未就绪时最多检查 5 次，每次间隔 150 毫秒。只检查设备，不重复发送播放。输出不明、通话通道未就绪或请求过期时跳过。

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

产物位于 `outputs/DefaultAppPlus-0.5.15.apk`。不同签名的 APK 不能直接覆盖安装，卸载会丢失本地规则，操作前请先记录配置。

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
