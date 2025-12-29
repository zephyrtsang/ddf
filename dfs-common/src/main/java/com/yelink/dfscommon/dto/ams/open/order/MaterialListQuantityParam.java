package com.yelink.dfscommon.dto.ams.open.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author zengzhengfu
 * @Date 2021-03-26 18:33
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialListQuantityParam {

    /**
     * 生产工单用料清单
     */
    @Schema(description = "生产工单用料清单", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer materialListMaterialId;

    /**
     * 实际数量
     */
    @Schema(description = "实际数量")
    private BigDecimal actualQuantity;

    /**
     * 退料数量
     */
    @Schema(description = "退料数量")
    private BigDecimal returnQuantity;

//    /**
//     * 已下推数量
//     */
//    @Schema(description = "已下推数量")
//    private BigDecimal pushDownQuantity;

    /**
     * 累计补料出库数
     */
    @Schema(description = "累计补料出库数")
    private BigDecimal totalMaterialIssued;


}




