package com.yelink.dfs.entity.datax;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author lx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "v_ams_sale_return_material", schema = "dfs_metrics")
public class DataxSaleReturnMaterialEntity extends Model<DataxSaleReturnMaterialEntity> {

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "sale_return_material_id", type = IdType.AUTO)
    private Integer saleReturnMaterialId;

    /**
     * 销售退货单号
     */
    @Schema(description = "销售退货单号ID")
    @TableField(value = "sale_return_id")
    private Integer saleReturnId;


    /**
     * 销售退货单号
     */
    @Schema(description = "销售退货单号")
    @TableField(value = "sale_return_code")
    private String saleReturnCode;

    /**
     * 关联上级单据物料行id
     */
    @Schema(description = "关联上级单据物料行id")
    @TableField(value = "relate_material_row_id")
    private Integer relateMaterialRowId;

    /**
     * ERP关联物料行id
     */
    @Schema(description = "ERP关联物料行id")
    @TableField(value = "external_material_id")
    private String externalMaterialId;


    /**
     * 物料编号
     */
    @Schema(description = "物料编号")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    @TableField(value = "material_name")
    private String materialName;

    /**
     * 客户物料编码
     */
    @Schema(description = "客户物料编码")
    @TableField(value = "customer_material_code")
    private String customerMaterialCode;
    /**
     * 客户物料编码
     */
    @Schema(description = "客户物料名称")
    @TableField(value = "customer_material_name")
    private String customerMaterialName;

    /**
     * 客户物料规格
     */
    @Schema(description = "客户物料规格")
    @TableField(value = "customer_specification")
    private String customerSpecification;
    /**
     * 是否赠品,0非赠品、1赠品
     */
    @Schema(description = "是否赠品,0非赠品、1赠品")
    @TableField(value = "is_gift")
    private Integer isGift;
    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    @TableField(value = "plan_amount")
    private Double planAmount;


    /**
     * 实际数量
     */
    @Schema(description = "实际数量")
    @TableField(value = "actual_amount")
    private Double actualAmount;

    /**
     * 退货类型
     */
    @Schema(description = "退货类型")
    @TableField(value = "return_type")
    private String returnType;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "material_remark")
    private String materialRemark;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;


    /**
     * 业务单元编码
     */
    @Schema(description = "业务单元编码")
    @TableField(value = "business_unit_code")
    private String businessUnitCode;
    /**
     * 业务单元名称
     */
    @Schema(description = "业务单元名称")
    @TableField(value = "business_unit_name")
    private String businessUnitName;

    /**
     * 销售退货单拓展字段1
     */
    @Schema(description = "销售退货单物料拓展字段1")
    @TableField(value = "sale_return_material_extend_field_one")
    private String saleReturnMaterialExtendFieldOne;
    /**
     * 销售退货单拓展字段2
     */
    @Schema(description = "销售退货单物料拓展字段2")
    @TableField(value = "sale_return_material_extend_field_two")
    private String saleReturnMaterialExtendFieldTwo;
    /**
     * 销售退货单拓展字段3
     */
    @Schema(description = "销售退货单物料拓展字段3")
    @TableField(value = "sale_return_material_extend_field_three")
    private String saleReturnMaterialExtendFieldThree;
    /**
     * 销售退货单拓展字段4
     */
    @Schema(description = "销售退货单物料拓展字段4")
    @TableField(value = "sale_return_material_extend_field_four")
    private String saleReturnMaterialExtendFieldFour;
    /**
     * 销售退货单拓展字段5
     */
    @Schema(description = "销售退货单物料拓展字段5")
    @TableField(value = "sale_return_material_extend_field_five")
    private String saleReturnMaterialExtendFieldFive;

    /**
     * 销售退货单拓展字段6
     */
    @Schema(description = "销售退货单物料拓展字段6")
    @TableField(value = "sale_return_material_extend_field_six")
    private String saleReturnMaterialExtendFieldSix;
    /**
     * 销售退货单拓展字段7
     */
    @Schema(description = "销售退货单物料拓展字段7")
    @TableField(value = "sale_return_material_extend_field_seven")
    private String saleReturnMaterialExtendFieldSeven;
    /**
     * 销售退货单拓展字段8
     */
    @Schema(description = "销售退货单物料拓展字段8")
    @TableField(value = "sale_return_material_extend_field_eight")
    private String saleReturnMaterialExtendFieldEight;
    /**
     * 销售退货单拓展字段9
     */
    @Schema(description = "销售退货单物料拓展字段9")
    @TableField(value = "sale_return_material_extend_field_nine")
    private String saleReturnMaterialExtendFieldNine;
    /**
     * 销售退货单拓展字段10
     */
    @Schema(description = "销售退货单物料拓展字段10")
    @TableField(value = "sale_return_material_extend_field_ten")
    private String saleReturnMaterialExtendFieldTen;


}
