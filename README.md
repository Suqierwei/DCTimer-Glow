# DCTimer Glow

> 面向魔方玩家的 Android 计时、打乱与智能魔方应用。基于 DCTimer-Android-BLE 与 DCTimer-Android 系列的非官方定制分支，当前版本 **3.3.0**。

DCTimer Glow 在保留 DCTimer 多项目计时、打乱和成绩统计的基础上，加入了更直观的三阶魔方 3D 打乱回放、清晰可读的青音液态玻璃界面，以及更适合日常练习的成绩反馈与 PB 庆祝动画。

[下载 Glow](https://github.com/Suqierwei/DCTimer-Glow/releases) · [功能亮点](#功能亮点) · [界面入口](#界面入口) · [本地构建](#构建) · [English](README-en.md)

## 界面预览

| 选择打乱与专项训练 | 打开计时页菜单 | 调整液态玻璃 |
| :---: | :---: | :---: |
| ![三阶随机状态和训练项目](.github/assets/glow-3.3.0/scrambles.jpg) | ![布局编辑器和打乱详情入口](.github/assets/glow-3.3.0/menu.jpg) | ![玻璃材质、模糊半径与边缘折射](.github/assets/glow-3.3.0/glass.jpg) |
| **自定义字体与背景** | **初音未来 · Miku Crystal☆** | **蔚蓝档案 · 夏莱的星空** |
| ![计时器和公式文字设置](.github/assets/glow-3.3.0/appearance.jpg) | ![Glow 原创主题选择与起停音试听](.github/assets/glow-3.3.0/miku.jpg) | ![阿罗娜主题与推荐文字搭配](.github/assets/glow-3.3.0/blue-archive.jpg) |

在 **设置 → 界面 → Glow 动漫主题** 中可以预览配色、试听起停音。想保留手动调整的字体和颜色，切换主题时请留空「使用推荐的文字搭配」。

## 功能亮点

### 计时与成绩

- 支持常见 WCA 项目及其他魔方变体的计时，包含二阶、三阶、四阶至七阶、三盲、最少步、金字塔、斜转、魔表、五魔方、SQ1 等打乱类型。
- 记录单次成绩、分组统计与历史成绩；支持罚时、DNF、成绩编辑和删除。
- 保存成绩后显示与上一次的对比：**比上次快、比上次慢或持平**，计入 +2 秒罚时，DNF 不参与 PB。
- **PB 反馈**：只有严格超过同一项目历史最快成绩时才提示新 PB，并播放不拦截操作的双波礼花动画（emoji、彩纸、星光和扩散光环）。

### 三阶 3D 打乱播放器

3.3.0 新增标准三阶打乱回放：

- 从复原状态开始，按打乱公式逐层执行真实转层动画，不是逐帧图片替换。
- 支持 **播放、暂停、继续、重播**，以及五档倍速：0.5×、0.75×、1×、1.5×、2×。
- 当前公式、步骤编号和进度条同步更新；可以点击公式任意一步、拖动进度条，或使用上一步/下一步逐步回看。
- 播放过程中可以拖动观察视角、双指缩放，保留 2D/3D 切换、视角复位。
- 拖动或卡顿不会跳过未展示的步骤；关闭动画时直接显示每步结果。

> 3D 播放器当前面向标准三阶公式。其他项目仍可按原有方式查看打乱图或展开公式。

<p align="center">
  <img src=".github/assets/glow-3.3.0/player.jpg" width="280" alt="三阶打乱播放到第 4 步，共 19 步，当前转动 R2 高亮显示" />
</p>

### 打乱生成

- 打乱公式由算法实时生成，并非预存公式库。
- 三阶 WCA 随机态打乱：随机生成长方体合法状态，再用两阶段求解器求出还原步骤作为打乱；理论状态数约 4.3×10¹⁹，没有固定公式数量上限。
- 按步数生成的项目可手动设置长度（界面最大 180 步）；WCA 随机态项目的长度由生成状态决定。
- 工程内不包含打乱公式数据库；`twophase.dat` 一类的数据是求解器查表缓存。

### 智能魔方与蓝牙设备

- 包含 GAN 智能魔方、GAN 魔方机器人、奇艺/魔域智能魔方及智能计时器等协议实现。
- 支持连接状态显示、实时魔方状态、打乱完成进度、解法提示和设备方向跟随等界面反馈。
- 具体可用功能取决于设备型号、固件版本与系统蓝牙权限。

### 青音液态玻璃界面

- 基于 **Qyin Liquid Glass 3.0** 的 Android View 适配，保留原有布局、图标、点击入口和计时触摸路由。
- 工具栏、导航底板、设置行、弹窗和浮层使用通透玻璃材质：清晰中心、边缘局部弯折、方向性柔光与磨砂渐变。
- 设置、成绩等页面移除整页白色覆盖层，使用共享壁纸与局部对比保护，保证文字可读性。
- 大尺寸静态壁纸、应用主题渐变参与折射；API 33+ 优先使用 AGSL，其余设备使用 Canvas 路径。不依赖定时整页截图模拟背景。
- 支持关闭玻璃效果恢复原控件样式；系统关闭动画时减少或跳过装饰性动画。

### 个性化

- 支持多种应用图标、主题、纯色/图片/视频背景以及文字颜色、字号、透明度和布局位置调整。
- 计时器文字可选实心或玻璃笔画样式，并保留 READY、RUNNING 等状态色。
- 设置项、成绩分享、快捷键与原有偏好继续保留；升级安装不会重置本地成绩和设置。

## 界面入口

1. 打开应用后选择打乱项目并生成公式。
2. 点击计时页面的三阶魔方预览，打开打乱详情；在 3.3.0 中点击底部 **▶ 播放** 开始 3D 回放。
3. 在设置中调整计时精度、打乱长度、背景、主题以及液态玻璃相关选项。

## 技术栈

| 项目 | 说明 |
| --- | --- |
| 语言 | Java |
| UI | Android Views、自定义绘制 View |
| 最低系统 | Android 4.0（API 14） |
| 编译目标 | Android 15（compileSdk / targetSdk 35） |
| 构建工具 | Gradle 8.11.1、Android Gradle Plugin 8.9.2 |
| 主要依赖 | AppCompat 1.6.1、Material Components 1.11.0、RecyclerView 1.3.2、ConstraintLayout 2.1.4 |
| 数据存储 | SQLite（成绩与设置，数据库版本 9）、SharedPreferences |
| 图形 | Canvas、OpenGL ES、AGSL（API 33+） |

## 项目结构

```text
glow_liquid_330/
├── app/
│   ├── build.gradle                 # 版本、签名与依赖配置
│   └── src/
│       ├── main/
│       │   ├── java/
│       │   │   ├── com/dctimer/     # 主应用：计时、设置、数据、视图
│       │   │   │   ├── activity/    # MainActivity、TimerStudio 等
│       │   │   │   ├── model/       # 成绩、智能魔方、ScramblePlayback
│       │   │   │   ├── view/        # GlowDigits、SmartCubeImageView 等
│       │   │   │   ├── widget/      # LiquidSeekBar 等
│       │   │   │   └── util/        # 蓝牙协议、方向与通用工具
│       │   │   ├── com/qyin/        # Qyin Liquid Glass 适配
│       │   │   ├── scrambler/       # 各类魔方打乱生成
│       │   │   ├── cs/              # 三阶/四阶/SQ1 求解器
│       │   │   └── solver/          # CFOP、桥式等求解提示
│       │   ├── res/                 # 布局、主题、颜色与多语言资源
│       │   └── assets/              # 字体、主题素材、着色器与许可
│       └── test/                    # JVM 单元测试
├── check_*.py                       # 渲染与交互回归脚本
├── GLASS-3.2.3.md                   # 液态玻璃改动记录
└── README.md
```

## 构建

### 环境要求

- JDK 17
- Android SDK（platform 35、build-tools）
- Gradle 8.11.1，或使用项目自带的 Gradle Wrapper 配置

### Release 构建

在工程根目录准备签名属性后执行：

```bash
gradle :app:assembleRelease
```

签名信息可以通过 `key.properties` 提供，也可以通过 Gradle 属性传入：

```bash
gradle :app:assembleRelease \
  -PreleaseStoreFile=/path/to/release.jks \
  -PreleaseStorePassword=YOUR_STORE_PASSWORD \
  -PreleaseKeyAlias=YOUR_KEY_ALIAS \
  -PreleaseKeyPassword=YOUR_KEY_PASSWORD
```

签名文件与密码不包含在源码包中。未配置 Release 签名时，Release 构建会被构建脚本拒绝；仅调试可使用 `gradle :app:assembleDebug`。

生成文件位于 `app/build/outputs/apk/release/`，包名为 `com.dctimer.glow`。

## 验证

以下为 v3.3.0 开发时记录的本地验证结果。

- 截图中的 21 步打乱在 24 种持握方向下逐步核对，共 528 个状态与求解器结果一致。
- 18 种基本转动在 64 个起始状态下完成正向与逆向几何验证，共 2304 次转层核对。
- 播放器的暂停、继续、跳转、卡顿、减少动画和重复触发测试通过。
- 成绩对比、持握方向等既有 JUnit 测试通过。
- 发布 APK 通过 v1/v2/v3 签名校验、版本信息检查与压缩包完整性检查。

> 注：以上为本地 JVM/脚本及构建验证，不等同于真机触摸、帧率、内存或耗电测试；不同设备上的液态玻璃性能和智能魔方兼容性仍需实机确认。

## 版本记录（近期）

- **3.3.0**：新增三阶 3D 打乱播放器，支持暂停、倍速、逐步回放、公式联动与视角操作。
- **3.2.9**：修复首次 PB 礼花不显示的问题，升级为双波庆祝动画。
- **3.2.8**：加入 PB 庆祝浮层。
- **3.2.7**：加入成绩对比与 PB 提示、数据库升级至 v9；重做细轨道圆形滑块；弱化玻璃黑边。
- **3.2.6**：缩短设置开关、提高文字对比度，修复列表滚动闪烁。
- **3.2.5**：优化液态玻璃底板缓存与导航切换稳定性。

## 许可与致谢

- DCTimer Glow 是非官方、非商业的爱好者项目，基于 [DCTimer-Android-BLE](https://github.com/huizhiLLL/DCTimer-Android-BLE)（huizhiLLL）与 **DCTimer-Android**（MeigenChou，Copyright © 2012–2022）开发。
- 应用内声明 Glow 源码按 [GNU GPL v3](LICENSE) 分发，并保留上游署名与第三方许可信息；详细声明见应用内「关于」及上游仓库的 `NOTICE.md`。
- 青音液态玻璃采用 MIT 许可；Kyant、Liquid-Glass-Android 等组件及其许可文件保留在 `app/src/main/assets/`。
- 字体 Fredoka、ZCOOL KuaiLe 采用 SIL OFL 1.1；主题插画、角色与第三方素材的相关权利归各自权利人所有，商业使用或付费分发前需另行确认授权。

> **DCTimer Glow 声明**：本仓库是 [DCTimer-Android-BLE](https://github.com/huizhiLLL/DCTimer-Android-BLE) 的**非官方非商业同人衍生版**，新增动漫主题、配套字体/音效、图标与 ZIP 预设。源码按 **GPLv3** 发布，原始 `LICENSE` 与上游鸣谢保留；「初音未来」「镜音铃」「镜音连」「巡音流歌」等角色 IP 不属于 GPL 授权范围，主题插画/图标为 AI 生成的粉丝向非商业内容，权利归 Crypton Future Media, INC. 及各自权利人所有，本项目与官方无隶属或代言关系。完整声明、字体 OFL 与第三方素材说明见 **[NOTICE.md](NOTICE.md)**；商业使用前须另行取得相关授权。

### 项目与贡献者

- [DCTimer-Android](https://github.com/MeigenChou/DCTimer-Android)：DCTimer-Android 原仓库
- [cstimer](https://github.com/cs0x7f/cstimer)：智能魔方协议以及部分算法参考
- [smartcube-web-bluetooth](https://github.com/poliva/smartcube-web-bluetooth)：智能魔方协议参考
- [qiyi_smartcube_protocol](https://codeberg.org/Flying-Toast/qiyi_smartcube_protocol)：智能魔方协议参考
- [CubicTimer](https://github.com/hato-ya/CubicTimer)：奇艺智能计时器协议参考
- [DCTimer2.0](https://gitee.com/andersgong/DCTimer)：枫叶魔方打乱状态图绘制参考
- [妙言](https://miaoyan.app)：官网设计参考
- [Codex](https://github.com/codex)：开发伙伴

- [Soda](https://space.bilibili.com/400839068)：奇艺智能及风智能测试魔方来源
- [Visionary](https://space.bilibili.com/674586122)：GAN 智能魔方测试
---

如果这个项目对你有帮助，希望你能给它一颗 Star， 这将成为我后续维护的动力 ~

**感谢以下对该项目的赞助支持:**
- 9247
- [锤子](https://space.bilibili.com/3493132083661706)
- [贾梦](https://github.com/nmb1337)

<details>
  <summary>赞助支持</summary>

  <p>
    <img src=".github/assets/sponsor-wechat.png" alt="微信支付赞助码" width="260" />
    <img src=".github/assets/sponsor-alipay.jpg" alt="支付宝赞助码" width="260" />
  </p>
</details>
