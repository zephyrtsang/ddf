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
public class YearVO {

    /**
     * 年份
     */
    private String year;
    /**
     * 月对象
     */
    private List<MonthVO> months;

}
