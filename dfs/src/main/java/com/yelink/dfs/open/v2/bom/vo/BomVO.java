package com.yelink.dfs.open.v2.bom.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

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
public class BomVO {

    /**
     * ID
     */
    @Schema(description = "ID")
    private Integer id;

    /**
     * bom单号
     */
    @Schema(description = "bom单号")
    private String bomNum;

    /**
     * bom名称
     */
    @Schema(description = "bom名称")
    private String bomName;

    /**
     * bom状态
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
    @Schema(description = "物料编码")
    private String code;

    /**
     * erp关联单据编号
     */
    @Schema(description = "erp关联单据编号")
    private String erpDocumentCode;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String bomDescribe;

    /**
     * 版本
     */
    @Schema(description = "版本")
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
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 是否弃用
     */
    @Schema(description = "是否弃用")
    private Integer stopUsing;

    @Schema(description = "bom物料清单")
    @Valid
    private List<BomMaterialVO> bomRawMaterialEntities;

    /**
     * 创建人中文名
     */
    @Schema(description = "创建人中文名")
    private String createByNickname;

    /**
     * 更新人中文名
     */
    @Schema(description = "更新人中文名")
    private String updateByNickname;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    private String stateName;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    private String approver;

    /**
     * 审核人名字
     */
    @Schema(description = "审核人名字")
    private String approverName;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    private String actualApprover;

    /**
     * 实际审批人签名地址
     */
    @Schema(description = "实际审批人签名地址")
    private String actualApproverSignatureUrl;

    /**
     * 实际审批人名字
     */
    @Schema(description = "实际审批人名字")
    private String actualApproverName;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private Integer approvalStatus;

    /**
     * 审批状态名称
     */
    @Schema(description = "审批状态名称")
    private String approvalStatusName;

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
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntity materialFields;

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

    @Schema(description = "生效时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date releaseTime;

    @Schema(description = "bom原始id")
    private Integer originId;

    @Schema(description = "bom原始编号")
    private String originNum;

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



}
