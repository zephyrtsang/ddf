package com.yelink.dfscommon.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuang
 * @date 2022/6/21 15:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BatchGenerateCodeReqDTO {

    /**
     * 单号列表
     */
    @Schema(description = "单号列表")
    private List<String> orderNumbers;

    /**
     * 关联类型 (1, "生产流水码", "productFlowCode"),
     *          (2, "生产成品码", "finishedProductCode"),
     *          (3, "采购单品码", "purchaseSingleProductCode"),
     *          (4, "订单流水码", "orderProductCode");
     */
    @Schema(description = "关联类型")
    private Integer type;
}
