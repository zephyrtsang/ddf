package com.yelink.dfs.entity.sensor;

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

import java.io.Serializable;
import java.util.Date;

/**
 * 设备类型采集配置表
 *
 * @author xiong
 * @Date 2021-09-23 16:35
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_sensor_product")
public class SensorProductEntity extends Model<SensorProductEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 采集设备类型名称
     */
    @Schema(description = "采集设备类型名称")
    @TableField(value = "sensor_type_name")
    private String sensorTypeName;

    /**
     * iot-ProductKey
     */
    @Schema(description = "iot-ProductKey")
    @TableField(value = "product_key")
    private String productKey;

    /**
     * 采集设备类型（该字段储存预处理方法）
     */
    @Schema(description = "采集设备类型")
    @TableField(value = "sensor_type")
    private String sensorType;

    /**
     * 采集设备类型编码
     */
    @Schema(description = "采集设备类型编码")
    @TableField(value = "sensor_type_code")
    private Integer sensorTypeCode;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 排序
     */
    @Schema(description = "排序")
    @TableField(value = "sort")
    private Integer sort;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
