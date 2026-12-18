package com.petfuneral.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petfuneral.entity.OperationLog;
import com.petfuneral.vo.OperationLogVO;

/**
 * 操作日志服务
 */
public interface OperationLogService {

    /**
     * 记录操作日志
     */
    void record(String operation, String method, String params, String ip);

    /**
     * 分页查询日志
     */
    IPage<OperationLogVO> page(long current, long size, String keyword);
}
