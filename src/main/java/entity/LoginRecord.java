package entity;

import java.util.Date;

/**
 * 上机记录实体：对应数据库login_record表
 */
public class LoginRecord {
    // 字段：记录ID、用户ID、机位ID、上机时间、下机时间、是否结束
    private int recordId;
    private int userId;
    private int seatId;
    private Date loginTime;
    private Date logoutTime;
    private int isEnd; // 0-未结束 1-已结束

    // 无参构造
    public LoginRecord() {}

    // 带参构造（常用字段）
    public LoginRecord(int userId, int seatId, Date loginTime) {
        this.userId = userId;
        this.seatId = seatId;
        this.loginTime = loginTime;
        this.isEnd = 0; // 默认未结束
    }

    // getter/setter
    public int getRecordId() {
        return recordId;
    }

    public void setRecordId(int recordId) {
        this.recordId = recordId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getSeatId() {
        return seatId;
    }

    public void setSeatId(int seatId) {
        this.seatId = seatId;
    }

    public Date getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(Date loginTime) {
        this.loginTime = loginTime;
    }

    public Date getLogoutTime() {
        return logoutTime;
    }

    public void setLogoutTime(Date logoutTime) {
        this.logoutTime = logoutTime;
    }

    public int getIsEnd() {
        return isEnd;
    }

    public void setIsEnd(int isEnd) {
        this.isEnd = isEnd;
    }
}