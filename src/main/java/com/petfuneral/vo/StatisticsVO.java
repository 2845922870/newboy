package com.petfuneral.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 统计 VO
 */
public class StatisticsVO {

    @Data
    public static class Overview implements Serializable {
        private static final long serialVersionUID = 1L;
        /** 总用户数 */
        private Long totalUsers;
        /** 总订单数 */
        private Long totalOrders;
        /** 总收入 */
        private BigDecimal totalRevenue;
        /** 今日订单数 */
        private Long todayOrders;
        /** 总宠物数 */
        private Long totalPets;
        /** 总纪念馆数 */
        private Long totalMemorials;
    }

    @Data
    public static class DateCount implements Serializable {
        private static final long serialVersionUID = 1L;
        /** 日期 */
        private LocalDate date;
        /** 数量 */
        private Long count;
    }

    @Data
    public static class DateAmount implements Serializable {
        private static final long serialVersionUID = 1L;
        /** 日期 */
        private LocalDate date;
        /** 金额 */
        private BigDecimal amount;
    }
}
