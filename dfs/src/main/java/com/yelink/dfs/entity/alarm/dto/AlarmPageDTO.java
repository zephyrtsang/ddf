package com.yelink.dfs.entity.alarm.dto;

import com.yelink.dfscommon.common.sort.BaseLimitCountPageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 告警分页查询入参
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AlarmPageDTO extends BaseLimitCountPageDTO {
    private Integer pageSize;

    private Integer currentPage;

    /**
     * 告警类型：历史问题, 事实上传的是alarmClassifyId
     */
    private List<String> alarmClassifyName;

    private List<String> alarmLevelName;

    private List<String> dealNickName;

    private List<String> alarmReportPersonnelNickName;

    private List<String> alarmDefinitionCode;

    private List<String> alarmRecoveryTypeName;

    private List<Integer> dealState;

    /**
     * 告警编号
     */
    private String alarmCodeId;

    private String alarmReportStartTime;

    private String alarmReportEndTime;

    private String alarmRecoveryStartTime;

    private String alarmRecoveryEndTime;

    private String alarmType;


    private String productOrderNumber;

    private String workOrderNumber;

    private String workCenterIds;

    private String procedureIds;

    private String teamIds;

    private String lineIds;

    private String deviceIds;
    private String alarmClassifyCode;

    private String alarmExtendFieldFour;

    private String deviceCode;

    private String detailName;
    private String detailKey;

}
