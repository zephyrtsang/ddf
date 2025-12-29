package com.yelink.dfs.entity.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Map;

/**
 * 任务路由结果VO
 * @author dfs-system
 * @date 2025-01-08
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TaskRouteResultVO {

    /**
     * 路由配置ID
     */
    @Schema(description = "路由配置ID")
    private Long configId;

    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    private String orderCategory;

    /**
     * 小程序ID
     */
    @Schema(description = "小程序ID")
    private String applicationId;

    /**
     * 路由地址
     */
    @Schema(description = "路由地址")
    private String routePath;

    /**
     * 完整的接口URL(已解析参数)
     */
    @Schema(description = "完整的接口URL")
    private String fullApiUrl;

    /**
     * 接口类型
     */
    @Schema(description = "接口类型")
    private String apiType;

    /**
     * 解析后的查询参数
     */
    @Schema(description = "解析后的查询参数")
    private Map<String, Object> queryParamsMap;

    /**
     * 解析后的请求体参数
     */
    @Schema(description = "解析后的请求体参数")
    private Map<String, Object> bodyParamsMap;

    /**
     * 是否为默认路由
     */
    @Schema(description = "是否为默认路由")
    private Integer isDefault;

    /**
     * 优先级
     */
    @Schema(description = "优先级")
    private Integer priority;

}
