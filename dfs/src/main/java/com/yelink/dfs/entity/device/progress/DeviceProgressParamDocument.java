package com.yelink.dfs.entity.device.progress;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

/**
 * 设备加工参数
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Document("device_progress_param")
public class DeviceProgressParamDocument {

    @Id
    private String id;

    /**
     * 出入站时间
     */
    @Indexed
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    @Indexed
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 流水码
     */
    @Indexed
    private String productFlowCode;

    /**
     * 单号
     */
    @Indexed
    private String saleOrderNumber;
    @Indexed
    private String productOrderNumber;
    @Indexed
    private String workOrderNumber;

    /**
     * 物料编码
     */
    @Indexed
    private String materialCode;
    @Indexed
    private String materialName;
    /**
     * 设备
     */
    @Indexed
    private Integer deviceId;
    @Indexed
    private String deviceCode;
    @Indexed
    private Integer deviceModelId;

    /**
     * 工序id
     */
    @Indexed
    private Integer produreId;

    /**
     * 工作中心
     */
    @Indexed
    private Integer workCenterId;
    @Indexed
    private String workCenterName;

    /**
     * 基本生产单元
     */
    @Indexed
    private Integer productionBasicUnitId;

    /**
     * 参数
     */
    @Indexed
    private String targetName;
    private Double max;
    private Double min;
    private Double average;
    private Double median;
}
