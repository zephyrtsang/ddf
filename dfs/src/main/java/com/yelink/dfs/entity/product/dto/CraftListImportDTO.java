package com.yelink.dfs.entity.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @description: 工艺列表导入数据传输对象
 * @author: shuang
 * @time: 2022/7/26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftListImportDTO {
    /**
     * 工艺编号
     */
    private String craftCode;

    /**
     * 工艺名称
     */
    private String craftName;

    /**
     * 工艺描述
     */
    private String craftDes;

    /**
     * 类型名称
     */
    private String typeName;

    /**
     * 物料id
     */
    private Integer materialId;



    /**
     * 物料编号
     */
    private String materialCode;

    /**
     * 物料名称
     */
    private String materialName;


    /**
     * 版本
     */
    private String version;


    /**
     * 状态
     */
    private Integer state;


    /**
     * 状态名称
     */
    private String stateName;


    /**
     * 工序 制造单元列表
     */
    public List<CraftImportProcedureDTO> craftImportProcedureDTOS;

    /**
     * 是否允许导入
     */
    private Boolean canImport;

}
