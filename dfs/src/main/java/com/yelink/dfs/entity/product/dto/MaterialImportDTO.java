package com.yelink.dfs.entity.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.MaterialAuxiliaryAttrEntity;
import com.yelink.dfscommon.utils.converter.DateConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author xiong
 * @Date 2022/3/2 14:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialImportDTO {


    @ExcelProperty(value = "物料编码*")
    private String code;

    @ExcelProperty(value = "物料名称*")
    private String name;


    @ExcelProperty(value = "英文名称")
    private String englishName;


    /**
     * 状态名称
     */
    @ExcelProperty(value = "状态*")
    private String stateName;
    /**
     * 状态
     */
    @ExcelIgnore
    private Integer state;
    /**
     * 分类名称
     */
    @ExcelProperty(value = "物料分类*")
    private String sortName;
    /**
     * 分类
     */
    @ExcelIgnore
    private String sort;
    /**
     * 物料类型
     */
    @ExcelIgnore
    private Integer type;
    @ExcelIgnore
    private String typeCode;
    /**
     * 物料类型名称
     */
    @ExcelProperty(value = "物料类型*")
    private String typeName;

    @ExcelProperty(value = "物料规格")
    private String standard;
    /**
     * 单位
     */
    @ExcelProperty(value = "单位*")
    private String comp;
    /**
     * 版本
     */
    @ExcelProperty(value = "版本")
    private String version;

    /**
     * 是/否
     */
    @ExcelProperty(value = "是否为双单位*")
    private String isDoubleUnitName;
    @ExcelIgnore
    private Boolean isDoubleUnit;

    @ExcelProperty(value = "计量系数")
    private Double scaleFactor;

    @ExcelProperty(value = "计量单位")
    private String unit;

    @ExcelProperty(value = "物料等级")
    private String level;

    /**
     * 是/否
     */
    @ExcelProperty(value = "批次管理*")
    private String isBatchMagName;
    @ExcelIgnore
    private Boolean isBatchMag;

    /**
     * 是/否
     */
    @ExcelProperty(value = "是否辅料")
    private String isAuxiliaryMaterialName;
    /**
     * 是否为辅料 0-false 1-true
     */
    @ExcelIgnore
    private Boolean isAuxiliaryMaterial = false;

    ///**
    // * 是/否
    // */
    //@ExcelProperty(value = "是否按流水码管理*")
    //private String isSupportCodeManageName;
    ///**
    // * 是否支持生产流水码管理(1-是 0-否)
    // */
    //@ExcelIgnore
    //private Boolean isSupportCodeManage;

    /**
     * 物料单价
     */
    @ExcelProperty(value = "单价")
    private Double materialPrice;
    /**
     * 物料图号
     */
    @ExcelProperty(value = "图号")
    private String drawingNumber;
    /**
     * 材质
     */
    @ExcelProperty(value = "材质")
    private String rawMaterial;
    /**
     * 损耗率
     */
    @ExcelProperty(value = "损耗率")
    private Double loseRate;

    /**
     * 工厂型号
     */
    @ExcelProperty(value = "工厂型号")
    private String factoryModel;
    /**
     * 物料备注
     */
    @ExcelProperty(value = "备注")
    private String remark;
    /**
     * 更改时间
     */
    @ExcelProperty(value = "更新时间", converter = DateConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    /**
     * 损耗率
     */
    @ExcelProperty(value = "最小生产批量")
    private Double minimumProductionLot;

    /**
     * 是否开启审批功能
     */
    @ExcelIgnore
    private Boolean isApproval;

    /**
     * 编制人
     */
    @ExcelProperty(value = "编制人")
    private String editor;

    /**
     * 编制人中文名
     */
    @ExcelIgnore
    private String editorName;

    /**
     * 扩展字段1
     */
    @ExcelProperty(value = "扩展字段1")
    private String customFieldOne;
    /**
     * 扩展字段2
     */
    @ExcelProperty(value = "扩展字段2")
    private String customFieldTwo;
    /**
     * 扩展字段3
     */
    @ExcelProperty(value = "扩展字段3")
    private String customFieldThree;
    /**
     * 扩展字段4
     */
    @ExcelProperty(value = "扩展字段4")
    private String customFieldFour;
    /**
     * 扩展字段5
     */
    @ExcelProperty(value = "扩展字段5")
    private String customFieldFive;
    /**
     * 扩展字段6
     */
    @ExcelProperty(value = "扩展字段6")
    private String customFieldSix;
    /**
     * 扩展字段7
     */
    @ExcelProperty(value = "扩展字段7")
    private String customFieldSeven;
    /**
     * 扩展字段8
     */
    @ExcelProperty(value = "扩展字段8")
    private String customFieldEight;
    /**
     * 扩展字段9
     */
    @ExcelProperty(value = "扩展字段9")
    private String customFieldNine;
    /**
     * 扩展字段10
     */
    @ExcelProperty(value = "扩展字段10")
    private String customFieldTen;
    /**
     * 扩展字段11
     */
    @ExcelProperty(value = "扩展字段11")
    private String customFieldEleven;

    /**
     * 质量等级
     */
    @ExcelProperty(value = "质量等级")
    private String qualityLevel;

    /**
     * 特征参数
     */
    @ExcelProperty(value = "特征参数")
    private String materialAuxiliary;

    /**
     * 理论寿命
     */
    @ExcelProperty("理论寿命")
    private Double theoryLife;

    /**
     * 寿命单位
     */
    @ExcelProperty("寿命单位")
    private String lifeUnit;

    /**
     * 寿命通知上限
     */
    @ExcelProperty("寿命通知上限")
    private Double lifeNoticeUp;

    /**
     * 是否启用保质期
     */
    @ExcelProperty("是否启用保质期")
    private String isEnableShelfLifeName;

    /**
     * 是否启用保质期
     */
    @ExcelIgnore
    private Boolean isEnableShelfLife;

    /**
     * 保质期
     */
    @ExcelProperty("保质期")
    private Double shelfLifeTime;

    /**
     * 保质期单位
     */
    @ExcelProperty("保质期单位")
    private String shelfLifeUnitName;

    /**
     * 保质期单位
     */
    @ExcelIgnore
    private String shelfLifeUnit;

    /**
     * 储藏条件
     */
    @ExcelProperty("储藏条件")
    private String storageConditions;

    /**
     * 计量系数分子
     */
    @ExcelProperty("计量系数分子")
    private Double unitNumerator;

    /**
     * 计量系数分母
     */
    @ExcelProperty("计量系数分母")
    private Double unitDenominator;

    /**
     * 特征参数列表
     */
    @ExcelIgnore
    private List<MaterialAuxiliaryAttrEntity> materialAuxiliaryAttrEntityList;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 是否启用序列号管理
     */
    @ExcelProperty(value = "序列号管理")
    private String isSupportSerialName;
    /**
     * 是否启用序列号管理 0-false 1-true
     */
    @ExcelIgnore
    private Boolean isSupportSerial = false;

    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty(value = "导入结果")
    private String importResult;
}
