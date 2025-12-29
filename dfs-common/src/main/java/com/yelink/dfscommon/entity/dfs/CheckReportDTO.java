package com.yelink.dfscommon.entity.dfs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author Chensn
 * @date 2022/5/25 19:40
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CheckReportDTO {
    private Integer id;
    private String workOrderNumber;
    private Double inputCount;
    private Double finishCount;
    private String orderNumber;
    /**
     * 关联类型 (1, "生产流水码", "productFlowCode"),
     *          (2, "生产成品码", "finishedProductCode"),
     *          (3, "采购单品码", "purchaseSingleProductCode"),
     *          (4, "订单流水码", "orderProductCode");
     */
    @Schema(description = "关联类型")
    private Integer type;
}
