package com.yelink.dfscommon.entity.ams;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 采购收货物料关联表
 * @author zhuangweiqin
 * @Date 2021-08-06 16:00
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("ams_purchase_receipt_material")
public class PurchaseReceiptMaterialEntity extends Model<PurchaseReceiptMaterialEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.INPUT)
	private Integer id;

    /**
     * 收货单id
     */
	@Schema(description = "收货单id")
	@TableField(value = "receipt_id")
	private Integer receiptId;

    /**
     * 收货单号
     */
	@Schema(description = "收货单号")
	@TableField(value = "receipt_code")
	private String receiptCode;


	/**
	 * 采购订单号
	 */
	@Schema(description = "采购订单号")
	@TableField(value = "purchase_code")
	private String purchaseCode;

    /**
     * 物料编号
     */
	@Schema(description = "物料编号")
	@TableField(value = "materiel_code")
	private String materielCode;

    /**
     * 物料名称
     */
	@Schema(description = "物料名称")
	@TableField(value = "materiel_name")
	private String materielName;

    /**
     * 数量
     */
	@Schema(description = "数量")
	@TableField(value = "amount")
	private Double amount;

    /**
     * 单位
     */
	@Schema(description = "单位")
	@TableField(value = "unit")
	private String unit;

	/**
	 * 全检关联数量
	 */
	@Schema(description = "全检关联数量")
	@TableField(value = "check_amount")
	private Double checkAmount;

	/**
	 * 不良品数量
	 */
	@Schema(description = "不良品数量")
	@TableField(value = "rejects_amount")
	private Double rejectsAmount;

	/**
	 * 剩余堆放数量
	 */
	@Schema(description = "剩余堆放数量")
	@TableField(value = "stack_amount")
	private Double stackAmount;

	/**
	 * 入库数量
	 */
	@Schema(description = "入库数量")
	@TableField(value = "warehousing_amount")
	private Double warehousingAmount;

	/**
	 * 状态
	 */
	@Schema(description = "状态")
	@TableField(value = "state")
	private String state;

	/**
	 * 更新人
	 */
	@Schema(description = "更新人")
	@TableField(value = "update_by")
	private String updateBy;

	/**
	 * 更新时间
	 */
	@Schema(description = "更新时间")
	@TableField(value = "update_time")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date updateTime;

	/**
	 * 收料时间
	 */
	@Schema(description = "收料时间")
	@TableField(value = "receiving_time")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date receivingTime;

	/**
	 * 是否已全部入库
	 */
	@TableField(value = "is_warehousing")
	private Boolean isWarehousing;

	@Schema(description = "")
	@TableField(exist = false)
	private MaterialEntity materialFields;

	@Schema(description = "供应商")
	@TableField(exist = false)
	private String supplier;

	@Schema(description = "关联批次")
	@TableField(exist = false)
	private String barCode;

	@Schema(description = "物料规格")
	@TableField(exist = false)
	private String materialStandard;

	@Schema(description = "物料单位")
	@TableField(exist = false)
	private String materialUnit;

	@Schema(description = "关联批次备注")
	@TableField(exist = false)
	private String barCodeRemark;

	/**
	 * 特征参数skuId
	 */
	@Schema(description = "特征参数skuId")
	@TableField(value = "sku_id")
	private Integer skuId;
	
	/**
	 * 供应商物料编码
	 */
	@Schema(description = "供应商物料编码")
	@TableField(exist = false)
	private String supplierMaterialCode;

	/**
	 * 采购数量：关联采购订单物料的计划采购数量
	 */
	@Schema(description = "采购数量")
	@TableField(exist = false)
	private Double purchaseQuantity;

	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
