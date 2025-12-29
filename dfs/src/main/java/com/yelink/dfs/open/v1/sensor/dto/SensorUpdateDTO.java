package com.yelink.dfs.open.v1.sensor.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author Chensn
 * @Date 2022-11-29 16:16
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SensorUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * Id
     */
    @Schema(description = "Id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "id不能为空")
    private Integer id;

    /**
     * 设备编号
     */
    @Schema(description = "设备编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "设备编号不能为空")
    private String eui;

    /**
     * 设备名称
     */
    @Schema(description = "设备名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "设备编号不能为空")
    private String name;

    /**
     * 采集器类型
     */
    @Schema(description = "采集器类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "设备编号不能为空")
    private Integer sensorType;

    /**
     * 采集器类型名称
     */
    @Schema(description = "采集器类型名称")
    private String sensorTypeName;

    /**
     * 公司id
     */
    @Schema(description = "公司id")
    private Integer cid;

    /**
     * 区域id
     */
    @Schema(description = "区域id")
    private Integer aid;

    /**
     * 网格id
     */
    @Schema(description = "网格id")
    private Integer gid;

    /**
     * 设施id
     */
    @Schema(description = "设施id")
    private Integer fid;
    /**
     * 父设备编号
     */
    @Schema(description = "父设备编号")
    private String parentEui;


    /**
     * 物联平台与设备唯一id
     */
    @Schema(description = "物联平台与设备唯一id")
    private String deviceId;


    /**
     * 信号强度
     */
    @Schema(description = "信号强度")
    private String rssi;

    /**
     * 在线状态：0-离线  1-在线
     */
    @Schema(description = "在线状态：0-离线  1-在线")
    private Boolean online;

    /**
     * 信噪比
     */
    @Schema(description = "信噪比")
    private String lorasnr;

    /**
     * 数据传输方式
     */
    @Schema(description = "数据传输方式")
    private String transMode;

    /**
     * 是否支持下行
     */
    @Schema(description = "是否支持下行")
    private Boolean supportSetDown;

    /**
     * 丢包率
     */
    @Schema(description = "丢包率")
    private String packetLossRate;


    /**
     * 电池电量：100为最大
     */
    @Schema(description = "电池电量")
    private Integer power;

    /**
     * 电源类型：直流、电池
     */
    @Schema(description = "电源类型：直流、电池")
    private String powerType;

    /**
     * 电源电压
     */
    @Schema(description = "电源电压")
    private String powerVoltage;

    /**
     * 品牌
     */
    @Schema(description = "品牌")
    private String brand;

    /**
     * 厂商
     */
    @Schema(description = "厂商")
    private String firm;

    /**
     * 固件型号/版本
     */
    @Schema(description = "固件型号/版本")
    private String spModel;

    /**
     * 报文版本号
     */
    @Schema(description = "报文版本号")
    private String agreementVersion;

    /**
     * 纬度
     */
    @Schema(description = "纬度")
    private String lat;

    /**
     * 经度
     */
    @Schema(description = "经度")
    private String lng;

    /**
     * 海拔
     */
    @Schema(description = "海拔")
    private String alt;

    /**
     * 信号接收功率
     */
    @Schema(description = "信号接收功率")
    private String rsrp;

    /**
     * 信号功率
     */
    @Schema(description = "信号功率")
    private String sp;

    /**
     * [{"ename":"smokeDensity"
     */
    @Schema(description = "数值")
    private String sensorValue;

    /**
     * 网关id
     */
    @Schema(description = "网关id")
    private String gatewayId;

    /**
     * 状态码/告警码
     */
    @Schema(description = "状态码/告警码")
    private String statusCode;

    /**
     * 采集器当前阈值：比如温湿度采集器：温度:0℃~40℃;时间：1小时~2小时{templ:{max:
     */
    @Schema(description = "采集器当前阈值")
    private String alarmConfig;

    /**
     * 采集器位置
     */
    @Schema(description = "采集器位置")
    private String place;

    /**
     * 采集器图片
     */
    @Schema(description = "采集器图片")
    private String img;

    /**
     * 备注信息
     */
    @Schema(description = "备注信息")
    private String remark;

    /**
     * 绑定状态：0未绑定、1已绑定
     */
    @Schema(description = "绑定状态：0未绑定、1已绑定")
    private Boolean bindState;

    /**
     * 平台接收数据时间
     */
    @Schema(description = "平台接收数据时间")
    private Date arriveTime;

    /**
     * 采集器传的告警时间
     */
    @Schema(description = "采集器传的告警时间")
    private Date eventTime;

    /**
     * 设备心跳周期，单位毫秒
     */
    @Schema(description = "设备心跳周期，单位毫秒")
    private Long heartPeriod;

    /**
     * 模块名称
     */
    @Schema(description = "模块名称")
    private String modelName;

    /**
     * productid，来自物联平台
     */
    @Schema(description = "productid，来自物联平台")
    private String productId;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 采集器事件代码  火灾  告警  故障  离线  测量 测试
     */
    @Schema(description = "采集器事件代码")
    private String alarmCode;

    /**
     * 采集器事件名称  火灾  告警  故障  离线  测量 测试
     */
    @Schema(description = "采集器事件名称")
    private String alarmCodeName;


}
