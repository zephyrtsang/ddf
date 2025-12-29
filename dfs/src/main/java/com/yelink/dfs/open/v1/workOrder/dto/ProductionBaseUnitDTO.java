package com.yelink.dfs.open.v1.workOrder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/11/9
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ProductionBaseUnitDTO {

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


}
