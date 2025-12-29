package com.yelink.dfs.open.v1.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
public class DeviceCountVO {

    @Schema(description = "设备总数")
    private Long count;

    @Schema(description = "运行数量")
    private Long runCount;

    @Schema(description = "待机数量")
    private Long pauseCount;

    @Schema(description = "停机数量")
    private Long stopCount;

    @Schema(description = "故障数量")
    private Long faultCount;

    @Schema(description = "维修数量")
    private Long maintainCount;


}
