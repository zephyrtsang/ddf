package com.yelink.dfs.entity.datax;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "v_qms_inspection_sheet_material", schema = "dfs_metrics")
public class InspectionSheetMaterialView extends Model<InspectionSheetMaterialView> {

    @Schema(description = "ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 产品检验单id
     */
    @Schema(description = "产品检验单id")
    @TableField("inspection_sheet_id")
    private Integer inspectionSheetId;
    /**
     * 产品检验单号
     */
    @Schema(description = "产品检验单号")
    @TableField("inspection_sheet_number")
    private String inspectionSheetNumber;
    /**
     * 关联单据的物料行id
     */
    @Schema(description = "关联单据的物料行id")
    @TableField("relate_order_material_row_id")
    private Integer relateOrderMaterialRowId;
    /**
     * 物料id
     */
    @Schema(description = "物料id")
    @TableField("material_id")
    private Integer materialId;
    /**
     * 物料code
     */
    @Schema(description = "物料code")
    @TableField("material_code")
    private String materialCode;
    /**
     * 检验方案id
     */
    @Schema(description = "检验方案id")
    @TableField("inspection_scheme_id")
    private Integer inspectionSchemeId;

    /**
     * AQL值
     */
    @Schema(description = "AQL值")
    @TableField("acceptance_quality_limit")
    private String acceptanceQualityLimit;
    /**
     * 检查水平
     */
    @Schema(description = "检查水平")
    @TableField("inspection_level")
    private String inspectionLevel;

    /**
     * 严宽水平：正常，加严，放宽
     */
    @Schema(description = "严宽水平：正常，加严，放宽")
    @TableField("strict_level")
    private String strictLevel;

    /**
     * 接受水准
     */
    @Schema(description = "接受水准")
    @TableField("ac_value")
    private Integer acValue;
    /**
     * 拒收水准
     */
    @Schema(description = "拒收水准")
    @TableField("re_value")
    private Integer reValue;

    /**
     * 物料批次号
     */
    @Schema(description = "物料批次号")
    @TableField("material_batch")
    private String materialBatch;
    /**
     * 原单数量
     */
    @Schema(description = "原单数量")
    @TableField("original_quantity")
    private Double originalQuantity;
    /**
     * 抽样数量
     */
    @Schema(description = "抽样数量")
    @TableField("sampling_quantity")
    private Double samplingQuantity;
    /**
     * 合格数量
     */
    @Schema(description = "合格数量")
    @TableField("qualified_quantity")
    private Double qualifiedQuantity;
    /**
     * 不合格数量
     */
    @Schema(description = "不合格数量")
    @TableField("unqualified_quantity")
    private Double unqualifiedQuantity;
    /**
     * 检验结论
     */
    @Schema(description = "检验结论")
    @TableField("check_result")
    private String checkResult;
    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField("remark")
    private String remark;


    /**
     * 备注
     */
    @Schema(description = "采购订单号")
    @TableField("purchase_order_number")
    private String purchaseOrderNumber;

    /**
     * 备注
     */
    @Schema(description = "采购收料单号")
    @TableField("purchase_receipt_number")
    private String purchaseReceiptNumber;

}
