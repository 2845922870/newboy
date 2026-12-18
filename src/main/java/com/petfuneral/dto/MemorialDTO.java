package com.petfuneral.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 纪念馆新增/修改 DTO
 */
@Data
public class MemorialDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotNull(message = "宠物ID不能为空")
    private Long petId;

    @NotBlank(message = "纪念馆名称不能为空")
    @Size(max = 100, message = "纪念馆名称长度不能超过100")
    private String hallName;

    private Integer hallType;

    private String coverImage;

    private String description;
}
