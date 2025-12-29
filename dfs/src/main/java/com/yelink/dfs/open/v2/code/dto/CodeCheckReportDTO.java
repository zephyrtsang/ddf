package com.yelink.dfs.open.v2.code.dto;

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
public class CodeCheckReportDTO {

    @Schema(description = "条码号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(description = "工单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String workOrderNumber;

    @Schema(description = "工位编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String fcode;
}
