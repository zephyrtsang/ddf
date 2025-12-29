package com.yelink.dfs.open.v1.code.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author yangyang
 * @Description 单品码表
 * @Date 2022/3/31 14:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodeDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 生产流水码id
     */
    @Schema(description = "单品码id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 生产流水码
     */
    @Schema(description = "单品码",requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "product_flow_code")
    private String productFlowCode;

    /**
     * 状态
     */
    @Schema(description = "状态")
    @TableField(value = "state")
    private Integer state;

    /**
     * 维修状态
     */
    @Schema(description = "维修状态")
    @TableField(value = "maintain_state")
    private Integer maintainState;

    /**
     * 质检状态
     */
    @Schema(description = "质检状态")
    @TableField(value = "quality_state")
    private Integer qualityState;

    /**
     * 类型
     */
    @Schema(description = "类型(1-工单流水码2-订单流水码)",requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "type")
    private Integer type;

    /**
     * 关联单据类型
     */
    @Schema(description = "关联单据类型")
    @TableField(value = "relation_type")
    private Integer relationType;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号",requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "relation_number")
    private String relationNumber;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;


    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    @TableField(value = "material_name")
    private String materialName;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 物料类型
     */
    @Schema(description = "物料类型")
    @TableField(value = "material_type")
    private Integer materialType;
    /**
     * 版本号
     */
    @Schema(description = "版本号")
    @TableField(value = "version")
    private Integer version;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 条码组成信息
     */
    @Schema(description = "条码组成信息")
    @TableField(value = "bar_code_info")
    private String barCodeInfo;

    /**
     * 条码生成规则编号
     */
    @Schema(description = "条码生成规则编号")
    @TableField(value = "rule_code")
    private String ruleCode;

    /**
     * 自增字段
     */
    @Schema(description = "自增字段")
    @TableField(value = "seq")
    private Integer seq;

    /**
     * 投入时间
     */
    @Schema(description = "投入时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "start_time")
    private Date startTime;

    /**
     * 产出时间
     */
    @Schema(description = "产出时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "end_time")
    private Date endTime;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    /**
     * 是否已打印
     */
    @Schema(description = "是否已打印")
    @TableField(value = "is_print")
    private Boolean isPrint;

    /**
     * 关联批次
     */
    @Schema(description = "关联批次")
    @TableField(value = "batch")
    private String batch;

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    @TableField(value = "supplier_code")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    @TableField(value = "supplier_name")
    private String supplierName;

    /**
     * 采购时间
     */
    @Schema(description = "采购时间")
    @TableField(value = "purchase_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date purchaseTime;

}
