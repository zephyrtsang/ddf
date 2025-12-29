package com.yelink.dfs.entity.model.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @description: 工位信息数据导入
 * @author: shuang
 * @time: 2022/10/25
 */
@Data
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
public class FacilitiesImportDTO {


    /**
     * 工位名称
     * 26个英文字母或者下划线，点或者中隔线隔开，不能重复
     */
    @ExcelProperty("工位名称*")
    private String fname;
    @ExcelIgnore
    private Integer fid;

    /**
     * 必须是系统里面已有的制造单元名称
     */
    @ExcelProperty("选择制造单元*")
    private String productName;

    @ExcelIgnore
    private Integer productionLineId;
    /**
     * 必须校验是这个制造单元对应的产线类型下的工位类型名称
     */
    @ExcelProperty("工位类型*")
    private String modelName;
    @ExcelIgnore
    private String modelCode;
    @ExcelIgnore
    private String modelId;

    /**
     * 必须是系统已存在的用户名称
     *
     */
    @ExcelProperty("选择负责人*")
    private String magNickname;
    @ExcelIgnore
    private String magPhone;
    @ExcelIgnore
    private String magName;

    /**
     * 必须是系统已存在的用户名称，允许存在多个用户名称，用英文逗号隔开区分）
     */
    @ExcelProperty("选择员工*")
    private String employeeNames;

    @ExcelIgnore
    private List<String> employeeName;

    @ExcelProperty("控制校验级别")
    private String networkStatusName;
    @ExcelIgnore
    private Integer networkStatus;

    @ExcelProperty("是否阻止不合格品过站")
    private String codeStateCheckName;
    @ExcelIgnore
    private Boolean codeStateCheck;

    @ExcelProperty("是否采集产量")
    private String isCheckName;
    @ExcelIgnore
    private Integer isCheck;

    /**
     * 受 是否采集产量 影响
     */
    @ExcelProperty("是否为主计数工位")
    private String isMainName;
    @ExcelIgnore
    private Boolean isMain;

    @ExcelProperty("是否支持同时采集多个工单")
    private String isCalConcurrentlyName;
    @ExcelIgnore
    private Boolean isCalConcurrently;

    @ExcelProperty("是否计算产线投入量")
    private String isInputName;
    @ExcelIgnore
    private Boolean isInput;

    // 原来的设计： 表字段 质检有isDefective, 但维修没有。不知为啥

    @ExcelProperty("质检方案名称")
    private String defectSchemeName;
    @ExcelIgnore
    private Integer defectSchemeId;
    @ExcelIgnore
    private Boolean isDefective;

    @ExcelProperty("维修方案名称")
    private String maintainSchemeName;
    @ExcelIgnore
    private Integer maintainSchemeId;
    @ExcelIgnore
    private Boolean isMaintain;

    @ExcelProperty("位置")
    private String place;

    @ExcelProperty("备注")
    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty("更新时间")
    private Date updateTime;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ExcelProperty("导入结果")
    private String importResult;

    @ExcelIgnore
    private Boolean verifyPass;


}
