package com.petfuneral.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petfuneral.entity.MemorialHall;
import com.petfuneral.vo.MemorialHallVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 纪念馆 Mapper
 */
public interface MemorialHallMapper extends BaseMapper<MemorialHall> {

    /**
     * 分页查询公开纪念馆（含宠物、用户信息）
     */
    IPage<MemorialHallVO> selectPublicPage(IPage<MemorialHallVO> page,
                                            @Param("keyword") String keyword);

    /**
     * 查询纪念馆详情
     */
    MemorialHallVO selectMemorialDetail(@Param("id") Long id);

    /**
     * 查询用户纪念馆列表
     */
    List<MemorialHallVO> selectMyMemorials(@Param("userId") Long userId);

    /**
     * 管理端分页查询
     */
    IPage<MemorialHallVO> selectAdminPage(IPage<MemorialHallVO> page,
                                          @Param("keyword") String keyword,
                                          @Param("status") Integer status);
}
