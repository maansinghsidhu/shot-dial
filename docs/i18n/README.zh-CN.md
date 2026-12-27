# ShotDial (`shot-dial`)

采用暗房工作室（Darkroom Studio）美学设计的精算意式计时器、2D 萃取罗盘、磨豆机微米换算器与咖啡豆库。

## 设计与架构亮点
- **设计原型：** Darkroom Studio（丰富的碳灰色表面 `#11100F`、温暖的纸质高光 `#FBF8F3`、 terracotta 陶土色 `#8C3B1E` 以及森林绿 `#355E4B`）。
- **排版：** Fraunces（标题展示）+ IBM Plex Mono（表格化计时器及 TDS/EY 数值）。
- **双版本（Dual Flavors）：** 100% 开源的 `foss` 版本（无跟踪器、离线可用）以及带有可选 Google 登录和 Firebase Cloud Firestore 同步的 `play` 版本。
- **原生 Android 超能力：** 用于即时意式 chronometer 的快捷设置卡片与活跃豆库 Glance 小组件。

## 免费版 vs 专业版功能
- **免费版：** 100% 离线意式与手冲计时器、2D 萃取罗盘、磨豆机刻度微米转换器及烘焙天数新鲜度追踪。
- **专业版：** AI 咖啡豆袋扫描仪（Firebase AI Logic Gemini 2.5）、多设备云端豆库同步、咖啡馆 SOP PDF 导出及历史萃取趋势图表。

## 构建与测试
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## 隐私保证
ShotDial 100% 离线运行，无需强制注册。
隐私政策：https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. 保留所有权利。