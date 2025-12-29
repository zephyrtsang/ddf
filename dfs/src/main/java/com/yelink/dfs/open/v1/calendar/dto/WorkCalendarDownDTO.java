package com.yelink.dfs.open.v1.calendar.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.work.calendar.WorkCalendarDownEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author zhuangweiqin
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkCalendarDownDTO {


    @Schema(description = "主键")
    private Integer downId;


    @Schema(description = "实例id")
    private Integer instanceId;


    @Schema(description = "实例编号")
    private String instanceCode;


    @Schema(description = "实例名称")
    private String instanceName;


    @Schema(description = "模型id")
    private Integer modelId;


    @Schema(description = "模型类型")
    private String modelType;


    @Schema(description = "计划停产名称")
    private String name;


    @Schema(description = "开始时间")
    private String start;


    @Schema(description = "结束时间")
    private String end;


    @Schema(description = "总时长")
    private Double duration;


    @Schema(description = "星期")
    private Integer week;


    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @Schema(description = "有效期开始日期")
    private Date validityStart;


    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @Schema(description = "有效期结束日期")
    private Date validityEnd;


    @Schema(description = "描述")
    private String description;


    @Schema(description = "创建人")
    private String createBy;


    @Schema(description = "修改人")
    private String updateBy;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "创建时间")
    private Date createTime;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "修改时间")
    private Date updateTime;


    @Schema(description = "星期名")
    private String weekName;

    public static WorkCalendarDownDTO convertToDto(WorkCalendarDownEntity entity) {
        return WorkCalendarDownDTO.builder()
                .downId(entity.getDownId())
                .instanceId(entity.getInstanceId())
                .instanceCode(entity.getInstanceCode())
                .instanceName(entity.getInstanceName())
                .modelId(entity.getModelId())
                .modelType(entity.getModelType())
                .name(entity.getName())
                .start(entity.getStart())
                .end(entity.getEnd())
                .duration(entity.getDuration())
                .week(entity.getWeek())
                .validityStart(entity.getValidityStart())
                .validityEnd(entity.getValidityEnd())
                .description(entity.getDescription())
                .createBy(entity.getCreateBy())
                .updateBy(entity.getUpdateBy())
                .createTime(entity.getCreateTime())
                .updateTime(entity.getUpdateTime())
                .weekName(entity.getWeekName())
                .build();
    }

}
