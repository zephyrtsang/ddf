package com.yelink.dfs.open.v1.production.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
// import com.yelink.dfscommon.annotation.LogTag;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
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
public class BomOpenEntityDTO {

    /**
     * ID
     */
    @Schema(description = "ID")
    private Integer id;

    /**
     * bom单号
     */
    @Schema(description = "bom单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String bomNum;

    /**
     * bom名称
     */
    @Schema(description = "bom名称")
    private String bomName;

    /**
     * bom状态（1-创建 2-启用 3-停用 4-废弃）
     */
    @Schema(description = "bom状态（1-创建 2-启用 3-停用 4-废弃）" , hidden = true)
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
     * 生效时间
     */
    @Schema(description = "生效时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date releaseTime;

    /**
     * 是否弃用
     */
    @Schema(description = "是否弃用")
    private Integer stopUsing;

    /**
     * 成品/半成品 关联的原料
     */
    @Schema(description = "成品/半成品 关联的原料")
    @TableField(exist = false)
//    @UnitFormatContainer
    @Valid
    private List<BomRawMaterialOpenEntityDTO> bomRawMaterialEntities;

    /**
     * 创建人中文名
     */
    @Schema(description = "创建人中文名")
    @TableField(exist = false)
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
    private Integer parentTemplateId;

    /**
     * 是否是模板，默认否
     */
    @Schema(description = "是否是模板，默认否")
    private Boolean isTemplate;

    /**
     * 编制人
     */
    @Schema(description = "编制人")
    private String editor;

    /**
     * 编制人中文名
     */
    @Schema(description = "编制人")
    private String editorName;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;


    /**
     * BOM扩展字段1
     */
    @Schema(description = "BOM扩展字段1")
    private String bomExtendOne;

    /**
     * BOM扩展字段2
     */
    @Schema(description = "BOM扩展字段2")
    private String bomExtendTwo;

    /**
     * BOM扩展字段3
     */
    @Schema(description = "BOM扩展字段3")
    private String bomExtendThree;

    /**
     * BOM扩展字段4
     */
    @Schema(description = "BOM扩展字段4")
    private String bomExtendFour;

    /**
     * BOM扩展字段5
     */
    @Schema(description = "BOM扩展字段5")
    private String bomExtendFive;

    /**
     * BOM扩展字段6
     */
    @Schema(description = "BOM扩展字段6")
    private String bomExtendSix;

    /**
     * BOM扩展字段7
     */
    @Schema(description = "BOM扩展字段7")
    private String bomExtendSeven;

    /**
     * BOM扩展字段8
     */
    @Schema(description = "BOM扩展字段8")
    private String bomExtendEight;

    /**
     * BOM扩展字段9
     */
    @Schema(description = "BOM扩展字段9")
    private String bomExtendNine;

    /**
     * BOM扩展字段10
     */
    @Schema(description = "BOM扩展字段10")
    private String bomExtendTen;


    /**
     * erp关联单据编号
     */
    @Schema(description = "erp关联单据编号")
    private String erpDocumentCode;


    @Schema(description = "bom原始编号")
    private String originNum;

}
