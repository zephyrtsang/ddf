package com.yelink.dfs.entity.screen.vo;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @date 2021/7/28 11:28
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class GridCompletedVO {
    private String dateStr;
    private Double completed;
}
