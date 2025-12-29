package com.yelink.dfscommon.dto.dfs;


import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableField;
import com.yelink.dfscommon.annotation.LogTag;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 仓库物料信息
 * @author yangyang
 * @Date 2021/10/11 21:02
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialStockExcelDTO {

    /**
     * 物料编码
     */
    @ExcelProperty(value = "物料编码")
    private String code;

    /**
     * 物料名称
     */
    @ExcelProperty(value = "物料名称")
    private String name;

    /**
     * 物料类型
     */
    @ExcelProperty(value = "物料类型")
    @TableField(value = "product_type")
    private String productType;
    /**
     * 物料规格
     */
    @ExcelProperty(value = "物料规格")
    private String standard;

    /**
     * 物料库存
     */
    @ExcelProperty(value = "库存量")
    private Double inventoryQuantity;

    /**
     * 单位
     */
    @ExcelProperty(value = "单位")
    private String comp;


    /**
     * 仓库名
     */
    @ExcelProperty(value = "库房名称")
    @LogTag(name = "仓库名")
    private String warehouseName;

    /**
     * 库房类型名称
     */
    @ExcelProperty(value = "库房类型")
    private String warehouseTypeName;

    /**
     * 库位编码
     */
    @Schema(description = "库位编码")
    private String stockLocationNum;

    /**
     * 库位名称
     */
    @Schema(description = "库位名称")
    private String stockLocationName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remarks;
}
