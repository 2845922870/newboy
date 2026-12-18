package com.petfuneral.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petfuneral.entity.ServiceReview;
import com.petfuneral.vo.ServiceReviewVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 服务评价 Mapper
 */
public interface ServiceReviewMapper extends BaseMapper<ServiceReview> {

    /**
     * 查询订单评价（含用户信息）
     */
    ServiceReviewVO selectReviewByOrderId(@Param("orderId") Long orderId);

    /**
     * 查询服务评价列表（含用户信息）
     */
    List<ServiceReviewVO> selectReviewList(@Param("serviceId") Long serviceId);
}
