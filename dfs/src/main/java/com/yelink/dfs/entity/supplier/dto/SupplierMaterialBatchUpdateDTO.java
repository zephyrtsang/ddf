package com.yelink.dfs.entity.supplier.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-04-07 15:26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SupplierMaterialBatchUpdateDTO {

    /**
     * 供应商物料清单ID
     */
    @Schema(description = "供应商物料清单ID")
    private List<Integer> supplierMaterialIds;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;


}
