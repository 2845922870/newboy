package com.petfuneral.dto;

import lombok.Data;

import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 分类新增/修改 DTO（服务分类、商品分类共用）
 */
@Data
public class CategoryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @Size(max = 50, message = "分类名称长度不能超过50")
    private String categoryName;

    private Long parentId;

    private Integer sortOrder;

    private Integer status;
}
