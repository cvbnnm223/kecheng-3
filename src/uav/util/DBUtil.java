package uav.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * 数据源工具：负责加载 JDBC 驱动并提供数据库连接
 * <p>使用前请先在 MySQL 中执行 db/schema.sql，并按本机情况修改 URL / 用户名 / 密码。</p>
 */
public class DBUtil {
    private static final String URL = "jdbc:mysql://localhost:3306/pilot-manager"
            + "?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8&allowPublicKeyRetrieval=true";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "718391";

    private DBUtil() {
    }

    static {
        try {
            // JDBC 4 之后可以自动注册驱动，这里显式加载便于定位驱动缺失问题
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("未找到 MySQL 驱动，请将 mysql-connector-j.jar 加入 classpath");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
