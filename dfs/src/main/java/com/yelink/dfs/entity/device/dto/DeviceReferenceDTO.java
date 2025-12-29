package com.yelink.dfs.entity.device.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author huangxiaocheng
 * @description:
 * @time 2021/7/15 9:53
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceReferenceDTO {
    private List<IndicatorEntityDTO> targetDiagramDTOList;
    private String targetName;
    private Integer instanceId;

}
