package com.petfuneral.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 预约请求 DTO
 */
@Data
public class AppointmentDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long petId;

    private Long serviceId;

    private String appointmentDate;

    private String appointmentTime;

    @Size(max = 255, message = "服务地址长度不能超过255")
    private String address;

    @Size(max = 50, message = "联系人长度不能超过50")
    private String contactName;

    @Size(max = 20, message = "联系电话长度不能超过20")
    private String contactPhone;

    private String remark;
}
