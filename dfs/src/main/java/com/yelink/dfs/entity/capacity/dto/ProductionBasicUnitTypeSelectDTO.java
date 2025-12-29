package com.yelink.dfs.entity.capacity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description: 生产基本单元类型查询对象
 * @Author: SQ
 * @Date: 2022/2/18 14:16
 * @Version:1.0
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductionBasicUnitTypeSelectDTO {

    @Schema(description = "工作中心id")
    private List<Integer> workCenterIds;

    @Schema(description = "厂区id")
    private List<Integer> aids;

    @Schema(description = "生产资源类型")
    private ProductionBasicUnitTypeDTO productionBasicUnitTypeDTO;

}
