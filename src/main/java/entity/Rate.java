package entity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 费率实体：对应数据库rate_info表
 */
public class Rate {
    // 字段：费率ID、机位类型、每小时费率、更新时间
    private int rateId;
    private String seatType;
    private BigDecimal hourlyRate;
    private Date updateTime;

    // 无参构造
    public Rate() {}

    // 带参构造（常用字段）
    public Rate(String seatType, BigDecimal hourlyRate) {
        this.seatType = seatType;
        this.hourlyRate = hourlyRate;
    }

    // getter/setter
    public int getRateId() {
        return rateId;
    }

    public void setRateId(int rateId) {
        this.rateId = rateId;
    }

    public String getSeatType() {
        return seatType;
    }

    public void setSeatType(String seatType) {
        this.seatType = seatType;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}