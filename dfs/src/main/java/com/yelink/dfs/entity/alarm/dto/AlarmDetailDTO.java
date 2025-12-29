package com.yelink.dfs.entity.alarm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author xiong
 * @Date 2021/11/3 10:20
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AlarmDetailDTO {
    /**
     * 用于告警详情展示
     */
    private String model;
    @Schema(description = "字段名")
    private String ename;
    @Schema(description = "字段昵称")
    private String name;
    @Schema(description = "字段值")
    private String value;

}
