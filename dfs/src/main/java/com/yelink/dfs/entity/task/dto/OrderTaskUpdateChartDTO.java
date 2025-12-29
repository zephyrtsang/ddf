package com.yelink.dfs.entity.task.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;


/**
 * @Description: 更新单据大类的任务链图表
 * @Author: zengzhengfu
 * @Date: 2024/12/5
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OrderTaskUpdateChartDTO implements Serializable {

    /**
     * 节点编码
     */
    private String id;
    /**
     * 位置坐标
     */
    private Double x;
    private Double y;


}
