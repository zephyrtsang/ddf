package com.yelink.dfs.entity.model.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.ToString;

/**
 * 模型导入导出
 * @author idea
 */
@Data
@ToString
public class ExportDeviceModelVO {

    @ExcelProperty("设备类型编码")
    private String code;

    @ExcelProperty("*设备类型名称")
    private String name;

    @ExcelProperty("备注")
    private String remark;

}
