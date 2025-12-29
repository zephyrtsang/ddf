package com.yelink.dfs.entity.iot;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhuang
 * @Date 2022-01-20 17:20
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_work_order_barcode")
public class WorkOrderBarcodeEntity extends Model<WorkOrderBarcodeEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 条码集
     */
	@TableField(value = "barcode_set")
	private String barcodeSet;

    /**
     * 工单号
     */
	@TableField(value = "work_order_num")
	private String workOrderNum;

    /**
     * 成品码
     */
	@TableField(value = "barcode")
	private String barcode;

    /**
     * 投入工位ID
     */
	@TableField(value = "input_fid")
	private Integer inputFid;

    /**
     * 投入时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@TableField(value = "input_time")
	private Date inputTime;

    /**
     * 产出工位ID
     */
	@TableField(value = "produce_fid")
	private Integer produceFid;

    /**
     * 产出时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@TableField(value = "produce_time")
	private Date produceTime;

	/**
	 * 投入工位名称
	 */
	@TableField(exist = false)
	private String inputFname;

	/**
	 * 产出工位名称
	 */
	@TableField(exist = false)
	private String produceFname;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
