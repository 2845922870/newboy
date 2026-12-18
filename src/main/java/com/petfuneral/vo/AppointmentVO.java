package com.petfuneral.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 预约 VO
 */
@Data
public class AppointmentVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String appointmentNo;
    private Long userId;
    private String username;
    private String nickname;
    private Long petId;
    private String petName;
    private Long serviceId;
    private String serviceName;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private Integer status;
    private String address;
    private String contactName;
    private String contactPhone;
    private String remark;
    private LocalDateTime createdAt;
}
