package com.yelink.dfs.open.v1.aksk.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpMethod;

/**
 * @Author：zengzf
 * @Date：2025-07-01
 * @Description：api新增类
 */
@Data
public class OpenApiAddDTO {

    @Schema(name = "需要调用的服务名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String service;
    @Schema(name = "模块", requiredMode = Schema.RequiredMode.REQUIRED)
    private String model;
    @Schema(name = "接口编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String interfaceCode;
    @Schema(name = "接口名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String interfaceName;
    @Schema(name = "请求方式 GET,required = true POST PUT DELETE", requiredMode = Schema.RequiredMode.REQUIRED)
    private String httpMethod;
    @Schema(name = "接口路径", requiredMode = Schema.RequiredMode.REQUIRED)
    private String path;

    public HttpMethod getHttpMethod() {
        return StringUtils.isNotEmpty(httpMethod) ? HttpMethod.valueOf(httpMethod) : null;
    }

}
