package com.yelink.dfs.open.v2.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderProcedureQueryDTO {

    /**
     * 工序id
     */
    @Schema(description = "工序id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "工序id不能为空")
    private Integer procedureId;

    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer current;

    /**
     * 每页大小
     */
    @Schema(description = "每页大小")
    private Integer size;

    /**
     * 用户名，默认登录用户
     */
    @Schema(description = "用户名，默认登录用户")
    private String username;
}
