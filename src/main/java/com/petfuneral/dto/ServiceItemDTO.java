package com.petfuneral.dto;

import lombok.Data;

import javax.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 服务项目新增/修改 DTO
 */
@Data
public class ServiceItemDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long categoryId;

    @Size(max = 100, message = "服务名称长度不能超过100")
    private String serviceName;

    @Size(max = 50, message = "服务编码长度不能超过50")
    private String serviceCode;

    private String description;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private Integer duration;

    private String image;

    private String serviceProcess;

    private String notice;

    private Integer status;

    private Integer sortOrder;
}
