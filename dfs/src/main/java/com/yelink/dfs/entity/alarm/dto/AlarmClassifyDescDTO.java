package com.yelink.dfs.entity.alarm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Date 2021/11/3 10:19
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AlarmClassifyDescDTO {

    /**
     * 告警分类详细字段
     * 用于告警分类新增
     */
    @Schema(description = "所属模块")
    private String model;
    @Schema(description = "字段标识")
    private String ename;
    @Schema(description = "字段名")
    private String name;

}
