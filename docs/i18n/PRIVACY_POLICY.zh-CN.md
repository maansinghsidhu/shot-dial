# ShotDial 隐私政策

**生效日期：** 2026 年 12 月  
**开发者：** Northfield Software LTD (Maani Singh)  
**注册地址：** 89 Queens Head Road, Birmingham, UK  
**联系邮箱：** maanindersinghsidhu@gmail.com  
**电话：** +447821354276

## 1. 离线优先与本地数据存储
ShotDial 采用离线优先架构构建。您的咖啡豆库、萃取日志、折光仪 TDS/EY 计算、磨豆机刀盘校准以及偏好设置均通过 Android Room 和 DataStore 本地存储在您的设备上。核心功能无需账户或互联网连接。

## 2. 可选云端同步与 Google 认证
如果您在工作室偏好设置（`OPTIONAL CLOUD VAULT SYNC`）中明确选择使用 Google 登录，ShotDial 将通过 Google Credential Manager 和独立隔离的 Firebase Identity Platform（`shot-dial-8qdbo`）进行身份验证。只有您的咖啡豆配置文件、研磨校准和萃取日志会同步到您在 Cloud Firestore（`shot-dial`）上的私有用户文档中。您可以随时退出登录并继续 100% 本地使用 ShotDial。

## 3. AI 咖啡豆袋扫描仪
当您在解锁专业版后点击**扫描豆袋照片**时，所选图片将被安全传输至 Firebase AI Logic（Gemini 2.5 Flash），其目的仅限于提取烘焙商、产地、处理法、烘焙日期及风味描述。不会进行任何后台常驻相机访问或数据收集。

## 4. 支付与 Google Play 计费
订阅和永久专业版解锁均通过 Google Play 计费独家处理。Northfield Software LTD 不会收集或存储任何支付卡信息。

## 5. 导出与用户控制
您可以随时将萃取日志和咖啡豆库导出为 CSV、JSON 备份、Markdown 配方卡片或 PDF SOP 报表，也可以直接在应用内删除单条咖啡豆或萃取记录。

## 6. 联系我们
如需隐私咨询或数据删除请求，请联系 **maanindersinghsidhu@gmail.com**。