package com.yelink.dfscommon.dto.ams.open.subcontract;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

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
public class SubcontractOrderDetailSelectDTO {

    /**
     * 委外订单号
     */
    @Schema(description = "委外订单号")
    private String subcontractOrderNumber;

}
