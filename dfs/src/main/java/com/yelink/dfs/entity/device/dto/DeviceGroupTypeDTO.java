package com.yelink.dfs.entity.device.dto;

import com.yelink.dfs.entity.device.DeviceEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author Chensn
 * @date 2023/2/14 14:42
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceGroupTypeDTO {

    /**
     * 设备类型
     */
    private String deviceType;

    /**
     * 设备分类id
     */
    private Integer modelId ;

    /**
     * 设备Entities
     */
    private List<DeviceEntity> deviceEntities;

}
