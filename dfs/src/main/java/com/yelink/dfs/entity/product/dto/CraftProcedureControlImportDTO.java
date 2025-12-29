package com.yelink.dfs.entity.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author xiong
 * 工艺工序物料导入对象
 * @Date 2022/5/10 12:19
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureControlImportDTO {
    /**
     * 工艺编号
     */
    private String craftCode;
    /**
     * 工序名称
     */
    private String procedureName;
    /**
     * 生产提前量
     */
    private Double increaseProductionVolume;

    /**
     * 跳站检查
     */
    private String jumpStationCheck;

    /**
     * 重做检查
     */
    private String reformCheck;


    /**
     * 物料检查
     */
    private String materialCheck;

    /**
     * 投产检查
     */
    private String productionCheck;

    /**
     * 工艺工序检查
     */
    private String craftProcedureCheck;

    /**
     * 换算系数
     */
    private Double conversionFactor;

}
