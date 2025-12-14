package dao;

import entity.User;

import java.math.BigDecimal;
import java.util.List;

// 用户数据访问接口（用户管理/充值功能）
public interface UserDao {
    // 原有方法
    User findById(int userId);
    // 新增用户管理方法
    boolean addUser(User user);       // 用户注册（管理员）
    boolean updateUser(User user);    // 修改用户信息
    List<User> findAllUsers();        // 查看所有用户（管理员）
    boolean recharge(int userId, double amount); // 充值功能

    boolean updateBalance(int userId, double newBalance);
}