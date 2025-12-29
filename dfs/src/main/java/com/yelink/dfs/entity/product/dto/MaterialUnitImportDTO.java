package com.yelink.dfs.entity.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @description: 物料单位导入对象
 * @author: shuang
 * @time: 2023/2/23
 */
@Data
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
public class MaterialUnitImportDTO {

    @ExcelProperty("单位编码*")
    private String code;
    @ExcelProperty("单位名称*")
    private String name;
    @ExcelProperty("单位描述")
    private String desc;
    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ExcelProperty(value = "导入结果")
    private String importResult;
    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;
}
