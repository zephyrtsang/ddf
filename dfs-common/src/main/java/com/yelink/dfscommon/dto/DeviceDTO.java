package com.yelink.dfscommon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.AppendixEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-03-03 14:52
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceDTO {

    /**
     * 设备id
     */
    private Integer deviceId;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 设备编号
     */
    private String deviceCode;

    /**
     * 单位id
     */
    private Integer cid;

    /**
     * 厂区id
     */
    private Integer aid;

    /**
     * 车间id
     */
    private Integer gid;

    /**
     * 工位id
     */
    private Integer fid;

    /**
     * 生产线id
     */
    private Integer productionLineId;

    /**
     * 模型id
     */
    private Integer modelId;

    /**
     * 类型1编码
     */
    private Integer typeCode;

    /**
     * 类型1名称
     */
    private String typeName;

    /**
     * 设备状态 0-停机 1-运行中 2-待机 3-故障
     */
    private Integer state;

    /**
     * 纬度y
     */
    private String lat;

    /**
     * 经度x
     */
    private String lng;

    /**
     * 海拔z
     */
    private String alt;

    /**
     * 设备地址
     */
    private String place;

    /**
     * 设备图片
     */
    private String img;

    /**
     * 模型图片
     */
    private String modelImg;

    /**
     * 仿真图
     */
    private String simulationImg;

    /**
     * 负责人员工id
     */
    private String magEmployeeId;

    /**
     * 管理人真实姓名
     */
    private String magNickname;

    /**
     * 管理人账号
     */
    private String magName;

    /**
     * 管理人手机号码
     */
    private String magPhone;

    /**
     * 备注信息
     */
    private String remark;

    /**
     * 经纬度
     */
    private Object location;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 设备类型（暂时没用）
     */
    private String sort;

    /**
     * 生产数据指标id
     */
    private String proTargetId;
    /**
     * 设备管理指标id
     */
    private String admTargetId;

    /**
     * 状态修改时间
     */
    private Date stateUpdateTime;

    /**
     * 绑定的设备列表
     */
//    private List<DeviceSensorEntity> sensorList;

    /**
     * 大屏展示的采集器
     */
//    private SensorEntity sensorForScreen;

    /**
     * 设备状态 0-停机 1-运行中 2-待机 3-故障
     */
    private String stateName;

    /**
     * 模型名称
     */
    private String modelName;

    /**
     * 告警描述
     */
    private String alarmDesc;

    /**
     * 自动告警发生时间
     */
    private Date alarmTime;

    /**
     * 状态持续时间/分钟
     */
    private String inStateTime;

    /**
     * 设备型号
     */
    private String spModel;

    /**
     * 设备排序号
     *
     * @param
     * @return
     */
    private Integer seq;


    /**
     * 附件地址
     */
    private String fileUrl;

    /**
     * 附件地址
     */
    private String fileName;

    /**
     * 关联的tagId
     */
    private Integer tagId;

    /**
     * 设备传感器，逗号隔开
     */
    private String euis;

    /**
     * 计数指标名
     */
    private String targetName;


    /**
     * 附件列表
     */
    private List<AppendixEntity> appendixEntity;


    public class Update {
    }

}
