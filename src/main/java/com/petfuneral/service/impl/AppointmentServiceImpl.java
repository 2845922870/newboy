package com.petfuneral.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petfuneral.common.ResultCode;
import com.petfuneral.dto.AppointmentDTO;
import com.petfuneral.entity.Appointment;
import com.petfuneral.exception.BusinessException;
import com.petfuneral.mapper.AppointmentMapper;
import com.petfuneral.service.AppointmentService;
import com.petfuneral.utils.OrderNoUtils;
import com.petfuneral.utils.SecurityUtils;
import com.petfuneral.vo.AppointmentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 预约服务实现
 */
@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentMapper appointmentMapper;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public void create(AppointmentDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        Appointment appointment = new Appointment();
        appointment.setAppointmentNo(OrderNoUtils.generateAppointmentNo());
        appointment.setUserId(userId);
        appointment.setPetId(dto.getPetId());
        appointment.setServiceId(dto.getServiceId());
        if (StringUtils.hasText(dto.getAppointmentDate())) {
            appointment.setAppointmentDate(LocalDate.parse(dto.getAppointmentDate(), DATE_FMT));
        }
        if (StringUtils.hasText(dto.getAppointmentTime())) {
            String t = dto.getAppointmentTime();
            if (!t.contains(":")) t = t + ":00:00";
            else if (t.split(":").length == 2) t = t + ":00";
            appointment.setAppointmentTime(LocalTime.parse(t, TIME_FMT));
        }
        appointment.setStatus(0);
        appointment.setAddress(dto.getAddress());
        appointment.setContactName(dto.getContactName());
        appointment.setContactPhone(dto.getContactPhone());
        appointment.setRemark(dto.getRemark());
        appointmentMapper.insert(appointment);
    }

    @Override
    public List<AppointmentVO> myAppointments() {
        Long userId = SecurityUtils.getCurrentUserId();
        return appointmentMapper.selectMyAppointments(userId);
    }

    @Override
    public void cancel(Long id) {
        Appointment appointment = get(id);
        if (!SecurityUtils.isAdmin()) {
            if (!appointment.getUserId().equals(SecurityUtils.getCurrentUserId())) {
                throw new BusinessException(ResultCode.FORBIDDEN, "无权操作他人预约");
            }
        }
        if (appointment.getStatus() != null && (appointment.getStatus() == 2 || appointment.getStatus() == 3)) {
            throw new BusinessException(ResultCode.APPOINTMENT_STATUS_ERROR, "预约已完成或取消，无法取消");
        }
        Appointment update = new Appointment();
        update.setId(id);
        update.setStatus(3);
        appointmentMapper.updateById(update);
    }

    @Override
    public IPage<AppointmentVO> adminPage(long current, long size, Integer status, String keyword) {
        return appointmentMapper.selectAppointmentPage(new Page<>(current, size), status, keyword);
    }

    @Override
    public void confirm(Long id) {
        Appointment appointment = get(id);
        if (appointment.getStatus() == null || appointment.getStatus() != 0) {
            throw new BusinessException(ResultCode.APPOINTMENT_STATUS_ERROR, "仅待确认状态可确认");
        }
        Appointment update = new Appointment();
        update.setId(id);
        update.setStatus(1);
        appointmentMapper.updateById(update);
    }

    @Override
    public void complete(Long id) {
        Appointment appointment = get(id);
        if (appointment.getStatus() == null || appointment.getStatus() != 1) {
            throw new BusinessException(ResultCode.APPOINTMENT_STATUS_ERROR, "仅已确认状态可完成");
        }
        Appointment update = new Appointment();
        update.setId(id);
        update.setStatus(2);
        appointmentMapper.updateById(update);
    }

    @Override
    public void adminCancel(Long id) {
        Appointment update = new Appointment();
        update.setId(id);
        update.setStatus(3);
        appointmentMapper.updateById(update);
    }

    private Appointment get(Long id) {
        Appointment appointment = appointmentMapper.selectById(id);
        if (appointment == null) {
            throw new BusinessException(ResultCode.APPOINTMENT_NOT_EXIST);
        }
        return appointment;
    }
}
