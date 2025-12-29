package com.yelink.dfs.open.v2.shift.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.shift.ShiftEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author AI Assistant
 * @description 班次新增或更新DTO（用于同步接口）
 * @Date 2025-08-18
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ShiftInsertOrUpdateDTO {

    /**
     * 主键（更新时必填）
     */
    @Schema(description = "主键（更新时必填）")
    private Integer id;

    /**
     * 班次类型
     */
    @Schema(description = "班次类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "班次类型不能为空")
    private String shiftType;

    /**
     * 上班时间集合
     */
    @Schema(description = "上班时间集合", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "上班时间集合不能为空")
    @Valid
    private List<InnerTimeZoneDTO> workTimeList;

    /**
     * 休息时间集合
     */
    @Schema(description = "休息时间集合")
    private List<InnerTimeZoneDTO> breakTimeList;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    @Data
    @ToString
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InnerTimeZoneDTO {

        @Schema(description = "开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "开始时间不能为空")
        private String startDate;

        @Schema(description = "结束时间", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "结束时间不能为空")
        private String endDate;
    }

    /**
     * 转换为实体对象
     */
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

    /**
     * 判断是否为更新操作（有ID则为更新）
     */
    public boolean isUpdate() {
        return id != null;
    }

    /**
     * 判断是否为新增操作（无ID则为新增）
     */
    public boolean isInsert() {
        return id == null;
    }
}
