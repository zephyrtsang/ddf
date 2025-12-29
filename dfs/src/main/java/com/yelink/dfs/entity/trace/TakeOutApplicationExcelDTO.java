package com.yelink.dfs.entity.trace;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TakeOutApplicationExcelDTO {


    /**
     * 生产领料单号
     */
    @ExcelProperty(value = "生产领料单号")
    private String applicationNum;

    /**
     * 领料单状态名称
     */
    @ExcelProperty(value = "状态")
    private String stateName;

    /**
     * 工单编号
     */
    @ExcelProperty(value = "工单编号")
    private String workOrderNumber;

    /**
     * 工单名称
     */
    @ExcelProperty(value = "工单名称")
    private String workOrderName;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private Date createTime;


    /**
     * 计划领料时间
     */
    @ExcelProperty(value = "计划领料时间")
    private Date planPickingTime;

    /**
     * 实际领料时间
     */
    @ExcelProperty(value = "实际领料时间")
    private Date actualPickingTime;


}
