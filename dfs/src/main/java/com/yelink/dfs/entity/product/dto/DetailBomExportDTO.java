package com.yelink.dfs.entity.product.dto;

import com.asyncexcel.core.annotation.DynamicExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.Constants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-04-06 19:38
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DetailBomExportDTO {

    @DynamicExcelProperty
    private String originNum;

    @DynamicExcelProperty
    private String version;

    @DynamicExcelProperty(fieldCode = "stateName")
    private String stateName;

    @DynamicExcelProperty(fieldCode = "productionStateName")
    private String productionStateName;

    /**
     * 物料编码
     */
    @DynamicExcelProperty(fieldCode = "code")
    private String materialCode;

    @DynamicExcelProperty(fieldCode = "auxiliaryAttr")
    private String auxiliaryAttrValues;

    @DynamicExcelProperty(fieldCode = "name")
    private String materialName;

    @DynamicExcelProperty(fieldCode = "createByNickname")
    private String createByNickname;

    @DynamicExcelProperty(fieldCode = "updateByNickname")
    private String updateByNickname;

    @DynamicExcelProperty(fieldCode = "editorName")
    private String editorName;

    @DynamicExcelProperty
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @DynamicExcelProperty
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @DynamicExcelProperty
    private String craftCode;

    @DynamicExcelProperty
    private String craftVersion;

    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD, fieldCode = "drawingNumber")
    private String materialDrawingNumber;

    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD, fieldCode = "standard")
    private String materialStandard;

    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD, fieldCode = "rawMaterial")
    private String materialRawMaterial;

    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD, fieldCode = "code")
    private String subMaterialCode;

    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD, fieldCode = "auxiliaryAttr")
    private String subAuxiliaryAttrValues;

    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD, fieldCode = "name")
    private String subMaterialName;

    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD, fieldCode = "typeName")
    private String subBomTypeName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD, fieldCode = "num")
    private BigDecimal subBomNumerator;

    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD, fieldCode = "number")
    private BigDecimal subBomDenominator;

    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD, fieldCode = "fixedDamage")
    private Double subFixedDamage;

    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD, fieldCode = "loseRate")
    private Double subLossRate;

    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_FIELD, fieldCode = "materialInfoRowRemark")
    private String subRemark;

    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD, fieldCode = "drawingNumber")
    private String subMaterialDrawingNumber;
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD, fieldCode = "standard")
    private String subMaterialStandard;
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD, fieldCode = "level")
    private String subMaterialLevel;

    /**
     * 物料实体类扩展字段1
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldOne;
    /**
     * 物料实体类扩展字段2
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldTwo;
    /**
     * 物料实体类扩展字段3
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldThree;
    /**
     * 物料实体类扩展字段4
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldFour;
    /**
     * 物料实体类扩展字段5
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldFive;
    /**
     * 物料实体类扩展字段6
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldSix;
    /**
     * 物料实体类扩展字段7
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldSeven;
    /**
     * 物料实体类扩展字段8
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldEight;
    /**
     * 物料实体类扩展字段9
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldNine;
    /**
     * 物料实体类扩展字段10
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldTen;
    /**
     * 物料实体类扩展字段11
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_EXTEND_FIELD)
    private String customFieldEleven;

    @DynamicExcelProperty(defaultValue = "替代方案编码")
    private String schemeCode;

    @DynamicExcelProperty(defaultValue = "替代方案名称")
    private String schemeName;

    @DynamicExcelProperty(defaultValue = "被替代物料编码")
    private String mainMaterialCode;

    @DynamicExcelProperty(defaultValue = "被替代物料名称")
    private String mainMaterialName;

    @DynamicExcelProperty(defaultValue = "替代物料编码")
    private String replaceMaterialCode;

    @DynamicExcelProperty(defaultValue = "替代物料名称")
    private String replaceMaterialName;

    @DynamicExcelProperty(defaultValue = "替代分子")
    private Double replaceMolecule;

    @DynamicExcelProperty(defaultValue = "替代分母")
    private Double replaceDenominator;

    /**
     * BOM扩展字段
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD, fieldCode = "bomExtendOne")
    private String bomExtendOneName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD, fieldCode = "bomExtendTwo")
    private String bomExtendTwoName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD, fieldCode = "bomExtendThree")
    private String bomExtendThreeName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD, fieldCode = "bomExtendFour")
    private String bomExtendFourName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD, fieldCode = "bomExtendFive")
    private String bomExtendFiveName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD, fieldCode = "bomExtendSix")
    private String bomExtendSixName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD, fieldCode = "bomExtendSeven")
    private String bomExtendSevenName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD, fieldCode = "bomExtendEight")
    private String bomExtendEightName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD, fieldCode = "bomExtendNine")
    private String bomExtendNineName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_EXTEND_FIELD, fieldCode = "bomExtendTen")
    private String bomExtendTenName;

    /**
     * 物料行扩展字段
     */
    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD, fieldCode = "bomMaterialExtendOne")
    private String bomMaterialExtendOneName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD, fieldCode = "bomMaterialExtendTwo")
    private String bomMaterialExtendTwoName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD, fieldCode = "bomMaterialExtendThree")
    private String bomMaterialExtendThreeName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD, fieldCode = "bomMaterialExtendFour")
    private String bomMaterialExtendFourName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD, fieldCode = "bomMaterialExtendFive")
    private String bomMaterialExtendFiveName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD, fieldCode = "bomMaterialExtendSix")
    private String bomMaterialExtendSixName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD, fieldCode = "bomMaterialExtendSeven")
    private String bomMaterialExtendSevenName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD, fieldCode = "bomMaterialExtendEight")
    private String bomMaterialExtendEightName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD, fieldCode = "bomMaterialExtendNine")
    private String bomMaterialExtendNineName;

    @DynamicExcelProperty(moduleCode = Constants.BASE_MATERIAL_LINE_EXTEND_FIELD, fieldCode = "bomMaterialExtendTen")
    private String bomMaterialExtendTenName;


}
