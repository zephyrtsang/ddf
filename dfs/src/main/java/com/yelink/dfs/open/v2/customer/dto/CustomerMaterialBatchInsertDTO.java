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
 * @description 客户物料批量新增DTO
 * @Date 2025-07-25
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CustomerMaterialBatchInsertDTO {

    /**
     * 客户物料列表
     */
    @Schema(description = "客户物料列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "客户物料列表不能为空")
    @Valid
    private List<CustomerMaterialInsertItemDTO> materials;

    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CustomerMaterialInsertItemDTO {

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

        /**
         * 状态(1-创建 2-生效 3-停用 4-废弃)
         */
        @Schema(description = "状态(1-创建 2-生效 3-停用 4-废弃)", requiredMode = Schema.RequiredMode.REQUIRED)
        private Integer state;

        /**
         * 客户物料编码
         */
        @Schema(description = "客户物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "客户物料编码不能为空")
        private String customerMaterialCode;

        /**
         * 客户物料名称
         */
        @Schema(description = "客户物料名称", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "客户物料名称不能为空")
        private String customerMaterialName;

        /**
         * 客户物料规格
         */
        @Schema(description = "客户物料规格")
        private String customerMaterialStandard;

        /**
         * 备注
         */
        @Schema(description = "备注")
        private String remark;

        /**
         * 价格
         */
        @Schema(description = "价格")
        private Double price;

        /**
         * 创建人
         */
        @Schema(description = "创建人")
        private String createBy;

        /**
         * 修改人
         */
        @Schema(description = "修改人")
        private String updateBy;

        /**
         * 扩展字段1
         */
        @Schema(description = "扩展字段1")
        private String customerMaterialExtendFieldOne;

        /**
         * 扩展字段2
         */
        @Schema(description = "扩展字段2")
        private String customerMaterialExtendFieldTwo;

        /**
         * 扩展字段3
         */
        @Schema(description = "扩展字段3")
        private String customerMaterialExtendFieldThree;

        /**
         * 扩展字段4
         */
        @Schema(description = "扩展字段4")
        private String customerMaterialExtendFieldFour;

        /**
         * 扩展字段5
         */
        @Schema(description = "扩展字段5")
        private String customerMaterialExtendFieldFive;

        /**
         * 扩展字段6
         */
        @Schema(description = "扩展字段6")
        private String customerMaterialExtendFieldSix;

        /**
         * 扩展字段7
         */
        @Schema(description = "扩展字段7")
        private String customerMaterialExtendFieldSeven;

        /**
         * 扩展字段8
         */
        @Schema(description = "扩展字段8")
        private String customerMaterialExtendFieldEight;

        /**
         * 扩展字段9
         */
        @Schema(description = "扩展字段9")
        private String customerMaterialExtendFieldNine;

        /**
         * 扩展字段10
         */
        @Schema(description = "扩展字段10")
        private String customerMaterialExtendFieldTen;
    }
}
