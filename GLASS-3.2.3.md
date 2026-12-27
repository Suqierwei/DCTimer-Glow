# DCTimer Glow 3.2.3

## 本次改动

- 在原有 Android View 绘制层接入 Qyin Liquid Glass 3.0 的 GlassLens、GlassStyle、GlassShader 和 GlassMotion。布局、原图标、点击入口和计时触摸路由保持原状。
- 通透模式采用清晰中心、边缘局部弯折、柔和方向性反光。工具栏、导航底板、打乱选择器、统计面板和设置行复用同一套材质适配器。
- 设置、成绩页面移除整页白色覆盖层。设置行使用共享的清晰壁纸，滚动时按屏幕坐标重新对齐。文字附近保留局部对比保护。
- 弹窗、菜单和抽屉复用应用已有的壁纸样本，停止绘制宿主根布局作为截图。不包含前景列表、文字或其他窗口。
- 玻璃数字启用时跳过原实心文字底层，使用清晰壁纸填充笔画并减轻渐变叠色。准备、计时等状态仍沿用原状态颜色。
- 降低导航选中底色与滑杆滑块的白色覆盖。系统关闭动画时，导航回弹和滑杆按压直接到位。滑杆离开窗口时停止动画。

## 使用与恢复

保留既有偏好，未重置已保存的材质参数。液态玻璃设置中开启“通透玻璃”可使用新内核，关闭后保留原面板材质。关闭液态玻璃总开关可恢复原始控件样式。旧安装包与旧工程没有覆盖。

版本签名与 3.2.2 一致，可作为更新安装。Android 通常阻止直接安装较低 versionCode 的旧包，恢复旧代码需要重新构建更高版本号，卸载会影响本地数据，操作前应先导出备份。

## 范围与限制

- 静态壁纸和应用渐变背景有可靠图源时进行局部折射。API 33 及以上的硬件画布优先 AGSL，其余路径使用 Canvas 网格。大面积、不可读或失败的图源采用分层光影。
- 视频、系统动态壁纸和其他应用窗口尚未接入实时图源。没有可靠图源的浮层保留可读底色。
- 不会折射宿主页面的前景文字和列表，浮层显示的是壁纸。没有使用定时整页截图模拟实时背景。
- 本次没有修改或修复 3D 魔方与计时器之间的触摸竞争。
- 发布前执行编译、资源检查、签名和复制一致性检查。未完成真机截图对照、触摸重放、帧时间、内存与耗电测量。

## 参考资料

本工程没有依赖 skill 安装路径运行。四份 Qyin 核心源文件和 MIT 许可证已复制到项目。

- 青音液态玻璃 3.0 的 references/platforms/android-view.md、references/materials.md、references/performance.md、references/scenes/overlay.md、references/scenes/scroll.md、references/validation.md。
- Lens 的 lens/START-HERE.md 与 lens/lab/design-system/DESIGN.md，采用清晰中心、窄边反光、克制空闲动态的原则。
- Emil Design Engineering 的高频操作动效审查、状态反馈、减少动画与保留现有设计参数的原则。本次未新增持续装饰动画或音效。

Qyin 源文件位于 app/src/main/java/com/qyin/liquidglass/。许可位于 app/src/main/assets/Qyin-Liquid-Glass-LICENSE-MIT.txt。原 QWEA0 和 Kyant 许可继续保留。
