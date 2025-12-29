package com.yelink.dfs.open.v1.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OperationLogInsertDTO {

    /**
     * 模块名称
     */
    @Schema(description = "模块名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "模块名称不能为空")
    private String module;

    /**
     * 操作类型：登录，新增，更新，删除
     */
    @Schema(description = "操作类型：登录，新增，更新，删除")
    private String type;

    /**
     * 操作描述
     */
    @Schema(description = "操作描述", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "操作描述不能为空")
    private String des;

    /**
     * 操作人账号
     */
    @Schema(description = "操作人账号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "操作人账号不能为空")
    private String username;

    /**
     * 操作人姓名
     */
    @Schema(description = "操作人姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "操作人姓名不能为空")
    private String nickname;

    /**
     * 更新项明细
     */
    @Schema(description = "更新项明细")
    private String changes;

    /**
     * 关联类型
     */
    @Schema(description = "关联类型")
    private String relationType;

    /**
     * 关联编码
     */
    @Schema(description = "关联编码")
    private String relationNumber;

}
