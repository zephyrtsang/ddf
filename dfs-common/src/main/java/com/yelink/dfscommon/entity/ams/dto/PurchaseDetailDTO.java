package com.yelink.dfscommon.entity.ams.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseDetailDTO {

    /**
     * 采购单号
     */
    @Schema(description = "采购单号", requiredMode = Schema.RequiredMode.REQUIRED)
    protected String purchaseCode;

}
