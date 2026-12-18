package com.petfuneral.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petfuneral.entity.Appointment;
import com.petfuneral.vo.AppointmentVO;
import org.apache.ibatis.annotations.Param;

/**
 * 预约 Mapper
 */
public interface AppointmentMapper extends BaseMapper<Appointment> {

    /**
     * 分页查询预约（含用户、宠物、服务信息）
     */
    IPage<AppointmentVO> selectAppointmentPage(IPage<AppointmentVO> page,
                                               @Param("status") Integer status,
                                               @Param("keyword") String keyword);

    /**
     * 查询当前用户预约列表
     */
    java.util.List<AppointmentVO> selectMyAppointments(@Param("userId") Long userId);
}
