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
public class DefectExcelDTO {

    /**
     * 序列号id
     */
    @ExcelProperty(value = "序列号id")
    private String sequenceId;

    /**
     * 物料code
     */
    @ExcelProperty(value = "物料编号")
    private String materialCode;

    /**
     * 不良类型
     */
    @ExcelProperty(value = "不良类型")
    private String abnormalName;


    /**
     * 记录时间
     */
    @ExcelProperty(value = "检验时间")
    private Date createDate;

    /**
     * 工单号
     */
    @ExcelProperty(value = "工单号")
    private String workOrderNumber;

    /**
     * 工位名称
     */
    @ExcelProperty(value = "工位")
    private String fname;

    /**
     * CreateBy
     */
    @ExcelProperty(value = "操作人")
    private String createByName;

}
