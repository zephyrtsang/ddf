package com.yelink.dfs.entity.device.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author Chensn
 * @Description 设备导入
 * @Date 2023/08/10 14:43
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceImportExcelDTO {

    /**
     * 设备名称
     */
    @ExcelProperty(value = "设备名称*")
    private String deviceName;

    /**
     * 设备编号
     */
    @ExcelProperty(value = "设备编号*")
    private String deviceCode;

    /**
     * 设备类型
     */
    @ExcelProperty(value = "设备类型*")
    private String modelName;

    /**
     * 设备分类
     */
    @ExcelProperty(value = "设备分类*")
    private String typeName;

    /**
     * 区域位置
     */
    @ExcelProperty(value = "区域位置")
    private String place;

    /**
     * 设备负责人账号 *
     */
    @ExcelIgnore
    private String magName;

    /**
     * 设备负责人
     */
    @ExcelProperty(value = "设备负责人")
    private String magNickname;

    /**
     * 备注信息
     */
    @ExcelProperty(value = "备注信息")
    private String remark;

    /**
     * 设备使用状态 0在用、1闲置、2维修、3移交、4报废、5借出
     */
    @ExcelProperty(value = "设备使用状态")
    private Integer useState;

    /**
     * 品牌型号
     */
    @ExcelProperty(value = "品牌型号")
    private String brandModel;

    /**
     * 购置日期
     */
    @ExcelProperty(value = "购置日期")
    private String purchaseDate;

    /**
     * 供应商
     */
    @ExcelProperty(value = "供应商")
    private String supplier;

    /**
     * 供应商联系方式
     */
    @ExcelProperty(value = "供应商联系方式")
    private String supplierContactWay;

    /**
     * 关联采集设备，逗号隔开
     */
    @ExcelProperty(value = "关联采集设备")
    private String euiNames;

    /**
     * 车间名称
     */
    @ExcelProperty(value = "车间名称")
    private String gname;

    /**
     * 工位名称
     */
    @ExcelProperty(value = "工位名称")
    private String fname;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;


    /**
     * 导入失败原因
     */
    @ExcelIgnore
    private String reason;

}
