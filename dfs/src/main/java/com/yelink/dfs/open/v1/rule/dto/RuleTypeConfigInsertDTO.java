package com.yelink.dfs.open.v1.rule.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 规则类型配置新增DTO
 */
@Data
@Builder
public class RuleTypeConfigInsertDTO {

    @NotNull(message = "类型编码不能为空")
    @Schema(description = "类型编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;

    @NotBlank(message = "模块名称不能为空")
    @Schema(description = "模块名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String moduleName;

    @NotBlank(message = "父级类型编码")
    @Schema(description = "父级类型编码，当前有以下几个父级类型：SALE--销售管理  PRODUCTION--生产管理  PURCHASE--采购管理  WAREHOUSE--仓储管理\n" +
            "QUALITY--质量管理  BASIC--基础资料  OUTSOURCE--委外管理  EQUIPMENT--设备管理  PACKAGE--包装管理  REPAIR--维修管理  OTHER--其他")
    private String parentTypeCode = "OTHER";

    @Schema(description = "编码规则组成信息,可不填，默认包含人工输入、当前日期、自动生成序号、固定信息")
    private List<RulePrefixConfigDTO> prefixConfigs;

    @Schema(description = "编码规则归一方式，可不填，默认包含跨天归1、跨月归1、跨年归1、不归一")
    private List<AutoIncrementConfigDTO> incrementConfigs;

    @Schema(description = "备注")
    private String remark;

    @Data
    @Builder
    @Schema(description = "编码规则组成信息")
    public static class RulePrefixConfigDTO {
        @NotBlank(message = "编码不能为空")
        @Schema(description = "编码", requiredMode = Schema.RequiredMode.REQUIRED)
        private String code;

        @NotBlank(message = "名称不能为空")
        @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)
        private String type;

        @Schema(description = "是否输入 1：手动输入 0：不需要手动输入")
        private Integer input = 0;
    }

    @Data
    @Schema(description = "编码规则归一方式，默认包含跨天归1、跨月归1、跨年归1、不归一")
    @Builder
    public static class AutoIncrementConfigDTO {
        @NotBlank(message = "编码不能为空")
        @Schema(description = "编码", requiredMode = Schema.RequiredMode.REQUIRED)
        private String code;

        @NotBlank(message = "名称不能为空")
        @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)
        private String name;

        @Schema(description = "归一时需要的其他组成信息编码，逗号分隔")
        private String needOtherRuleCodes;
    }
}