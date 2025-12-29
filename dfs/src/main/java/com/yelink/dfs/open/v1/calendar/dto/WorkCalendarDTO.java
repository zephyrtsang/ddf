package com.yelink.dfs.open.v1.calendar.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.work.calendar.WorkCalendarEntity;
import com.yelink.dfs.entity.work.calendar.dto.TimeRangeDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author zhuangweiqin
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkCalendarDTO {


    @Schema(description = "主键")
    private Integer calendarId;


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


    @Schema(description = "班次名称")
    private String name;


//    @Schema(description = "开始时间")
//    private String start;
//
//
//    @Schema(description = "结束时间")
//    private String end;


    @Schema(description = "总工时")
    private Double duration;


    @Schema(description = "非工作时间")
    private String downTime;

    @TableField("班次时间")
    private String workCalendarTime;

    @Schema(description = "有效期开始日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date validityStart;


    @Schema(description = "有效期结束日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date validityEnd;


    @Schema(description = "描述")
    private String description;


    @Schema(description = "创建人")
    private String createBy;


    @Schema(description = "修改人")
    private String updateBy;


    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;


    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;


    @Schema(description = "非工作时间集合")
    private List<TimeRangeDTO> downTimes;

    @Schema(description = "班次时间集合")
    private List<TimeRangeDTO> workCalendarTimes;




    public static WorkCalendarDTO convertToDto(WorkCalendarEntity entity) {
        return WorkCalendarDTO.builder()
                .calendarId(entity.getCalendarId())
                .instanceId(entity.getInstanceId())
                .instanceCode(entity.getInstanceCode())
                .instanceName(entity.getInstanceName())
                .modelId(entity.getModelId())
                .modelType(entity.getModelType())
                .name(entity.getName())
//                .start(entity.getStart())
//                .end(entity.getEnd())
                .duration(entity.getDuration())
                .downTime(entity.getDownTime())
                .workCalendarTime(entity.getWorkCalendarTime())
                .validityStart(entity.getValidityStart())
                .validityEnd(entity.getValidityEnd())
                .description(entity.getDescription())
                .createBy(entity.getCreateBy())
                .updateBy(entity.getUpdateBy())
                .createTime(entity.getCreateTime())
                .updateTime(entity.getUpdateTime())
                .downTimes(entity.getDownTimes())
                .workCalendarTimes(entity.getWorkCalendarTimes())
                .build();
    }

}
