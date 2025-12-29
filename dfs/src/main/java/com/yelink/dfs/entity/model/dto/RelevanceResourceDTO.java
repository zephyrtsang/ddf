package com.yelink.dfs.entity.model.dto;

import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description: 关联资源DTO
 * @Author: Chensn
 * @Date: 2021/9/11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RelevanceResourceDTO {
    /**
     * 关联资源类型 设备、班组、制造单元
     */
    private String type;


    /**
     * 设备列表
     */
    private List<DeviceEntity> deviceEntities;

    /**
     * 班组列表
     */
    private List<ProductionLineEntity> lineEntities;

    /**
     * 制造单元列表
     */
    private List<SysTeamEntity> teamEntities;


}
