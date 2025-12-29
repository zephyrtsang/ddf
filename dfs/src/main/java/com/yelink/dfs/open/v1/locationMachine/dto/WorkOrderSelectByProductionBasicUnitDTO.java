package com.yelink.dfs.open.v1.locationMachine.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:13
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderSelectByProductionBasicUnitDTO {

    /**
     * 制造单元id
     */
    @Schema(description = "制造单元id")
    private Integer lineId;

    /**
     * 设备id
     */
    @Schema(description = "设备id")
    private Integer deviceId;

    /**
     * 班组id
     */
    @Schema(description = "班组id")
    private Integer teamId;

    /**
     * 条码号
     */
    @Schema(description = "条码号")
    private String code;
}
