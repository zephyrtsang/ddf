package com.yelink.dfscommon.dto.ams.open.purchase;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-08-06 16:00
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseReceiptMaterialDTO {

    /**
     * 收货单id
     */
	@Schema(description = "收货单id")
	private Integer receiptId;

    /**
     * 收货单号
     */
	@Schema(description = "收货单号")
	private String receiptCode;

    /**
     * 物料编号
     */
	@Schema(description = "物料编号")
	private String materielCode;

    /**
     * 物料名称
     */
	@Schema(description = "物料名称")
	private String materielName;

    /**
     * 数量
     */
	@Schema(description = "数量")
	private Double amount;

    /**
     * 单位
     */
	@Schema(description = "单位")
	private String unit;

	/**
	 * 全检关联数量
	 */
	@Schema(description = "全检关联数量")
	private Double checkAmount;

	/**
	 * 不良品数量
	 */
	@Schema(description = "不良品数量")
	private Double rejectsAmount;

	/**
	 * 剩余堆放数量
	 */
	@Schema(description = "剩余堆放数量")
	private Double stackAmount;

	/**
	 * 入库数量
	 */
	@Schema(description = "入库数量")
	private Double warehousingAmount;

	/**
	 * 赠品数量
	 */
	@Schema(description = "赠品数量")
	private Double giftQuantity;


	/**
	 * 状态
	 */
	@Schema(description = "状态")
	private String state;

	/**
	 * 更新人
	 */
	@Schema(description = "更新人")
	private String updateBy;

	/**
	 * 收料时间
	 */
	@Schema(description = "收料时间")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date receivingTime;

	/**
	 * 采购订单号
	 */
	@Schema(description = "采购订单号")
	private String purchaseCode;

	/**
	 * 特征参数skuId
	 */
	@Schema(description = "特征参数skuId")
	private Integer skuId;

}
