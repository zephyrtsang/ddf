package com.yelink.dfs.entity.common;

import com.yelink.dfs.service.impl.common.WorkPropertise;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * 对外请求接口所需的请求对象
 *
 * @author zhaungwq
 */
@Data
@Schema
@Builder
public class ExtRequestReq {

    @Schema(description = "对外接口配置")
    private ExtApiConfig extApiConfig;
    @Schema(description = "url参数")
    private Map<String, String> param;
    @Schema(description = "body")
    private Object body;
    @Schema(description = "当前登录的token")
    private String token;

    public String getIOTUrl() {
        // 走IOT的网关拼接路径
        WorkPropertise workPropertise = com.yelink.dfs.utils.SpringUtil.getBean(WorkPropertise.class);
        // 拼接url
        return StringUtils.isNotEmpty(extApiConfig.getPath()) ? workPropertise.getServiceUrl().concat(extApiConfig.getPath()) : extApiConfig.getPath();
    }

    public String getDFSUrl() {
        // 走DFS网关拼接路径
        WorkPropertise workPropertise = com.yelink.dfs.utils.SpringUtil.getBean(WorkPropertise.class);
        String dfsUrl = workPropertise.getServiceUrl().replace("8301", "8080/factory/v1");
        // 拼接url
        return StringUtils.isNotEmpty(extApiConfig.getPath()) ? dfsUrl.concat(extApiConfig.getPath()) : extApiConfig.getPath();
    }

}
