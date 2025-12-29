package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhuang
 * @Date 2022-02-12 15:56
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_fac_input_record")
public class FacInputRecordEntity extends Model<FacInputRecordEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 工单号
     */
	@TableField(value = "work_order")
	private String workOrder;

    /**
     * 工位id
     */
	@TableField(value = "fid")
	private Integer fid;

    /**
     * 累计投入量
     */
	@TableField(value = "input_count")
	private Double inputCount;

	/**
	 * 累计损耗量
	 */
	@TableField(value = "loss_count")
	private Double lossCount;

	/**
	 * 累计质检不合格量
	 */
	@TableField(value = "defect_count")
	private Double defectCount;

	/**
     * 采集器上次采集时间
     */
	@TableField(value = "last_record_time")
	private Date lastRecordTime;

    /**
     * 采集器采集时间
     */
	@TableField(value = "input_record_time")
	private Date inputRecordTime;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
