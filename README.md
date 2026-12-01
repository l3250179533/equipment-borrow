# 校园实验室设备借用管理系统

基于 **Maven + Servlet + JSP + JDBC + MySQL** 的原生 JavaEE 校园实验室设备借用管理系统，包含**学生**和**管理员**双角色功能。

## 技术栈

| 分类 | 技术 |
|------|------|
| 后端 | JavaEE8：`javax.servlet-api 4.0.1`、JSP 2.3.3、JSTL 1.2、原生 JDBC |
| 数据库 | MySQL 8.x / 9.x（驱动 `com.mysql:mysql-connector-j 8.4.0` 兼容 MySQL 9） |
| 构建工具 | Maven（Maven Wrapper，编译目标 JDK 11） |
| 打包方式 | WAR |
| 服务器 | Tomcat 9.x（兼容 JavaEE8 / Servlet 4.0） |

## 功能说明

### 学生端
- 注册 / 登录
- 浏览可借用设备列表
- 申请借用设备
- 查看个人借用记录及审核状态

### 管理员端
- 设备管理（增删改查、调整库存、标记维修）
- 借用审核（通过 / 拒绝）
- 确认设备归还
- 查看全部借用记录与逾期记录
- 逾期自动标记机制

## 项目结构

```
equipment-borrow/
├── src/main/java/com/equipmentborrow/
│   ├── entity/      # 实体类（User、Equipment、Borrow）
│   ├── util/        # DBUtil 数据库连接工具
│   ├── dao/         # 数据访问层（UserDAO、EquipmentDAO、BorrowDAO）
│   └── servlet/     # 控制器（Login、Register、各业务 Servlet、LoginFilter）
├── src/main/resources/
│   ├── db.properties   # 数据库连接配置
│   └── schema.sql      # 数据库建表脚本（含测试数据）
└── src/main/webapp/
    ├── login.jsp、register.jsp
    ├── student/     # 学生端页面
    └── admin/       # 管理员端页面
```

## 部署

完整的脱离 IDE 部署步骤（环境前提、构建、数据库初始化、独立 Tomcat 启动、验证、故障分支、内网穿透）见 **[DEPLOY.md](DEPLOY.md)**。

- 健康检查：`http://localhost:8080/equipment-borrow/health`
- 容器方案（备选）：`Dockerfile` + `docker-compose.yml`

## 环境要求

- JDK 11+（推荐 11 或 17，JDK 21 也可运行，pom.xml 编译目标为 11）
- Maven 3.6+（项目自带 Maven Wrapper，无需单独安装）
- MySQL 8.0 / 9.x
- Tomcat 9.x

## 部署步骤（IDEA + Tomcat）

### 1. 克隆项目

```bash
git clone <你的仓库地址>
cd equipment-borrow
```

### 2. 创建数据库并导入数据

登录 MySQL 后执行 `src/main/resources/schema.sql`，该脚本会自动创建 `equipment_borrow` 数据库、三张表及测试数据：

```sql
SOURCE 你的项目路径/src/main/resources/schema.sql;
```

> ⚠️ 注意：脚本包含中文，务必确保以 **utf8mb4** 编码执行，避免中文乱码。推荐使用 Navicat、DataGrip 等图形化工具打开 `schema.sql` 后直接运行，或在 MySQL 命令行中先执行 `SET NAMES utf8mb4;`。

### 3. 修改数据库连接配置

编辑 `src/main/resources/db.properties`，将用户名和密码改为你本地 MySQL 的账号：

```properties
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/equipment_borrow?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=UTF-8&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=你的MySQL密码
```

### 4. 用 IDEA 打开项目

- File → Open → 选择项目根目录
- IDEA 会自动识别为 Maven 项目，等待依赖下载完成

### 5. 配置 Tomcat

- Run → Edit Configurations → 左上角 `+` → Tomcat Server → Local
- 在 `Server` 选项卡中配置 Tomcat 安装路径
- 在 `Deployment` 选项卡中点击 `+` → `Artifact` → 选择 `equipment_borrow:war exploded`
- Application context 建议设为 `/equipment_borrow`

### 6. 启动并访问

启动 Tomcat，浏览器访问：

```
http://localhost:8080/equipment_borrow/login
```

## 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 学生 | student | 123456 |

也可通过注册页面自行创建学生账号。

## 数据库表结构

- `user`：用户表（学生、管理员）
- `equipment`：设备表（含库存、状态）
- `borrow`：借用记录表（含借用时间、预计归还、实际归还、审核状态）

详细字段见 `src/main/resources/schema.sql`。

## 配对部署验证

本项目已由 **杨广柱（24110741041，仓库 https://github.com/Y2827/ubiquitou-spork）** 在 **Windows 11 + JDK 21 + Maven 3.9 + Tomcat 9（8080 端口独立实例）+ MySQL 9.x** 环境中，依据本仓库 `DEPLOY.md` 独立完成部署验证：构建成功、数据库导入成功、登录与学生借用流程可用、`/health` 返回 `db: UP`。

- 部署环境与对方项目完全隔离（对方项目为 Struts/Jakarta EE，运行在独立 Tomcat 10.1 / 8081 端口）。
- 部署过程中补充的文档缺口：数据库导入需指定 `--default-character-set=utf8mb4`、访问路径由 WAR 的 `finalName` 决定，均已写入 `DEPLOY.md` 第 3、6、7 节。
- 对应实验记录：课程实验六（我部署对方项目）、实验七（对方部署我的项目）。
