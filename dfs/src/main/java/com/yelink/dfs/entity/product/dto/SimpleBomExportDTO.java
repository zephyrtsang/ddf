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
public class SimpleBomExportDTO {

    /**
     * bom编号
     */
    @DynamicExcelProperty
    private String originNum;

    /**
     * BOM版本
     */
    @DynamicExcelProperty
    private String version;

    /**
     * bom状态（1-创建 2-生效 3-停用 4-废弃）
     */
    @DynamicExcelProperty(fieldCode = "stateName")
    private String stateName;

    @DynamicExcelProperty(fieldCode = "productionStateName")
    private String productionStateName;

    /**
     * sku名称
     */
    @DynamicExcelProperty(fieldCode = "auxiliaryAttr")
    private String skuName;

    /**
     * 物料编码
     */
    @DynamicExcelProperty(fieldCode = "code")
    private String materialCode;

    /**
     * 物料名称
     */
    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD, fieldCode = "name")
    private String materialName;

    /**
     * 创建人中文名
     */
    @DynamicExcelProperty(fieldCode = "createByNickname")
    private String createByNickname;

    /**
     * 更新人中文名
     */
    @DynamicExcelProperty(fieldCode = "updateByNickname")
    private String updateByNickname;

    /**
     * 编制人中文名
     */
    @DynamicExcelProperty(fieldCode = "editorName")
    private String editorName;

    /**
     * 创建时间
     */
    @DynamicExcelProperty
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @DynamicExcelProperty
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 工艺编号
     */
    @DynamicExcelProperty
    private String craftCode;

    /**
     * 工艺版本号
     */
    @DynamicExcelProperty
    private String craftVersion;

    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD, fieldCode = "drawingNumber")
    private String materialDrawingNumber;

    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD, fieldCode = "standard")
    private String materialStandard;

    @DynamicExcelProperty(moduleCode = Constants.MATERIAL_BASE_FIELD, fieldCode = "rawMaterial")
    private String materialRawMaterial;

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

}
