package com.yelink.dfs.entity.defect.dto;

import com.asyncexcel.core.annotation.DynamicExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.Constants;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-10-19 10:34
 */
@Data
@SuperBuilder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DefectRecordSumExcelDTO {

    /**
     * 记录号
     */
    @DynamicExcelProperty
    private String serialNumber;

    /**
     * 不良追溯码
     */
    @DynamicExcelProperty
    private String sequenceId;

    /**
     * 不良总数
     */
    @DynamicExcelProperty
    private Double unqualified;

    /**
     * 维修总数
     */
    @DynamicExcelProperty
    private Double maintainCount;

    /**
     * 维修成功数
     */
    @DynamicExcelProperty
    private Double maintainSuccessCount;

    /**
     * 维修报废数
     */
    @DynamicExcelProperty
    private Double maintainFailCount;

    /**
     * 处理状态
     */
    @DynamicExcelProperty
    private String stateName;

    /**
     * 上报工序
     */
    @DynamicExcelProperty
    private String craftProcedureName;

    /**
     * 上报位置
     */
    @DynamicExcelProperty
    private String fname;

    /**
     * 操作员
     */
    @DynamicExcelProperty
    private String createByName;

    /**
     * 上报时间
     */
    @DynamicExcelProperty
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createDate;

    /**
     * 上报生产基本单元类型
     */
    @DynamicExcelProperty
    private String workCenterTypeName;

    /**
     * 上报生产基本单元
     */
    @DynamicExcelProperty
    private String productionBasicUnitName;

    /**
     * 工单名称
     */
    @DynamicExcelProperty
    private String workOrderName;

    /**
     * 生产工单号
     */
    @DynamicExcelProperty
    private String workOrderNumber;

    /**
     * 物料编码
     */
    @DynamicExcelProperty
    private String materialCode;

    /**
     * 物料名称
     */
    @DynamicExcelProperty
    private String materialName;

    /**
     * 物料规格
     */
    @DynamicExcelProperty
    private String materialStandard;

    /**
     * 关联生产订单
     */
    @DynamicExcelProperty
    private String productOrderNumber;

    /**
     * 关联销售订单
     */
    @DynamicExcelProperty
    private String saleOrderNumber;

    /**
     * 工作中心
     */
    @DynamicExcelProperty
    private String workCenterName;

    /**
     * 关联资源
     */
    @DynamicExcelProperty
    private String relevanceResourceName;

    /**
     * 工厂型号
     */
    @DynamicExcelProperty
    private String factoryModel;

    /**
     * 不良记录扩展字段1
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String extendFieldOne;

    /**
     * 不良记录扩展字段2
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String extendFieldTwo;

    /**
     * 不良记录扩展字段3
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String extendFieldThree;

    /**
     * 不良记录扩展字段4
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String extendFieldFour;

    /**
     * 不良记录扩展字段5
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String extendFieldFive;
}
