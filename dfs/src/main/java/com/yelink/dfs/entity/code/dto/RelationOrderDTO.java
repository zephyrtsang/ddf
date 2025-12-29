package com.yelink.dfs.entity.code.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 工单工序统计
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RelationOrderDTO {

    /**
     * 关联单据号
     */
    @Schema(description = "关联单据号")
    private String relationNumber;

    /**
     * 物料行Id
     */
    @Schema(description = "物料行Id")
    private Long materialLineId;

    /**
     * 关联单据类型
     */
    @Schema(description = "关联单据类型")
    private String relationType;

    /**
     * 关联单据类型名称
     */
    @Schema(description = "关联单据类型名称")
    private String relationTypeName;

    /**
     * 关联方式
     */
    @Schema(description = "关联方式")
    private String relationSource;

    /**
     * 单据状态编码
     */
    @Schema(description = "单据状态编码")
    private String orderState;

    /**
     * 单据状态名称
     */
    @Schema(description = "单据状态名称")
    private String orderStateName;

    /**
     * 单据进度
     */
    @Schema(description = "单据进度")
    private Double orderProgress;

    /**
     * 车间编码
     */
    @Schema(description = "车间编码")
    private String gridCode;

    /**
     * 车间名称
     */
    @Schema(description = "车间名称")
    private String gridName;

    /**
     * 工作中心ID
     */
    @Schema(description = "工作中心ID")
    private Integer workCenterId;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    private String workCenterName;

    /**
     * 生产基本单元编码
     */
    @Schema(description = "生产基本单元编码")
    private String productionBasicUnitCode;

    /**
     * 生产基本单元名称
     */
    @Schema(description = "生产基本单元名称")
    private String productionBasicUnitName;

}
