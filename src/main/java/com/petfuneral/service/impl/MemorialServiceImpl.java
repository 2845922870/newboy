package com.petfuneral.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petfuneral.common.ResultCode;
import com.petfuneral.dto.MemorialDTO;
import com.petfuneral.dto.MemorialMessageDTO;
import com.petfuneral.entity.MemorialContent;
import com.petfuneral.entity.MemorialHall;
import com.petfuneral.entity.MemorialMessage;
import com.petfuneral.exception.BusinessException;
import com.petfuneral.mapper.MemorialContentMapper;
import com.petfuneral.mapper.MemorialHallMapper;
import com.petfuneral.mapper.MemorialMessageMapper;
import com.petfuneral.service.MemorialService;
import com.petfuneral.utils.SecurityUtils;
import com.petfuneral.vo.MemorialHallVO;
import com.petfuneral.vo.MemorialMessageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 纪念馆服务实现
 */
@Service
@RequiredArgsConstructor
public class MemorialServiceImpl implements MemorialService {

    private final MemorialHallMapper memorialHallMapper;
    private final MemorialContentMapper memorialContentMapper;
    private final MemorialMessageMapper memorialMessageMapper;

    @Override
    public IPage<MemorialHallVO> publicPage(long current, long size, String keyword) {
        return memorialHallMapper.selectPublicPage(new Page<>(current, size), keyword);
    }

    @Override
    public MemorialHallVO detail(Long id) {
        MemorialHallVO vo = memorialHallMapper.selectMemorialDetail(id);
        if (vo == null) {
            throw new BusinessException(ResultCode.MEMORIAL_NOT_EXIST);
        }
        // 私密纪念馆仅创建者可见
        if (vo.getHallType() != null && vo.getHallType() == 2) {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            if (!SecurityUtils.isAdmin() && (currentUserId == null || !currentUserId.equals(vo.getUserId()))) {
                throw new BusinessException(ResultCode.FORBIDDEN, "私密纪念馆无权访问");
            }
        }
        // 增加访问次数
        MemorialHall update = new MemorialHall();
        update.setId(id);
        LambdaUpdateWrapper<MemorialHall> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(MemorialHall::getId, id)
                .setSql("visit_count = visit_count + 1");
        memorialHallMapper.update(null, wrapper);
        return vo;
    }

    @Override
    public void create(MemorialDTO dto) {
        MemorialHall hall = new MemorialHall();
        BeanUtils.copyProperties(dto, hall);
        hall.setUserId(SecurityUtils.getCurrentUserId());
        hall.setVisitCount(0);
        if (hall.getHallType() == null) {
            hall.setHallType(1);
        }
        if (hall.getStatus() == null) {
            hall.setStatus(1);
        }
        memorialHallMapper.insert(hall);
    }

    @Override
    public void update(MemorialDTO dto) {
        MemorialHall hall = get(dto.getId());
        checkOwner(hall);
        MemorialHall update = new MemorialHall();
        BeanUtils.copyProperties(dto, update);
        memorialHallMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        MemorialHall hall = get(id);
        checkOwner(hall);
        // 先删从表（外键约束），再删主表
        memorialContentMapper.delete(new LambdaQueryWrapper<MemorialContent>()
                .eq(MemorialContent::getHallId, id));
        memorialMessageMapper.delete(new LambdaQueryWrapper<MemorialMessage>()
                .eq(MemorialMessage::getHallId, id));
        memorialHallMapper.deleteById(id);
    }

    @Override
    public List<MemorialMessageVO> messages(Long hallId) {
        return memorialMessageMapper.selectMessagesByHallId(hallId);
    }

    @Override
    public void addMessage(Long hallId, MemorialMessageDTO dto) {
        // 校验纪念馆存在
        get(hallId);
        MemorialMessage message = new MemorialMessage();
        message.setHallId(hallId);
        message.setUserId(SecurityUtils.getCurrentUserId());
        message.setMessage(dto.getMessage());
        memorialMessageMapper.insert(message);
    }

    @Override
    public List<MemorialHallVO> myMemorials() {
        Long userId = SecurityUtils.getCurrentUserId();
        return memorialHallMapper.selectMyMemorials(userId);
    }

    @Override
    public IPage<MemorialHallVO> adminPage(long current, long size, String keyword, Integer status) {
        return memorialHallMapper.selectAdminPage(new Page<>(current, size), keyword, status);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        MemorialHall update = new MemorialHall();
        update.setId(id);
        update.setStatus(status);
        memorialHallMapper.updateById(update);
    }

    @Override
    public void addContent(Long hallId, Integer contentType, String content, String mediaUrl) {
        MemorialHall hall = get(hallId);
        checkOwner(hall);
        MemorialContent mc = new MemorialContent();
        mc.setHallId(hallId);
        mc.setContentType(contentType);
        mc.setContent(content);
        mc.setMediaUrl(mediaUrl);
        memorialContentMapper.insert(mc);
    }

    private MemorialHall get(Long id) {
        MemorialHall hall = memorialHallMapper.selectById(id);
        if (hall == null) {
            throw new BusinessException(ResultCode.MEMORIAL_NOT_EXIST);
        }
        return hall;
    }

    private void checkOwner(MemorialHall hall) {
        if (SecurityUtils.isAdmin()) {
            return;
        }
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!hall.getUserId().equals(currentUserId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作他人纪念馆");
        }
    }
}
