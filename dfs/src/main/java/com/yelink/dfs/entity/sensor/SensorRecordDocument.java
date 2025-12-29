package com.yelink.dfs.entity.sensor;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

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
@Document("dfs_sensor_record")
public class SensorRecordDocument {

    /**
     * id
     */
    @Id
    private String id;

    /**
     * 数据库id
     */
    private Integer sensorRecordId;

    /**
     * 传感器eui
     */
    private String eui;

    /**
     * 接收时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 生产线id
     */
    private Integer productionLineId;

    /**
     * 产线名称
     */
    private String productionLineName;

    /**
     * 计划id
     */
    private Integer scheduleId;

    /**
     * 计划名称
     */
    private String scheduleName;

    /**
     * 员工账号
     */
    private String userName;

    /**
     * 员工姓名
     */
    private String nickName;

    /**
     * 设施id
     */
    private Integer fid;

    /**
     * 设施名称
     */
    private String fname;

    /**
     * 数据 json格式
     */
    private String sensorValue;

    /**
     * 事件码
     */
    private String messageCode;

    /**
     * 事件码中文
     */
    private String messageCodeName;

    /**
     * 数据描述
     */
    private String des;

    /**
     * 初始上报数据
     */
    private String initSensorValue;


}
