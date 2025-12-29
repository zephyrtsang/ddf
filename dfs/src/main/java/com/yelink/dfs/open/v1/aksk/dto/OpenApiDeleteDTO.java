package com.yelink.dfs.open.v1.aksk.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Author：zengzf
 * @Date：2025-07-01
 * @Description：api新增类
 */
@Data
public class OpenApiDeleteDTO {

    @Schema(name = "需要调用的服务名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String service;
    @Schema(name = "模块", requiredMode = Schema.RequiredMode.REQUIRED)
    private String model;
    @Schema(name = "接口编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String interfaceCode;

}
