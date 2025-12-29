package com.yelink.dfscommon.dto.dfs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 单据下推标识查询DTO
 *
 * @author makejava
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OrderPushDownIdentifierSelectDTO {

    /**
     * 源单据类型
     */
    @Schema(description = "源单据类型")
    private String orderType;

    /**
     * 单据物料行id
     */
    @Schema(description = "单据物料行id")
    private String orderMaterialId;

    /**
     * 批次号
     */
    @Schema(description = "批次号")
    private String batchNumber;

    /**
     * 下推标识状态
     */
    @Schema(description = "下推标识状态(noPushDown-未下推 partPushDown-部分下推 allPushDown-已下推)")
    private String state;

    /**
     * 目标单据类型
     */
    @Schema(description = "目标单据类型")
    private String targetOrderType;

    /**
     * 页码
     */
    @Schema(description = "页码")
    private Integer current = 1;

    /**
     * 每页大小
     */
    @Schema(description = "每页大小")
    private Integer size = 10;

}
