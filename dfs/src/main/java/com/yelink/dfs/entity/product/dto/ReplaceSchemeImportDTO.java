package com.yelink.dfs.entity.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.vo.ReplaceSchemeRelateBomVO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @description: 替代方案导入数据模板
 * @author: shuang
 * @time: 2022/12/14
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReplaceSchemeImportDTO {

    @ExcelProperty("替代方案编号*")
    private String schemeCode;
    @ExcelIgnore
    private Integer replaceSchemeId;

    @ExcelProperty("替代方案名称*")
    private String schemeName;

    @ExcelIgnore
    private String replaceStrategy;
    /**
     *（混用替代-mixedReplace  整批替代-batchReplace 手工替代-manualReplace  整批+混用替代：mixedAndBatchReplace）
     */
    @ExcelProperty("方案策略*")
    private String replaceStrategyName;

    @ExcelProperty("主物料编码*")
    private String mainMaterialCode;

    @ExcelIgnore
    private Integer state;

    @ExcelProperty("状态*")
    private String stateName;

    @ExcelProperty("主物料用量:分子*")
    private Double mainMolecule;

    @ExcelProperty("主物料用量:分母*")
    private Double mainDenominator;

    @ExcelIgnore
    private String approver;
    @ExcelProperty("审批人*")
    private String approverName;

    @ExcelProperty("替代物料优先级*")
    private Integer priority;

    @ExcelProperty("替代物料编码*")
    private String replaceMaterialCode;
    @ExcelIgnore
    private Boolean existReplaceMaterialCode = false;

    @ExcelProperty("替代物料用量:分子*")
    private Double replaceMolecule;

    @ExcelProperty("替代物料用量:分母*")
    private Double replaceDenominator;

    @ExcelProperty("备注")
    private String remark;

    @ExcelProperty("BOM编号")
    private String bomNums;

    @ExcelProperty("BOM子物料拓展字段")
    private String extendOne;

    @ExcelIgnore
    private List<ReplaceSchemeRelateBomVO> replaceSchemeRelateBomVOS;

    /**
     * 覆盖/增加; 默认增加;
     */
    @ExcelProperty("关联BOM更新方式")
    private String relateBomUpdateMethod;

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
