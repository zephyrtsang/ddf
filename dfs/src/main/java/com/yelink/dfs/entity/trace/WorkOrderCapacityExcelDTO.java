package com.yelink.dfs.entity.trace;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderCapacityExcelDTO {

    /**
     * 产能
     */
    @ExcelProperty(value = "产能(每小时)")
    private Double capacity;


}
