package com.petfuneral.service.impl;

import com.petfuneral.mapper.OrdersMapper;
import com.petfuneral.service.StatisticsService;
import com.petfuneral.vo.StatisticsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * 统计服务实现
 */
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final OrdersMapper ordersMapper;

    @Override
    public StatisticsVO.Overview overview() {
        return ordersMapper.selectOverview();
    }

    @Override
    public List<StatisticsVO.DateCount> orders(LocalDate startDate, LocalDate endDate) {
        LocalDate start = startDate == null ? LocalDate.now().minusDays(30) : startDate;
        LocalDate end = endDate == null ? LocalDate.now() : endDate;
        return ordersMapper.selectOrderCountByDate(start, end);
    }

    @Override
    public List<StatisticsVO.DateAmount> revenue(LocalDate startDate, LocalDate endDate) {
        LocalDate start = startDate == null ? LocalDate.now().minusDays(30) : startDate;
        LocalDate end = endDate == null ? LocalDate.now() : endDate;
        return ordersMapper.selectRevenueByDate(start, end);
    }
}
