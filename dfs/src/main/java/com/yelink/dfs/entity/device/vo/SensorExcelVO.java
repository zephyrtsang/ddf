package com.yelink.dfs.entity.device.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 采集设备excel出参
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SensorExcelVO {

    @ExcelProperty(value = "采集设备编码")
    private String eui;

    @ExcelProperty(value = "采集设备名称")
    private String name;

    @ExcelProperty(value = "采集设备类型")
    private String sensorTypeName;

    @ExcelProperty(value = "区域位置")
    private String place;

    @ExcelProperty(value = "采集设备负责人")
    private String magNickname;

    @ExcelProperty(value = "备注")
    private String remark;

    @ExcelProperty(value = "创建人")
    private String createByName;

    @ExcelProperty(value = "创建时间")
    private Date createTime;

    @ExcelProperty(value = "更新人")
    private String updateByName;

    @ExcelProperty(value = "更新时间")
    private Date updateTime;

}
