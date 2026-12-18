package com.petfuneral.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petfuneral.common.ResultCode;
import com.petfuneral.dto.ServiceItemDTO;
import com.petfuneral.entity.ServiceItem;
import com.petfuneral.exception.BusinessException;
import com.petfuneral.mapper.ServiceItemMapper;
import com.petfuneral.service.ServiceItemService;
import com.petfuneral.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 服务项目服务实现
 */
@Service
@RequiredArgsConstructor
public class ServiceItemServiceImpl implements ServiceItemService {

    private final ServiceItemMapper serviceItemMapper;
    private final RedisUtils redisUtils;

    private static final String CACHE_LIST_KEY = "service:item:list:category:";
    private static final long CACHE_TTL = 30;

    @Override
    public List<ServiceItem> list(Long categoryId) {
        String cacheKey = CACHE_LIST_KEY + (categoryId == null ? "all" : categoryId);
        Object cached = redisUtils.get(cacheKey);
        if (cached instanceof List) {
            @SuppressWarnings("unchecked")
            List<ServiceItem> list = (List<ServiceItem>) cached;
            return list;
        }
        LambdaQueryWrapper<ServiceItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceItem::getStatus, 1);
        if (categoryId != null) {
            wrapper.eq(ServiceItem::getCategoryId, categoryId);
        }
        wrapper.orderByAsc(ServiceItem::getSortOrder);
        List<ServiceItem> list = serviceItemMapper.selectList(wrapper);
        redisUtils.set(cacheKey, list, CACHE_TTL, TimeUnit.MINUTES);
        return list;
    }

    @Override
    public ServiceItem detail(Long id) {
        ServiceItem item = serviceItemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException(ResultCode.SERVICE_NOT_EXIST);
        }
        return item;
    }

    @Override
    public IPage<ServiceItem> adminPage(long current, long size, String keyword, Long categoryId, Integer status) {
        LambdaQueryWrapper<ServiceItem> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(ServiceItem::getServiceName, keyword)
                    .or().like(ServiceItem::getServiceCode, keyword));
        }
        if (categoryId != null) {
            wrapper.eq(ServiceItem::getCategoryId, categoryId);
        }
        if (status != null) {
            wrapper.eq(ServiceItem::getStatus, status);
        }
        wrapper.orderByAsc(ServiceItem::getSortOrder);
        return serviceItemMapper.selectPage(new Page<>(current, size), wrapper);
    }

    @Override
    public void add(ServiceItemDTO dto) {
        ServiceItem item = new ServiceItem();
        BeanUtils.copyProperties(dto, item);
        if (item.getStatus() == null) {
            item.setStatus(1);
        }
        if (item.getSortOrder() == null) {
            item.setSortOrder(0);
        }
        serviceItemMapper.insert(item);
        clearCache();
    }

    @Override
    public void update(ServiceItemDTO dto) {
        ServiceItem item = new ServiceItem();
        BeanUtils.copyProperties(dto, item);
        serviceItemMapper.updateById(item);
        clearCache();
    }

    @Override
    public void delete(Long id) {
        serviceItemMapper.deleteById(id);
        clearCache();
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        ServiceItem item = new ServiceItem();
        item.setId(id);
        item.setStatus(status);
        serviceItemMapper.updateById(item);
        clearCache();
    }

    private void clearCache() {
        // 清除所有服务列表缓存（按通配符，覆盖所有分类维度）
        redisUtils.deleteByPattern(CACHE_LIST_KEY + "*");
    }
}
