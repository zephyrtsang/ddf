package com.yelink.dfs.entity.order.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.*;

/**
 * @ClassName: WorkOrderAndBarCodeVO
 * @Description:
 * @Author: XXY
 * @Date: 2025/12/2 16:17
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderAndBarCodeVO {

    @ExcelProperty(value = "批次号")
    private String barCode;

    @ExcelProperty(value = "状态名称")
    private String stateName;

    @ExcelProperty(value = "计划数量")
    private String count;

    @ExcelProperty(value = "生产数量")
    private String finishCount;

    @ExcelProperty(value = "不良数量")
    private String unqualified;

    @ExcelProperty(value = "创建人名称")
    private String createByNickName;

    @ExcelProperty(value = "备注")
    private String remarks;
}
