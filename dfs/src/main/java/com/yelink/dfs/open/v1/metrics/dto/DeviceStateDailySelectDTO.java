package com.yelink.dfs.open.v1.metrics.dto;

import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * @Description: 设备状态时长查询条件
 * @Author: zengzhengfu
 * @Date: 2024/6/21
 */
@Data
@ToString
public class DeviceStateDailySelectDTO extends BaseSortPageDTO {

    @Schema(description = "设备id")
    private Integer deviceId;

    @Schema(description = "设备编码")
    private String deviceCode;

    @Schema(description = "记录日期")
    private String recordDate;

}
