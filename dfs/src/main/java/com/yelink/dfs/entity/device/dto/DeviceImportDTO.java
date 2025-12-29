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
 * 设备导入
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceImportDTO extends EasyExcelDTO {


    /**
     * 设备名称
     */
    @ExcelProperty(value = "设备名称*")
    private String deviceName;

    /**
     * 设备编号
     */
//    @ExcelProperty(value = "设备编号*")
    @ExcelProperty(value = {"设备编号*", "设备编号"})
    private String deviceCode;

    /**
     * 设备类型
     */
    @ExcelProperty(value = "设备类型*")
    private String modelName;

    /**
     * 设备负责人
     */
    @ExcelProperty(value = "设备负责人")
    private String magNickname;

    /**
     * 设备维护人
     */
    @ExcelProperty(value = "设备维护人")
    private String maintainerNickname;


    /**
     * 区域位置
     */
    @ExcelProperty(value = "区域位置")
    private String place;

    /**
     * 备注信息
     */
    @ExcelProperty(value = "备注信息")
    private String remark;


    /**
     * 设备使用状态 0在用、1闲置、2维修、3移交、4报废、5借出
     */
    @ExcelProperty(value = "设备使用状态")
    private String useStateName;

    /**
     * 品牌型号
     */
    @ExcelProperty(value = "品牌型号")
    private String brandModel;

    /**
     * 购置日期
     */
    @ExcelProperty(value = "购置日期")
    private Date purchaseDate;

    /**
     * 供应商
     */
    @ExcelProperty(value = "供应商")
    private String supplier;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;


}
