package com.yelink.dfs.open.v1.capacity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liangyurong
 * @date 2022-09-19
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CapacitySelectDTO {

    /**
     * 产能类型
     */
    @Schema(description = "产能类型,允许取值为\n" +
            "lineCapacity : 制造单元产能\n" +
            "deviceCapacity : 设备产能\n" +
            "teamCapacity : 班组产能")
    private String productBasicUnitType;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 生产基本单元id
     */
    @Deprecated
    @Schema(description = "生产基本单元id,字段废弃，建议使用productBasicUnitIds")
    private Integer productBasicUnitId;

    /**
     * 生产基本单元id
     */
    @Schema(description = "生产基本单元id")
    private List<Integer> productBasicUnitIds;

}
