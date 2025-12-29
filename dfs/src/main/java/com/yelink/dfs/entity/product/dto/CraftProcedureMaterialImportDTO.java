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
public class CraftProcedureMaterialImportDTO {
    /**
     * 工艺编号
     */
    private String craftCode;

    /**
     * 工序名称
     */
    private String procedureName;

    /**
     * 物料编号
     */
    private String materialCode;

    /**
     * 物料名称
     */
    private Double num;

}
