package com.yelink.dfs.entity.device.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 设备台账分页数据
 * @author xuxinyu
 * @date 2025/10/11 11:14
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DevicePageDTO {

    @Schema(description = "设备总数")
    private Double totalCount;

    @Schema(description = "运行中设备数量")
    private Double runningCount;

    @Schema(description = "待机设备数量")
    private Double standbyCount;

    @Schema(description = "停机设备数量")
    private Double stoppedCount;

    @Schema(description = "故障设备数量")
    private Double faultCount;

    @Schema(description = "维修中设备数量")
    private Double maintenanceCount;
}
