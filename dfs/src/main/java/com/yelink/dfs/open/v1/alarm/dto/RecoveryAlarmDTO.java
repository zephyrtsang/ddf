package com.yelink.dfs.open.v1.alarm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author zhenghengqiu
 * @Date 2022/10/13 16:04
 */
@Data
public class RecoveryAlarmDTO {

    /**
     * 告警id
     */
    @Schema(description = "告警ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer alarmId;

    /**
     * 告警编号ID
     */
    @Schema(description = "告警编号ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String alarmCodeId;

    /**
     * 处理人姓名
     */
    @Schema(description = "处理人姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String dealName;

    /**
     * 告警聚合码：（设备的故障代码）
     */
    @Schema(description = "告警聚合码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String aggregateCode;

}
