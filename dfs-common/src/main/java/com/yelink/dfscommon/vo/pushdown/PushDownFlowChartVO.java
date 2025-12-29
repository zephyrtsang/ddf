package com.yelink.dfscommon.vo.pushdown;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 下推配置流程图VO
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PushDownFlowChartVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 节点数据
     */
    @Schema(description = "节点数据")
    private List<NodeData> nodes;

    /**
     * 节点关系（连线）
     */
    @Schema(description = "节点关系（连线）")
    private List<NodeLine> lines;

    /**
     * 节点数据
     */
    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NodeData implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 节点id，对应OrderRelation的order_category
         */
        @Schema(description = "节点id，对应单据类型编码")
        private String id;

        /**
         * 节点数据
         */
        @Schema(description = "节点数据")
        private NodeDataDetail data;

        /**
         * 是否开启配置（RULE类型的下推数据是否全部关闭）
         */
        @Schema(description = "是否开启配置")
        private Boolean hasConfig;

        /**
         * 横坐标
         */
        @Schema(description = "横坐标")
        private Double x;

        /**
         * 纵坐标
         */
        @Schema(description = "纵坐标")
        private Double y;
    }

    /**
     * 节点详细数据
     */
    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NodeDataDetail implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 节点标题，对应dfs_order_push_down_config的name
         */
        @Schema(description = "节点标题")
        private String title;

        /**
         * 单据类型列表
         */
        @Schema(description = "单据类型列表")
        private List<OrderTypeItem> list;
    }

    /**
     * 单据类型项
     */
    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderTypeItem implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 单据类型名称
         */
        @Schema(description = "单据类型名称")
        private String name;

        /**
         * 单据类型编码
         */
        @Schema(description = "单据类型编码")
        private String code;

        /**
         * 业务类型编码
         */
        @Schema(description = "业务类型编码")
        private String businessTypeCode;
    }

    /**
     * 节点连线
     */
    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NodeLine implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 源节点
         */
        @Schema(description = "源节点")
        private NodeCell source;

        /**
         * 目标节点
         */
        @Schema(description = "目标节点")
        private NodeCell target;
    }

    /**
     * 节点单元
     */
    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NodeCell implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 节点编码，对应dfs_order_push_down_config的full_path_code
         */
        @Schema(description = "节点编码")
        private String cell;
    }
}

