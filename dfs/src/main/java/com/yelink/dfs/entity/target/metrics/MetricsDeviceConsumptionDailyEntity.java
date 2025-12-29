package com.yelink.dfs.entity.target.metrics;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfscommon.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 设备能耗-每日统计
 * @author idea
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_device_consumption_daily")
public class MetricsDeviceConsumptionDailyEntity extends Model<MetricsDeviceConsumptionDailyEntity> {


    /**
     * 记录id
     */
    @Schema(description = "记录id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 唯一标识 [device_id + record_time]
     */
    @TableField(value = "uni_code")
    private String uniCode;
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
     * 设备类型
     */
    @Schema(description = "设备类型")
    @TableField(value = "device_model_type")
    private String deviceModelType;

    /**
     * 关联产线名称
     */
    @Schema(description = "关联产线名称")
    @TableField(value = "relate_line_name")
    private String relateLineName;
    /**
     * 关联工位名称
     */
    @Schema(description = "关联工位名称")
    @TableField(value = "relate_fac_name")
    private String relateFacName;


    /**
     * 记录日期
     */
    @Schema(description = "记录日期")
    @TableField(value = "record_time")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordTime;


    /**
     * 用电能耗
     */
    @TableField(value = "energy_consumption", updateStrategy = FieldStrategy.ALWAYS)
    private Double energyConsumption;

    /**
     * 用水能耗
     */
    @TableField(value = "water_consumption", updateStrategy = FieldStrategy.ALWAYS)
    private Double waterConsumption;

    /**
     * 用气能耗
     */
    @TableField(value = "gas_consumption", updateStrategy = FieldStrategy.ALWAYS)
    private Double gasConsumption;

    /**
     * 碳排能耗
     */
    @TableField(value = "carbon_consumption", updateStrategy = FieldStrategy.ALWAYS)
    private Double carbonConsumption;

    /**
     * 用电能耗 - 尖
     */
    @TableField(value = "energy_sharp_consumption", updateStrategy = FieldStrategy.ALWAYS)
    private Double energySharpConsumption;

    /**
     * 用电能耗 - 峰
     */
    @TableField(value = "energy_peak_consumption", updateStrategy = FieldStrategy.ALWAYS)
    private Double energyPeakConsumption;

    /**
     * 用电能耗 - 尖
     */
    @TableField(value = "energy_shoulder_consumption", updateStrategy = FieldStrategy.ALWAYS)
    private Double energyShoulderConsumption;

    /**
     * 用电能耗 - 谷
     */
    @TableField(value = "energy_off_peak_consumption", updateStrategy = FieldStrategy.ALWAYS)
    private Double energyOffPeakConsumption;

    /**
     * 用电能耗 - 深谷
     */
    @TableField(value = "energy_deep_off_peak_consumption", updateStrategy = FieldStrategy.ALWAYS)
    private Double energyDeepOffPeakConsumption;


    /**
     * 最新统计时间
     */
    @Schema(description = "最新统计时间")
    @TableField(value = "time")
    private Date time;

    /**
     * 车间id[附属信息]
     */
    @TableField(value = "gid")
    private Integer gid;

    /**
     * 车间名称[附属信息]
     */
    @TableField(value = "gname")
    private String gname;

    /**
     * 工作中心id[附属信息]
     */
    @TableField(value = "work_center_id")
    private Integer workCenterId;

    /**
     * 工作中心名称[附属信息]
     */
    @TableField(value = "work_center_name")
    private String workCenterName;

    public String getUniCode() {
        return this.deviceId
                + Constant.UNDERLINE + DateUtil.dateStr(this.recordTime)
        ;
    }
}
