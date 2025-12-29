package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author xiong
 * @Date 2021-08-26 15:14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_work_order_material_plan")
public class RecordWorkOrderMaterialPlanEntity extends Model<RecordWorkOrderMaterialPlanEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 工单号
     */
	@TableField(value = "work_order_number")
	private String workOrderNumber;

    /**
     * 物料编码
     */
	@TableField(value = "material_code")
	private String materialCode;

    /**
     * 计划数量
     */
	@TableField(value = "plan_quantity")
	private Double planQuantity;

    /**
     * 规格单位 
     */
	@TableField(value = "unit")
	private String unit;

    /**
     * 计量重量
     */
	@TableField(value = "measurement_quantity")
	private Double measurementQuantity;

    /**
     * 计量单位
     */
	@TableField(value = "measurement_unit")
	private String measurementUnit;

    /**
     * 创建时间
     */
	@TableField(value = "create_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

    /**
     * 修改时间
     */
	@TableField(value = "update_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date updateTime;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
