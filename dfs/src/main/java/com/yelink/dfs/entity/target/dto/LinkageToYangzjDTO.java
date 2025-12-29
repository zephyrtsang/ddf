package com.yelink.dfs.entity.target.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author xiong
 * @Date 2021/7/8 11:46
 */
@Data
@Builder
@AllArgsConstructor
public class LinkageToYangzjDTO {
    private List<DeviceTargetToYangzjDTO> xpjRecord;
    private List<DeviceTargetToYangzjDTO> gzjRecord;
    private List<RunningStatePieChartDTO> pieChar;


}
