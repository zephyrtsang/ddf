package com.yelink.dfs.entity.statement.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.entity.statement.vo.ProcedureStatementVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureStatementExportDTO {

    @ExcelProperty(value = "销售订单号")
    private String saleOrderNumber;

    @ExcelProperty(value = "生产订单号")
    private String productOrderNumber;

    @ExcelProperty(value = "产线名称")
    private String lineName;

    @ExcelProperty(value = "物料编号")
    private String materialCode;

    @ExcelProperty(value = "物料名称")
    private String materialName;

    /**
     * 计划数量
     */
    @ExcelProperty(value = "计划数量")
    private Double planQuantity;

    /**
     * 完成数量
     */
    @ExcelProperty(value = "完成数量")
    private Double finishCount;

    /**
     * 工序进度
     */
    @ExcelProperty(value = "工序进度")
    private String procedureProgress;

    public static ProcedureStatementExportDTO convertToExportDTO(ProcedureStatementVO entity) {
        return ProcedureStatementExportDTO.builder()
                .saleOrderNumber(entity.getSaleOrderNumber())
                .productOrderNumber(entity.getProductOrderNumber())
                .lineName(entity.getLineName())
                .materialCode(entity.getMaterialCode())
                .materialName(entity.getMaterialName())
                .planQuantity(entity.getPlanQuantity())
                .finishCount(entity.getFinishCount())
                .procedureProgress(entity.getProcedureProgress())
                .build();
    }
}
