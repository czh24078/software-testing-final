package com.ssmbank.common;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 分页结果封装
 *
 * @param <T> 列表元素类型
 */
public class PageResult<T> implements Serializable {

    /** 当前页码（从 1 开始） */
    private int pageNum;
    /** 每页条数 */
    private int pageSize;
    /** 总记录数 */
    private long total;
    /** 总页数 */
    private int pages;
    /** 当前页数据 */
    private List<T> list;

    public PageResult() {
    }

    public PageResult(int pageNum, int pageSize, long total, List<T> list) {
        this.pageNum = pageNum <= 0 ? 1 : pageNum;
        this.pageSize = pageSize <= 0 ? 10 : pageSize;
        this.total = total;
        this.list = list == null ? Collections.emptyList() : list;
        this.pages = (int) ((total + this.pageSize - 1) / this.pageSize);
    }

    public static <T> PageResult<T> of(int pageNum, int pageSize, long total, List<T> list) {
        return new PageResult<>(pageNum, pageSize, total, list);
    }

    /** 是否有上一页 */
    public boolean isHasPrev() {
        return pageNum > 1;
    }

    /** 是否有下一页 */
    public boolean isHasNext() {
        return pageNum < pages;
    }

    /** 分页偏移量 */
    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }

    public int getPageNum() {
        return pageNum;
    }

    public void setPageNum(int pageNum) {
        this.pageNum = pageNum;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public int getPages() {
        return pages;
    }

    public void setPages(int pages) {
        this.pages = pages;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }
}
