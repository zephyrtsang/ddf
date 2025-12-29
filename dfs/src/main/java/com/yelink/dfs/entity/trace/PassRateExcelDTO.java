package com.yelink.dfs.entity.trace;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description:
 * @author: zhuangwq
 * @create: 2021-07-23 10:49
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PassRateExcelDTO {


    @ExcelIgnore
    private Integer deviceId;
    @ExcelProperty(value = "设备名称")
    private String deviceName;
    @ExcelProperty(value = "合格率")
    private Double passRate;

}
