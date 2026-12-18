package com.petfuneral.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petfuneral.common.ResultCode;
import com.petfuneral.dto.ReviewDTO;
import com.petfuneral.entity.Orders;
import com.petfuneral.entity.ServiceReview;
import com.petfuneral.exception.BusinessException;
import com.petfuneral.mapper.OrdersMapper;
import com.petfuneral.mapper.ServiceReviewMapper;
import com.petfuneral.service.ServiceReviewService;
import com.petfuneral.utils.SecurityUtils;
import com.petfuneral.vo.ServiceReviewVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 服务评价服务实现
 */
@Service
@RequiredArgsConstructor
public class ServiceReviewServiceImpl implements ServiceReviewService {

    private final ServiceReviewMapper serviceReviewMapper;
    private final OrdersMapper ordersMapper;

    @Override
    public void add(ReviewDTO dto) {
        // 校验订单存在且属于当前用户、状态为已完成
        Orders order = ordersMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!SecurityUtils.isAdmin() && !order.getUserId().equals(currentUserId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权评价他人订单");
        }
        if (order.getOrderStatus() == null || order.getOrderStatus() != 3) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "订单未完成，无法评价");
        }
        // 校验是否已评价
        Long count = serviceReviewMapper.selectCount(new LambdaQueryWrapper<ServiceReview>()
                .eq(ServiceReview::getOrderId, dto.getOrderId()));
        if (count != null && count > 0) {
            throw new BusinessException(ResultCode.REVIEW_ALREADY_EXIST);
        }
        ServiceReview review = new ServiceReview();
        review.setOrderId(dto.getOrderId());
        review.setUserId(currentUserId);
        review.setRating(dto.getRating());
        review.setContent(dto.getContent());
        review.setImages(dto.getImages());
        serviceReviewMapper.insert(review);
    }

    @Override
    public ServiceReviewVO getByOrderId(Long orderId) {
        return serviceReviewMapper.selectReviewByOrderId(orderId);
    }

    @Override
    public List<ServiceReviewVO> listByServiceId(Long serviceId) {
        return serviceReviewMapper.selectReviewList(serviceId);
    }
}
