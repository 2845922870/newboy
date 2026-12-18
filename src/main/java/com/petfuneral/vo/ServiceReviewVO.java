package com.petfuneral.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 服务评价 VO
 */
@Data
public class ServiceReviewVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long orderId;
    private String orderNo;
    private Long userId;
    private String username;
    private String nickname;
    private String userAvatar;
    private Integer rating;
    private String content;
    private String images;
    private LocalDateTime createdAt;
}
