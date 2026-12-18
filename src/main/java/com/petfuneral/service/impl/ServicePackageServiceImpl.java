package com.petfuneral.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petfuneral.common.ResultCode;
import com.petfuneral.entity.PackageServiceRelation;
import com.petfuneral.entity.ServiceCategory;
import com.petfuneral.entity.ServiceItem;
import com.petfuneral.entity.ServicePackage;
import com.petfuneral.exception.BusinessException;
import com.petfuneral.mapper.PackageServiceRelationMapper;
import com.petfuneral.mapper.ServiceCategoryMapper;
import com.petfuneral.mapper.ServiceItemMapper;
import com.petfuneral.mapper.ServicePackageMapper;
import com.petfuneral.service.ServicePackageService;
import com.petfuneral.vo.PackageDetailVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 套餐服务实现
 */
@Service
@RequiredArgsConstructor
public class ServicePackageServiceImpl implements ServicePackageService {

    private final ServicePackageMapper servicePackageMapper;
    private final PackageServiceRelationMapper relationMapper;
    private final ServiceItemMapper serviceItemMapper;
    private final ServiceCategoryMapper categoryMapper;

    private void enrich(List<ServicePackage> list) {
        if (list == null || list.isEmpty()) return;
        // 收集 categoryIds
        List<Long> catIds = list.stream()
                .map(ServicePackage::getCategoryId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, String> catMap = new HashMap<>();
        if (!catIds.isEmpty()) {
            categoryMapper.selectBatchIds(catIds).forEach(c -> catMap.put(c.getId(), c.getCategoryName()));
        }
        for (ServicePackage pkg : list) {
            if (pkg.getCategoryId() != null) {
                pkg.setCategoryName(catMap.getOrDefault(pkg.getCategoryId(), ""));
            }
            // 计算优惠价
            BigDecimal discount = pkg.getDiscount() != null ? pkg.getDiscount() : BigDecimal.ONE;
            if (pkg.getTotalPrice() != null) {
                pkg.setDiscountPrice(pkg.getTotalPrice().multiply(discount).setScale(2, RoundingMode.HALF_UP));
            }
        }
    }

    @Override
    public List<ServicePackage> list() {
        List<ServicePackage> list = servicePackageMapper.selectList(new LambdaQueryWrapper<ServicePackage>()
                .eq(ServicePackage::getStatus, 1)
                .orderByDesc(ServicePackage::getCategoryId)
                .orderByAsc(ServicePackage::getId));
        enrich(list);
        return list;
    }

    @Override
    public List<ServicePackage> listByServiceId(Long serviceId) {
        List<PackageServiceRelation> relations = relationMapper.selectList(
                new LambdaQueryWrapper<PackageServiceRelation>()
                        .eq(PackageServiceRelation::getServiceId, serviceId));
        if (relations.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> packageIds = relations.stream()
                .map(PackageServiceRelation::getPackageId)
                .collect(Collectors.toList());
        List<ServicePackage> list = servicePackageMapper.selectList(new LambdaQueryWrapper<ServicePackage>()
                .in(ServicePackage::getId, packageIds)
                .eq(ServicePackage::getStatus, 1));
        enrich(list);
        return list;
    }

    @Override
    public PackageDetailVO detail(Long id) {
        ServicePackage pkg = servicePackageMapper.selectById(id);
        if (pkg == null) {
            throw new BusinessException(ResultCode.PACKAGE_NOT_EXIST);
        }
        PackageDetailVO vo = new PackageDetailVO();
        BeanUtils.copyProperties(pkg, vo);
        // 查询关联服务（套餐包含的服务）
        List<PackageServiceRelation> relations = relationMapper.selectList(
                new LambdaQueryWrapper<PackageServiceRelation>()
                        .eq(PackageServiceRelation::getPackageId, id));
        if (relations.isEmpty()) {
            vo.setServices(new ArrayList<>());
            return vo;
        }
        List<Long> serviceIds = relations.stream()
                .map(PackageServiceRelation::getServiceId)
                .collect(Collectors.toList());
        List<ServiceItem> items = serviceItemMapper.selectBatchIds(serviceIds);
        List<PackageDetailVO.PackageServiceVO> services = items.stream().map(item -> {
            PackageDetailVO.PackageServiceVO ps = new PackageDetailVO.PackageServiceVO();
            ps.setId(item.getId());
            ps.setServiceId(item.getId());
            ps.setServiceName(item.getServiceName());
            ps.setServiceCode(item.getServiceCode());
            ps.setPrice(item.getPrice());
            ps.setDuration(item.getDuration());
            ps.setImage(item.getImage());
            relations.stream()
                    .filter(r -> r.getServiceId().equals(item.getId()))
                    .findFirst()
                    .ifPresent(r -> ps.setQuantity(r.getQuantity() == null ? 1 : r.getQuantity()));
            return ps;
        }).collect(Collectors.toList());
        vo.setServices(services);
        return vo;
    }

    @Override
    public IPage<ServicePackage> adminPage(long current, long size, String keyword, Long categoryId, Integer status) {
        LambdaQueryWrapper<ServicePackage> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(ServicePackage::getPackageName, keyword)
                    .or().like(ServicePackage::getPackageCode, keyword));
        }
        if (categoryId != null) {
            wrapper.eq(ServicePackage::getCategoryId, categoryId);
        }
        if (status != null) {
            wrapper.eq(ServicePackage::getStatus, status);
        }
        wrapper.orderByAsc(ServicePackage::getCategoryId)
               .orderByAsc(ServicePackage::getId);
        IPage<ServicePackage> page = servicePackageMapper.selectPage(new Page<>(current, size), wrapper);
        enrich(page.getRecords());
        return page;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(ServicePackage pkg) {
        if (pkg.getStatus() == null) {
            pkg.setStatus(1);
        }
        if (pkg.getDiscount() == null) {
            pkg.setDiscount(new BigDecimal("1.00"));
        }
        servicePackageMapper.insert(pkg);
    }

    @Override
    public void update(ServicePackage pkg) {
        servicePackageMapper.updateById(pkg);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        servicePackageMapper.deleteById(id);
        relationMapper.delete(new LambdaQueryWrapper<PackageServiceRelation>()
                .eq(PackageServiceRelation::getPackageId, id));
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        ServicePackage pkg = new ServicePackage();
        pkg.setId(id);
        pkg.setStatus(status);
        servicePackageMapper.updateById(pkg);
    }
}
