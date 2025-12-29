package com.yelink.dfs.entity.attendance.vo;


import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 打卡记录导出excelVO
 * @author liangyurong
 * @date 2022-08-24
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceExcelVO {

    @ExcelProperty("用户名")
    private String userName;

    @ExcelProperty("姓名")
    private String nickName;

    @ExcelProperty("上机时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startRecordTime;

    @ExcelProperty("下机时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endRecordTime;

    @ExcelProperty("有效时长")
    private BigDecimal durationH;

    @ExcelProperty("累计时长")
    private BigDecimal originDurationH;

    @ExcelProperty("提交人")
    private String submitterName;

    @ExcelProperty("提交时间")
    private Date submitTime;

    @ExcelProperty("生产工单号")
    private String workOrderNumber;

    @ExcelProperty("销售订单号")
    private String saleOrderNumber;

    @ExcelProperty("生产订单号")
    private String productOrderNumber;

    @ExcelProperty("产品编码")
    private String materialCode;

    @ExcelProperty("产品名称")
    private String materialName;

    @ExcelProperty("工序名称")
    private String craftProcedureName;

    @ExcelProperty("工作中心")
    private String workCenterName;

    @ExcelProperty("生产基本单元")
    private String productionBasicUnitName;

    public static AttendanceExcelVO convertToDTO(AttendanceRecordVO record) {
        return AttendanceExcelVO.builder()
                .userName(record.getUserName())
                .nickName(record.getNickName())
                .startRecordTime(record.getStartRecordTime())
                .endRecordTime(record.getEndRecordTime())
                .durationH(record.getDurationH())
                .originDurationH(record.getOriginDurationH())
                .submitterName(record.getSubmitterName())
                .submitTime(record.getSubmitTime())
                .workOrderNumber(record.getWorkOrderNumber())
                .saleOrderNumber(record.getSaleOrderNumber())
                .productOrderNumber(record.getProductOrderNumber())
                .materialCode(record.getMaterialCode())
                .materialName(record.getMaterialName())
                .craftProcedureName(record.getCraftProcedureName())
                .workCenterName(record.getWorkCenterName())
                .productionBasicUnitName(record.getProductionBasicUnitName())
                .build();
    }

}

