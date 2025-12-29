package com.yelink.dfs.entity.product.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Date;

/**
 * @author zhuangweiqin
 */
@Data
@SuperBuilder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SimpleCraftExportV2DTO {

    /**
     * 工艺名称
     */
    @ExcelProperty("工艺名称")
    private String name;

    /**
     * 工艺编号
     */
    @ExcelProperty("工艺编号")
    private String originCode;

    /**
     * 工艺版本号
     */
    @ExcelProperty("工艺版本号")
    private String craftVersion;

    /**
     * 工艺描述
     */
    @ExcelProperty("工艺描述")
    private String craftDesc;

    @ExcelProperty("状态")
    private String stateName;

    @ExcelProperty("生产状态")
    private String productionStateName;

    @ExcelProperty("工艺类型")
    private String typeName;

    @ExcelProperty("编制人")
    private String editorName;

    @ExcelProperty("创建人")
    private String createByNickname;


    @ExcelProperty("更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @ExcelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;


    @ExcelProperty("物料编号")
    private String materialCode;

    @ExcelProperty("物料名称")
    private String materialName;

    @ExcelProperty(value = "图号")
    private String materialDrawingNumber;

    @ExcelProperty(value = "物料规格")
    private String materialStandard;

    @ExcelProperty(value = "材质")
    private String materialRawMaterial;







}
