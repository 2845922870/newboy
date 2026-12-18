package com.petfuneral.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单列表 VO
 */
@Data
public class OrderListVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String orderNo;
    private Long userId;
    private String username;
    private String nickname;
    private Long petId;
    private String petName;
    private BigDecimal totalAmount;
    private BigDecimal payAmount;
    private BigDecimal discountAmount;
    private Integer orderStatus;
    private Integer payType;
    private LocalDateTime payTime;
    private LocalDateTime serviceTime;
    private String serviceAddress;
    private String contactName;
    private String contactPhone;
    private String remark;
    private LocalDateTime createdAt;
}
