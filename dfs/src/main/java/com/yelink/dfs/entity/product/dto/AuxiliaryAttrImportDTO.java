package com.yelink.dfs.entity.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @description: 特征参数导入数据模板
 * @author: shuang
 * @time: 2022/12/14
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuxiliaryAttrImportDTO {

    @ExcelIgnore
    private Integer state;

    @ExcelProperty("状态")
    private String stateName;

    @ExcelProperty("特征参数编码*")
    private String auxiliaryAttrCode;

    @ExcelProperty("特征参数名称*")
    private String auxiliaryAttrName;

    @ExcelIgnore
    private String approver;
    @ExcelProperty("审批人姓名")
    private String approverName;

    @ExcelProperty("备注")
    private String remark;

    @ExcelProperty("特征值编码")
    private String valueCode;

    @ExcelProperty("特征值名称*")
    private String valueName;

    @ExcelIgnore
    private Integer valueState;

    @ExcelProperty("特征值状态")
    private String valueStateName;

    @ExcelProperty("特征值备注")
    private String valueRemark;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty("导入结果")
    private String importResult;
}
