package com.yelink.dfscommon.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 精制消息，跳转小程序信息
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AppMessageDataV2DTO {

    @Schema(description = "applicationId", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private String applicationId;
    /**
     * 路由参数
     * ?id=1&name=123
     */
    @Schema(description = "路由参数")
    private String data;

    /**
     * 展示标题, businessPrincipal中无效
     */
    @Schema(description = "展示标题, 在businessPrincipal中无效")
    private String remark;

}


