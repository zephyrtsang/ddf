package com.yelink.dfs.entity.target.record;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author xiong
 * @Date 2021-09-13 17:49
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_device_utilization_rate")
public class RecordDeviceUtilizationRateEntity extends Model<RecordDeviceUtilizationRateEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 记录id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 设施id
     */
	@TableField(value = "device_id")
	private Integer deviceId;

    /**
     * 设备使用率
     */
	@TableField(value = "utilization_rate")
	private String utilizationRate;

    /**
     * 批次号
     */
	@TableField(value = "batch")
	private String batch;

    /**
     * 记录时间
     */
	@TableField(value = "time")
	private Date time;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
