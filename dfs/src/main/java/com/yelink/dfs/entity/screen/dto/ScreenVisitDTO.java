package com.yelink.dfs.entity.screen.dto;

import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuangweiqin
 * @date 2021/6/2 17:06
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ScreenVisitDTO {
    private String productionLineName;
    private List<FacilitiesEntity> facilitiesList;
    private List<DeviceEntity> deviceList;
}
