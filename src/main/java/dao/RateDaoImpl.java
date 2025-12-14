package dao;

import entity.Rate;
import java.math.BigDecimal;

public class RateDaoImpl implements RateDao {
    // 模拟：根据机位类型返回费率（普通区5元/小时，电竞区8元/小时）
    @Override
    public Rate findBySeatType(String seatType) {
        Rate rate = new Rate();
        rate.setSeatType(seatType);

        if ("普通区".equals(seatType)) {
            rate.setHourlyRate(new BigDecimal("5.00")); // 普通区5元/小时
        } else if ("电竞区".equals(seatType)) {
            rate.setHourlyRate(new BigDecimal("8.00")); // 电竞区8元/小时
        } else {
            rate.setHourlyRate(new BigDecimal("6.00")); // 其他类型默认6元/小时
        }
        return rate;
    }
}