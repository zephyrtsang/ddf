package com.yelink.dfs.open.v1.alarm.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author shiqidi
 */
@Data
public class UpdateAlarmDTO {

    /**
     * 告警id
     */
    @Schema(description = "告警ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Integer alarmId;

    @Schema(description = "告警级别, 777:轻微告警, 888:一般告警, 999:严重告警")

    private String alarmLevel;
    @JsonIgnore
    @Schema(hidden = true)
    private String alarmLevelName;

    @Schema(description = "上级通知人, 多个按,分隔")

    private String higherNotification;

}
