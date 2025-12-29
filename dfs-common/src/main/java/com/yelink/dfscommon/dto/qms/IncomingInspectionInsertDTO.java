package com.yelink.dfscommon.dto.qms;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-04-10 19:05
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class IncomingInspectionInsertDTO {
    /**
     * 来料检验单号
     */
    @Schema(description = "来料检验单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String orderNumber;
    /**
     * 关联采购收货单单号
     */
    @Schema(description = "关联采购收货单单号")
    private String purchaseReceiptNumber;
    /**
     * 关联采购订单单号
     */
    @Schema(description = "关联采购订单单号")
    private String purchaseOrderNumber;
    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    private String supplierCode;
    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    private String supplierName;
    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;
    /**
     * 指定审批人
     */
    @Schema(description = "指定审批人")
    private String approver;

    /**
     * 关联物料信息
     */
    @Schema(description = "关联物料信息", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<IncomingInspectionMaterialInsertDTO> incomingInspectionMaterials;
    /**
     * 关联附件列表
     */
    @Schema(description = "关联附件列表")
    @TableField(exist = false)
    private List<IncomingInspectionFileInsertDTO> incomingInspectionFiles;


    @Data
    @Builder
    @ToString
    public static class IncomingInspectionMaterialInsertDTO {
        /**
         * 关联单据的物料行id
         */
        @Schema(description = "关联单据的物料行id")
        private Integer relateOrderMaterialRowId;
        /**
         * 物料id
         */
        @Schema(description = "物料id", requiredMode = Schema.RequiredMode.REQUIRED)
        private Integer materialId;
        /**
         * 物料code
         */
        @Schema(description = "物料code", requiredMode = Schema.RequiredMode.REQUIRED)
        private String materialCode;
        /**
         * 检验方案id
         */
        @Schema(description = "检验方案id", requiredMode = Schema.RequiredMode.REQUIRED)
        private Integer inspectionSchemeId;

        /**
         * AQL值
         */
        @Schema(description = "AQL值")
        private String acceptanceQualityLimit;
        /**
         * 检查水平
         */
        @Schema(description = "检查水平")
        private String inspectionLevel;
        /**
         * 严宽水平：正常，加严，放宽
         */
        @Schema(description = "严宽水平：正常，加严，放宽")
        private String strictLevel;
        /**
         * 接受水准
         */
        @Schema(description = "接受水准")
        private Integer acValue;
        /**
         * 拒收水准
         */
        @Schema(description = "拒收水准")
        private Integer reValue;
        /**
         * 物料批次号
         */
        @Schema(description = "物料批次号")
        private String materialBatch;
        /**
         * 原单数量
         */
        @Schema(description = "原单数量", requiredMode = Schema.RequiredMode.REQUIRED)
        private Double originalQuantity;
        /**
         * 抽样数量
         */
        @Schema(description = "抽样数量", requiredMode = Schema.RequiredMode.REQUIRED)
        private Double samplingQuantity;
        /**
         * 合格数量
         */
        @Schema(description = "合格数量", requiredMode = Schema.RequiredMode.REQUIRED)
        private Double qualifiedQuantity;
        /**
         * 不合格数量
         */
        @Schema(description = "不合格数量", requiredMode = Schema.RequiredMode.REQUIRED)
        private Double unqualifiedQuantity;
        /**
         * 检验结论
         */
        @Schema(description = "检验结论", requiredMode = Schema.RequiredMode.REQUIRED)
        private String checkResult;
        /**
         * 备注
         */
        @Schema(description = "备注")
        private String remark;

        /**
         * 采购批次号
         */
        @Schema(description = "采购批次号")
        private String purchaseBatchNumber;
    }

    @Data
    @Builder
    @ToString
    public static class IncomingInspectionFileInsertDTO {
        /**
         * 附件类型:检验标准附件 1、检验结果附件 2、检验不良附件 3
         */
        @Schema(description = "1:检验标准附件、2:检验结果附件、3:检验不良附件", requiredMode = Schema.RequiredMode.REQUIRED)
        private Integer type;
        /**
         * 附件名称
         */
        @Schema(description = "附件名称",requiredMode = Schema.RequiredMode.REQUIRED)
        private String name;
        /**
         * url
         */
        @Schema(description = "url", requiredMode = Schema.RequiredMode.REQUIRED)
        private String url;
        /**
         * 编制人
         */
        @Schema(description = "编制人")
        private String compactor;
        /**
         * 备注
         */
        @Schema(description = "备注")
        private String remark;
    }
}
