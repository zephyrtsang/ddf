package com.yelink.dfs.entity.model.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 生产基本单元类型导出
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ExportBasicTypeVO {

    @ExcelProperty("*生产资源类型：制造单元、设备、班组")
    private String type;

    @ExcelProperty("*生产基本单元类型名称")
    private String name;

    @ExcelProperty("生产基本单元类型编码")
    private String code;
}
