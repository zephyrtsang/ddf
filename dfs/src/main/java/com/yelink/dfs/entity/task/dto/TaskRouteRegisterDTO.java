package com.yelink.dfs.entity.task.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 任务路由注册DTO（二开专用）
 * @author dfs-system
 * @date 2025-01-08
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TaskRouteRegisterDTO {

    /**
     * 单据类型(如：workOrder-工单, workOrderMaterialList-工单用料清单)
     */
    @Schema(description = "单据类型", required = true)
    @NotBlank(message = "单据类型不能为空")
    private String orderCategory;

    /**
     * 小程序ID
     */
    @Schema(description = "小程序ID", required = true)
    @NotBlank(message = "小程序ID不能为空")
    private String applicationId;

    /**
     * 路由地址
     */
    @Schema(description = "路由地址", required = true)
    @NotBlank(message = "路由地址不能为空")
    private String routePath;

    /**
     * 接口地址
     */
    @Schema(description = "接口地址", required = true)
    @NotBlank(message = "接口地址不能为空")
    private String apiUrl;

    /**
     * 接口类型：PATH-路径参数, QUERY-查询参数, BODY-请求体参数
     */
    @Schema(description = "接口类型（PATH-路径参数, QUERY-查询参数, BODY-请求体参数）", required = true, allowableValues = "PATH,QUERY,BODY")
    @NotBlank(message = "接口类型不能为空")
    private String apiType;

    /**
     * 路径参数名称(当api_type为PATH时必填)
     */
    @Schema(description = "路径参数名称(当api_type为PATH时必填)")
    private String pathParamName;

    /**
     * 查询参数配置(JSON格式)
     */
    @Schema(description = "查询参数配置(JSON格式)(当api_type为QUERY时必填)")
    private String queryParams;

    /**
     * 请求体参数配置(JSON格式)
     */
    @Schema(description = "请求体参数配置(JSON格式)(当api_type为BODY时必填)")
    private String bodyParams;

    /**
     * 是否为默认路由(0-否, 1-是)，默认为0
     */
    @Schema(description = "是否为默认路由")
    private Integer isDefault = 0;

    /**
     * 优先级(数字越小优先级越高)，默认为100
     */
    @Schema(description = "优先级")
    private Integer priority = 100;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

}
