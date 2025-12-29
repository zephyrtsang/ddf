package com.yelink.dfs.entity.capacity.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.MaterialAuxiliaryAttrEntity;
import com.yelink.dfscommon.utils.converter.DateConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author xiong
 * @Date 2022/3/2 14:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CapacityImportDTO {


    @ExcelProperty(value = "厂区*")
    private String areaName;
    @ExcelIgnore
    private String areaCode;

    @ExcelProperty(value = "工作中心*")
    private String workCenterName;
    @ExcelIgnore
    private Integer workCenterId;

    @ExcelProperty(value = "工作中心类型*")
    private String workCenterTypeName;
    @ExcelIgnore
    private String workCenterType;

    @ExcelProperty(value = "生产资源类型*")
    private String productionBasicUnitTypeName;
    @ExcelIgnore
    private Integer productionBasicUnitType;

    @ExcelProperty(value = "生产资源编码*")
    private String productionBasicUnitCode;
    @ExcelIgnore
    private Integer productionBasicUnitId;
    @ExcelIgnore
    private String productionBasicUnitName;

    @ExcelProperty(value = "物料类型*")
    private String materialTypeName;
    @ExcelIgnore
    private Integer materialType;

    @ExcelProperty(value = "物料编码*")
    private String materialCode;
    @ExcelIgnore
    private Integer materialId;

    @ExcelProperty(value = "产能*")
    private Double capacity;

    @ExcelProperty(value = "单位*")
    private String capacityUnitName;
    @ExcelIgnore
    private String capacityUnit;

    @ExcelProperty(value = "理论生产人数")
    private Integer theoryStaffNum;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty(value = "导入结果")
    private String importResult;
}
