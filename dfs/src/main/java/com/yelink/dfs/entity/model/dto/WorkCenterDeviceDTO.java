package com.yelink.dfs.entity.model.dto;

import com.yelink.dfs.entity.device.DeviceEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description: 工作中心可选产线实体
 * @Author: zhuang
 * @Date: 2022/3/3
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkCenterDeviceDTO {

    /**
     * 设备类型id
     */
    @Schema(description = "设备类型id")
    private Integer id;

    /**
     * 设备类型名称
     */
    @Schema(description = "设备类型名称")
    private String name;

    /**
     * 可选制造单元
     */
    @Schema(description = "可选设备")
    private List<DeviceEntity> deviceEntityList;


}
