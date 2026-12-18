package com.petfuneral.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petfuneral.entity.ServicePackage;
import com.petfuneral.vo.PackageDetailVO;

/**
 * 套餐服务
 */
public interface ServicePackageService {

    /**
     * 用户端列表
     */
    java.util.List<ServicePackage> list();

    /**
     * 按服务ID查询包含该服务的套餐列表
     */
    java.util.List<ServicePackage> listByServiceId(Long serviceId);

    /**
     * 套餐详情（含关联服务）
     */
    PackageDetailVO detail(Long id);

    /**
     * 管理端分页
     */
    IPage<ServicePackage> adminPage(long current, long size, String keyword, Long categoryId, Integer status);

    /**
     * 新增套餐
     */
    void add(ServicePackage pkg);

    /**
     * 修改套餐
     */
    void update(ServicePackage pkg);

    /**
     * 删除套餐
     */
    void delete(Long id);

    /**
     * 上下架切换
     */
    void updateStatus(Long id, Integer status);
}
