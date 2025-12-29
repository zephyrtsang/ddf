package com.yelink.dfs.open.v1.shift.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.shift.ShiftEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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
public class ShiftUpdateDTO {


    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Integer id;


    @Schema(description = "班次类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "班次类型不能为空")
    private String shiftType;


    @Schema(description = "上班时间集合", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "上班时间集合不能为空")
    @Size(min = 1, message = "至少需要一个上班时间段")
    private List<InnerTimeZoneDTO> workTimeList;


    @Schema(description = "休息时间集合")
    private List<InnerTimeZoneDTO> breakTimeList;


    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;


    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;


    @Schema(description = "更新人")
    private String updateBy;


    @Data
    public static class InnerTimeZoneDTO {

        @Schema(description = "开始时间(格式：HH:mm)", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "开始时间不能为空")
        @Pattern(regexp = "^([01]?[0-9]|2[0-3]):[0-5][0-9]$", message = "开始时间格式错误，请使用HH:mm格式")
        private String startDate;


        @Schema(description = "结束时间(格式：HH:mm)", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "结束时间不能为空")
        @Pattern(regexp = "^([01]?[0-9]|2[0-3]):[0-5][0-9]$", message = "结束时间格式错误，请使用HH:mm格式")
        private String endDate;
    }

    public ShiftEntity convertToEntity() {
        ShiftEntity entity = JacksonUtil.convertObject(this, ShiftEntity.class);

        // 手动转换 workTimeList
        if (this.workTimeList != null) {
            List<com.yelink.dfs.entity.device.dto.DurationVo> workTimeVoList = this.workTimeList.stream()
                    .map(timeZone -> com.yelink.dfs.entity.device.dto.DurationVo.builder()
                            .startDate(timeZone.getStartDate())
                            .endDate(timeZone.getEndDate())
                            .build())
                    .collect(java.util.stream.Collectors.toList());
            entity.setWorkTimeList(workTimeVoList);
        }

        // 手动转换 breakTimeList
        if (this.breakTimeList != null) {
            List<com.yelink.dfs.entity.device.dto.DurationVo> breakTimeVoList = this.breakTimeList.stream()
                    .map(timeZone -> com.yelink.dfs.entity.device.dto.DurationVo.builder()
                            .startDate(timeZone.getStartDate())
                            .endDate(timeZone.getEndDate())
                            .build())
                    .collect(java.util.stream.Collectors.toList());
            entity.setBreakTimeList(breakTimeVoList);
        }

        return entity;
    }
}
