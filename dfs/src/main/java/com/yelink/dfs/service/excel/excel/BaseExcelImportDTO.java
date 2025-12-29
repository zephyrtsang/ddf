package com.yelink.dfs.service.excel.excel;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfscommon.common.excel.ImportExcelDTO;
import lombok.Data;

import java.util.Optional;

/**
 * @author idea
 */
@Data
public abstract class BaseExcelImportDTO implements ImportExcelDTO {

    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty(value = "导入结果")
    private String importResult;

    public Boolean getVerifyPass() {
        return Optional.ofNullable(verifyPass).orElse(false);
    }
}
