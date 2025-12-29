package com.yelink.dfs.entity.target.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author xiong
 * @Date 2021/7/7 15:36
 * 运行状态对比饼图
 */
@Data
@Builder
@AllArgsConstructor
public class RunningStatePieChartDTO {
    private List<DeviceStateToYangzjDTO> pieChar;
}
