<h4 align="right"><strong><a href="README-en.md">English</a></strong> | 简体中文</h4>

# DCTimer Glow

DCTimer Glow 是一款 Android 魔方计时与训练应用，基于 [DCTimer-Android-BLE](https://github.com/huizhiLLL/DCTimer-Android-BLE) 开发。用手机触屏就能开始练习。连接兼容的智能魔方后，你还可以对照屏幕上的 3D 魔方检查打乱，复盘每一步转动，找出最费时的阶段。

- **日常计时** · 生成打乱，使用观察倒计时，记录每次还原成绩并查看平均用时。
- **专项训练** · 查看 CFOP 或 Roux 分段用时，挑出薄弱环节，单独练习 F2L、OLL、PLL 或 CMLL。
- **蓝牙设备** · 支持 GAN、魔域、奇艺的部分智能魔方和奇艺智能计时器，具体型号见[设备列表](#支持)。
- **个性化界面** · 用壁纸、玻璃效果、数字字体和提示音搭配自己的计时界面，也可以通过 ZIP 文件分享预设。

[下载安装](#下载安装) · [主题图鉴](docs/GLOW_CROSSOVER_40.md) · [预设合集](#预设合集) · [授权与鸣谢](NOTICE.md)

> **DCTimer Glow 声明**：本仓库是 [DCTimer-Android-BLE](https://github.com/huizhiLLL/DCTimer-Android-BLE) 的**非官方非商业同人衍生版**，新增动漫主题、配套字体/音效、图标与 ZIP 预设。源码按 **GPLv3** 发布，原始 `LICENSE` 与上游鸣谢保留；「初音未来」「镜音铃」「镜音连」「巡音流歌」等角色 IP 不属于 GPL 授权范围，主题插画/图标为 AI 生成的粉丝向非商业内容，权利归 Crypton Future Media, INC. 及各自权利人所有，本项目与官方无隶属或代言关系。完整声明、字体 OFL 与第三方素材说明见 **[NOTICE.md](NOTICE.md)**；商业使用前须另行取得相关授权。

## 内置主题 · 四十套跨作品同人（v2.5.0）

- [查看《四十·万象》主题图鉴与完整清单](docs/GLOW_CROSSOVER_40.md)：在原有 7 套之外新增 40 套内置主题（id 7–46），覆盖 **龙族 4、东方Project 6、原神 6、崩坏：星穹铁道 5、绝区零 4、明日方舟 4、蔚蓝档案 3、鸣潮 4、宝可梦 4**。
- 每套都带独立的原创同人图标、竖屏场景、字体配色与字距、工具栏/导航/结果与设置页纸色、11 种界面装饰语言之一，以及 40 个独立合成音色库（每库 6 段提示音）。在 **设置 → 界面 → Glow 动漫主题** 顶部选择作品分类即可浏览、试听并应用；应用主题会同步切换桌面图标。
- 这些是根据指定作品创作的免费非官方同人主题，不包含官方立绘、语音、音乐或游戏素材；角色和作品权利归各自权利人，不随 GPLv3 授权，声明详见 [NOTICE.md](NOTICE.md)。

## 预设合集

- [《魔方与星轨》26 套预设（附编号预览图）](presets/README.md)：01–08 为魔方图标，09–26 为二次元角色图标，含独立竖屏背景、字体配色和内置音效搭配。整包或单套 ZIP 均可下载。
- 导入：解压整包一次后，在 Glow 的 **设置 → 预设 → 导入预设（.zip）** 中选择带编号的内层 ZIP。

<div align="center">
  <img src=".github/assets/dctimer-logo.png" alt="DCTimer-BLE logo" width="128" height="128" />

  <h1>DCTimer-BLE</h1>

  <p>
    基于 DCTimer-Android 二次开发的魔方计时器，支持智能魔方和奇艺智能计时器
  </p>

  <p>
    <img alt="Android" src="https://img.shields.io/badge/Android-targetSdk%2035-3DDC84?style=for-the-badge&logo=android&logoColor=white" />
    <img alt="Java" src="https://img.shields.io/badge/Java-17-007396?style=for-the-badge&logo=openjdk&logoColor=white" />
    <img alt="Gradle" src="https://img.shields.io/badge/Gradle-8.11.1-02303A?style=for-the-badge&logo=gradle&logoColor=white" />
  </p>

  <p>
    <img src="website/assets/web1.svg" alt="DCTimer-BLE 计时界面截图" height="280" />
    <img src="website/assets/web3.svg" alt="DCTimer-BLE 功能改进截图" height="280" />
  </p>
</div>

---
## 下载安装

- [DCTimer Glow 版本发布页](https://github.com/Suqierwei/DCTimer-Glow/releases) · 如有 APK 附件，请展开对应版本的 Assets 下载。
- [上游项目 DCTimer-Android-BLE 的发布页](https://github.com/huizhiLLL/DCTimer-Android-BLE/releases/latest)

## 说明
- DCTimer-BLE 使用了新的包名，不会与原 DCTimer 发生安装冲突
- DCTimer-BLE 兼容原数据格式，可从原 DCTimer 导出数据再导入
- 某些设备下的 DCTimer 可能会出现数据导出失败问题，建议将导出时的路径删除`DCTimer`，即留下`/storage/emulated/0/database.db`；导入时在手机存储的根路径下选择该 db 文件

## 特点

- 兼容主流的智能魔方品牌（GAN、Moyu、Qiyi）
- 支持奇艺智能计时器、GAN 魔方机器人二代
- 支持 CFOP/Roux 解法分段及专项训练
  - CFOP：F2L/OLL/PLL/顶层/CLL/ELL/COLL/EOCP/2GLL/OLLCP/ZZLL/ZBLS/ZBLL
  - Roux：CMLL/LSE/L10P
- 自由的 3D 虚拟魔方同步以及陀螺仪跟随视角（三品牌均适配）
- 精心优化的智能打乱推进/纠错体验
- 连接极速（无需手动获取 MAC 地址，软件启动到连接成功只需 2-4s）

## 支持

- `Moyu32`（魔域智能）
- `QYSC` / `Tornado V4`（奇艺智能及风系列）
- `GAN`（`v2 / v3 / v4`）（GAN 智能）
- `QiYi Smart Timer`（奇艺智能计时器）
- `GAN Robot v2`（GAN 魔方机器人二代）

## 新增 / 改进

- 手动输入计时自动分割，无需输入小数点
- wca 观察模式补全 8s/12s 语音提醒
- 成绩列表的 PB 历程标注和排序
- 枫叶、FTO 打乱及状态图绘制
- 魔表打乱状态绘制适应 WCA 新规则
- 导入导出数据库、导入/导出打乱、背景图选择切换到系统文档选择器
- 升级到 `AndroidX / AGP 8.9.2 / Gradle 8.11.1 / targetSdk 35`

## 鸣谢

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

## License

GPLv3
