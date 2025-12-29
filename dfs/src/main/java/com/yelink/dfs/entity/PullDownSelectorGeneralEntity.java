package com.yelink.dfs.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 通用下拉选择器数据格式
 * @author: shuang
 * @time: 2022/7/18
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PullDownSelectorGeneralEntity {


    /**
     * 显示数据
     */
    private Object value;

    /**
     * 显示名称
     */
    private String label;

    /**
     * 一般可存储枚举的下标数据
     */
    private Integer id;
}
