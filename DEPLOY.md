# 部署文档 DEPLOY.md

校园实验室设备借用管理系统（JavaEE8 / Servlet 4.0 / JSP / JDBC / MySQL / Tomcat 9）。
本文档描述**脱离 IDE** 的完整部署过程，目标是：一个没有参与开发的人，按本文档即可从零跑起来，并在遇到第一次报错时能自己定位。

---

## 1. 环境前提

| 组件 | 版本要求 | 检查命令 | 说明 |
|------|----------|----------|------|
| JDK | 11（最低 8） | `java -version` | 编译目标为 11；不要用 JDK 21+ 搭配 Tomcat 9 之外的组合 |
| Maven | 3.6+ | `mvn -v` | 项目自带 `mvnw`，可不装 |
| Tomcat | **9.x**（必须，不能 10+） | `catalina.bat version` | Tomcat 10+ 是 `jakarta.*` 命名空间，本项目是 `javax.*`，部署必失败 |
| MySQL | 8.0 / 9.x | `mysql --version` | 驱动 `mysql-connector-j 8.4.0` 兼容 MySQL 9 |
| 操作系统 | Windows / Linux 均可 | — | 下文命令以 Windows 为主，Linux 差异处单独标注 |

> 关键约束：**JavaEE8（javax.*）+ Tomcat 9**。部署前先确认 Tomcat 版本，这是最常见的失败原因。

---

## 2. 构建

```bash
# 在项目根目录执行
mvn clean package -DskipTests
```

产物：`target/equipment-borrow.war`

构建成功应看到：

```
[INFO] Building war: ...\target\equipment-borrow.war
[INFO] BUILD SUCCESS
```

> `pom.xml` 中 `finalName` 固定为 `equipment-borrow`，因此 WAR 名和访问上下文都是 `/equipment-borrow`，不会出现 `-1.0-SNAPSHOT` 后缀导致的路径不一致。

---

## 3. 数据库初始化

```bash
mysql -u root -p --default-character-set=utf8mb4 < src/main/resources/schema.sql
```

脚本会创建 `equipment_borrow` 库、`user` / `equipment` / `borrow` 三张表及测试数据。

验证：

```sql
USE equipment_borrow;
SHOW TABLES;
SELECT username, real_name, role FROM `user`;
SELECT id, name, code, stock, status FROM equipment;
```

预期：3 张表；2 个账号；5 条设备记录（其中 `实验工具箱` 状态为 `REPAIR`）。

> 注意：
> - 必须加 `--default-character-set=utf8mb4`，否则中文会导入成问号，且日志无任何报错。
> - `user` 是 MySQL 保留字，手写 SQL 时要加反引号。

---

## 4. 修改数据库连接配置

编辑 `src/main/resources/db.properties`：

```properties
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/equipment_borrow?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=UTF-8&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=你的MySQL密码
```

要点：

- `characterEncoding` 必须写 `UTF-8`，**不能写 `utf8mb4`**（`utf8mb4` 是 MySQL 的字符集名，不是 Java 的编码名，驱动会抛 `Unsupported character encoding 'utf8mb4'`）。
- 不想把密码写进文件时，可用环境变量覆盖（优先级高于 `db.properties`）：

```bat
set DB_URL=jdbc:mysql://127.0.0.1:3306/equipment_borrow?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=UTF-8&allowPublicKeyRetrieval=true
set DB_USER=root
set DB_PASSWORD=你的密码
```

```bash
# Linux
export DB_URL="jdbc:mysql://127.0.0.1:3306/equipment_borrow?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=UTF-8&allowPublicKeyRetrieval=true"
export DB_USER=root
export DB_PASSWORD=你的密码
```

改完配置后必须**重新构建**（`db.properties` 在 classpath 中，会被打进 WAR）。

---

## 5. 启动（两种方式，任选其一）

### 方式 A：IDEA + Tomcat 本地实例（开发调试）

1. Run → Edit Configurations → `+` → Tomcat Server → Local
2. Server 选项卡选择 Tomcat 9 安装目录
3. Deployment → `+` → Artifact → `equipment-borrow:war exploded`
4. Application context 设为 `/equipment-borrow`
5. 启动

### 方式 B：独立 Tomcat + WAR（生产口径，推荐用于验证交付物）

```bat
rem 1) 复制 WAR
copy target\equipment-borrow.war D:\apache-tomcat-9.0.95\webapps\

rem 2) 启动
D:\apache-tomcat-9.0.95\bin\startup.bat
```

或使用独立的 `CATALINA_BASE`（与机器上已有的 Tomcat 隔离，端口互不影响）：

```bat
set CATALINA_HOME=D:\apache-tomcat-9.0.95
set CATALINA_BASE=C:\tomcat-base-equipment
mkdir %CATALINA_BASE%
xcopy /E /I %CATALINA_HOME%\conf %CATALINA_BASE%\conf
rem 在 %CATALINA_BASE%\conf\Catalina\localhost\ 下新建 equipment-borrow.xml：
rem <Context docBase="C:/path/to/equipment-borrow/target/equipment-borrow" reloadable="false"/>
%CATALINA_HOME%\bin\catalina.bat run
```

> Linux 下把 `startup.bat` 换成 `startup.sh`，环境变量用 `export`。

启动日志中应出现：

```
Server startup in [xxxx] ms
```

---

## 6. 验证访问

| 验证项 | 地址 | 预期 |
|--------|------|------|
| 登录页 | `http://localhost:8080/equipment-borrow/login` | 显示登录表单，无 404 / 500 |
| 健康检查 | `http://localhost:8080/equipment-borrow/health` | 纯文本 `app: UP` / `db: UP` |
| 登录 | admin / 123456 | 跳转管理端设备列表 |

命令行验证：

```bash
curl -I http://localhost:8080/equipment-borrow/login
# 期望 HTTP/1.1 200

curl -s http://localhost:8080/equipment-borrow/health
# 期望
# app: UP
# time: 2026-xx-xx xx:xx:xx
# db: UP
```

测试账号：

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 学生 | student | 123456 |

### 外部访问（内网穿透，可选）

本机部署完成后，可用内网穿透把 `8080` 暴露到公网，便于用手机 4G 验证"非本机访问"：

```bash
cloudflared tunnel --url http://localhost:8080
# 输出形如 https://xxxx.trycloudflare.com 的临时地址
```

访问 `https://xxxx.trycloudflare.com/equipment-borrow/login` 即可。临时隧道地址每次重启都会变化，仅用于演示与验证。

---

## 7. 故障分支

| 故障 | 现象 | 排查与处理 |
|------|------|-----------|
| 端口被占用 | 启动报 `Address already in use: bind` | `netstat -ano \| findstr :8080` 找到 PID，`taskkill /PID xxx /F`；或改 `conf/server.xml` 的 Connector 端口 |
| 数据库连接失败 | 页面 500，日志 `Communications link failure` | 确认 MySQL 已启动；确认账号密码；确认 url 里 host / port / 库名；MySQL 8/9 需要 `allowPublicKeyRetrieval=true` |
| 编码错误 | 500，`Unsupported character encoding 'utf8mb4'` | 把 url 中 `characterEncoding` 改为 `UTF-8` |
| 中文乱码 | 页面/数据库中文变问号 | 导入脚本加 `--default-character-set=utf8mb4`；url 中 `characterEncoding=UTF-8` |
| 访问 404 | 首页打不开 | 访问路径必须是 `/<WAR名>/`，查看 `webapps` 下解压目录名确认；`finalName` 已固定为 `equipment-borrow` |
| Tomcat 版本不对 | `NoClassDefFoundError: javax/servlet/http/HttpServlet` | 必须用 Tomcat 9；Tomcat 10+ 是 `jakarta.*`，与 `javax.servlet` 不兼容 |
| WAR 未解压 | `webapps` 下只有 `.war` 没有目录 | 看 `logs/catalina.out` 是否有部署异常；确认 WAR 完整、磁盘空间足够 |
| 改了配置不生效 | 行为与配置不符 | `db.properties` 在 classpath 内，改后必须重新 `mvn package` 并重启 |

---

## 8. 目录与工件对照

| 工件 | 仓库路径 | 说明 |
|------|----------|------|
| 构建脚本 | `pom.xml` | `finalName=equipment-borrow` |
| 数据库脚本 | `src/main/resources/schema.sql` | 建库、建表、测试数据 |
| 配置模板 | `src/main/resources/db.properties.example` | 不含真实密码 |
| 健康检查 | `src/main/java/com/equipmentborrow/servlet/HealthServlet.java` | `/health` |
| 容器方案 | `Dockerfile`、`docker-compose.yml` | 一键启动（备选） |
| 部署文档 | `DEPLOY.md` | 本文档 |
