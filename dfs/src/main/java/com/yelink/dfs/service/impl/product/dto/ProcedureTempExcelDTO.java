package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureTempExcelDTO {

    /**
     * 工序编号
     */
    @ExcelProperty(value = "工序编号")
    private String procedureCode;

    /**
     * 工序名称
     */
    @ExcelProperty(value = "工序名称*")
    private String procedureName;

    /**
     * 工序别名
     */
    @ExcelProperty(value = "工序别名")
    private String alias;


    /**
     * 生产基本单元
     */
    @ExcelProperty(value = "生产基本单元*")
    private String  productionBasicUnit;


    /**
     * 制造单元类型
     */
    @ExcelIgnore
    private Integer lineModelId;

    /**
     * 制造单元类型名称
     */
    @ExcelProperty(value = "制造单元类型名称")
    private String lineModelName;

    /**
     * 工位类型名称
     */
    @ExcelIgnore
    private List<Integer> facModelIds;

    /**
     * 工位类型名称
     */
    @ExcelProperty(value = "工位类型名称")
    private String facModelName;

    /**
     * 工作中心
     */
    @ExcelProperty(value = "工作中心")
    private String workCenterName;
    /**
     * 工作中心
     */
    @ExcelIgnore
    private String workCenterIds;

    /**
     * 审批人
     */
    @ExcelProperty(value = "审批人")
    private String approverName;
    /**
     * 审批人
     */
    @ExcelIgnore
    private String approver;

    /**
     * 审批状态
     */
    @ExcelIgnore
    private Integer approvalState;

    /**
     * 是否委外, 0：否、1：完全、2：部分
     */
    @ExcelProperty(value = "是否委外")
    private String isOutsourcingStr;
    @ExcelIgnore
    private Integer isOutsourcing;

    /**
     * 委外供应商
     */
    @ExcelProperty(value = "委外供应商")
    private String outsourcingSupplierName;

    /**
     * 委外供应商编号
     */
    @ExcelIgnore
    private String outsourcingSupplierCode;

    /**
     * 是否检验工序
     */
    @ExcelProperty(value = "是否检验工序")
    private String isInspectionStr;
    @ExcelIgnore
    private Boolean isInspection;

    /**
     * 是否质检工序
     */
    @ExcelProperty(value = "是否质检工序")
    private String isQualityInspectionStr;
    @ExcelIgnore
    private Boolean isQualityInspection;

    /**
     * 是否维修工序
     */
    @ExcelProperty(value = "是否维修工序")
    private String isMaintainStr;
    @ExcelIgnore
    private Boolean isMaintain;

    /**
     * 是否生效
     */
    @ExcelProperty(value = "是否生效")
    private String isEffectStr;
    @ExcelIgnore
    private Boolean isEffect;

    @ExcelProperty(value = "质检方案名称")
    private String defectSchemeName;
    @ExcelIgnore
    private Integer defectSchemeId;

    @ExcelProperty(value = "维修方案名称")
    private String maintainSchemeName;
    @ExcelIgnore
    private Integer maintainSchemeId;

    @ExcelProperty(value = "状态")
    private String stateName;
    @ExcelIgnore
    private Integer state;

    @ExcelProperty(value = "工序备注")
    private String remark;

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
