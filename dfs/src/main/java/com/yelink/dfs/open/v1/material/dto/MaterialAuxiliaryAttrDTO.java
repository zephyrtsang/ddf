package com.yelink.dfs.open.v1.material.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2021-03-08 09:32
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialAuxiliaryAttrDTO {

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
     * 备注
     */
    @Schema(description = "备注")
    protected String remark;


}
