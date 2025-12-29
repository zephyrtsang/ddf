package com.yelink.dfs.entity.order.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @description: 替代方案导入数据模板
 * @author: shuang
 * @time: 2022/12/14
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderMaterialListImportDTO {

    @ExcelIgnore
    private Integer state;

    @ExcelProperty("状态")
    private String stateName;

    @ExcelProperty("生产工单用料清单编号*")
    private String materialListCode;

    /**
     * 关联单据类型
     */
    @ExcelIgnore
    private String relateType;

    @ExcelProperty("关联单据编号*")
    private String relateNumber;

    /**
     * 关联单据物料编码
     */
    @ExcelIgnore
    private String relateMaterialCode;

    /**
     * 关联单据数量
     */
    @ExcelIgnore
    private Double relateQuantity;

    /**
     * 关联单据特征参数skuId
     */
    @ExcelIgnore
    private Integer relateSkuId;

    @ExcelIgnore
    private String approver;
    @ExcelProperty("审批人姓名")
    private String approverName;

    @ExcelProperty("备注")
    private String remark;

    @ExcelProperty("物料编码*")
    private String materialCode;

    @ExcelProperty("计划用量*")
    private Double planQuantity;

    @ExcelIgnore
    private Integer subType;

    @ExcelProperty("单据类型")
    private String orderTypeName;
    @ExcelIgnore
    private String orderType;
    @ExcelIgnore
    private String businessType;

    @ExcelProperty("子项类型*")
    private String subTypeName;

    @ExcelProperty("替换数量")
    private Double replaceQuantity;

    /**
     * 物料特征参数
     */
    @ExcelProperty(value = "物料特征参数")
    private String auxiliaryAttrValues;
    @ExcelIgnore
    private Integer skuId;

    @ExcelProperty("计划生产数量*")
    private Double materialListPlanQuantity;

    @ExcelProperty("普通件物料编码")
    private String mainMaterialCode;

    /**
     * 业务单元编码
     */
    @ExcelProperty("业务单元编码")
    private String businessUnitCode;
    /**
     * 业务单元名称
     */
    @ExcelIgnore
    private String businessUnitName;

    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty("导入结果")
    private String importResult;

    /**
     * 生产工单用料清单扩展字段1
     */
    @ExcelProperty(value = "生产工单用料清单扩展字段1")
    private String materialListExtendFieldOne;
    /**
     * 生产工单用料清单扩展字段2
     */
    @ExcelProperty(value = "生产工单用料清单扩展字段2")
    private String materialListExtendFieldTwo;
    /**
     * 生产工单用料清单扩展字段3
     */
    @ExcelProperty(value = "生产工单用料清单扩展字段3")
    private String materialListExtendFieldThree;
    /**
     * 生产工单用料清单扩展字段4
     */
    @ExcelProperty(value = "生产工单用料清单扩展字段4")
    private String materialListExtendFieldFour;
    /**
     * 生产工单用料清单扩展字段5
     */
    @ExcelProperty(value = "生产工单用料清单扩展字段5")
    private String materialListExtendFieldFive;

    /**
     * 生产工单用料清单扩展字段6
     */
    @ExcelProperty(value = "生产工单用料清单扩展字段6")
    private String materialListExtendFieldSix;
    /**
     * 生产工单用料清单扩展字段7
     */
    @ExcelProperty(value = "生产工单用料清单扩展字段7")
    private String materialListExtendFieldSeven;
    /**
     * 生产工单用料清单扩展字段8
     */
    @ExcelProperty(value = "生产工单用料清单扩展字段8")
    private String materialListExtendFieldEight;
    /**
     * 生产工单用料清单扩展字段9
     */
    @ExcelProperty(value = "生产工单用料清单扩展字段9")
    private String materialListExtendFieldNine;
    /**
     * 生产工单用料清单扩展字段10
     */
    @ExcelProperty(value = "生产工单用料清单扩展字段10")
    private String materialListExtendFieldTen;

    /**
     * 生产工单用料清单物料扩展字段1
     */
    @ExcelProperty(value = "生产工单用料清单物料扩展字段1")
    private String materialListMaterialExtendFieldOne;
    /**
     * 生产工单用料清单物料扩展字段2
     */
    @ExcelProperty(value = "生产工单用料清单物料扩展字段2")
    private String materialListMaterialExtendFieldTwo;
    /**
     * 生产工单用料清单物料扩展字段3
     */
    @ExcelProperty(value = "生产工单用料清单物料扩展字段3")
    private String materialListMaterialExtendFieldThree;
    /**
     * 生产工单用料清单物料扩展字段4
     */
    @ExcelProperty(value = "生产工单用料清单物料扩展字段4")
    private String materialListMaterialExtendFieldFour;
    /**
     * 生产工单用料清单物料扩展字段5
     */
    @ExcelProperty(value = "生产工单用料清单物料扩展字段5")
    private String materialListMaterialExtendFieldFive;

    /**
     * 生产工单用料清单物料扩展字段6
     */
    @ExcelProperty(value = "生产工单用料清单物料扩展字段6")
    private String materialListMaterialExtendFieldSix;
    /**
     * 生产工单用料清单物料扩展字段7
     */
    @ExcelProperty(value = "生产工单用料清单物料扩展字段7")
    private String materialListMaterialExtendFieldSeven;
    /**
     * 生产工单用料清单物料扩展字段8
     */
    @ExcelProperty(value = "生产工单用料清单物料扩展字段8")
    private String materialListMaterialExtendFieldEight;
    /**
     * 生产工单用料清单物料扩展字段9
     */
    @ExcelProperty(value = "生产工单用料清单物料扩展字段9")
    private String materialListMaterialExtendFieldNine;
    /**
     * 生产工单用料清单物料扩展字段10
     */
    @ExcelProperty(value = "生产工单用料清单物料扩展字段10")
    private String materialListMaterialExtendFieldTen;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
}
