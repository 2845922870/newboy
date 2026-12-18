package com.petfuneral.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petfuneral.common.ResultCode;
import com.petfuneral.dto.OrderCreateDTO;
import com.petfuneral.entity.*;
import com.petfuneral.exception.BusinessException;
import com.petfuneral.mapper.*;
import com.petfuneral.service.OrderService;
import com.petfuneral.utils.OrderNoUtils;
import com.petfuneral.utils.SecurityUtils;
import com.petfuneral.vo.OrderDetailVO;
import com.petfuneral.vo.OrderListVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 订单服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrdersMapper ordersMapper;
    private final OrderDetailMapper orderDetailMapper;
    private final ServiceItemMapper serviceItemMapper;
    private final ServicePackageMapper servicePackageMapper;
    private final PackageServiceRelationMapper packageServiceRelationMapper;
    private final PaymentRecordMapper paymentRecordMapper;

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(OrderCreateDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        Orders order = new Orders();
        order.setOrderNo(OrderNoUtils.generateOrderNo());
        order.setUserId(userId);
        order.setPetId(dto.getPetId());
        order.setTotalAmount(dto.getTotalAmount());
        order.setPayAmount(dto.getPayAmount());
        order.setDiscountAmount(dto.getDiscountAmount() == null ? BigDecimal.ZERO : dto.getDiscountAmount());
        order.setOrderStatus(0);
        order.setPayType(dto.getPayType());
        if (StringUtils.hasText(dto.getServiceTime())) {
            order.setServiceTime(LocalDateTime.parse(dto.getServiceTime(), DT_FMT));
        }
        order.setServiceAddress(dto.getServiceAddress());
        order.setContactName(dto.getContactName());
        order.setContactPhone(dto.getContactPhone());
        order.setRemark(dto.getRemark());
        ordersMapper.insert(order);

        // 生成订单详情
        List<OrderDetail> details = new ArrayList<>();
        if (dto.getPackageId() != null) {
            // 套餐订单：拉取套餐关联服务快照
            List<PackageServiceRelation> relations = packageServiceRelationMapper.selectList(
                    new LambdaQueryWrapper<PackageServiceRelation>()
                            .eq(PackageServiceRelation::getPackageId, dto.getPackageId()));
            List<Long> serviceIds = relations.stream()
                    .map(PackageServiceRelation::getServiceId).collect(Collectors.toList());
            if (!serviceIds.isEmpty()) {
                List<ServiceItem> items = serviceItemMapper.selectBatchIds(serviceIds);
                for (ServiceItem item : items) {
                    int qty = relations.stream()
                            .filter(r -> r.getServiceId().equals(item.getId()))
                            .findFirst()
                            .map(r -> r.getQuantity() == null ? 1 : r.getQuantity())
                            .orElse(1);
                    details.add(buildDetail(order.getId(), item, qty));
                }
            }
        } else if (dto.getServiceIds() != null && !dto.getServiceIds().isEmpty()) {
            List<ServiceItem> items = serviceItemMapper.selectBatchIds(dto.getServiceIds());
            for (ServiceItem item : items) {
                details.add(buildDetail(order.getId(), item, 1));
            }
        }
        for (OrderDetail d : details) {
            orderDetailMapper.insert(d);
        }
        return order.getId();
    }

    private OrderDetail buildDetail(Long orderId, ServiceItem item, int quantity) {
        OrderDetail d = new OrderDetail();
        d.setOrderId(orderId);
        d.setServiceId(item.getId());
        d.setServiceName(item.getServiceName());
        d.setServicePrice(item.getPrice());
        d.setQuantity(quantity);
        d.setSubtotal(item.getPrice().multiply(new BigDecimal(quantity)));
        return d;
    }

    @Override
    public List<OrderListVO> myOrders() {
        Long userId = SecurityUtils.getCurrentUserId();
        return ordersMapper.selectMyOrders(userId);
    }

    @Override
    public OrderDetailVO detail(Long id) {
        OrderDetailVO vo = ordersMapper.selectOrderDetail(id);
        if (vo == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }
        // 非管理员仅能查看本人订单
        if (!SecurityUtils.isAdmin()) {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            if (!vo.getUserId().equals(currentUserId)) {
                throw new BusinessException(ResultCode.FORBIDDEN, "无权查看他人订单");
            }
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pay(Long id, Integer payType) {
        Orders order = getOrder(id);
        if (order.getOrderStatus() != null && order.getOrderStatus() != 0) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "订单非待支付状态");
        }
        // 非管理员仅能支付本人订单
        if (!SecurityUtils.isAdmin()) {
            if (!order.getUserId().equals(SecurityUtils.getCurrentUserId())) {
                throw new BusinessException(ResultCode.FORBIDDEN, "无权操作他人订单");
            }
        }
        // 模拟支付：直接成功
        Orders update = new Orders();
        update.setId(id);
        update.setOrderStatus(1);
        update.setPayType(payType == null ? order.getPayType() : payType);
        update.setPayTime(LocalDateTime.now());
        ordersMapper.updateById(update);

        // 写入支付记录
        PaymentRecord record = new PaymentRecord();
        record.setOrderId(id);
        record.setPaymentNo(OrderNoUtils.generatePaymentNo());
        record.setAmount(order.getPayAmount());
        record.setPayType(payType == null ? order.getPayType() : payType);
        record.setStatus(1);
        record.setPayTime(LocalDateTime.now());
        paymentRecordMapper.insert(record);
        log.info("订单 {} 模拟支付成功", order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelMyOrder(Long id) {
        Orders order = getOrder(id);
        // 非管理员仅能取消本人订单
        if (!SecurityUtils.isAdmin()) {
            if (!order.getUserId().equals(SecurityUtils.getCurrentUserId())) {
                throw new BusinessException(ResultCode.FORBIDDEN, "无权操作他人订单");
            }
        }
        // 仅待付款状态可取消
        if (order.getOrderStatus() == null || order.getOrderStatus() != 0) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "订单非待付款状态，无法取消");
        }
        Orders update = new Orders();
        update.setId(id);
        update.setOrderStatus(4);
        ordersMapper.updateById(update);
        log.info("订单 {} 已取消", order.getOrderNo());
    }

    @Override
    public IPage<OrderListVO> adminPage(long current, long size, Integer orderStatus, String keyword) {
        return ordersMapper.selectOrderPage(new Page<>(current, size), orderStatus, keyword);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Orders order = getOrder(id);
        Orders update = new Orders();
        update.setId(id);
        update.setOrderStatus(status);
        // 若状态为已完成，记录完成时间
        if (status != null && status == 3) {
            update.setServiceTime(LocalDateTime.now());
        }
        ordersMapper.updateById(update);
    }

    @Override
    public void assign(Long id, String serviceTime, String serviceAddress) {
        Orders order = getOrder(id);
        Orders update = new Orders();
        update.setId(id);
        if (StringUtils.hasText(serviceTime)) {
            update.setServiceTime(LocalDateTime.parse(serviceTime, DT_FMT));
        }
        if (StringUtils.hasText(serviceAddress)) {
            update.setServiceAddress(serviceAddress);
        }
        // 已支付订单分配后进入服务中
        if (order.getOrderStatus() != null && order.getOrderStatus() == 1) {
            update.setOrderStatus(2);
        }
        ordersMapper.updateById(update);
    }

    private Orders getOrder(Long id) {
        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }
        return order;
    }
}
