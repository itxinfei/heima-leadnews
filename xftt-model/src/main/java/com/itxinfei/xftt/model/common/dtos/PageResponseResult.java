package com.itxinfei.xftt.model.common.dtos;

import com.itxinfei.xftt.model.common.enums.AppHttpCodeEnum;

public class PageResponseResult extends ResponseResult {
    private Integer currentPage;
    private Integer size;
    private Integer total;

    public PageResponseResult(Integer currentPage, Integer size, Integer total) {
        // 统一成功码口径：SUCCESS(0)，与 okResult 及三端拦截器一致
        this.setCode(AppHttpCodeEnum.SUCCESS.getCode());
        this.currentPage = currentPage;
        this.size = size;
        this.total = total;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }
}
