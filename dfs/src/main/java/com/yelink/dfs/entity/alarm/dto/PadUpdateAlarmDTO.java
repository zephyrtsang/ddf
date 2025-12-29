package com.yelink.dfs.entity.alarm.dto;

import com.yelink.dfscommon.entity.AppendixEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * 设备告警更新
 * @author idea
 */
@Data
@ToString
public class PadUpdateAlarmDTO {

    @NotNull
    private Integer alarmId;

    /**
     * 上传附件
     */
    private List<AppendixEntity> appendixList;

    /**
     * 告警分类字段详情
     */
    @Schema(description = "告警分类字段详情")
    private List<AlarmDetailTempDTO> detailTemps;

    @Schema(description = "告警说明")
    private String alarmExplain;

    @Schema(description = "告警扩展字段1")
    private String alarmExtendFieldOne;

    @Schema(description = "告警扩展字段2")
    private String alarmExtendFieldTwo;

    @Schema(description = "告警扩展字段3")
    private String alarmExtendFieldThree;

    @Schema(description = "告警扩展字段4")
    private String alarmExtendFieldFour;

}
