package com.yelink.dfs.entity.common;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

/**
 * DFS对外接口配置
 *
 * @author zhuangwq
 */
@Component
@Data
@TableName("dfs_config_open_api")
public class ExtApiConfig {

    @Schema(description = "需要调用的服务名")
    private String service;
    @Schema(description = "模块")
    private String model;
    @Schema(description = "接口编号")
    private String interfaceCode;
    @Schema(description = "接口名称")
    private String interfaceName;
    @Schema(description = "请求方式 GET POST PUT DELETE")
    private String httpMethod;
    @Schema(description = "接口路径")
    private String path;
    @Schema(description = "接口提交方式")
    @TableField(exist = false)
    private MediaType mediaType;

    public HttpMethod getHttpMethod() {
        return StringUtils.isNotEmpty(httpMethod) ? HttpMethod.valueOf(httpMethod) : null;
    }

    public MediaType getMediaType() {
        return mediaType == null ? MediaType.APPLICATION_JSON_UTF8 : mediaType;
    }
}
