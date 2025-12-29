package com.yelink.dfs.entity.capacity.dto;

import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description: 产能查询对象
 * @Author: SQ
 * @Date: 2022/2/18 14:16
 * @Version:1.0
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CapacityGetDTO extends BaseSortPageDTO {

    @Schema(description = "物料编码")
    private String materialCode;

    @Schema(description = "工作中心id")
    private Integer workCenterId;

    @Schema(description = "主资源")
    private List<ProductionResourceDTO> mainResourceDTOS;

    @Schema(description = "关联资源")
    private List<ProductionResourceDTO> relatedResourceDTOS;

    /**
     * 生产资源类型id，不需要开发传递
     */
    @Schema(hidden = true)
    private List<Integer> productBasicUnitTypes;

    /**
     * 厂区编码，不需要开发传递
     */
    @Schema(hidden = true)
    private String areaCode;

    /**
     * 物料类型id，不需要开发传递
     */
    @Schema(hidden = true)
    private Integer materialType;
}
