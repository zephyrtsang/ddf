package com.yelink.dfs.entity.model.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 模型导入导出
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class ExcelDeviceModelDTO extends BaseExcelImportDTO implements ExcelModelDTO {

//    @ExcelProperty("*设备类型编码")
    @ExcelProperty(value = {"*设备类型编码", "设备类型编码"})
    private String code;

    @ExcelProperty("*设备类型名称")
    private String name;

    @ExcelProperty("备注")
    private String remark;

    @Override
    public String modelDesc() {
        return "设备";
    }

}
