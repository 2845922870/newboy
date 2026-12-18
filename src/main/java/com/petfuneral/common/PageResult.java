package com.petfuneral.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页返回结果
 */
@Data
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 当前页
     */
    private Long current;

    /**
     * 每页大小
     */
    private Long size;

    /**
     * 总页数
     */
    private Long pages;

    /**
     * 数据列表
     */
    private List<T> list;

    public PageResult() {
    }

    public PageResult(Long total, Long current, Long size, Long pages, List<T> list) {
        this.total = total;
        this.current = current;
        this.size = size;
        this.pages = pages;
        this.list = list;
    }

    /**
     * 由 MyBatis-Plus 的 IPage 构造
     */
    public static <T> PageResult<T> of(IPage<T> page) {
        return new PageResult<>(page.getTotal(), page.getCurrent(), page.getSize(), page.getPages(), page.getRecords());
    }

    /**
     * 由 IPage + 转换后的列表构造
     */
    public static <T> PageResult<T> of(IPage<?> page, List<T> list) {
        return new PageResult<>(page.getTotal(), page.getCurrent(), page.getSize(), page.getPages(), list);
    }

    /**
     * 通用构造
     */
    public static <T> PageResult<T> of(Long total, Long current, Long size, List<T> list) {
        long pages = size == 0 ? 0 : (total + size - 1) / size;
        return new PageResult<>(total, current, size, pages, list);
    }
}
