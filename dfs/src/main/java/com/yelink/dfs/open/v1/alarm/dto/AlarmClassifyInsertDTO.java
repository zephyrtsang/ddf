package com.yelink.dfs.open.v1.alarm.dto;

import com.yelink.dfs.entity.alarm.dto.AlarmClassifyDescDTO;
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
 * @Date: 2022/11/25
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor

public class AlarmClassifyInsertDTO {

    /**
     * 告警分类编号
     */
    @Schema(description = "告警分类编号")
    private String alarmClassifyCode;

    /**
     * 告警分类的名称
     */
    @Schema(description = "告警分类名称")
    private String alarmClassifyName;

    /**
     * 关键字段
     */
    @Schema(description = "关键字段（通过接口获取）")
    private List<AlarmClassifyDescDTO> alarmClassifyDescDateList;

}
