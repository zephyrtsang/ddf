package com.yelink.dfs.entity.sensor;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.yelink.fakedata.entity.ReportDTO;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:16
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_sensor")
public class SensorEntity extends Model<SensorEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 单位id
     */
    @Schema(description = "单位id")
    @TableField(value = "cid")
    private Integer cid;

    /**
     * 厂区id
     */
    @Schema(description = "厂区id")
    @TableField(value = "aid")
    private Integer aid;

    /**
     * 车间id
     */
    @Schema(description = "车间id")
    @TableField(value = "gid")
    private Integer gid;

    /**
     * 工位id
     */
    @Schema(description = "工位id")
    @TableField(value = "fid")
    private Integer fid;

    /**
     * 父设备编号
     */
//    @Schema(description = "父设备编号")
    @TableField(value = "parent_eui")
    private String parentEui;

    /**
     * 设备编号
     */
    @Schema(description = "设备编号")
    @TableField(value = "eui")
    @OpLogField(name = "设备编号")
    private String eui;

    /**
     * 物联平台与设备唯一id
     */
    @Schema(description = "物联平台与设备唯一id")
    @TableField(value = "device_id")
    private String deviceId;

    /**
     * 设备名称
     */
    @Schema(description = "设备名称")
    @TableField(value = "name")
    @OpLogField(name = "设备名称", isKey = true)
    private String name;

    /**
     * 信号强度
     */
    @Schema(description = "信号强度")
    @TableField(value = "rssi")
    private String rssi;

    /**
     * 在线状态：0-离线  1-在线
     */
    @Schema(description = "在线状态：0-离线  1-在线")
    @TableField(value = "online")
    private Boolean online;

    /**
     * 信噪比
     */
    @Schema(description = "信噪比")
    @TableField(value = "lorasnr")
    private String lorasnr;

    /**
     * 数据传输方式
     */
    @Schema(description = "数据传输方式")
    @TableField(value = "trans_mode")
    private String transMode;

    /**
     * 是否支持下行
     */
    @Schema(description = "是否支持下行")
    @TableField(value = "support_set_down")
    private Boolean supportSetDown;

    /**
     * 丢包率
     */
    @Schema(description = "丢包率")
    @TableField(value = "packet_loss_rate")
    private String packetLossRate;

    /**
     * 传感器类型
     */
    @Schema(description = "传感器类型")
    @TableField(value = "sensor_type")
    @OpLogField(name = "传感器类型")
    private Integer sensorType;

    /**
     * 传感器类型名称
     */
    @Schema(description = "传感器类型名称")
    @TableField(value = "sensor_type_name")
    @OpLogField(name = "传感器类型名称")
    private String sensorTypeName;

    /**
     * 电池电量：100为最大
     */
    @Schema(description = "电池电量")
    @TableField(value = "power")
    @OpLogField(name = "电池电量")
    private Integer power;

    /**
     * 电源类型：直流、电池
     */
    @Schema(description = "电源类型：直流、电池")
    @TableField(value = "power_type")
    @OpLogField(name = "电源类型")
    private String powerType;

    /**
     * 电源电压
     */
    @Schema(description = "电源电压")
    @TableField(value = "power_voltage")
    @OpLogField(name = "电源电压")
    private String powerVoltage;

    /**
     * 品牌
     */
    @Schema(description = "品牌")
    @TableField(value = "brand")
    @OpLogField(name = "品牌")
    private String brand;

    /**
     * 厂商
     */
    @Schema(description = "厂商")
    @TableField(value = "firm")
    @OpLogField(name = "厂商")
    private String firm;

    /**
     * 固件型号/版本
     */
    @Schema(description = "固件型号/版本")
    @TableField(value = "sp_model")
    @OpLogField(name = "固件型号/版本")
    private String spModel;

    /**
     * 报文版本号
     */
    @Schema(description = "报文版本号")
    @TableField(value = "agreement_version")
    @OpLogField(name = "报文版本号")
    private String agreementVersion;

    /**
     * 纬度
     */
//    @Schema(description = "纬度")
    @TableField(value = "lat")
    private String lat;

    /**
     * 经度
     */
//    @Schema(description = "经度")
    @TableField(value = "lng")
    private String lng;

    /**
     * 海拔
     */
//    @Schema(description = "海拔")
    @TableField(value = "alt")
    private String alt;

    /**
     * 信号接收功率
     */
    @Schema(description = "信号接收功率")
    @TableField(value = "rsrp")
    @OpLogField(name = "信号接收功率")
    private String rsrp;

    /**
     * 信号功率
     */
    @Schema(description = "信号功率")
    @TableField(value = "sp")
    @OpLogField(name = "信号功率")
    private String sp;

    /**
     * 采集数据（非实时）
     */
    @Schema(description = "采集数据（非实时）")
    @TableField(value = "sensor_value")
    @OpLogField(name = "采集数据（非实时）")
    private String sensorValue;

    /**
     * 网关id
     */
    @Schema(description = "网关id")
    @TableField(value = "gateway_id")
    private String gatewayId;

    /**
     * 状态码/告警码
     */
    @Schema(description = "状态码/告警码")
    @TableField(value = "status_code")
    @OpLogField(name = "状态码/告警码")
    private String statusCode;

    /**
     * 传感器当前阈值：比如温湿度传感器：温度:0℃~40℃;时间：1小时~2小时{templ:{max:
     */
    @Schema(description = "传感器当前阈值")
    @TableField(value = "alarm_config")
    @OpLogField(name = "传感器当前阈值")
    private String alarmConfig;

    /**
     * 传感器位置
     */
    @Schema(description = "传感器位置")
    @TableField(value = "place")
    @OpLogField(name = "传感器位置")
    private String place;

    /**
     * 传感器图片
     */
    @Schema(description = "传感器图片")
    @TableField(value = "img")
    private String img;

    /**
     * 备注信息
     */
    @Schema(description = "备注信息")
    @TableField(value = "remark")
    @OpLogField(name = "备注信息")
    private String remark;

    /**
     * 绑定状态：0未绑定、1已绑定
     */
    @Schema(description = "绑定状态：0未绑定、1已绑定")
    @TableField(value = "bind_state")
    @OpLogField(name = "绑定状态")
    private Boolean bindState;

    /**
     * 平台接收数据时间
     */
    @Schema(description = "平台接收数据时间")
    @TableField(value = "arrive_time")
    @OpLogField(name = "平台接收数据时间")
    private Date arriveTime;

    /**
     * 传感器传的告警时间
     */
    @Schema(description = "传感器传的告警时间")
    @TableField(value = "event_time")
    @OpLogField(name = "传感器传的告警时间")
    private Date eventTime;

    /**
     * 设备心跳周期，单位毫秒
     */
    @Schema(description = "设备心跳周期，单位毫秒")
    @TableField(value = "heart_period")
    @OpLogField(name = "设备心跳周期")
    private Long heartPeriod;

    /**
     * 模块名称
     */
    @Schema(description = "模块名称")
    @TableField(value = "model_name")
    @OpLogField(name = "模块名称")
    private String modelName;

    /**
     * productid，来自物联平台
     */
    @Schema(description = "productid，来自物联平台")
    @TableField(value = "product_id")
    private String productId;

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
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    @TableField(exist = false)
    private String createByName;

    /**
     * 更新人名称
     */
    @Schema(description = "更新人名称")
    @TableField(exist = false)
    private String updateByName;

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
     * 负责人真实姓名
     */
    @Schema(description = "负责人真实姓名")
    @TableField(value = "mag_nickname")
    @OpLogField(name = "负责人真实姓名")
    private String magNickname;

    /**
     * 负责人账号
     */
    @Schema(description = "负责人账号")
    @TableField(value = "mag_name")
    @OpLogField(name = "负责人账号")
    private String magName;


    @Override
    public Serializable pkVal() {
        return this.id;
    }


    /**
     * 传感器事件代码  火灾  告警  故障  离线  测量 测试
     */
//    @Schema(description = "传感器事件代码")
    @TableField(exist = false)
    private String alarmCode;

    /**
     * 传感器事件名称  火灾  告警  故障  离线  测量 测试
     */
//    @Schema(description = "传感器事件名称")
    @TableField(exist = false)
    private String alarmCodeName;

    /**
     * 数据描述
     */
    @Schema(description = "数据描述")
    @TableField(exist = false)
    private String des;

    /**
     * 拓展信息，主要用于电气火灾传值
     */
//    @Schema(description = "拓展信息")
    @JsonIgnore
    @TableField(exist = false)
    private byte[] sensorExpand;
    /**
     * 上报数据
     */
//    @Schema(description = "上报数据")
    @TableField(exist = false)
    private ReportDTO report;

    /**
     * 初始上报数据
     */
//    @Schema(description = "初始上报数据")
    @TableField(exist = false)
    private String initSensorValue;
    /**
     * 检测对象的状态
     */
//    @Schema(description = "检测对象的状态")
    @JsonIgnore
    @TableField(exist = false)
    private Integer objectState;
}
