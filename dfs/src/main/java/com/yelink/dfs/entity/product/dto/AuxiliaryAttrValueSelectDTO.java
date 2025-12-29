package com.yelink.dfs.entity.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.constraints.NotBlank;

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
public class AuxiliaryAttrValueSelectDTO {

    /**
     * 特征参数编号
     */
    @Schema(description = "特征参数编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "特征参数编号不能为空")
    private String auxiliaryAttrCode;

    /**
     * 状态（1-显示 2-隐藏）
     */
    @Schema(description = "状态（1-显示 2-隐藏）")
    private Integer state;

    /**
     * 特征值编码
     */
    @Schema(description = "特征值编码（支持模糊查询）")
    private String valueCode;

    /**
     * 特征值名称
     */
    @Schema(description = "特征值名称（支持模糊查询）")
    private String valueName;
}
