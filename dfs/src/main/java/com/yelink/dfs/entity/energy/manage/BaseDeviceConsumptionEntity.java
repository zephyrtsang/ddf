package com.yelink.dfs.entity.energy.manage;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.Date;

/**
 * @author shiqidi
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public abstract class BaseDeviceConsumptionEntity <T extends BaseDeviceConsumptionEntity<T>> extends Model<T>{
    /**
     * id
     */
	@Schema(description = "id")
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 设备id
     */
	@Schema(description = "设备id")
	@TableField(value = "device_id")
	private Integer deviceId;

    /**
     * 设备编号
     */
	@Schema(description = "设备编号")
	@TableField(value = "device_code")
	private String deviceCode;

    /**
     * 设备名称
     */
	@Schema(description = "设备名称")
	@TableField(value = "device_name")
	private String deviceName;

    /**
     * 传感器eui
     */
	@Schema(description = "传感器eui")
	@TableField(value = "eui")
	private String eui;

    /**
     * 能耗
     */
	@Schema(description = "能耗")
	@TableField(value = "consumption")
	private Double consumption;

	@TableField(value = "start_consumption")
	private Double startConsumption;
	@TableField(value = "end_consumption")
	private Double endConsumption;

    /**
     * 日期
     */
	@Schema(description = "日期")
	@JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
	@TableField(value = "record_date")
	private Date recordDate;
	@TableField(exist = false)
	private String recordDateStr;


	@TableField(value = "start_time")
	private Date startTime;
	@TableField(value = "end_time")
	private Date endTime;

	/**
	 * 车间名称
	 */
	@TableField(exist = false)
	private String gridName;

	@Override
	public Serializable pkVal() {
		return this.id;
	}

	public String getRecordDateStr() {
		if(StringUtils.isNotEmpty(recordDateStr)) {
			return recordDateStr;
		}
		if(recordDate != null) {
			return DateUtil.dateStr(recordDate);
		}
		return null;
	}
}
