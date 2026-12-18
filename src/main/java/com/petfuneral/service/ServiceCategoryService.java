package com.petfuneral.service;

import com.petfuneral.dto.CategoryDTO;
import com.petfuneral.entity.ServiceCategory;

import java.util.List;

/**
 * 服务分类服务
 */
public interface ServiceCategoryService {

    List<ServiceCategory> list();

    void add(CategoryDTO dto);

    void update(CategoryDTO dto);

    void delete(Long id);
}
