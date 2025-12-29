package com.yelink.dfs.entity.approve.config.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

/**
 * @author shiqidi
 */
@Data
@ToString
public class ApproveOuterTemplateDTO {

    /**
     * 外部系统模板ID
     */
    @Schema(description = "外部系统模板ID")
    private String outerTemplateId;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String userName;

}
