package com.petfuneral.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petfuneral.dto.AppointmentDTO;
import com.petfuneral.vo.AppointmentVO;

import java.util.List;

/**
 * 预约服务
 */
public interface AppointmentService {

    /**
     * 创建预约
     */
    void create(AppointmentDTO dto);

    /**
     * 当前用户预约列表
     */
    List<AppointmentVO> myAppointments();

    /**
     * 用户取消预约
     */
    void cancel(Long id);

    /**
     * 管理端分页
     */
    IPage<AppointmentVO> adminPage(long current, long size, Integer status, String keyword);

    /**
     * 管理端确认预约
     */
    void confirm(Long id);

    /**
     * 管理端完成预约
     */
    void complete(Long id);

    /**
     * 管理端取消预约
     */
    void adminCancel(Long id);
}
