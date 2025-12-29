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
public class IncomingInspectionUpdateDTO {

    @Schema(description = "incomingInspectionId", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer incomingInspectionId;
    /**
     * 来料检验单号
     */
    @Schema(description = "来料检验单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String orderNumber;
    /**
     * 状态，创建、生效、完成、关闭
     */
    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer state;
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
    private List<IncomingInspectionMaterialUpdateDTO> incomingInspectionMaterials;
    /**
     * 关联附件列表
     */
    @Schema(description = "关联附件列表")
    @TableField(exist = false)
    private List<IncomingInspectionFileUpdateDTO> incomingInspectionFiles;

    /**
     * 关联检验样次信息
     */
    @Schema(description = "关联检验样次信息")
    @TableField(exist = false)
    private List<IncomingInspectionSampleUpdateDTO> incomingInspectionSamples;
    /**
     * 关联检验不良信息
     */
    @Schema(description = "关联检验不良信息")
    @TableField(exist = false)
    private List<IncomingInspectionDefectUpdateDTO> incomingInspectionDefects;

    @Data
    @Builder
    @ToString
    public static class IncomingInspectionMaterialUpdateDTO {
        @Schema(description = "ID")
        private Integer id;
        /**
         * 来料检验单id
         */
        @Schema(description = "来料检验单id")
        private Integer incomingInspectionId;
        /**
         * 来料检验单号
         */
        @Schema(description = "来料检验单号")
        private String incomingInspectionNumber;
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
    }

    @Data
    @Builder
    @ToString
    public static class IncomingInspectionFileUpdateDTO {
        @Schema(description = "ID")
        private Integer id;
        /**
         * 附件类型:检验标准附件、检验结果附件、检验不良附件
         */
        @Schema(description = "附件类型 1:检验标准附件、2:检验结果附件、3:检验不良附件")
        private Integer type;
        /**
         * 附件名称
         */
        @Schema(description = "附件名称", requiredMode = Schema.RequiredMode.REQUIRED)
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

    @Data
    @Builder
    @ToString
    public static class IncomingInspectionSampleUpdateDTO {
        @Schema(description = "样次id")
        private Integer sampleId;
        /**
         * 来料检验单id
         */
        @Schema(description = "来料检验单id")
        private Integer incomingInspectionId;
        /**
         * 检验方案id
         */
        @Schema(description = "检验方案id", requiredMode = Schema.RequiredMode.REQUIRED)
        private Integer inspectionSchemeId;
        /**
         * 检验次数
         */
        @Schema(description = "检验次数", requiredMode = Schema.RequiredMode.REQUIRED)
        private Integer num;
        /**
         * 检验结论
         */
        @Schema(description = "检验结论")
        private String inspectionResult;
        /**
         * 复核结论
         */
        @Schema(description = "复核结论")
        private String reviewResult;
        /**
         * 样次检验项信息
         */
        @Schema(description = "样次检验项信息")
        private List<IncomingInspectionSampleRecordUpdateDTO> sampleRecords;
    }


    @Data
    @Builder
    @ToString
    public static class IncomingInspectionSampleRecordUpdateDTO {
        @Schema(description = "ID")
        private Integer id;
        /**
         * 样次id
         */
        @Schema(description = "样次id")
        private Integer sampleId;
        /**
         * 检验项目组id
         */
        @Schema(description = "检验项目组id", requiredMode = Schema.RequiredMode.REQUIRED)
        @TableField("inspection_group_id")
        private String inspectionGroupId;
        /**
         * 检验项目id
         */
        @Schema(description = "检验项目id", requiredMode = Schema.RequiredMode.REQUIRED)
        @TableField("inspection_item_id")
        private Integer inspectionItemId;
        /**
         * 检验值
         */
        @Schema(description = "检验值")
        @TableField("examine_value")
        private String examineValue;
        /**
         * 是否符合
         */
        @Schema(description = "是否符合", requiredMode = Schema.RequiredMode.REQUIRED)
        private Integer isConform;
        /**
         * 备注
         */
        @Schema(description = "备注")
        private String remark;

    }

    @Data
    @Builder
    @ToString
    public static class IncomingInspectionDefectUpdateDTO {
        /**
         * 不良id
         */
        @Schema(description = "不良id", requiredMode = Schema.RequiredMode.REQUIRED)
        private Integer defectId;
        /**
         * 不良数量
         */
        @Schema(description = "不良数量", requiredMode = Schema.RequiredMode.REQUIRED)
        private Double defectQuantity;
        /**
         * 备注
         */
        @Schema(description = "备注")
        private String remark;
    }
}
