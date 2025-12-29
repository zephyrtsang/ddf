package com.yelink.dfs.open.v1.calendar.dto;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.work.calendar.WorkCalendarEntity;
import com.yelink.dfs.entity.work.calendar.dto.TimeRangeDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author shiqidi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkCalendarUpdateDTO {


    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "主键不可为空")
    private Integer calendarId;


    @Schema(description = "实例id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "实例id不可为空")
    private Integer instanceId;


    @Schema(description = "实例编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "实例编号不可为空")
    private String instanceCode;


    @Schema(description = "实例名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "实例名称不可为空")
    private String instanceName;


    @Schema(description = "模型id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "模型id不可为空")
    private Integer modelId;


    @Schema(description = "模型类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "模型类型不可为空")
    private String modelType;


    @Schema(description = "班次名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "班次名称不可为空")
    private String name;


    @Schema(description = "开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "开始时间不可为空")
    private String start;


    @Schema(description = "结束时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "开始时间不可为空")
    private String end;


    @Schema(description = "有效期开始日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date validityStart;


    @Schema(description = "有效期结束日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date validityEnd;


    @Schema(description = "描述")
    private String description;


    @Schema(description = "修改人")
    private String updateBy;


    @Schema(description = "非工作时间集合")
    private List<TimeRangeDTO> downTimes;

    public WorkCalendarEntity convertToEntity() {
        return JSONUtil.toBean(JSONUtil.toJsonStr(this), WorkCalendarEntity.class);
    }
}
