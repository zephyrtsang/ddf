package com.yelink.dfscommon.entity.ams.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 采购入库-物料导入实体类
 *
 * @author shenzm
 * @Date 2022/12/7 15:20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseReceiptMaterialImportDTO{


    /**
     * 物料编码
     */
    @ExcelProperty(value = "物料编号*")
    private String materielCode;

    /**
     * 批次
     */
    @ExcelProperty(value = "批次")
    private String barCode;

    /**
     * 数量
     */
    @ExcelProperty(value = "数量*")
    private Double amount;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String barCodeRemark;


    @ExcelProperty("导入结果")
    private String importResult;

}
