package com.yelink.dfs.open.v1.metrics.dto;

import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;


@Data
@ToString
public class MetricsListSelectDTO extends BaseSortPageDTO {

    @Schema(description = "标识符", requiredMode = Schema.RequiredMode.REQUIRED)
    private String targetName;
    @Schema(description = "设备编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String deviceCode;
    @Schema(description = "开始时间")
    private String startDate;
    @Schema(description = "结束时间")
    private String endDate;
    @Schema(description = "工单")
    private String workOrderNumber;
}
