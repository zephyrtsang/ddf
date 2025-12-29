package com.yelink.dfs.open.v1.barcode.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.entity.barcode.BarCodeEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sunwu
 * @Date 2022/12/8 14:49
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BarCodeLocationImportDTO {
    @ExcelProperty("批次号*")
    private String barCode;

    @ExcelProperty("库位编号*")
    private String locationNum;

    @ExcelProperty("库位名称")
    private String locationName;

    // ------- 以下是校验导入数据时赋值 -------

    @ExcelProperty("导入结果")
    private String importResult;

    /**
     * 第几条数据
     */
    @ExcelIgnore
    private Integer row;
    /**
     * 条码表主键id, 校验时赋值,方便更新
     */
    @ExcelIgnore
    private BarCodeEntity oldBarCode;
    /**
     * 仓库id
     */
    @ExcelIgnore
    private Integer warehouseId;
    /**
     * 仓库编码
     */
    @ExcelIgnore
    private String warehouseCode;

}
