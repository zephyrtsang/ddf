package com.yelink.dfscommon.dto.ams.open.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-12-20 20:01
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("ams_product_order_material_list_material")
@LogTag(bean = "productOrderMaterialListMaterialImpl", method = "getById", param = "id")
public class ProductOrderMaterialListMaterialEntity extends Model<ProductOrderMaterialListMaterialEntity> {

	/**
	 * 用料清单关联物料id
	 */
	@Schema(description = "用料清单关联物料id", requiredMode = Schema.RequiredMode.REQUIRED)
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

	/**
	 * 生产订单用料清单id
	 */
	@Schema(description = "生产订单用料清单id", requiredMode = Schema.RequiredMode.REQUIRED)
	@TableField(value = "material_list_id")
	private Integer materialListId;

	/**
	 * 生产订单用料清单编号
	 */
	@Schema(description = "生产订单用料清单编号", requiredMode = Schema.RequiredMode.REQUIRED)
	@TableField(value = "material_list_code")
	private String materialListCode;

	/**
	 * 生产订单用料清单计划数量
	 */
	@Schema(description = "生产订单用料清单计划数量", requiredMode = Schema.RequiredMode.REQUIRED)
	@TableField(value = "material_list_plan_quantity")
	private Double materialListPlanQuantity;

	/**
	 * 物料编码
	 */
	@Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
	@TableField(value = "material_code")
	private String materialCode;

	/**
	 * bom分子
	 */
	@Schema(description = "bom分子")
	@TableField(value = "bom_numerator")
	private Double bomNumerator;

	/**
	 * bom分母
	 */
	@Schema(description = "bom分母")
	@TableField(value = "bom_denominator")
	private Double bomDenominator;

	/**
	 * 计划数量
	 */
	@Schema(description = "计划数量", requiredMode = Schema.RequiredMode.REQUIRED)
	@TableField(value = "plan_quantity")
	private Double planQuantity;

	/**
	 * 实际数量
	 */
	@Schema(description = "实际数量")
	@TableField(value = "actual_quantity")
	private Double actualQuantity;

	/**
	 * 参考数量
	 */
	@Schema(description = "计划数量", requiredMode = Schema.RequiredMode.REQUIRED)
	@TableField(value = "reference_quantity")
	private Double referenceQuantity;

	/**
	 * 领补数量
	 */
	@Schema(description = "领补数量")
	@TableField(value = "take_out_quantity")
	private Double takeOutQuantity;

	/**
	 * 退料数量
	 */
	@Schema(description = "退料数量")
	@TableField(value = "return_quantity")
	private Double returnQuantity;

	/**
	 * 物料字段
	 */
	@TableField(exist = false)
	private MaterialEntity materialFields;

	/**
	 * 子项类型(1001-标准件  1002-替代件)
	 */
	@TableField(value = "sub_type")
	private Integer subType;

	/**
	 * 子项类型名称(1001-标准件  1002-替代件)
	 */
	@TableField(exist = false)
	private String subTypeName;

	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间")
	@TableField(value = "create_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

	/**
	 * 替代数量
	 */
	@Schema(description = "替代数量")
	@TableField(value = "replace_quantity")
	private Double replaceQuantity;

	/**
	 * 主物料编号
	 */
	@TableField(value = "main_material_code")
	private String mainMaterialCode;

	/**
	 * 可供选择的替代物id（多个则按逗号分隔)
	 */
	@Schema(description = "可供选择的替代物id（多个则按逗号分隔）")
	@TableField(value = "replace_material_id")
	private String replaceMaterialId;

	/**
	 * 已选择的替代物id（多个则按逗号分隔)
	 */
	@Schema(description = "已选择的替代物id（多个则按逗号分隔）")
	@TableField(value = "selected_replace_material_id")
	private String selectedReplaceMaterialId;

	/**
	 * 特征参数skuId
	 */
	@Schema(description = "特征参数skuId")
	@TableField(value = "sku_id")
	private Integer skuId;

	/**
	 * 已选择的替代物物料编码（多个则按逗号分隔）
	 */
	@Schema(description = "已选择的替代物物料编码（多个则按逗号分隔）")
	@TableField(exist = false)
	private String selectedReplaceMaterialCode;

    /**
     * 物料当前总库存
     */
    @Schema(description = "物料当前总库存")
    @TableField(exist = false)
    private Double stockQuantity;

	@Override
	public Serializable pkVal() {
		return this.materialListId;
	}

}
