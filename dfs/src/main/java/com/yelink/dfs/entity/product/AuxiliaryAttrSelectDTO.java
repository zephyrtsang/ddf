package com.yelink.dfs.entity.product;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/4/22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AuxiliaryAttrSelectDTO extends CommSelectPageDTO {

    /**
     * 特征参数编号
     */
    @Schema(description = "特征参数编号")
    private String auxiliaryAttrCode;

    /**
     * 特征参数名称
     */
    @Schema(description = "特征参数名称")
    private String auxiliaryAttrName;

    /**
     * 状态（1-创建 2-启用 3-停用 4-废弃）
     */
    @Schema(description = "状态（1-创建 2-启用 3-停用 4-废弃）")
    private Integer state;

    /**
     * 状态（1-创建 2-启用 3-停用 4-废弃(可选多个状态，逗号分割)）
     */
    @Schema(description = "状态（1-创建 2-启用 3-停用 4-废弃）(可选多个状态，逗号分割)")
    private String states;

    /**
     * 审批人
     */
    @Schema(description = "审批人")
    private String approver;
    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    private String actualApprover;

    /**
     * 审批状态(可选多个状态,逗号分割)
     */
    @Schema(description = "审批状态(可选多个状态,逗号分割)")
    private String approvalStatus;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createName;

}
