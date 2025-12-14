package entity;

public class User {
    private int userId;
    private String userName;
    private String password; // 登录密码
    private double balance;
    private int userType; // 权限：0=普通用户，1=管理员

    // 无参构造
    public User() {}
    // 带参构造
    public User(int userId, String userName, String password, double balance, int userType) {
        this.userId = userId;
        this.userName = userName;
        this.password = password;
        this.balance = balance;
        this.userType = userType;
    }

    // Getter/Setter
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
    public int getUserType() { return userType; }
    public void setUserType(int userType) { this.userType = userType; }
}