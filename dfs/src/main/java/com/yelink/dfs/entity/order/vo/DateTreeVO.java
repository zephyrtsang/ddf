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
public class DateTreeVO {

    /**
     * 年对象
     */
    private List<YearVO> years;
}
