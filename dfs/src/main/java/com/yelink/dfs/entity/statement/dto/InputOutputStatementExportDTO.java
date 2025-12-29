package com.yelink.dfs.entity.statement.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfscommon.utils.converter.DoubleToPercentConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InputOutputStatementExportDTO {

    @ExcelProperty(value = "销售订单号")
    private String saleOrderNumber;

    @ExcelProperty(value = "生产工单号")
    private String workOrderNumber;

    @ExcelProperty(value = "车间名称")
    private String gridName;

    @ExcelProperty(value = "产线名称")
    private String lineName;

    @ExcelProperty(value = "设备名称")
    private String deviceName;

    @ExcelProperty(value = "班组名称")
    private String teamName;

    @ExcelProperty(value = "计划开始时间")
    private Date planStartTime;

    @ExcelProperty(value = "实际开始时间")
    private Date actualStartTime;

    @ExcelProperty(value = "生产时间")
    private Date recordTime;

    @ExcelProperty(value = "产品编码")
    private String materialCode;

    @ExcelProperty(value = "产品名称")
    private String materialName;

    /**
     * 计划数量
     */
    @ExcelProperty(value = "计划数量")
    private Double planQuantity;

    @ExcelProperty(value = "投入数")
    private Double inputQuantity;

    @ExcelProperty(value = "产出数")
    private Double produceQuantity;

    @ExcelProperty(value = "不良数")
    private Double unqualifiedQuantity;

    @ExcelProperty(value = "合格率", converter = DoubleToPercentConverter.class)
    private Double qualifiedRate;

    @ExcelProperty(value = "工单迄今产出数")
    private Double finishCount;

    @ExcelProperty(value = "迄今达成率", converter = DoubleToPercentConverter.class)
    private Double finishRate;

    @ExcelProperty(value = "入库数")
    private Double stockCount;

    @ExcelProperty(value = "不良品记录数")
    private Double unqualifiedRecordQuantity;

    @ExcelProperty(value = "不良项记录数")
    private Double unqualifiedRecordItemQuantity;

    public static InputOutputStatementExportDTO convertToExportDTO(InputOutputStatementListDTO dto) {
        return InputOutputStatementExportDTO.builder()
                .saleOrderNumber(dto.getSaleOrderNumber())
                .workOrderNumber(dto.getWorkOrderNumber())
                .gridName(dto.getGridName())
                .lineName(dto.getLineName())
                .deviceName(dto.getDeviceName())
                .teamName(dto.getTeamName())
                .planStartTime(dto.getPlanStartTime())
                .actualStartTime(dto.getActualStartTime())
                .recordTime(dto.getRecordTime())
                .materialCode(dto.getMaterialCode())
                .materialName(dto.getMaterialName())
                .planQuantity(dto.getPlanQuantity())
                .inputQuantity(dto.getInputQuantity())
                .produceQuantity(dto.getProduceQuantity())
                .unqualifiedQuantity(dto.getUnqualifiedQuantity())
                .qualifiedRate(dto.getQualifiedRate())
                .finishCount(dto.getFinishCount())
                .finishRate(dto.getFinishRate())
                .stockCount(dto.getStockCount())
                .unqualifiedRecordQuantity(dto.getUnqualifiedRecordQuantity())
                .unqualifiedRecordItemQuantity(dto.getUnqualifiedRecordItemQuantity())
                .build();
    }
}
