package com.yelink.dfs.entity.screen.dto;

import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * @author yijx
 * @description: 产线设备
 * @time 2021/9/25
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class LineDeviceDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * 实例产线信息
     */
    private ProductionLineEntity productionLineEntity;

    /**
     * 实例设备信息
     */
    private List<DeviceEntity> deviceEntities;
}


