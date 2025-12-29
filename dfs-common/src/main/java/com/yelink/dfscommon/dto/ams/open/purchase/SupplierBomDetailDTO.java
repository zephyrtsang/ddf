package com.yelink.dfscommon.dto.ams.open.purchase;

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
 * @Date: 2022/9/24
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SupplierBomDetailDTO {

    /**
     * 物料清单单号
     */
    @Schema(description = "物料清单单号", requiredMode = Schema.RequiredMode.REQUIRED)
    protected String bomNum;

}
