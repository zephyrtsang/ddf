package com.yelink.dfs.entity.approve.config.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ApproveFullPathCodeDTO implements Serializable {

    /**
     * 配置的全路径编码
     */
    @Schema(description = "配置的全路径编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "配置的全路径编码不能为空")
    private String fullPathCode;

    @Schema(description = "单据编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "单据编码不能为空")
    private String orderNumber;

    @Schema(description = """
            单据信息对象(附件信息包含在里面)
            附件信息(对应dfs的AppendixEntity类)，示例：
            ```js
            [
                {
                    "fileName": "附件名称(必填，如：图片.png)",
                    "filePath": "附件地址(必填，如：group1/dfs/20251103100207657.png)"
                }
            ]
            ```
            """, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "单据信息不能为空")
    private Object orderObject;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String userName;

}
