package com.yelink.dfs.open.v1.barcode.dto;

import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 用于流水码查询条件的对象
 *
 * @author xiong
 * @Date 2021/12/10 11:18
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodePrintDTO {

    /**
     * 标签规则id
     */
    @Schema(description = "标签规则id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer ruleId;

    /**
     * 流水码
     */
    @Schema(description = "流水码")
    private String productFlowCode;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    private String workOrder;
    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer currentPage;
    /**
     * 当前页的个数
     */
    @Schema(description = "当前页的个数")
    private Integer size;
    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;
    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;
    /**
     * 开始时间
     */
    @Schema(description = "开始时间")
    private String startTime;
    /**
     * 结束时间
     */
    @Schema(description = "结束时间")
    private String endTime;
    /**
     * 自增字段开始范围
     */
    @Schema(description = "自增字段开始范围")
    private Integer seqStart;
    /**
     * 自增字段结束范围
     */
    @Schema(description = "自增字段结束范围")
    private Integer seqEnd;
    /**
     * 关联类型
     */
    @Schema(description = "关联类型")
    private Integer type;
    /**
     * 流水码列表
     */
    @Schema(description = "流水码列表")
    private List<ProductFlowCodeEntity> list;

}
