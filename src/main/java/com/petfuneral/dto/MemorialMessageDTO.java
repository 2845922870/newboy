package com.petfuneral.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 纪念馆留言 DTO
 */
@Data
public class MemorialMessageDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "留言内容不能为空")
    @Size(max = 1000, message = "留言内容长度不能超过1000")
    private String message;
}
