package com.petfuneral.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 创建订单请求 DTO
 */
@Data
public class OrderCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 宠物ID（可空，部分服务无需关联宠物）
     */
    private Long petId;

    /**
     * 套餐ID（下套餐订单时传，与 serviceIds 二选一）
     */
    private Long packageId;

    /**
     * 服务ID列表（下普通订单时传）
     */
    private List<Long> serviceIds;

    @NotNull(message = "订单总金额不能为空")
    private BigDecimal totalAmount;

    @NotNull(message = "实付金额不能为空")
    private BigDecimal payAmount;

    private BigDecimal discountAmount;

    /**
     * 支付方式（1微信，2支付宝，3银行卡）
     */
    private Integer payType;

    private String serviceTime;

    @Size(max = 255, message = "服务地址长度不能超过255")
    private String serviceAddress;

    @Size(max = 50, message = "联系人长度不能超过50")
    private String contactName;

    @Size(max = 20, message = "联系电话长度不能超过20")
    private String contactPhone;

    private String remark;
}
