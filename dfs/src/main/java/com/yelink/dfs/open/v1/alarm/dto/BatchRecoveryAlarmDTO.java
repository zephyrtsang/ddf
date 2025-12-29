package com.yelink.dfs.open.v1.alarm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * @author shiqidi
 */
@Data
public class BatchRecoveryAlarmDTO {


    /**
     * 告警编号ID
     */
    @Schema(description = "告警流水码列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty
    private List<String> alarmCodeIds;

    /**
     * 处理人姓名
     */
    @Schema(description = "处理人姓名, 未指定则为当前用户")
    private String dealName;


}
