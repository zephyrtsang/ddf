package com.yelink.dfs.open.v2.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderQuerySqlDTO {

    /**
     * 生产工单主表sql
     */
    private String workOrderSql;

    /**
     * 关联的生产基本单元表sql
     */
    private String workOrderBasicUnitRelationSql;

    /**
     * 关联的工艺工序表sql
     */
    private String workOrderProcedureRelationSql;

    /**
     * 关联的物料表sql
     */
    private String materialSql;

    /**
     * 字段排序sql
     */
    private String orderBySql;
}
