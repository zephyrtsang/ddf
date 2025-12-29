package com.yelink.dfs.service.excel.excel;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;


/**
 * 设备 指标导入
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class MaterialTypeImportDTO extends BaseExcelImportDTO {

    /**
     * 物料类型编码
     */
    @ExcelProperty("物料类型编码")
    private String code;

    /**
     * 物料类型名称
     */
    @ExcelProperty("物料类型名称")
    private String name;

    /**
     * 物料类型描述
     */
    @ExcelProperty("物料类型描述")
    private String des;

    /**
     * 是否启用默认工艺
     * WhetherEnum
     * enable: true,false 字符
     */
    @ExcelProperty("是否启用默认工艺")
    private String isDefaultCraft;
    @ExcelIgnore
    private Boolean enable;

    /**
     * 默认工艺模板: 按逗号分隔  (系统存在的工艺模板编码)
     * value: craftIds-按逗号分隔
     */
    @ExcelProperty("默认工艺模板")
    private String defaultCraftTemplate;
    @ExcelIgnore
    private String value;

    /**
     * 是否是工装品
     * isProcessAssembly - WhetherEnum
     */
    @ExcelProperty("是否是工装品")
    private String isProcessAssemblyStr;
    @ExcelIgnore
    private Boolean isProcessAssembly;


    /**
     * 质量等级
     */
    @ExcelProperty("质量等级")
    private String qualityLevel;

    /**
     * 默认单位 (系统存在的物料单位名称)
     */
    @ExcelProperty("默认单位")
    private String url;


}
