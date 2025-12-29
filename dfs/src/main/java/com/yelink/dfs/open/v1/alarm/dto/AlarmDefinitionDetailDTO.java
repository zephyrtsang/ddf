package com.yelink.dfs.open.v1.alarm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/11/25
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor

public class AlarmDefinitionDetailDTO {

    /**
     * 告警定义编号
     */
    @Schema(description = "告警定义编号")
    private String alarmDefinitionCode;

}
