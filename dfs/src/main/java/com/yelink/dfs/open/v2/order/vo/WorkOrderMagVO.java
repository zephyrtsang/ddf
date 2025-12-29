package com.yelink.dfs.open.v2.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 工单绑定的计划员对象
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderMagVO {
    /**
     * 计划员真实姓名
     */
    @Schema(description = "计划员真实姓名")
    private String magNickname;

    /**
     * 计划员手机号
     */
    @Schema(description = "计划员手机号")
    private String magPhone;

    /**
     * 计划员账号
     */
    @Schema(description = "计划员账号")
    private String magName;
}
