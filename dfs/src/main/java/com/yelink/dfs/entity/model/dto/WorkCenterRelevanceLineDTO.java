package com.yelink.dfs.entity.model.dto;

import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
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
public class WorkCenterRelevanceLineDTO {

    /**
     * 制造单元类型code
     */
    @Schema(description = "制造单元类型code")
    private Integer id;

    /**
     * 制造单元类型name
     */
    @Schema(description = "制造单元类型name")
    private String name;

    /**
     * 可选制造单元
     */
    @Schema(description = "可选制造单元")
    private List<ProductionLineEntity> productionLineEntityList;


}
