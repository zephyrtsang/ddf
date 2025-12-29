package com.yelink.dfs.entity.device.dto;

import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author xiong
 * @Date 2021/7/8 17:17
 * 设备类型以及对应的设备
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceTypeAndDeviceDTO {
    private ModelEntity deviceType;
    private List<DeviceEntity> device;
}
