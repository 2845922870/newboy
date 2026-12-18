package com.petfuneral.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 宠物新增/修改 DTO
 */
@Data
public class PetDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotBlank(message = "宠物名称不能为空")
    @Size(max = 50, message = "宠物名称长度不能超过50")
    private String petName;

    private String petType;

    private String breed;

    private Integer gender;

    private String birthDate;

    private String deathDate;

    private String weight;

    private String photo;

    private String description;
}
