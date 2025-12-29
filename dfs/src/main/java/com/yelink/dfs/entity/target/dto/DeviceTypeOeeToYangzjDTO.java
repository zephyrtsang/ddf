package com.yelink.dfs.entity.target.dto;

import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author xiong
 * @Date 2021/7/7 10:05
 */
@Data
@Builder
@AllArgsConstructor
public class DeviceTypeOeeToYangzjDTO {
    private String deviceName;
    private List<IndicatorEntityDTO> oee;

}
