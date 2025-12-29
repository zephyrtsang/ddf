package com.yelink.dfs.open.v1.production.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.dfscommon.common.unit.config.UnitFormatContainer;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-04-06 19:38
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomUpdateDTO {

    /**
     * ID
     */
    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "id不能为空")
    private Integer id;

    /**
     * bom单号
     */
    @Schema(description = "bom单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Bom单号不能为空")
    private String bomNum;

    /**
     * bom名称
     */
    @Schema(description = "bom名称")
    private String bomName;

    /**
     * bom状态（1-创建 2-生效 3-停用 4-废弃）
     */
    @Schema(description = "bom状态（1-创建 2-生效 3-停用 4-废弃）")
    private Integer state;

    /**
     * 生产状态
     */
    @Schema(description = "生产状态(testProduction-试产,massProduction-量产)")
    private String productionState;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "物料编码不能为空")
    private String code;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String bomDescribe;

    /**
     * 版本
     */
    @Schema(description = "版本", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "版本不能为空")
    private String version;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 是否弃用
     */
    @Schema(description = "是否弃用")
    private Integer stopUsing;

    /**
     * 成品/半成品 关联的原料
     */
    @Schema(description = "成品/半成品 关联的原料")
    @UnitFormatContainer
    @Valid
    private List<BomRawMaterialOpenEntityDTO> bomRawMaterialEntities;

    /**
     * 创建人中文名
     */
    @Schema(description = "创建人中文名")
    private String createByNickname;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    private String approver;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    private String actualApprover;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private Integer approvalStatus;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;
    /**
     * 导入时间
     */
    @Schema(description = "导入时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date importTime;

    /**
     * 工艺编号
     */
    @Schema(description = "工艺编号")
    private String craftCode;

    /**
     * 工艺版本号
     */
    @Schema(description = "工艺版本号")
    private String craftVersion;

    /**
     * 父模板ID
     */
    @Schema(description = "父模板ID")
    @TableField(value = "parent_template_id")
    private Integer parentTemplateId;

    /**
     * 是否是模板，默认否
     */
    @Schema(description = "是否是模板，默认否")
    @TableField(value = "is_template")
    private Boolean isTemplate;

    /**
     * 编制人
     */
    @Schema(description = "编制人")
    @TableField(value = "editor")
    private String editor;

    /**
     * 编制人中文名
     */
    @Schema(description = "编制人")
    @TableField(value = "editor_name")
    private String editorName;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    /**
     * BOM扩展字段1
     */
    @Schema(description = "BOM扩展字段1")
    @TableField(value = "bom_extend_one")
    private String bomExtendOne;

    /**
     * BOM扩展字段2
     */
    @Schema(description = "BOM扩展字段2")
    @TableField(value = "bom_extend_two")
    private String bomExtendTwo;

    /**
     * BOM扩展字段3
     */
    @Schema(description = "BOM扩展字段3")
    @TableField(value = "bom_extend_three")
    private String bomExtendThree;

    /**
     * BOM扩展字段4
     */
    @Schema(description = "BOM扩展字段4")
    @TableField(value = "bom_extend_four")
    private String bomExtendFour;

    /**
     * BOM扩展字段5
     */
    @Schema(description = "BOM扩展字段5")
    @TableField(value = "bom_extend_five")
    private String bomExtendFive;

    /**
     * BOM扩展字段6
     */
    @Schema(description = "BOM扩展字段6")
    @TableField(value = "bom_extend_six")
    private String bomExtendSix;

    /**
     * BOM扩展字段7
     */
    @Schema(description = "BOM扩展字段7")
    @TableField(value = "bom_extend_seven")
    private String bomExtendSeven;

    /**
     * BOM扩展字段8
     */
    @Schema(description = "BOM扩展字段8")
    @TableField(value = "bom_extend_eight")
    private String bomExtendEight;

    /**
     * BOM扩展字段9
     */
    @Schema(description = "BOM扩展字段9")
    @TableField(value = "bom_extend_nine")
    private String bomExtendNine;

    /**
     * BOM扩展字段10
     */
    @Schema(description = "BOM扩展字段10")
    @TableField(value = "bom_extend_ten")
    private String bomExtendTen;


    /**
     * erp关联单据编号
     */
    @Schema(description = "erp关联单据编号")
    @TableField(value = "erp_document_code")
    // @LogTag(name = "erp关联单据编号")
    @OpLogField(name = "erp关联单据编号")
    private String erpDocumentCode;

}
