package com.yelink.dfs.entity.device.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.MaterialEntity;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * 单品的设备加工参数
 * @author idea
 */
@Data
@ToString
public class DeviceProgressParamVO{
    private String id;

    /**
     * 出入站时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 流水码
     */
    private String productFlowCode;

    /**
     * 单号
     */
    private String saleOrderNumber;
    private String productOrderNumber;
    private String workOrderNumber;

    /**
     * 物料编码
     */
    private String materialCode;
    private String materialName;
    private MaterialEntity materialFields;
    /**
     * 设备
     */
    private Integer deviceId;
    private String deviceCode;
    private String deviceName;
    private Integer deviceModelId;
    private String deviceModelName;

    /**
     * 工序
     */
    private Integer produreId;
    private String produreName;

    /**
     * 工作中心
     */
    private Integer workCenterId;
    private String workCenterName;

    /**
     * 基本生产单元
     */
    private Integer productionBasicUnitId;
    private Integer lineId;
    private String lineName;
    private String teamId;
    private String teamName;

    /**
     * 客户
     */
    private String customerCode;
    private String customerName;

    /**
     * 参数
     */
    private String targetName;
    private String targetCname;
    private Double max;
    private Double min;
    private Double average;
    private Double median;
}
