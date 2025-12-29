package com.yelink.dfs.entity.sensor;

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
 * @author zhuangweiqin
 * @Date 2022-03-04 22:36
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_sensor_related")
public class SensorRelatedEntity extends Model<SensorRelatedEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 采集器id
     */
	@TableField(value = "sensor_id")
	private Integer sensorId;

    /**
     * 采集器eui
     */
	@TableField(value = "sensor_eui")
	private String sensorEui;

    /**
     * 采集器名称
     */
	@TableField(value = "sensor_name")
	private String sensorName;

    /**
     * 关联采集器id
     */
	@TableField(value = "related_sensor_id")
	private Integer relatedSensorId;

    /**
     * 关联采集器eui
     */
	@TableField(value = "related_sensor_eui")
	private String relatedSensorEui;

    /**
     * 关联采集器名称
     */
	@TableField(value = "related_sensor_name")
	private String relatedSensorName;

    /**
     * 集成时间范围的起点(秒)
     */
	@TableField(value = "range_start")
	private Integer rangeStart;

    /**
     * 集成时间范围的终点(秒)
     */
	@TableField(value = "range_end")
	private Integer rangeEnd;

    /**
     * 创建人
     */
	@TableField(value = "create_by")
	private String createBy;

    /**
     * 修改人
     */
	@TableField(value = "update_by")
	private String updateBy;

    /**
     * 创建时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@TableField(value = "create_time")
	private Date createTime;

    /**
     * 修改时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@TableField(value = "update_time")
	private Date updateTime;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
