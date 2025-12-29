package com.yelink.dfs.open.v2.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 工单关联的投产检查结果对象
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderInvestCheckResultVO {

    /**
     * 投产检查结果（true--通过  false--不通过  null--空）
     */
    @Schema(description = "投产检查结果（true--通过  false--不通过  null--空）")
    private Boolean investCheckResult;

    /**
     * 投产检查结果名称
     */
    @Schema(description = "投产检查结果名称")
    private String investCheckResultName;

    /**
     * 投产结果明细
     */
    @Schema(description = "投产结果明细")
    private String investCheckResultDetail;
}
