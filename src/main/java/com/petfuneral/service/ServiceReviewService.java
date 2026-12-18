package com.petfuneral.service;

import com.petfuneral.dto.ReviewDTO;
import com.petfuneral.vo.ServiceReviewVO;

import java.util.List;

/**
 * 服务评价服务
 */
public interface ServiceReviewService {

    /**
     * 提交评价（订单完成后）
     */
    void add(ReviewDTO dto);

    /**
     * 查询订单评价
     */
    ServiceReviewVO getByOrderId(Long orderId);

    /**
     * 查询服务评价列表
     */
    List<ServiceReviewVO> listByServiceId(Long serviceId);
}
