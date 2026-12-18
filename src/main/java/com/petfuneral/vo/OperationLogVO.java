package com.petfuneral.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志 VO（含管理员信息）
 */
@Data
public class OperationLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long adminId;
    private String adminName;
    private String realName;
    private String operation;
    private String method;
    private String params;
    private String ip;
    private LocalDateTime createdAt;
}
