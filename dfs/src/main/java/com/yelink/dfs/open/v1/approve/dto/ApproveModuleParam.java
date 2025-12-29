package com.yelink.dfs.open.v1.approve.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 审批模块编码
 * @author zhuangweiqin
 * @Date 2023-05-26 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ApproveModuleParam {

    /**
     * 审批模块编码
     */
    @Schema(description = "审批模块编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String approveModuleCode;

}
