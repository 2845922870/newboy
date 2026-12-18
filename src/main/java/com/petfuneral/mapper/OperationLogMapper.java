package com.petfuneral.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petfuneral.entity.OperationLog;
import com.petfuneral.vo.OperationLogVO;
import org.apache.ibatis.annotations.Param;

/**
 * 操作日志 Mapper
 */
public interface OperationLogMapper extends BaseMapper<OperationLog> {

    /**
     * 分页查询日志（含管理员信息）
     */
    IPage<OperationLogVO> selectLogPage(IPage<OperationLogVO> page,
                                         @Param("keyword") String keyword);
}
