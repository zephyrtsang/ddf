package com.yelink.dfs.entity.device.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.entity.device.DeviceEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 设备履历出参
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceExcelVO {


    @ExcelProperty(value = "设备编码")
    private String deviceCode;

    @ExcelProperty(value = "设备名称")
    private String deviceName;

    @ExcelProperty(value = "品牌型号")
    private String brandModel;

    @ExcelProperty(value = "状态")
    private String useStateName;

    @ExcelProperty(value = "设备类型")
    private String modelName;

    @ExcelProperty(value = "设备负责人")
    private String magNickname;

    @ExcelProperty(value = "设备维护人")
    private String maintainerName;

    @ExcelProperty(value = "关联采集设备")
    private String euiNames;

    @ExcelProperty(value = "供应商")
    private String supplier;

    @ExcelProperty(value = "供应商联系方式")
    private String supplierContactWay;

    @ExcelProperty(value = "绑定日期")
    private Date bindingDate;

    @ExcelProperty(value = "购置日期")
    private Date purchaseDate;

    @ExcelProperty(value = "车间")
    private String gname;

    @ExcelProperty(value = "工位")
    private String fname;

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

    public static DeviceExcelVO convertToExportDTO(DeviceEntity deviceEntity) {
        return DeviceExcelVO.builder()
                .deviceCode(deviceEntity.getDeviceCode())
                .deviceName(deviceEntity.getDeviceName())
                .brandModel(deviceEntity.getBrandModel())
                .useStateName(deviceEntity.getUseStateName())
                .modelName(deviceEntity.getModelName())
                .magNickname(deviceEntity.getMagNickname())
                .maintainerName(deviceEntity.getMaintainerName())
                .euiNames(deviceEntity.getEuiNames())
                .supplier(deviceEntity.getSupplier())
                .supplierContactWay(deviceEntity.getSupplierContactWay())
                .bindingDate(deviceEntity.getBindingDate())
                .purchaseDate(deviceEntity.getPurchaseDate())
                .gname(deviceEntity.getGname())
                .fname(deviceEntity.getFname())
                .remark(deviceEntity.getRemark())
                .createByName(deviceEntity.getCreateByName())
                .createTime(deviceEntity.getCreateTime())
                .updateByName(deviceEntity.getUpdateByName())
                .updateTime(deviceEntity.getUpdateTime())
                .build();
    }
}
