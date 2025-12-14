package service;

import dao.UserDao;
import dao.UserDaoImpl;
import entity.User;

public class UserService {
    private UserDao userDao = new UserDaoImpl();

    // 注册用户
    public String register(User user) {
        if (userDao.findById(user.getUserId()) != null) {
            return "注册失败：用户ID已存在";
        }
        boolean success = userDao.addUser(user);
        return success ? "注册成功！用户ID：" + user.getUserId() : "注册失败";
    }

    // 验证登录（ID+密码）
    public User validateUser(int userId, String password) {
        User user = userDao.findById(userId);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    // 查询余额
    public String getBalance(int userId) {
        User user = userDao.findById(userId);
        if (user == null) {
            return "查询失败：用户不存在";
        }
        return String.format("用户ID：%d，当前余额：%.2f元", userId, user.getBalance());
    }
}