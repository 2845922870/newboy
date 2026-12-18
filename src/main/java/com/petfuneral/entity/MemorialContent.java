package com.petfuneral.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 纪念内容表
 */
@Data
@TableName("memorial_content")
public class MemorialContent implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long hallId;

    private Integer contentType;

    private String content;

    private String mediaUrl;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
