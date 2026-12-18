package com.petfuneral.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 纪念馆 VO
 */
@Data
public class MemorialHallVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private String username;
    private String nickname;
    private String userAvatar;
    private Long petId;
    private String petName;
    private String petPhoto;
    private String hallName;
    private Integer hallType;
    private String coverImage;
    private String description;
    private Integer visitCount;
    private Integer status;
    private LocalDateTime createdAt;
}
