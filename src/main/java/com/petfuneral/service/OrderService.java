package com.petfuneral.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petfuneral.dto.OrderCreateDTO;
import com.petfuneral.entity.Orders;
import com.petfuneral.vo.OrderDetailVO;
import com.petfuneral.vo.OrderListVO;

import java.util.List;

/**
 * 订单服务
 */
public interface OrderService {

    /**
     * 创建订单（普通/套餐）
     */
    Long createOrder(OrderCreateDTO dto);

    /**
     * 当前用户订单列表
     */
    List<OrderListVO> myOrders();

    /**
     * 订单详情
     */
    OrderDetailVO detail(Long id);

    /**
     * 模拟支付
     */
    void pay(Long id, Integer payType);

    /**
     * 用户端取消订单（仅本人且待付款状态可取消）
     */
    void cancelMyOrder(Long id);

    /**
     * 管理端分页查询
     */
    IPage<OrderListVO> adminPage(long current, long size, Integer orderStatus, String keyword);

    /**
     * 管理端更新订单状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 管理端分配服务/安排
     */
    void assign(Long id, String serviceTime, String serviceAddress);
}
