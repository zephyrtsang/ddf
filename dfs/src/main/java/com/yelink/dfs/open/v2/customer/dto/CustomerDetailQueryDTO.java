package com.yelink.dfs.open.v2.customer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @author AI Assistant
 * @description 客户档案详情查询DTO
 * @Date 2025-07-25
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class CustomerDetailQueryDTO {

    /**
     * 客户编码
     */
    @Schema(description = "客户编码(优先级比客户id高)")
    private String customerCode;

    /**
     * 客户id
     */
    @Schema(description = "客户id")
    private Integer customerId;

}
