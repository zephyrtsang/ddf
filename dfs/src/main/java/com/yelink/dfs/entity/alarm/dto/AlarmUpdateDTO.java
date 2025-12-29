package com.yelink.dfs.entity.alarm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 异常管理: 告警小程序上报
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = false)
public class AlarmUpdateDTO extends AlarmInsertDTO{

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Integer id;

}
