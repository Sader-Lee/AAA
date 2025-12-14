package dao;

import entity.User;
import java.util.ArrayList;
import java.util.List;

public class UserDaoImpl implements UserDao {
    private static List<User> users = new ArrayList<>();

    // 静态代码块：预设管理员（userType=1）
    static {
        User admin = new User(999, "admin", "admin123", 0, 1);
        users.add(admin);

        // 2. 新增：预设普通用户（userType=0）
        User normalUser = new User(1, "普通用户001", "123456", 50.0, 0);
        users.add(normalUser);
    }

    @Override
    public boolean addUser(User user) {
        return users.add(user);
    }

    @Override
    public User findById(int userId) {
        for (User user : users) {
            if (user.getUserId() == userId) {
                return user;
            }
        }
        return null;
    }

    @Override
    public boolean updateBalance(int userId, double newBalance) {
        User user = findById(userId);
        if (user == null) {
            return false;
        }
        user.setBalance(newBalance);
        return true;
    }

    @Override
    public boolean updateUser(User user) {
        // 1. 根据用户ID找到要更新的用户
        User oldUser = findById(user.getUserId());
        if (oldUser == null) {
            return false; // 用户不存在，更新失败
        }
        // 2. 更新用户的所有属性（用户名、密码、余额、权限）
        oldUser.setUserName(user.getUserName());
        oldUser.setPassword(user.getPassword());
        oldUser.setBalance(user.getBalance());
        oldUser.setUserType(user.getUserType());
        return true; // 更新成功
    }
    @Override
    public List<User> findAllUsers() {
        // 返回所有用户的列表副本（避免外部直接修改内部存储）
        return new ArrayList<>(users);
    }

    public boolean recharge(int userId, double amount) {
        // 1. 根据用户ID找到用户
        User user = findById(userId);
        if (user == null) {
            return false; // 用户不存在，充值失败
        }
        // 2. 充值（余额 = 原余额 + 充值金额）
        user.setBalance(user.getBalance() + amount);
        return true; // 充值成功
    }
}