package com.petfuneral.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petfuneral.common.ResultCode;
import com.petfuneral.dto.PetDTO;
import com.petfuneral.entity.Pet;
import com.petfuneral.exception.BusinessException;
import com.petfuneral.mapper.PetMapper;
import com.petfuneral.service.PetService;
import com.petfuneral.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 宠物服务实现
 */
@Service
@RequiredArgsConstructor
public class PetServiceImpl implements PetService {

    private final PetMapper petMapper;

    @Override
    public void add(PetDTO dto) {
        Pet pet = new Pet();
        BeanUtils.copyProperties(dto, pet);
        pet.setUserId(SecurityUtils.getCurrentUserId());
        parseDateFields(dto, pet);
        parseWeight(dto, pet);
        petMapper.insert(pet);
    }

    @Override
    public void update(PetDTO dto) {
        Pet pet = get(dto.getId());
        checkOwner(pet);
        BeanUtils.copyProperties(dto, pet);
        parseDateFields(dto, pet);
        parseWeight(dto, pet);
        petMapper.updateById(pet);
    }

    @Override
    public void delete(Long id) {
        Pet pet = get(id);
        checkOwner(pet);
        petMapper.deleteById(id);
    }

    @Override
    public List<Pet> myPets() {
        Long userId = SecurityUtils.getCurrentUserId();
        return petMapper.selectList(new LambdaQueryWrapper<Pet>()
                .eq(Pet::getUserId, userId)
                .orderByDesc(Pet::getCreatedAt));
    }

    @Override
    public Pet detail(Long id) {
        return get(id);
    }

    @Override
    public IPage<Pet> adminPage(long current, long size, String keyword, Long userId) {
        LambdaQueryWrapper<Pet> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(Pet::getUserId, userId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Pet::getPetName, keyword)
                    .or().like(Pet::getPetType, keyword)
                    .or().like(Pet::getBreed, keyword));
        }
        wrapper.orderByDesc(Pet::getCreatedAt);
        return petMapper.selectPage(new Page<>(current, size), wrapper);
    }

    @Override
    public Pet get(Long id) {
        Pet pet = petMapper.selectById(id);
        if (pet == null) {
            throw new BusinessException(ResultCode.PET_NOT_EXIST);
        }
        return pet;
    }

    /**
     * 校验当前用户是否为宠物主人
     */
    private void checkOwner(Pet pet) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (SecurityUtils.isAdmin()) {
            return;
        }
        if (!pet.getUserId().equals(currentUserId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作他人宠物");
        }
    }

    private void parseDateFields(PetDTO dto, Pet pet) {
        if (StringUtils.hasText(dto.getBirthDate())) {
            pet.setBirthDate(LocalDate.parse(dto.getBirthDate()));
        }
        if (StringUtils.hasText(dto.getDeathDate())) {
            pet.setDeathDate(LocalDate.parse(dto.getDeathDate()));
        }
    }

    private void parseWeight(PetDTO dto, Pet pet) {
        if (StringUtils.hasText(dto.getWeight())) {
            try {
                pet.setWeight(new BigDecimal(dto.getWeight()));
            } catch (NumberFormatException e) {
                // 忽略非法数值
            }
        }
    }
}
