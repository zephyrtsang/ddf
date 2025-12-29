package com.yelink.dfs.open.v1.supplier.dto;

import com.yelink.dfs.constant.supplier.SupplierCategoryEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/9/24
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SupplierDetailDTO {

    /**
     * 供应商编号
     */
    @Schema(description = "供应商编号", requiredMode = Schema.RequiredMode.REQUIRED)
    protected String code;

    /**
     * 供应商编号
     */
    @Schema(description = "供应商状态")
    protected Integer state;

    @Schema(description = "类型（合格供应商：1001，导入供应商：1002，临时供应商：1003，非合格供应商：1004 委外供应商：1005）")
    private String type;

    @Schema(description = "类型（采购：PURCHASE，委外：SUBCONTRACT，综合：COMPREHENSIVE")
    private List<SupplierCategoryEnum> categoryList;

}
