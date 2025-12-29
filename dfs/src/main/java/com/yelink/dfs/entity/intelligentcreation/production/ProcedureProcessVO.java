package com.yelink.dfs.entity.intelligentcreation.production;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author xiong
 * 生产订单进度--工序详情展示对象
 * @Date 2022/5/26 11:41
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureProcessVO {

    /**
     * 工艺工序名称
     */
    private Integer craftProcedureId;
    private String craftProcedureName;
    private String craftProcedureAlias;
    /**
     * 进度
     */
    private Double progress;
    /**
     * 计划数量
     */
    private Double plannedQuantity;
    /**
     * 完成数量
     */
    private Double finishQuantity;
    /**
     * 不良数
     */
    private Double unqualifiedQuantity;
    /**
     * 不良率
     */
    private Double unqualifiedRate;
    /**
     * 流转数量
     */
    private Double inStockCount;


}
