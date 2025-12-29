package com.yelink.dfs.entity.task.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.constraints.NotBlank;


/**
 * 任务关联项 新增/更新
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TaskRelationUpsertDTO {

    /**
     * 单据类型
     */
    @Schema(description = "主单据类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "主单据类型不能为空")
    private String orderCategory;

    /**
     * 单据编码
     */
    @Schema(description = "主单据编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "主单据编码不能为空")
    private String orderNumber;

    @Schema(description = "物料行Id")
    private Long materialLineId;
    /**
     * 关联类型
     */
    @Schema(description = "关联类型,当applicationId为空时，该项必填")
    private String relateType;

    @Schema(description = "applicationId")
    private String applicationId;


    /**
     * 关联id
     */
    @Schema(description = "关联id", required = true)
    @NotBlank(message = "关联id不能为空")
    private String relateId;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String username;







}
