package com.yelink.dfs.open.v2.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class DictInsertV2DTO {

    /**
     * 名称
     */
    @NotNull(message = "名称不能为空")
    @Schema(description = "名称",requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    /**
     * 类型
     */
    @NotNull(message = "类型不能为空")
    @Schema(description = "类型(tradeAgreement--贸易条款  paymentAgreement--收付款条件  transportAgreement--运输条款)",requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String des;

    @Schema(description = "收付款类型(receivables--应付  accountsPayable--应收),如果类型为收付款条件时，该字段必填")
    private String value;

    @Schema(description = "附件列表")
    private List<DictFileInsertDTO> fileList;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "更新人")
    private String updateBy;

}
