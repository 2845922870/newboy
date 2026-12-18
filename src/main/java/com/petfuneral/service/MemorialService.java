package com.petfuneral.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petfuneral.dto.MemorialDTO;
import com.petfuneral.dto.MemorialMessageDTO;
import com.petfuneral.entity.MemorialContent;
import com.petfuneral.vo.MemorialHallVO;
import com.petfuneral.vo.MemorialMessageVO;

import java.util.List;

/**
 * 纪念馆服务
 */
public interface MemorialService {

    /**
     * 公开纪念馆分页
     */
    IPage<MemorialHallVO> publicPage(long current, long size, String keyword);

    /**
     * 纪念馆详情（含宠物、内容）
     */
    MemorialHallVO detail(Long id);

    /**
     * 创建纪念馆
     */
    void create(MemorialDTO dto);

    /**
     * 修改纪念馆
     */
    void update(MemorialDTO dto);

    /**
     * 删除纪念馆
     */
    void delete(Long id);

    /**
     * 纪念馆留言列表
     */
    List<MemorialMessageVO> messages(Long hallId);

    /**
     * 发表留言
     */
    void addMessage(Long hallId, MemorialMessageDTO dto);

    /**
     * 当前用户纪念馆列表
     */
    List<MemorialHallVO> myMemorials();

    /**
     * 管理端分页
     */
    IPage<MemorialHallVO> adminPage(long current, long size, String keyword, Integer status);

    /**
     * 管理端更新状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 添加纪念馆内容
     */
    void addContent(Long hallId, Integer contentType, String content, String mediaUrl);
}
