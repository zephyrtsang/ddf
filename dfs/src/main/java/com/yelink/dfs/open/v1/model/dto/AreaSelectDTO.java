package com.yelink.dfs.open.v1.model.dto;

import com.yelink.dfs.entity.capacity.dto.ProductionBasicUnitTypeDTO;
import com.yelink.dfscommon.common.sort.BasePageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:10
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AreaSelectDTO extends BasePageDTO {
    /**
     * 厂区id
     */
    @Schema(description = "厂区id")
    private Integer aid;
    /**
     * 厂区编码
     */
    @Schema(description = "厂区编码（支持模糊查询）")
    private String code;
    /**
     * 厂区名称
     */
    @Schema(description = "厂区名称（支持模糊查询）")
    private String name;

    @Schema(description = "工作中心id")
    private List<Integer> workCenterIds;

    @Schema(description = "生产资源类型")
    private List<ProductionBasicUnitTypeDTO> productionBasicUnitTypeDTOS;

}
