package com.petfuneral.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 套餐详情 VO（含关联服务列表）
 */
@Data
public class PackageDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String packageName;
    private String packageCode;
    private String description;
    private BigDecimal totalPrice;
    private BigDecimal discount;
    private Integer status;
    private LocalDateTime createdAt;

    /**
     * 套餐包含的服务列表
     */
    private List<PackageServiceVO> services;

    @Data
    public static class PackageServiceVO implements Serializable {
        private static final long serialVersionUID = 1L;
        private Long id;
        private Long serviceId;
        private String serviceName;
        private String serviceCode;
        private BigDecimal price;
        private Integer duration;
        private String image;
        private Integer quantity;
    }
}
