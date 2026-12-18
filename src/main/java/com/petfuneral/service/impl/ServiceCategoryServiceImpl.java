package com.petfuneral.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petfuneral.dto.CategoryDTO;
import com.petfuneral.entity.ServiceCategory;
import com.petfuneral.mapper.ServiceCategoryMapper;
import com.petfuneral.service.ServiceCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 服务分类服务实现
 */
@Service
@RequiredArgsConstructor
public class ServiceCategoryServiceImpl implements ServiceCategoryService {

    private final ServiceCategoryMapper serviceCategoryMapper;

    @Override
    public List<ServiceCategory> list() {
        return serviceCategoryMapper.selectList(new LambdaQueryWrapper<ServiceCategory>()
                .eq(ServiceCategory::getStatus, 1)
                .orderByAsc(ServiceCategory::getSortOrder));
    }

    @Override
    public void add(CategoryDTO dto) {
        ServiceCategory category = new ServiceCategory();
        BeanUtils.copyProperties(dto, category);
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        serviceCategoryMapper.insert(category);
    }

    @Override
    public void update(CategoryDTO dto) {
        ServiceCategory category = new ServiceCategory();
        BeanUtils.copyProperties(dto, category);
        serviceCategoryMapper.updateById(category);
    }

    @Override
    public void delete(Long id) {
        serviceCategoryMapper.deleteById(id);
    }
}
