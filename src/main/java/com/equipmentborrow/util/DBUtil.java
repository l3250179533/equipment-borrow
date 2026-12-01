package com.equipmentborrow.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * 数据库连接工具类。
 * 负责加载 JDBC 驱动、获取连接、释放资源。
 */
public class DBUtil {

    private static String driver;
    private static String url;
    private static String username;
    private static String password;

    // 静态代码块：类加载时读取 db.properties，再用环境变量覆盖，最后注册驱动
    static {
        Properties props = new Properties();
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new RuntimeException("未找到 db.properties 配置文件");
            }
            props.load(in);
            // 读取顺序：环境变量优先，其次 db.properties。部署时可用环境变量注入，不改仓库文件
            driver = envOrProp("DB_DRIVER", props, "jdbc.driver");
            url = envOrProp("DB_URL", props, "jdbc.url");
            username = envOrProp("DB_USER", props, "jdbc.username");
            password = envOrProp("DB_PASSWORD", props, "jdbc.password");

            Class.forName(driver);
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("加载数据库配置失败", e);
        }
    }

    /** 环境变量存在且非空时用环境变量，否则退回配置文件 */
    private static String envOrProp(String envKey, Properties props, String propKey) {
        String v = System.getenv(envKey);
        if (v != null && !v.trim().isEmpty()) {
            return v.trim();
        }
        return props.getProperty(propKey);
    }

    /**
     * 获取数据库连接。
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(url, username, password);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("SET NAMES utf8mb4");
        }
        return conn;
    }

    /**
     * 释放资源（ResultSet、Statement、Connection）。
     * 按 ResultSet -> Statement -> Connection 顺序关闭。
     */
    public static void close(ResultSet rs, Statement stmt, Connection conn) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 释放资源（Statement、Connection），无 ResultSet 时使用。
     */
    public static void close(Statement stmt, Connection conn) {
        close(null, stmt, conn);
    }
}
