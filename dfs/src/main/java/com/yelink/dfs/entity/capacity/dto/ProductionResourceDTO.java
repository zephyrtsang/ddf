package com.yelink.dfs.entity.capacity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description: 生产资源对象
 * @Author: SQ
 * @Date: 2022/2/18 14:16
 * @Version:1.0
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductionResourceDTO {

    @Schema(description = "工作中心类型(line-制造单元 device-设备 team-班组)")
    private String workCenterType;

    @Schema(description = "生产资源id(制造单元/设备/班组)")
    private Integer productionBasicUnitId;

}
