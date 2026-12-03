package com.itxinfei.xftt.model.media.dtos;

import lombok.Data;

import java.util.List;

/**
 * 图文统计查询入参。
 * stime/etime 采用字符串（yyyy-MM-dd）：Jackson 3 对 java.util.Date 的 ISO 字符串反序列化不稳定（会静默置 null），
 * 这里直接用字符串下推到 SQL 的 date() 比较，契约更直观。
 */
@Data
public class StatisticDto {

    /** 0 当日；1 自定义区间（需 stime/etime） */
    private Short type;
    /** 起始日期 yyyy-MM-dd */
    private String stime;
    /** 结束日期 yyyy-MM-dd */
    private String etime;

    private List<String> time;

}
