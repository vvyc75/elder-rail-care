# 高铁独自出行老年旅客看护服务系统

软件工程课程大作业 · 第八组　|　王若曦　202406120223　|　2026 年 12 月

面向独自乘高铁出行的老年旅客，由家属在小程序/手机端提交看护申请，车站工作人员在后台受理、进站接人、随行巡视、到站交接，全过程以时间线形式回传家属，异常情况即时告警。

---

## 一、项目组成

| 子工程 | 说明 | 技术栈 | 端口 |
|---|---|---|---|
| `railcare` | 后端服务，提供 16 个 REST 接口 | Spring Boot 3.2.5 + MyBatis-Plus 3.5.7 + MySQL/H2 | 8081 |
| `railcare-admin` | 工作人员后台 | Vue 3.4 + Element Plus + Vite | 5173（开发） |
| `railcare-mini` | 家属端微信小程序（8 个页面、4 个 tab） | 原生小程序（CommonJS） | — |
| `railcare-h5` | 家属端 H5（演示用，功能与小程序一致） | 单文件 HTML + 原生 JS | 由后端 8081 托管 |
| `文档` | 实验七详细设计、实验八测试报告、9 张设计图、测试脚本 | — | — |
| `init.sql` | MySQL 建库建表与初始数据 | — | — |

> 移动端说明：微信开发者工具在本机（macOS + Apple M1）存在渲染故障（新建空白项目同样白屏），因此另做了功能等价的 H5 家属端用于演示；小程序代码完整可运行，在 Windows 开发者工具中导入 `railcare-mini` 即可。

---

## 二、如何运行

### 方式 A：IDEA 导入后直接运行（现场看代码最省事，已配置好）

只需 JDK 17，不需要装 MySQL、不需要导入 SQL。

1. IDEA → `Open` → 选择 `railcare` 目录（只导后端；后台和 H5 已打包进 `resources/static`，不用动 Node）。
2. 右下角提示 **Load Maven Project** 就点 Load（没弹就右键 `pom.xml` → Add as Maven Project）；弹 Trust Project 选 Trust。
3. 首次打开等 Maven 下载依赖（需联网，约 1～3 分钟）。
4. `File → Project Structure → Project` 确认 SDK 为 **17**。
5. 打开 `src/main/java/com/railcare/RailcareApplication.java`，点左侧绿色三角运行。
6. 控制台出现 `Started RailcareApplication in ...` 后，浏览器打开 `http://localhost:8081`。

详细步骤与常见报错见根目录 **`IDEA运行说明.md`**。

> 工程已把演示模式设为默认（`application.yml` 里 `spring.profiles.default: demo`），所以"点运行"就是 H2 内存库 + 种子数据，启动约 2 秒，中文不会乱码（SQL 脚本显式 UTF-8）。要连同 MySQL 开发调试时，运行参数加 `--spring.profiles.active=mysql`，并按下方方式 C 配好数据库。

### 方式 B：一键演示版（不装 JDK 也行）

已单独提供 `railcare-演示包-win.zip`：内置 Windows 版 JRE 17、内置 H2 内存数据库、内置前端页面，解压后双击 `启动演示.bat`，访问 `http://localhost:8081`。

该模式与源码完全同源，只是启动参数加了 `--spring.profiles.active=demo`，数据库由 MySQL 换成 H2（启动时自动建表并写入种子数据）。

### 方式 C：从源码构建（MySQL 版）

前置：JDK 17、Maven 3.9、MySQL 8.0、Node 18+。

1. 建库：用 Navicat 新建数据库 `railcare`（字符集 utf8mb4），执行根目录 `init.sql`。
2. 改数据库密码：编辑 `railcare/src/main/resources/application.yml` 中的 `password`，或启动时设环境变量 `MYSQL_PASSWORD`。
3. 启动后端：
   ```bash
   cd railcare
   mvn clean package -DskipTests
   java -jar target/railcare-server-0.0.1-SNAPSHOT.jar
   ```
4. 启动后台（可选，仅开发时需要）：
   ```bash
   cd railcare-admin
   npm install
   npm run dev      # http://127.0.0.1:5173
   ```
5. 家属端：浏览器打开 `http://localhost:8081/h5/index.html`（H5 版），或用微信开发者工具导入 `railcare-mini`。

> 打包后的 jar 已内置后台与 H5 静态资源：`http://localhost:8081` 是导航首页，`/admin/` 是后台，`/h5/` 是家属端，`/doc.html` 是接口文档。

---

## 三、账号与入口

| 入口 | 地址 | 账号 |
|---|---|---|
| 导航首页 | http://localhost:8081 | — |
| 家属端（H5） | http://localhost:8081/h5/index.html | 手机号 `13900001111`（mock 登录） |
| 管理后台 | http://localhost:8081/admin/ | `admin` / `123456` |
| 接口文档 | http://localhost:8081/doc.html | 无需登录 |

---

## 四、代码导览（建议从这几个文件看起）

| 文件 | 作用 |
|---|---|
| `railcare/.../service/OrderService.java` | 业务核心：创建工单、状态迁移、事件写入、消息联动 |
| `railcare/.../common/OrderStatus.java` | 六状态枚举与合法迁移规则，`canTransfer` 是防越级跳转的唯一校验 |
| `railcare/.../service/EventService.java` | 事件落库，构成家属可见的时间线 |
| `railcare/.../service/MessageService.java` | 告警消息写入与未读统计 |
| `railcare/.../config/AuthInterceptor.java` + `common/JwtUtil.java` | JWT 签发、解析与请求拦截 |
| `railcare/.../controller/AdminOrderController.java` | 后台审核与四类看护事件上报入口 |
| `railcare/.../config/WebConfig.java` | 跨域、拦截器注册、后台子路径转发 |
| `railcare-mini/app.json` | 小程序页面与 tabBar 配置 |
| `railcare-admin/src/views/` | 后台 5 个页面（登录/框架/看板/审核/工单详情） |
| `railcare-h5/index.html` | 家属端单文件实现，含 8 个视图与状态渲染 |

---

## 五、四个关键设计

1. **状态变更只有一个入口**。所有状态变化都必须经过 `OrderService.transfer`，Controller 不允许直接改 `status`。`transfer` 内先 `canTransfer` 校验，再在同一事务中更新状态、写事件、推消息。
2. **事件表即时间线**。家属端进度不存冗余字段，全部由 `order_event` 渲染，新增看护动作只需加事件类型。
3. **字典驱动下拉**。关系、行动能力、状态名称存 `sys_dict`，三端统一取值，新增选项不改代码。
4. **一个 jar 交付整套系统（仅演示形态）**。后台与 H5 打包进 `static/`，配 H2 后可在任意装了 JRE 的电脑上离线运行。

---

## 六、部署形态：真实项目 vs 课堂演示

真实上线时采用前后端分离，与演示包不是一套部署方式：

| 维度 | 真实部署 | 课堂演示（本包） |
|---|---|---|
| 家属端 | 微信小程序（主）/ H5（兜底），走公网域名 | 同一个 jar 的 `/h5/index.html` |
| 管理后台 | 独立 Vue 应用，部署在内网，独立域名与登录 | 同一个 jar 的 `/admin/` |
| 接口文档 | Knife4j 关闭，或仅内网 + 鉴权可访问 | demo profile 下开放，供答辩对照 16 个接口 |
| 数据库 | MySQL 主从 + 备份 | H2 内存库，重启即重置种子数据 |
| 鉴权 | 小程序 code2session + 后台 SSO/RBAC | mock openid + `admin/123456` |

代码层面家属端与后台本来就是两个独立工程（`railcare-h5`、`railcare-admin`）、两套登录、两套页面，仅在后端 `static/` 里合并托管，方便课堂用一台电脑演示。答辩时可说明：拆分部署只需把 `static/admin`、`static/h5` 交给各自域名，后端不变。

> 接口文档并非“为了作业硬加”：真实项目同样有 Swagger/Knife4j，只是限于内网与开发环境。本项目已把开关做成配置项——`application.yml` 中 `knife4j.enable: false`（生产关闭），`application-demo.yml` 中为 `true`（仅演示开放）。

---

## 七、测试

`文档/exp8_tests.py` 为自动化测试脚本，真实调用 37 条用例（16 接口 + 状态机 + 边界值），结果见 `文档/实验八_系统测试.docx`：36 通过、1 未通过（提交接口缺少幂等控制，编号 D01，已登记为 V1.1 首项）。

复现：以 demo 配置启动服务后执行 `python3 exp8_tests.py`。

---

## 八、已知限制

- 家属身份用手机号生成 mock openid，未接入微信 `code2session`；配置 `app.wx.appid/secret` 后自动切换真实流程。
- 提交接口无幂等控制（D01），快速重复点击可能产生两张工单。
- 消息提醒采用 15 秒轮询，紧急告警存在秒级延迟。
- 未做并发压测与小程序真机验证（见测试报告第 7 章）。

---

## 九、常见问题

| 现象 | 处理 |
|---|---|
| IDEA 打开后 Maven 依赖下载慢/报红 | 首次导入需联网；可在 `settings.xml` 配阿里云镜像 `https://maven.aliyun.com/repository/public` |
| IDEA 运行报 `Web server failed to start. Port 8081 was already in use` | 之前有实例没关：macOS/Linux `lsof -i:8081` 找到 PID 后 kill；Windows `netstat -ano | findstr :8081` 后 `taskkill /PID 进程号 /F` |
| 8081 被占用（其他程序） | 关掉占端口的程序，或加 `--server.port=8089` |
| 数据库连不上 | 确认 MySQL 已启动、`railcare` 库已建、密码与 `application.yml` 一致；不想连库就直接用默认 demo 模式 |
| 后台白屏 | 确认访问的是 `/admin/`（带斜杠）；生产包已配置子路径与哈希路由 |
| 页面中文乱码 | 演示包 v2 已修复（SQL 脚本显式 UTF-8）；源码版请确认 `init.sql` 以 UTF-8 导入 |
