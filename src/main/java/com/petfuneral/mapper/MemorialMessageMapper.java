package com.petfuneral.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petfuneral.entity.MemorialMessage;
import com.petfuneral.vo.MemorialMessageVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 纪念馆留言 Mapper
 */
public interface MemorialMessageMapper extends BaseMapper<MemorialMessage> {

    /**
     * 查询纪念馆留言列表（含留言用户信息）
     */
    List<MemorialMessageVO> selectMessagesByHallId(@Param("hallId") Long hallId);
}
