package com.yelink.dfs.entity.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description: 工作中心可选产线实体
 * @Author: zhuang
 * @Date: 2022/3/3
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleDTO {

    private List<ScheduleBasicUnitDTO> scheduleBasicUnitDTOS;

    private Integer workCenterId;
    private Integer templateId;

    private String planStartTime;

    private String planEndTime;

    private List<Integer> noScheduleList;

    private List<Integer> scheduleList;
}
