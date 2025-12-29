package com.yelink.dfs.open.v2.common.config.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 扩展字段关联配置 新增/更新 DTO
 *
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ExtendFieldRelationUpsertDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 允许配置字段列表
     */
    @Schema(description = "允许配置字段列表")
    private List<AllowFieldConfigDTO> allowFieldConfigs;

    /**
     * 表单上下游关系配置列表
     */
    @Schema(description = "表单上下游关系配置列表")
    private List<UpDownStreamRelationConfigDTO> upDownStreamRelationConfigs;

    /**
     * 允许配置字段DTO
     */
    @Builder
    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AllowFieldConfigDTO implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 单据所属表单路由
         */
        @Schema(description = "单据所属表单路由", requiredMode = Schema.RequiredMode.REQUIRED, example = "/order-model/product-order")
        @NotBlank(message = "单据所属表单路由不能为空")
        private String route;

        /**
         * 字段所属的对应单据类型
         */
        @Schema(description = "字段所属的对应单据类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "productOrder")
        @NotBlank(message = "字段所属的对应单据类型不能为空")
        private String orderType;

        /**
         * 单据字段编码
         */
        @Schema(description = "单据字段编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "productOrderExtendFieldOne")
        @NotBlank(message = "单据字段编码不能为空")
        private String fieldCode;

        /**
         * 单据字段源名称
         */
        @Schema(description = "单据字段源名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "生产订单扩展字段1")
        @NotBlank(message = "单据字段源名称不能为空")
        private String fieldName;
    }

    /**
     * 表单上下游关系配置DTO
     */
    @Builder
    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UpDownStreamRelationConfigDTO implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 上游所属服务
         */
        @Schema(description = "上游所属服务", requiredMode = Schema.RequiredMode.REQUIRED, example = "ams")
        @NotBlank(message = "上游所属服务不能为空")
        private String upstreamService;

        /**
         * 上游单据编码
         */
        @Schema(description = "上游单据编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "productOrder")
        @NotBlank(message = "上游单据编码不能为空")
        private String upstreamOrderType;

        /**
         * 上游单据名称
         */
        @Schema(description = "上游单据名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "生产订单")
        @NotBlank(message = "上游单据名称不能为空")
        private String upstreamOrderName;

        /**
         * 下游所属服务
         */
        @Schema(description = "下游所属服务", requiredMode = Schema.RequiredMode.REQUIRED, example = "dfs")
        @NotBlank(message = "下游所属服务不能为空")
        private String downstreamService;

        /**
         * 下游单据编码
         */
        @Schema(description = "下游单据编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "workOrder")
        @NotBlank(message = "下游单据编码不能为空")
        private String downstreamOrderType;

        /**
         * 下游单据名称
         */
        @Schema(description = "下游单据名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "生产工单")
        @NotBlank(message = "下游单据名称不能为空")
        private String downstreamOrderName;
    }
}
