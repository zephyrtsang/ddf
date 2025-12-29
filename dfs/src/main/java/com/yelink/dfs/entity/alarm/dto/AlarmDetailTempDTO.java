package com.yelink.dfs.entity.alarm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author xiong
 * 用于pad新增告警前端传过来的实体类
 * @Date 2021/11/3 10:20
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AlarmDetailTempDTO {

    /**
     * 事件分类详细字段
     */
    @Schema(description = "模型")
    private String model;
    @Schema(description = "英文名")
    private String ename;
    @Schema(description = "中文名")
    private String name;
    /**
     * 前端用的值
     */
    @Schema(description = "值")
    private String value;
    /**
     * 输入类型（下拉框/输入框）"text" : "select"
     */
    @Schema(description = "输入类型")
    private String type;

}
