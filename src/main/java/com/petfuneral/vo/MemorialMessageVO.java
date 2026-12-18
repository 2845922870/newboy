package com.petfuneral.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 纪念馆留言 VO
 */
@Data
public class MemorialMessageVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long hallId;
    private Long userId;
    private String username;
    private String nickname;
    private String userAvatar;
    private String message;
    private LocalDateTime createdAt;
}
