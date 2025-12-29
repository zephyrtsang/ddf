package com.yelink.dfs.entity.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 导入的物料信息
 * @Date 2021/12/1 15:17
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialExcelImportDTO {

    /**
     * 物料编码
     */
    @ExcelProperty(value = "物料编码", order = 1)
    private String code;

    /**
     * 物料名称
     */
    @ExcelProperty(value = "物料名称", order = 2)
    private String name;

    /**
     * 文件名称
     */
    @ExcelProperty(value = "文件名称", order = 3)
    private String fileName;

    /**
     * 原因
     */
    @ExcelIgnore
    private String reason;
}
