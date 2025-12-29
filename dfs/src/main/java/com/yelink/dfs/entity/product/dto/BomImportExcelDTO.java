package com.yelink.dfs.entity.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author zm   BOM导出模板接收对象
 * @Date 2023/3/2 14:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomImportExcelDTO {


    /**
     * bom编号
     */
    @ExcelProperty(value = "BOM编号*")
    private String originNum;

    @ExcelIgnore
    private String bomNum;

    /**
     * 物料编码*
     */
    @ExcelProperty(value = "物料编码*")
    private String materialCode;

    /**
     * BOM物料特征参数
     */
    @ExcelProperty(value = "BOM物料特征参数特征值")
    private String valueNames;

    /**
     * 物料编码特征参数
     */
    @ExcelIgnore
    private String valueIds;


    @ExcelIgnore
    private Integer skuId;

    /**
     * BOM版本*
     */
    @ExcelProperty(value = "BOM版本*")
    private String version;

    /**
     * updateTime
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "updateTime")
    private Date updateTime;

    /**
     * 工艺
     */
    @ExcelProperty(value = "工艺编码(版本号)")
    private String craftCode;

    /**
     *编制人姓名
     */
    @ExcelProperty(value = "编制人姓名")
    private String editorName;

    /**
     *编制人
     */
    @ExcelIgnore
    private String editor;

    /**
     * 审批人姓名
     */
    @ExcelProperty(value = "审批人姓名")
    private String approverName;

    /**
     * 审批人
     */
    @ExcelIgnore
    private String approver;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String bomDescribe;
    /**
     * 状态
     */
    @ExcelIgnore
    private Integer state;

    /**
     * 状态名称
     */
    @ExcelProperty(value = "状态*")
    private String stateName;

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


    @ExcelIgnore
    private List<BomMaterialImportDTO> sonMaterialList;


    /**
     * 子物料编码*
     */
    @ExcelIgnore
    private String code;

    /**
     * 子物料特征参数
     */
    @ExcelIgnore
    private String childSkuName;

    /**
     * 子物料特征参数
     */
    @ExcelIgnore
    private Integer childSkuId;

    /**
     * 子物料BOM子项类型
     */
    @ExcelIgnore
    private String bomTypeName;

    /**
     * 子物料BOM子项类型*
     */
    @ExcelIgnore
    private String bomType;

    /**
     * 子物料用量：分子
     */
    @ExcelIgnore
    private String num;

    /**
     * 子物料用量：分母
     */
    @ExcelIgnore
    private Double number;

    /**
     * 子物料固定损耗
     */
    @ExcelIgnore
    private Double fixedDamage;

    /**
     * 子物料损耗率
     */
    @ExcelIgnore
    private Double lossRate;

    /**
     * 替代方案编码
     */
    @ExcelIgnore
    private String replaceMaterialCodes;

    /**
     * 替代方案编码id
     *
     */
    @ExcelIgnore
    private String replaceMaterialIds;

    /**
     * BOM物料特征参数
     */
    @ExcelProperty(value = "BOM物料特征参数")
    private String auxiliaryAttrValues;

    /**
     * 子物料行备注
     */
    @ExcelIgnore
    private  String remark;

    @ExcelProperty(value = "子物料行校验结果")
    private String importResult1;

    /**
     * 子物料拓展字段
     */
    @ExcelProperty(value = "子物料拓展字段")
    private  String extendOne;
}
