package com.yelink.dfs.entity.order.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author yangyang
 * @Date 2022/8/2 16:57
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StaffPieceWorkTimeDTO {

    /**
     * 员工编号
     */
    @ExcelProperty(value = "员工编号", order = 1)
    private String staffCode;

    /**
     * 员工姓名
     */
    @ExcelProperty(value = "员工姓名", order = 2)
    private String staffName;

    /**
     * 生产日期
     */
    @ExcelProperty(value = "生产日期", order = 3)
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date productRecord;

    /**
     * 班次
     */
    @ExcelProperty(value = "班次", order = 4)
    private String shift;

    /**
     * 生产工单
     */
    @ExcelProperty(value = "生产工单", order = 5)
    private String workOrderNumber;

    /**
     * 作业工单
     */
    @ExcelProperty(value = "作业工单", order = 6)
    private String assignmentNumber;

    /**
     * 生产数量
     */
    @ExcelProperty(value = "生产数量", order = 7)
    private Double productNum;

    /**
     * 生产总计
     */
    @ExcelProperty(value = "生产总计", order = 8)
    private Double productNumSum;

    /**
     * 工时
     */
    @ExcelProperty(value = "工时", order = 9)
    private Double hours;

    /**
     * 工时总计
     */
    @ExcelProperty(value = "工时总计", order = 10)
    private Double hourSum;
}
