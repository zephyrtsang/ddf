package com.yelink.dfs.open.v2.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author Chensn
 * @date 2022/5/25 19:40
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CheckReportV2DTO {

    @Schema(description = "报工记录id")
    private Integer id;
    @Schema(description = "工单号")
    private String workOrderNumber;
    @Schema(description = "投入数量")
    private Double inputCount;
    @Schema(description = "完成数量")
    private Double finishCount;
}
