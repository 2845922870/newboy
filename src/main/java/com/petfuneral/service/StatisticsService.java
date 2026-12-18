package com.petfuneral.service;

import com.petfuneral.vo.StatisticsVO;

import java.time.LocalDate;

/**
 * 统计服务
 */
public interface StatisticsService {

    /**
     * 概览统计
     */
    StatisticsVO.Overview overview();

    /**
     * 按日期统计订单数
     */
    java.util.List<StatisticsVO.DateCount> orders(LocalDate startDate, LocalDate endDate);

    /**
     * 按日期统计收入
     */
    java.util.List<StatisticsVO.DateAmount> revenue(LocalDate startDate, LocalDate endDate);
}
