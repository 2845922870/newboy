package com.petfuneral.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petfuneral.dto.PetDTO;
import com.petfuneral.entity.Pet;

import java.util.List;

/**
 * 宠物服务
 */
public interface PetService {

    /**
     * 新增宠物
     */
    void add(PetDTO dto);

    /**
     * 修改宠物
     */
    void update(PetDTO dto);

    /**
     * 删除宠物（逻辑删除）
     */
    void delete(Long id);

    /**
     * 查询当前用户宠物列表
     */
    List<Pet> myPets();

    /**
     * 查询宠物详情（含档案）
     */
    Pet detail(Long id);

    /**
     * 分页查询（管理端）
     */
    IPage<Pet> adminPage(long current, long size, String keyword, Long userId);

    /**
     * 根据 ID 查询
     */
    Pet get(Long id);
}
