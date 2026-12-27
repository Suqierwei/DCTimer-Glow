<h4 align="right">English | <strong><a href="README.md">简体中文</a></strong></h4>

# DCTimer Glow

DCTimer Glow is an Android speedcubing timer and training app based on [DCTimer-Android-BLE](https://github.com/huizhiLLL/DCTimer-Android-BLE). Start with the touchscreen timer, or pair a compatible smart cube to check your scramble against a 3D model and review each turn after a solve.

- **Timed solves** · Generate scrambles, use the inspection countdown, and track your times and averages.
- **Focused practice** · Review CFOP or Roux splits, then drill individual steps such as F2L, OLL, PLL, or CMLL.
- **Bluetooth devices** · Connect [supported models](#support) from GAN, MoYu, and QiYi or use a QiYi Smart Timer.
- **Customization** · Combine wallpapers, glass effects, timer fonts, and sound cues. Share your setup as a ZIP preset.

[Download](#download) · [Theme gallery](docs/GLOW_CROSSOVER_40.md) · [Presets](#preset-collection) · [Credits and licensing](NOTICE.md)

> **DCTimer Glow notice**: This is an unofficial, non-commercial fan derivative of [DCTimer-Android-BLE](https://github.com/huizhiLLL/DCTimer-Android-BLE), adding illustrated themes with matching typography and sounds, an app icon, and ZIP presets. Source code is distributed under **GPLv3** with the original `LICENSE` and upstream credits retained. Vocaloid characters such as Hatsune Miku, Kagamine Rin/Len and Megurine Luka remain the property of Crypton Future Media, INC. and their respective rights holders; the AI-generated fan illustrations and icon are not covered by GPLv3. This project is not affiliated with or endorsed by the rights holders. See **[NOTICE.md](NOTICE.md)** for the full notice, OFL font texts, and third-party material notes. Commercial use requires separate permission.

## Built-in themes · 40 crossover fan themes (v2.5.0)

- [Browse the 40-theme gallery and full catalogue](docs/GLOW_CROSSOVER_40.md): the 7 original sets remain, and 40 new built-in sets (ids 7–46) cover **Dragon Raja 4, Touhou Project 6, Genshin Impact 6, Honkai: Star Rail 5, Zenless Zone Zero 4, Arknights 4, Blue Archive 3, Wuthering Waves 4 and Pokémon 4**.
- Each set bundles its own fan-art icon, portrait scene, typefaces, sizes and tracking, paper colours for toolbar/navigation/result/settings pages, one of 11 interface ornament languages, and an independent synthesizer bank (six cues). Open **Settings → Interface → Glow anime themes**, pick a category tab, preview audio and artwork, then apply. Applying a theme also switches the launcher icon.
- These are free unofficial fan themes. No official artwork, voices, music or game assets are included; character and franchise rights belong to their respective owners and are not licensed by GPLv3. See [NOTICE.md](NOTICE.md).

## Preset collection

- [26 Glow presets with numbered previews](presets/README.md): cube icons for 01–08 and original anime-style icons for 09–26, each paired with its own portrait background, typography palette and built-in sound theme.
- To import, extract the collection once, then open **Settings → Presets → Import preset (.zip)** and select an inner numbered ZIP.

<div align="center">
  <img src=".github/assets/dctimer-logo.png" alt="DCTimer-BLE logo" width="128" height="128" />

  <h1>DCTimer-BLE</h1>

  <p>
    A speedcubing timer based on DCTimer-Android, with support for smart cubes and the QiYi Smart Timer
  </p>

  <p>
    <img alt="Android" src="https://img.shields.io/badge/Android-targetSdk%2035-3DDC84?style=for-the-badge&logo=android&logoColor=white" />
    <img alt="Java" src="https://img.shields.io/badge/Java-17-007396?style=for-the-badge&logo=openjdk&logoColor=white" />
    <img alt="Gradle" src="https://img.shields.io/badge/Gradle-8.11.1-02303A?style=for-the-badge&logo=gradle&logoColor=white" />
  </p>

  <p>
    <img src="website/assets/web1.svg" alt="DCTimer-BLE timer screen" height="280" />
    <img src="website/assets/web3.svg" alt="DCTimer-BLE feature improvements" height="280" />
  </p>
</div>

---

## Download

- [DCTimer Glow releases](https://github.com/Suqierwei/DCTimer-Glow/releases) · Check the Assets section of each release for an APK.
- [Upstream DCTimer-Android-BLE releases](https://github.com/huizhiLLL/DCTimer-Android-BLE/releases/latest)

## Notes

- DCTimer-BLE uses a new package name, so it will not conflict with the original DCTimer during installation
- DCTimer-BLE is compatible with the original data format. You can export data from the original DCTimer and import it into DCTimer-BLE
- On some devices, DCTimer may fail to export data. If that happens, remove `DCTimer` from the export path and keep `/storage/emulated/0/database.db`; when importing, choose that db file from the root path of phone storage

## Features

- Compatible with mainstream smart cube brands
- Supports CFOP/Roux solve reconstruction and dedicated training modes
  - CFOP: F2L/OLL/PLL/Last Layer/CLL/ELL/COLL/EOCP/2GLL/OLLCP/ZZLL/ZBLS/ZBLL
  - Roux: CMLL/LSE/L10P
- Draggable real-time 3D smart cube rendering and gyroscope-following view (currently MoYu only)
- Carefully optimized smart scramble guidance and correction flow
- Fast connection, with no manual MAC address entry required. From app launch to connected, it usually takes only 2-4 seconds

## Support

- `Moyu32` (MoYu smart cube)
- `QYSC` / `Tornado V4` (QiYi smart cube and Tornado series)
- `GAN` (`v2 / v3 / v4`) (GAN smart cube)
- `QiYi Smart Timer` (QiYi smart timer)

## New / Improved

- Manual time entry now auto-splits the time, so no extra decimal point is needed
- Added 8s/12s voice reminders for WCA inspection mode
- PB history markers and sorting in the solve list
- Maple Leaf scramble and FTO scramble state rendering
- Clock scramble state rendering adapted to the new WCA rules
- Database import/export, scramble import/export, and background image selection have been migrated to the system document picker
- Upgraded to `AndroidX / AGP 8.9.2 / Gradle 8.11.1 / targetSdk 35`

## Acknowledgements

- [DCTimer-Android](https://github.com/MeigenChou/DCTimer-Android): original DCTimer-Android repository
- [cstimer](https://github.com/cs0x7f/cstimer): smart cube protocol and partial algorithm reference
- [smartcube-web-bluetooth](https://github.com/poliva/smartcube-web-bluetooth): smart cube protocol reference
- [qiyi_smartcube_protocol](https://codeberg.org/Flying-Toast/qiyi_smartcube_protocol): smart cube protocol reference
- [CubicTimer](https://github.com/hato-ya/CubicTimer): QiYi Smart Timer protocol reference
- [Miaoyan](https://miaoyan.app): official website design reference
- [Codex](https://github.com/codex): development partner

- [Soda](https://space.bilibili.com/400839068): provided QiYi and Tornado smart cube test hardware
- [Visionary](https://space.bilibili.com/674586122): GAN smart cube testing
---

If this project is helpful to you, I hope you can give it a Star. It will motivate me to keep maintaining it ~

**Thanks to the following sponsors for supporting this project:**
- 9247
- [锤子](https://space.bilibili.com/3493132083661706)
- [贾梦](https://github.com/nmb1337)

<details>
  <summary>Sponsor support</summary>

  <p>
    <img src=".github/assets/sponsor-wechat.png" alt="WeChat Pay sponsor QR code" width="260" />
    <img src=".github/assets/sponsor-alipay.jpg" alt="Alipay sponsor QR code" width="260" />
  </p>
</details>

## License

GPLv3
