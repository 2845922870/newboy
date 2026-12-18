package com.petfuneral.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petfuneral.dto.ServiceItemDTO;
import com.petfuneral.entity.ServiceItem;

import java.util.List;

/**
 * 服务项目服务
 */
public interface ServiceItemService {

    /**
     * 用户端分页查询（仅上架）
     */
    List<ServiceItem> list(Long categoryId);

    /**
     * 服务详情
     */
    ServiceItem detail(Long id);

    /**
     * 管理端分页查询
     */
    IPage<ServiceItem> adminPage(long current, long size, String keyword, Long categoryId, Integer status);

    /**
     * 新增
     */
    void add(ServiceItemDTO dto);

    /**
     * 修改
     */
    void update(ServiceItemDTO dto);

    /**
     * 删除
     */
    void delete(Long id);

    /**
     * 上下架
     */
    void updateStatus(Long id, Integer status);
}
