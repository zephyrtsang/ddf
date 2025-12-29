
package com.yelink.dfs.entity.screen.dto;

import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.model.GridEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yijx
 * @description: 车间产线设备
 * @time 2021/9/25
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class GridLineDeviceDTO {
    /**
     * 实例车间信息
     */
    private GridEntity gridEntity;

    /**
     * 实例产线设备信息
     */
    private List<LineDeviceDTO> lineDeviceDTOS;

    /**
     * 与车间绑定的设备信息
     */
    private  List<DeviceEntity> deviceEntities;

}

