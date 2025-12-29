package com.yelink.dfs.entity.screen.dto;

import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.screen.ScreenDeviceTagEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TagDeviceDTO {
    /**
     * 设备对象
     */
    private List<DeviceEntity> deviceEntities;
    /**
     *  与设备绑定的tag对象
     */
    private ScreenDeviceTagEntity screenDeviceTagEntity;
}
