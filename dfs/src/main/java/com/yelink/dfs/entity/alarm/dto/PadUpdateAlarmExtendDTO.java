package com.yelink.dfs.entity.alarm.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

/**
 * 设备告警更新
 * @author idea
 */
@Data
@ToString
public class PadUpdateAlarmExtendDTO {


    @NotNull
    private Integer alarmId;

    private String alarmExtendFieldOne ;
    private String alarmExtendFieldTwo ;
    private String alarmExtendFieldThree ;
    private String alarmExtendFieldFour ;

}
