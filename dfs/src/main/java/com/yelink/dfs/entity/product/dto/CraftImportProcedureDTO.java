package com.yelink.dfs.entity.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description:
 * @author: shuang
 * @time: 2022/7/26
 */


@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftImportProcedureDTO {
    /**
     * 工序名称
     */
    private String procedureName;
    /**
     * 工序别名
     */
    private String procedureAlias;
    /**
     * 产线类型名称
     */
    private String lineModelName;
    /**
     * 工位类型名称
     */
    private String facModelName;

    private String workCentNames;

    /**
     * 是否为委外工序
     */
    private String isOutsourcingStr;
    /**
     * 委外供应商名称
     */
    private String outsourcingSupplierNames;
}
