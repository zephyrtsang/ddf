package com.yelink.dfs.open.v2.sys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:13
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AppFacSelectV2DTO {

    /**
     * 小程序id
     */
    @Schema(description = "小程序id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "小程序id不能为空")
    private String appId;

    /**
     * 制造单元id
     */
    @Schema(description = "制造单元id")
    private Integer lineId;

    /**
     * 工单编号
     */
    @Schema(description = "工单编号")
    private String workOrderNumber;

}
