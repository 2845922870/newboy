package com.petfuneral.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petfuneral.entity.Orders;
import com.petfuneral.vo.OrderDetailVO;
import com.petfuneral.vo.OrderListVO;
import com.petfuneral.vo.StatisticsVO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * 订单 Mapper（复杂查询走 XML）
 */
public interface OrdersMapper extends BaseMapper<Orders> {

    /**
     * 分页查询订单（含用户、宠物、关联信息）
     *
     * @param page        分页对象
     * @param orderStatus 订单状态（可空）
     * @param keyword     订单号/联系人关键字（可空）
     * @return 订单列表
     */
    IPage<OrderListVO> selectOrderPage(IPage<OrderListVO> page,
                                       @Param("orderStatus") Integer orderStatus,
                                       @Param("keyword") String keyword);

    /**
     * 查询当前用户的订单列表
     */
    List<OrderListVO> selectMyOrders(@Param("userId") Long userId);

    /**
     * 查询订单详情（含订单详情服务列表）
     */
    OrderDetailVO selectOrderDetail(@Param("id") Long id);

    /**
     * 统计概览：总用户数、总订单数、总收入、今日订单数
     */
    StatisticsVO.Overview selectOverview();

    /**
     * 按日期统计订单数量
     */
    List<StatisticsVO.DateCount> selectOrderCountByDate(@Param("startDate") LocalDate startDate,
                                                         @Param("endDate") LocalDate endDate);

    /**
     * 按日期统计收入
     */
    List<StatisticsVO.DateAmount> selectRevenueByDate(@Param("startDate") LocalDate startDate,
                                                      @Param("endDate") LocalDate endDate);
}
