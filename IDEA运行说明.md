# 在 IDEA 中运行（答辩/老师验收用）

## 一次性准备

- JDK 17（Temurin / Oracle 均可）
- IntelliJ IDEA 2022.3 及以上（Ultimate 体验最好；Community 版也能跑，只是没有 Spring 专属面板）
- 首次导入需要联网下载 Maven 依赖，约 1～3 分钟；本机已缓存后可离线

## 六步操作

1. **File → Open**，选择 `railcare` 这个目录（**不要**选外层 `railcare-源码包`，否则 IDEA 认不出 Maven 工程）。
2. 右下角弹出 **"Maven project detected / Load Maven Project"** 时点 **Load**；
   若没弹，右键 `pom.xml` → **Add as Maven Project**。
3. 弹出 **Trust Project** 提示时选 **Trust Project**（不信任会导致依赖不索引）。
4. **File → Project Structure → Project**，把 **SDK** 设为 **17**；
   本机没有 17 时点 **Add SDK → Download JDK**，厂商选 **Eclipse Temurin，版本 17**。
5. 等右下角 **Indexing / Resolving dependencies** 跑完（进度条消失）。
6. 打开 `src/main/java/com/railcare/RailcareApplication.java`，点类名左侧的**绿色三角**，选 **Run 'RailcareApplication'**。

## 怎么算成功

控制台出现这一行即启动成功（约 2 秒）：

```
Started RailcareApplication in 2.0xx seconds
```

浏览器打开 `http://localhost:8081`：导航页 → 家属端 `/h5/index.html`（手机号 13900001111）→ 后台 `/admin/`（admin / 123456）→ 接口文档 `/doc.html`。

## 为什么不用配 MySQL

`application.yml` 里写了 `spring.profiles.default: demo`，所以直接 Run 就是演示模式：H2 内存库自动建表、自动写入种子数据（两张工单、两位老人），不连 MySQL、不报连接错误。要连 MySQL 调试时，Run Configuration 的 **Active profiles** 填 `mysql`，并按 README 方式 C 建库。

## 常见问题

| 现象 | 原因与处理 |
|---|---|
| `src` 目录全红、import 报错 | Maven 没加载或没网：右键 `pom.xml` → Maven → Reload Project |
| 提示 `Web server failed to start. Port 8081 was already in use` | 上次实例没关；macOS `lsof -i:8081` 后 kill，Windows `netstat -ano` 找到 PID 后 `taskkill /PID 进程号 /F`，或 Run Configuration 加 `--server.port=8090` |
| 找不到 JDK 17 | Project Structure → SDK → Download JDK → Temurin 17（需联网） |
| Community 版没有 Spring 面板 | 正常，直接 Run 主类一样能起 |
| 老师电脑完全没网 | 提前在自己电脑把 `~/.m2/repository`（约 266MB）拷到 U 盘，IDEA 里 Settings → Build Tools → Maven → Local repository 指向该目录 |
| 控制台中文乱码 | Help → Edit Custom VM Options 追加 `-Dfile.encoding=UTF-8`，重启 IDEA |
