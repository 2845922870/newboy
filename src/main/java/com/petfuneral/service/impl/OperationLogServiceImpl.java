package com.petfuneral.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petfuneral.entity.OperationLog;
import com.petfuneral.mapper.OperationLogMapper;
import com.petfuneral.service.OperationLogService;
import com.petfuneral.utils.SecurityUtils;
import com.petfuneral.vo.OperationLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 操作日志服务实现
 */
@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogMapper operationLogMapper;

    @Async
    @Override
    public void record(String operation, String method, String params, String ip) {
        try {
            OperationLog log = new OperationLog();
            log.setAdminId(SecurityUtils.getCurrentUserId());
            log.setOperation(operation);
            log.setMethod(method);
            log.setParams(params);
            log.setIp(ip);
            operationLogMapper.insert(log);
        } catch (Exception ignored) {
            // 日志失败不影响业务
        }
    }

    @Override
    public IPage<OperationLogVO> page(long current, long size, String keyword) {
        return operationLogMapper.selectLogPage(new Page<>(current, size), keyword);
    }
}
