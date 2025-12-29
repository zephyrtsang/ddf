package com.yelink.dfs.entity.defect.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.asyncexcel.core.annotation.DynamicExcelProperty;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.Constants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-10-19 10:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DefectRecordExcelDTO {

    /**
     * 记录号
     */
    @DynamicExcelProperty
    private String serialNumber;

    /**
     * 流水码
     */
    @DynamicExcelProperty
    private String sequenceId;

    /**
     * 不良项目
     */
    @DynamicExcelProperty
    private String abnormalName;

    /**
     * 不良类型
     */
    @DynamicExcelProperty
    private String defectTypeName;

    /**
     * 状态
     */
    @DynamicExcelProperty
    private String stateName;

    /**
     * 工单号
     */
    @DynamicExcelProperty
    private String workOrderNumber;

    /**
     * 订单号，用逗号隔开
     */
    @DynamicExcelProperty
    private String productOrderNumber;

    /**
     * 销售订单号，用逗号隔开
     */
    @DynamicExcelProperty
    private String saleOrderNumber;

    /**
     * 工序
     */
    @DynamicExcelProperty
    private String procedureName;

    /**
     * 工单名称
     */
    @DynamicExcelProperty
    private String workOrderName;

    /**
     * 物料code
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
     * 工厂型号
     */
    @DynamicExcelProperty
    private String factoryModel;


    /**
     * 上报位置
     */
    @DynamicExcelProperty
    private String fname;

    /**
     * 创建人
     */
    @DynamicExcelProperty
    private String createByName;

    /**
     * 创建时间
     */
    @DynamicExcelProperty
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createDate;

    /**
     * 备注说明
     */
    @DynamicExcelProperty
    private String remark;


    /**
     * 关联资源名称
     */
    @DynamicExcelProperty
    private String relevanceResourceName;

    /**
     * 工作中心名称
     */
    @DynamicExcelProperty
    private String workCenterName;

    /**
     * 生产基本单元名称
     */
    @DynamicExcelProperty
    private String productionBaseUnitName;

    /**
     * 维修代号
     */
    @DynamicExcelProperty
    private String maintainCodes;

    /**
     * 维修名称
     */
    @DynamicExcelProperty
    private String maintainNames;

    /**
     * 扩展字段1
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String recordWorkOrderUnqualifiedExtendOne;

    /**
     * 扩展字段2
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String recordWorkOrderUnqualifiedExtendTwo;

    /**
     * 扩展字段3
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String recordWorkOrderUnqualifiedExtendThree;

    /**
     * 扩展字段4
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String recordWorkOrderUnqualifiedExtendFour;

    /**
     * 扩展字段5
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD)
    private String recordWorkOrderUnqualifiedExtendFive;


}
