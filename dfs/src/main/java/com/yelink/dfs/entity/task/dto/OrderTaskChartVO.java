package com.yelink.dfs.entity.task.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;


/**
 * @Description: 查询单据大类的任务链图表
 * @Author: zengzhengfu
 * @Date: 2024/12/5
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OrderTaskChartVO implements Serializable {

    /**
     * 节点数据
     */
    private List<NodeData> nodes;

    /**
     * 节点关系
     */
    private List<NodeLink> lines;

    @Data
    @Builder
    @ToString
    public static class NodeData {
        /**
         * 节点编码
         */
        private String id;
        /**
         * 节点名称
         */
        private String text;
        /**
         * 字体颜色
         */
        private String fontColor;
        /**
         * 背景颜色
         */
        private String color;
        /**
         * 图标大小
         */
        private Double width;
        private Double height;
        /**
         * 位置坐标
         */
        private Double x;
        private Double y;
        /**
         * 图标事件
         */
        private DataCondition data;

    }

    @Data
    @Builder
    @ToString
    public static class NodeLink {

        /**
         * 上级节点
         */
        private String from;
        /**
         * 下级节点
         */
        private String to;
        /**
         * 线颜色
         */
        private String color;
        private String fontColor;

    }

    @Data
    @Builder
    @ToString
    public static class DataCondition {
        /**
         * 是否启用
         */
        private Boolean enable;
    }

}
