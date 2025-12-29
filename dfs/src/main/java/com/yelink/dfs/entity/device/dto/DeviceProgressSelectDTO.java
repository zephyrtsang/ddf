package com.yelink.dfs.entity.device.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Date;

/**
 * 单品的设备加工参数 查询入参
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class DeviceProgressSelectDTO extends BaseSortPageDTO {

    /**
     * 物料字段
     */
    private MaterialEntitySelectDTO materialFields;

    private String productFlowCode;

    private String saleOrderNumber;
    private String productOrderNumber;
    private String workOrderNumber;


    /**
     * 设备
     */
    private String deviceCodes;
    private String deviceModelIds;

    /**
     * 工序id
     */
    private String produreIds;

    /**
     * 工作中心
     */
    private String workCenterIds;

    /**
     * 基本单元
     */
    private String lineIds;
    private String teamIds;

    /**
     * 客户
     */
    private String customerCode;
    private String customerName;


    /**
     * 开始时间 - 上限: <
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTimeUpper;

    /**
     * 开始时间 - 下限: >=
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTimeLower;

    /**
     * 结束时间 - 上限: <
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTimeUpper;

    /**
     * 结束时间 - 下限: >=
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTimeLower;

    /**
     * 参数编码/名称
     */
    private String targetName;
    private String targetCname;

}
