package com.yelink.dfs.entity.alarm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Date 2021/11/6 17:12
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AlarmDetailNameDTO {
    /**
     * 中文名称
     */
    @Schema(description = "中文名称")
    private String name;
    /**
     * 英文名称
     */
    @Schema(description = "英文名称")
    private String ename;
    /**
     * 模块
     */
    @Schema(description = "模块")
    private String model;
    /**
     * 值
     */
    @Schema(description = "值")
    private String value;
}
