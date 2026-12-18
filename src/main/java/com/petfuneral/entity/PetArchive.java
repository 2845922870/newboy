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
 * 宠物档案表
 */
@Data
@TableName("pet_archive")
public class PetArchive implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long petId;

    private String medicalHistory;

    private String vaccinationRecord;

    private String specialHabits;

    private String favoriteFood;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
