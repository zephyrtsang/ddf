package com.yelink.dfs.entity.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.common.FileModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author xiong
 * 工艺工序物料导入对象
 * @Date 2022/5/10 12:19
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureFileImportDTO {
    /**
     * 工艺编码/模板编码
     */
    @ExcelProperty(value = "工艺编码*")
    private String originCode;
    @ExcelProperty(value = "版本*")
    private String version;

    @ExcelIgnore
    private String craftCode;
    @ExcelIgnore
    private Integer craftId;
    /**
     * 工序名称(此字段为工艺工序名称，饶燕生的需求写着工序名称)
     */
    @ExcelProperty(value = "工序名称*")
    private String craftProcedureName;
    /**
     * 工艺工序id
     */
    @ExcelIgnore
    private Integer craftProcedureId;

    @ExcelProperty(value = "附件名称*")
    private String fileName;
    @ExcelIgnore
    private FileModel fileModel;

    @ExcelProperty(value = "编制人")
    private String editorName;
    @ExcelIgnore
    private String editor;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty(value = "导入结果")
    private String importResult;

}
