package com.yelink.dfs.entity.order.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.entity.order.WorkOrderProcedureInspectResultEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 工单工序检验项结果传输数据对象
 *
 * @author xiong
 * @Date 2021/12/15 16:14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderProcedureInspectResultVO {
    /**
     * 检验样次
     */
    @ExcelProperty("检验样次")
    private Integer sampleCount;

    /**
     * 条码号
     */
    @ExcelProperty("条码号")
    private String flowCode;

    /**
     * 检验结果列表
     */
    @ExcelProperty("检验结果列表")
    private List<WorkOrderProcedureInspectResultEntity> inspectResultEntities;


}
