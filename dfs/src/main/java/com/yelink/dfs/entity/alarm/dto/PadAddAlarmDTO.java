package com.yelink.dfs.entity.alarm.dto;

import com.yelink.dfscommon.entity.AppendixEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/7/24
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PadAddAlarmDTO {

    /**
     * 告警定义编号
     */
    @Schema(description = "告警定义编号")
    private String alarmDefinitionCode;

    /**
     * 告警定义名称
     */
    @Schema(description = "告警定义名称")
    private String alarmDefinitionName;

    /**
     * 告警分类id
     */
    @Schema(description = "告警分类id")
    private Integer alarmClassifyId;

    /**
     * 告警分类名称
     */
    @Schema(description = "告警分类名称")
    private String alarmClassifyName;

    /**
     * 告警级别
     */
    @Schema(description = "告警级别")
    private String alarmLevel;

    /**
     * 告警级别名称
     */
    @Schema(description = "告警级别名称")
    private String alarmLevelName;

    /**
     * 告警分类字段详情
     */
    @Schema(description = "告警分类字段详情")
    private List<AlarmDetailTempDTO> detailTemps;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 图片URL
     */
    private String photoUrl;

    /**
     * 告警上报人
     */
    @Schema(description = "告警上报人")
    private String reportPerson;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 上传附件
     */
    private List<AppendixEntity> appendixList;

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
