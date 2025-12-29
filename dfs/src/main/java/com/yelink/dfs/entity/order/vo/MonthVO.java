package com.yelink.dfs.entity.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @description: 日期树
 * @author: Chenshuainan
 * @create:
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MonthVO {
    /**
     * 月份
     */
    private String month;

    /**
     * 日
     */
    private List<String> days;
}
