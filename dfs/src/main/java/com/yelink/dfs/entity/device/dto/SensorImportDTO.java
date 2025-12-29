package com.yelink.dfs.entity.device.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.utils.EasyExcelDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 采集设备excel导入
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SensorImportDTO extends EasyExcelDTO {


    @ExcelProperty(value = "采集设备编码*")
    private String eui;

    @ExcelProperty(value = "采集设备名称*")
    private String name;

    @ExcelProperty(value = "采集设备类型*")
    private String sensorTypeName;

    @ExcelProperty(value = "区域位置")
    private String place;

    @ExcelProperty(value = "采集设备负责人")
    private String magNickname;

    @ExcelProperty(value = "备注信息")
    private String remark;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ExcelProperty(value = "导入结果")
    private String importResult;
}
