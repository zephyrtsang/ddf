package com.yelink.dfs.entity.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.iot.WorkOrderBarcodeEntity;
import com.yelink.dfs.entity.order.vo.DeviceVO;
import com.yelink.dfs.entity.target.record.RecordDeviceDayRunEntity;
import com.yelink.dfs.entity.target.record.RecordLineBeatEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @description: 前端传生产追溯信息实体类
 * @author: zhuangwq
 * @create: 2021-07-21 16:34
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductInfoDTO {

    /**
     * 设备运行记录
     */
    private List<RecordDeviceDayRunEntity> deviceDayRunEntities;
    /**
     * 设备指标参数、故障告警
     */
    private List<DeviceVO> deviceList;
    /**
     * 小时级节拍
     */
    private List<RecordLineBeatEntity> lineBeat;
    /**
     * 小时级产能
     */
    private Double capacity;
    /**
     * 工单开始时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startDate;
    /**
     * 工单结束时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endDate;
    /**
     * 工单成品码
     */
    private List<WorkOrderBarcodeEntity> barcodeEntities;

}
