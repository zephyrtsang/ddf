package com.yelink.dfs.entity.statement.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.device.vo.DeviceResumeVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author sunwu
 * @Date 2024/3/1 11:01
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DeviceRunRecordExportDTO {
    /**
     * 设备
     */
    @ExcelProperty(value = "设备编码")
    private String deviceCode;
    @ExcelProperty(value = "设备名称")
    private String deviceName;

    @ExcelProperty(value = "设备类型")
    private String modelName;
    /**
     * 工单号
     */
    @ExcelProperty(value = "生产工单号")
    private String workOrderNumber;
    /**
     * 物料
     */
    @ExcelProperty(value = "物料编码")
    private String materialCode;
    @ExcelProperty(value = "物料名称")
    private String materialName;

    /**
     * 设备状态，0-停机 1-运行中 2-待机 3-故障
     */
    @ExcelIgnore
    private Integer deviceState;
    @ExcelProperty(value = "运行状态")
    private String deviceStateName;

    /**
     * 开始时间
     */
    @ExcelProperty(value = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;
    /**
     * 结束时间
     */
    @ExcelProperty(value = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;
    /**
     * 持续时长(小时)
     */
    @ExcelProperty(value = "时长(小时)")
    private BigDecimal durationH;
    /**
     * 原因
     */
    @ExcelProperty(value = "原因")
    private String reason;


    public static DeviceRunRecordExportDTO convertToExportDTO(DeviceResumeVO dto) {
        return DeviceRunRecordExportDTO.builder()
                .deviceCode(dto.getDeviceCode())
                .deviceName(dto.getDeviceName())
                .modelName(dto.getModelName())
                .workOrderNumber(dto.getWorkOrderNumber())
                .materialCode(dto.getMaterialCode())
                .materialName(dto.getMaterialName())
                .deviceState(dto.getDeviceState())
                .deviceStateName(dto.getDeviceStateName())
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .durationH(dto.getDurationH())
                .reason(dto.getReason())
                .build();
    }
}
