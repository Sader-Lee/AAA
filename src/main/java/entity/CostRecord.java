package entity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 消费记录实体：对应数据库cost_record表
 */
public class CostRecord {
    // 字段：消费ID、上机记录ID、总费用、结算时间、支付状态
    private int costId;
    private int recordId;
    private BigDecimal totalCost;
    private Date payTime;
    private String payStatus; // 已结算/未结算

    // 无参构造
    public CostRecord() {}

    // 带参构造（常用字段）
    public CostRecord(int recordId, BigDecimal totalCost) {
        this.recordId = recordId;
        this.totalCost = totalCost;
        this.payTime = new Date();
        this.payStatus = "已结算";
    }

    // getter/setter
    public int getCostId() {
        return costId;
    }

    public void setCostId(int costId) {
        this.costId = costId;
    }

    public int getRecordId() {
        return recordId;
    }

    public void setRecordId(int recordId) {
        this.recordId = recordId;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public Date getPayTime() {
        return payTime;
    }

    public void setPayTime(Date payTime) {
        this.payTime = payTime;
    }

    public String getPayStatus() {
        return payStatus;
    }

    public void setPayStatus(String payStatus) {
        this.payStatus = payStatus;
    }
}