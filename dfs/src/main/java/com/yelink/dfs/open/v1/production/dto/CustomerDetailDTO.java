package com.yelink.dfs.open.v1.production.dto;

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
public class CustomerDetailDTO {

    /**
     * 客户编码
     */
    @Schema(description = "客户编码", requiredMode = Schema.RequiredMode.REQUIRED)
    protected String customerCode;

    /**
     * 客户编码
     */
    @Schema(description = "客户名称", requiredMode = Schema.RequiredMode.REQUIRED)
    protected String customerName;

    /**
     * 客户状态（创建1 生效2 停用3)
     */
    @Schema(description = "客户状态（创建1 生效2 停用3)")
    private Integer cusState;

}
