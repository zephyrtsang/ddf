package com.yelink.dfs.open.v2.customer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author AI Assistant
 * @description 客户物料批量删除DTO
 * @Date 2025-07-25
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CustomerMaterialBatchDeleteDTO {

    /**
     * 客户物料删除列表
     */
    @Schema(description = "客户物料删除列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "客户物料删除列表不能为空")
    @Valid
    private List<CustomerMaterialDeleteItemDTO> materials;

    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CustomerMaterialDeleteItemDTO {

        /**
         * 客户编码
         */
        @Schema(description = "客户编码", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "客户编码不能为空")
        private String customerCode;

        /**
         * 物料编码
         */
        @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "物料编码不能为空")
        private String materialCode;
    }
}
