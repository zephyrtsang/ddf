package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author xiong
 * @Date 2021/10/19 11:36
 * 质量检测Top
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class UnqualifiedVO implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * 维修项目名称
     */
    private String unqualifiedName;
    /**
     * 数量
     */
    private Long num;

    /**
     * 比率
     * (当前维修项目+排在当前维修项目之前的不良数之和)/本月所有不良产品的次数
     */
    private Double rate;

}
