package com.yelink.dfs.open.v1.report.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2021-03-26 18:33
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReportActionDTO {

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    private String workOrder;

    /**
     * 0-投产  1-完成 2-挂起
     */
    @Schema(description = "0-投产  1-完成 2-挂起")
    private Integer action;

}




