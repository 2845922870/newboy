package com.petfuneral.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 服务套餐表（含原 service_item 12 个服务的归并数据）
 */
@Data
@TableName("service_package")
public class ServicePackage implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String packageName;

    private String packageCode;

    private Long categoryId;

    /** 来源服务ID（指向 service_item.id，null 表示组合套餐） */
    private Long sourceServiceId;

    private String description;

    private BigDecimal totalPrice;

    private BigDecimal discount;

    private Integer status;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /** 分类名称（非数据库字段，查询时填充） */
    @TableField(exist = false)
    private String categoryName;

    /** 优惠价（非数据库字段，计算得出） */
    @TableField(exist = false)
    private BigDecimal discountPrice;
}
