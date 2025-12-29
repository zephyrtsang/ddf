package com.yelink.dfs.entity.capacity.dto;

import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description: 每天的产能利用率实体类
 * @Author: SQ
 * @Date: 2022/2/18 14:16
 * @Version:1.0
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CapacitySelectDTO extends BaseSortPageDTO {

    @Schema(description = "物料编码")
    private String materialCode;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "工作中心类型名称")
    private String workCenterTypeNames;

    @Schema(description = "物料类型名称")
    private String materialTypeName;

    @Schema(description = "工作中心名称")
    private String workCenterName;

    @Schema(description = "厂区名称")
    private String areaName;

    @Schema(description = "生产资源类型名称")
    private String productionBasicUnitTypeName;

    @Schema(description = "生产资源id，多选则按英文逗号分隔")
    private String productBasicUnitIds;

    @Schema(description = "生产资源编号")
    private String productBasicUnitCode;

    @Schema(description = "生产资源编号，多选则按英文逗号分隔")
    private String productBasicUnitCodes;

    @Schema(description = "生产资源名称，多选则按英文逗号分隔")
    private String productBasicUnitNames;
}
