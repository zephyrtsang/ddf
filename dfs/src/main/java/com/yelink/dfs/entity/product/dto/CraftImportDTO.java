package com.yelink.dfs.entity.product.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 工艺导入转换类
 * @date 2022/4/19 14:32
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftImportDTO {


    /**
     * 工艺编号
     */
    private String craftCode;

    /**
     * 工艺名称
     */
    private String craftName;

    /**
     * 类型
     */
    private String type;

    /**
     * 物料编号
     */
    private String materialCode;

    /**
     * 物料名称
     */
    private String materialName;

    /**
     * 工序序号
     */
    private String serialNumber;

    /**
     * 工序编号
     */
    private String procedureCode;

    /**
     * 工序名称
     */
    private String procedureName;

    /**
     * 产线类型名称
     */
    private String lineModelName;

    /**
     * 工位类型名称
     */
    private String facModelName;

    /**
     * 描述
     */
    private String describe;

    /**
     * 版本
     */
    private String version;

    /**
     * 状态名称
     */
    private String stateName;

    /**
     * 物料id
     */
    private Integer materialId;

    /**
     * 工序id
     */
    private Integer procedureId;

    /**
     * 工位类型id
     */
    private Integer lineModelId;

    /**
     * 工位类型id
     */
    private Integer facModelId;

    /**
     * 状态
     */
    private Integer state;

    /**
     * 表名
     */
    private String sheetName;

    /**
     * 行号
     */
    private Integer rowIndex;

    /**
     * 原因
     */
    private String reason;

    /**
     * 是否为委外工序
     */
    private String isOutsourcing;

    /**
     * 委外供应商名称
     */
    private String outsourcingSupplierName;

    /**
     * 委外供应商编号
     */
    private String outsourcingSupplierCode;


}
