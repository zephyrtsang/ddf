package com.yelink.dfs.open.v1.approve.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SubmitApproveDTO {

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
            """)
    private Object orderObject;

    /**
     * 提交人账号
     */
    @Schema(description = "提交人账号")
    private String userName;

    /**
     * 审批类型，0关闭,1:系统审批,2:企微审批(若未指定，则取审批配置的值)
     */
    @Schema(description = "审批类型")
    private Integer approveType;

    /**
     * 审批人账号，系统审批时必填
     */
    @Schema(description = "审批人账号，系统审批时必填")
    private String approverId;
}
