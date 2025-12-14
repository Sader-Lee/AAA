package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
    // 数据库连接参数（根据你的MySQL配置修改）
    private static final String URL = "jdbc:mysql://localhost:3306/internet_cafe_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai";
    private static final String USER = "root"; // 你的MySQL用户名，默认通常是root
    private static final String PASSWORD = "123456"; // 你的MySQL密码，安装时设置的

    // 获取数据库连接
    public static Connection getConnection() {
        Connection conn = null;
        try {
            // 加载MySQL驱动（MySQL 8.0+用这个驱动类）
            Class.forName("com.mysql.cj.jdbc.Driver");
            // 建立连接
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
           // System.out.println("数据库连接成功！");
        } catch (ClassNotFoundException e) {
            System.err.println("驱动加载失败：可能是驱动包没添加正确");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("连接失败：检查URL、用户名、密码是否正确");
            e.printStackTrace();
        }
        return conn;
    }

    // 关闭连接（用完必须关闭，释放资源）
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
               // System.out.println("连接已关闭");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // 测试连接是否成功（可单独运行）
    public static void main(String[] args) {
        Connection conn = getConnection(); // 调用连接方法
        closeConnection(conn); // 关闭连接
    }
}