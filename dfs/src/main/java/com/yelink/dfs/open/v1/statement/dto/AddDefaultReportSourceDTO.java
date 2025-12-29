package com.yelink.dfs.open.v1.statement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2024/8/19 10:21
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AddDefaultReportSourceDTO {

    /**
     * 数据源类型：dfs、api
     */
    @Schema(description = "数据源类型：dfs、api", requiredMode = Schema.RequiredMode.REQUIRED)
    private String sourceType;
    /**
     * 数据源编码
     */
    @Schema(description = "唯一的数据源编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String sourceCode;
    /**
     * 数据源名称
     */
    @Schema(description = "数据源名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String sourceName;

    /**
     * 数据源描述
     */
    @Schema(description = "数据源描述")
    private String sourceDesc;
    /**
     * api请求路径
     */
    @Schema(description = "api请求路径,数据源类型为api时必传")
    private String apiUrl;
    /**
     * 请求方式：get、post
     */
    @Schema(description = "请求方式：get、post,数据源类型为api时必传")
    private String method;
    /**
     * 请求头
     */
    @Schema(description = "请求头,数据源类型为api时必传")
    private String header;
    /**
     * 请求体
     */
    @Schema(description = "请求体,数据源类型为api时的请求体")
    private String body;

    /**
     * 数据装换脚本类型,js
     */
    @Schema(description = "数据装换脚本类型：js")
    private String scriptType;
    /**
     * 数据装换脚本
     */
    @Schema(description = "数据装换脚本")
    private String transScript;

    /**
     * 请求参数
     */
    @Schema(description = "请求参数,数据源类型为api时的请求参数")
    private List<ManageSourceParamDTO> params;
    /**
     * 响应字段列表
     */
    @Schema(description = "响应字段列表,数据源类型为api时必传")
    private List<ManageSourceFieldDTO> respFields;

}
