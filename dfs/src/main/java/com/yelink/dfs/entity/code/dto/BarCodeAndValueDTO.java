package com.yelink.dfs.entity.code.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 批次的查询条件
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BarCodeAndValueDTO {
    /**
     * 批次码
     */
    @Schema(description = "批次码")
    private String barCode;


    /**
     * 关联检验单号：采购收料单批次物料存在批次回写在批次上，非批次物料写在物料上
     */
    @Schema(description = "关联检验单号")
    private String relateInspectOrder;

}
