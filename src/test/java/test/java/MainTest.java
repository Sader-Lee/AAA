
package test.java;

import service.*;
import entity.User;
import dao.SeatDaoImpl;
import dao.SeatDao;
import java.util.Date;
import java.util.Scanner;
import java.util.InputMismatchException;

public class MainTest {
    // 服务类初始化
    private static UserService userService = new UserService();
    private static LoginService loginService = new LoginService();
    private static LogoutService logoutService = new LogoutService();
    private static CostService costService = new CostService();
    private static Scanner scanner = new Scanner(System.in);
    private static User currentUser = null; // 保存当前登录用户（区分权限）

    public static void main(String[] args) {
        System.out.println("===== 欢迎使用自助上机系统 =====");

        // 第一步：强制登录（未登录无法操作，支持错误重试）
        if (!initialLogin()) {
            scanner.close();
            return;
        }

        // 登录成功后，进入功能菜单循环
        while (true) {
            printMenu(); // 按用户权限显示菜单

            // 处理菜单选择的输入错误（非数字输入）
            int choice = -1;
            while (choice == -1) {
                try {
                    System.out.print("请选择功能（输入数字）：");
                    choice = scanner.nextInt();
                    scanner.nextLine(); // 清空缓冲区
                } catch (InputMismatchException e) {
                    System.out.println("输入错误：请输入数字（0-6）！");
                    scanner.nextLine(); // 清除错误输入，避免死循环
                }
            }

            // 按权限执行操作
            switch (choice) {
                case 1:
                    registerUser();
                    break;
                case 2:
                    userLogin();
                    break;
                case 3:
                    userLogout();
                    break;
                case 4:
                    checkBalance();
                    break;
                case 5:
                    checkUserCostRecords();
                    break;
                case 6:
                    // 仅管理员可见/可操作
                    if (currentUser.getUserType() == 1) {
                        checkTodayTotalCost();
                    } else {
                        System.out.println("权限不足：仅管理员可查看今日总消费！");
                    }
                    break;
                case 0:
                    System.out.println("系统已退出，谢谢使用！");
                    scanner.close();
                    return;
                default:
                    System.out.println("无效选择，请输入0-6之间的数字！");
            }
            System.out.println("\n按回车键继续...");
            scanner.nextLine();
        }
    }

    // 初始登录方法（支持错误重试）
    private static boolean initialLogin() {
        while (true) { // 循环直到登录成功或用户放弃
            System.out.println("\n----- 系统登录 -----");
            try {
                System.out.print("请输入用户ID：");
                int userId = scanner.nextInt();
                scanner.nextLine(); // 处理换行符

                System.out.print("请输入密码：");
                String password = scanner.nextLine().trim(); // 去除前后空格

                // 验证用户ID和密码
                User user = userService.validateUser(userId, password);
                if (user != null) {
                    currentUser = user;
                    System.out.println("登录成功！欢迎你，" + user.getUserName() + "！");
                    return true; // 登录成功
                } else {
                    System.out.println("登录失败：用户ID或密码错误！");
                    // 询问是否重试
                    if (!retryOrQuit("是否重新登录？")) {
                        return false; // 用户选择退出
                    }
                }
            } catch (InputMismatchException e) {
                System.out.println("输入错误：用户ID必须是数字！");
                scanner.nextLine(); // 清除错误输入
                // 询问是否重试
                if (!retryOrQuit("是否重新登录？")) {
                    return false; // 用户选择退出
                }
            }
        }
    }

    // 用户注册（支持输入错误重试）
    private static void registerUser() {
        System.out.println("\n----- 用户注册 -----");
        int userId = -1;
        String username = null;
        String password = null;
        double balance = -1;

        // 循环获取用户ID（必须是数字且有效）
        while (userId == -1) {
            try {
                System.out.print("请输入用户ID（数字）：");
                userId = scanner.nextInt();
                scanner.nextLine(); // 处理换行符
                // 简单验证ID有效性（例如ID不能为负数）
                if (userId <= 0) {
                    System.out.println("用户ID必须是正整数！");
                    userId = -1; // 重置为-1，继续循环
                }
            } catch (InputMismatchException e) {
                System.out.println("输入错误：用户ID必须是数字！");
                scanner.nextLine(); // 清除错误输入
            }
        }

        // 获取用户名（不能为空）
        while (username == null || username.trim().isEmpty()) {
            System.out.print("请输入用户名：");
            username = scanner.nextLine().trim();
            if (username.isEmpty()) {
                System.out.println("用户名不能为空！");
            }
        }

        // 获取密码（不能为空）
        while (password == null || password.trim().isEmpty()) {
            System.out.print("请输入密码：");
            password = scanner.nextLine().trim();
            if (password.isEmpty()) {
                System.out.println("密码不能为空！");
            }
        }

        // 循环获取初始余额（必须是正数）
        while (balance == -1) {
            try {
                System.out.print("请输入初始余额（元）：");
                balance = scanner.nextDouble();
                scanner.nextLine(); // 处理换行符
                if (balance < 0) {
                    System.out.println("初始余额不能为负数！");
                    balance = -1; // 重置为-1，继续循环
                }
            } catch (InputMismatchException e) {
                System.out.println("输入错误：余额必须是数字！");
                scanner.nextLine(); // 清除错误输入
            }
        }

        // 注册为普通用户（userType=0）
        User newUser = new User();
        newUser.setUserId(userId);
        newUser.setUserName(username);
        newUser.setPassword(password);
        newUser.setBalance(balance);
        newUser.setUserType(0);

        String result = userService.register(newUser);
        System.out.println(result);
    }

    // 用户上机（支持座位号错误重试）
    private static void userLogin() {
        System.out.println("\n----- 用户上机 -----");
        SeatService seatService = new SeatService();
        String freeSeatsInfo = seatService.getFreeSeats();
        System.out.println(freeSeatsInfo);

        if (freeSeatsInfo.contains("当前无空闲座位")) {
            System.out.println("无法上机：暂无可用座位");
            return;
        }

        // 循环获取有效的座位号
        int seatId = -1;
        while (seatId == -1) {
            System.out.print("请从以上空闲座位中选择座位号（例如A01）：");
            String seatNum = scanner.nextLine().trim();

            SeatDao seatDao = new SeatDaoImpl();
            seatId = seatDao.findSeatIdByNum(seatNum);
            if (seatId == -1) {
                System.out.println("错误：该座位号不存在或已被占用！");
                // 询问是否重试
                if (!retryOrQuit("是否重新选择座位？")) {
                    return; // 用户选择放弃
                }
            }
        }

        String result = loginService.login(currentUser.getUserId(), seatId, new Date());
        System.out.println(result);
    }

    // 用户下机（支持记录ID输入错误重试）
    private static void userLogout() {
        System.out.println("\n----- 用户下机 -----");
        int recordId = -1;

        // 循环获取有效的记录ID
        while (recordId == -1) {
            try {
                System.out.print("请输入上机记录ID：");
                recordId = scanner.nextInt();
                scanner.nextLine(); // 处理换行符
                if (recordId <= 0) {
                    System.out.println("记录ID必须是正整数！");
                    recordId = -1; // 重置为-1，继续循环
                }
            } catch (InputMismatchException e) {
                System.out.println("输入错误：记录ID必须是数字！");
                scanner.nextLine(); // 清除错误输入
                // 询问是否重试
                if (!retryOrQuit("是否重新输入？")) {
                    return; // 用户选择放弃
                }
            }
        }

        String result = logoutService.logout(currentUser.getUserId(), recordId);
        System.out.println(result);
    }

    // 查询余额（保持不变，无输入风险）
    private static void checkBalance() {
        System.out.println("\n----- 查询余额 -----");
        String result = userService.getBalance(currentUser.getUserId());
        System.out.println(result);
    }

    // 查看个人消费记录（保持不变，无输入风险）
    private static void checkUserCostRecords() {
        System.out.println("\n----- 个人消费记录 -----");
        String result = costService.getCostRecordByUserId(currentUser.getUserId());
        System.out.println(result);
    }

    // 查看今日总消费（管理员，保持不变）
    private static void checkTodayTotalCost() {
        System.out.println("\n----- 今日总消费 -----");
        String result = costService.getTodayTotalCost();
        System.out.println(result);
    }

    // 按用户权限动态生成菜单（保持不变）
    private static void printMenu() {
        System.out.println("\n----- 功能菜单 -----");
        System.out.println("1. 用户注册");
        System.out.println("2. 用户上机（登录）");
        System.out.println("3. 用户下机");
        System.out.println("4. 查询余额");
        System.out.println("5. 查看个人消费记录");
        // 管理员额外显示“查看今日总消费”
        if (currentUser.getUserType() == 1) {
            System.out.println("6. 查看今日总消费（管理员）");
        }
        System.out.println("0. 退出系统");
    }

    // 工具方法：询问用户是否重试（抽取重复逻辑）
    private static boolean retryOrQuit(String message) {
        while (true) {
            System.out.print(message + "(y/n)：");
            String choice = scanner.nextLine().trim().toLowerCase();
            if (choice.equals("y")) {
                return true; // 重试
            } else if (choice.equals("n")) {
                System.out.println("已取消操作");
                return false; // 放弃
            } else {
                System.out.println("输入无效，请输入y或n！");
            }
        }
    }
}