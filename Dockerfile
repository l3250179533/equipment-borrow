# 基于 Tomcat 9 + JDK 11（与课程 JavaEE8 基线一致）
FROM tomcat:9.0-jdk11-temurin

# 清空默认应用，避免 ROOT 示例页干扰
RUN rm -rf /usr/local/tomcat/webapps/*

# 部署 WAR 为 ROOT，访问路径为 /（也可改为 equipment-borrow.war 访问 /equipment-borrow）
COPY target/equipment-borrow.war /usr/local/tomcat/webapps/equipment-borrow.war

# 数据库连接可通过环境变量注入（DBUtil 优先读取环境变量）
ENV DB_URL="jdbc:mysql://mysql:3306/equipment_borrow?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=UTF-8&allowPublicKeyRetrieval=true"
ENV DB_USER="root"
ENV DB_PASSWORD="123456"

EXPOSE 8080
