package com.yelink.dfscommon.dto.pushdown.item;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 单据大类开启/关闭DTO
 *
 * @author idea
 */
@Data
public class OrderCategoryEnableDTO {

    /**
     * 单据类型编码
     */
    @Schema(description = "单据类型编码")
    @NotBlank(message = "单据类型编码不能为空")
    private String orderCategory;

    /**
     * 是否启用（true-开启，false-关闭）
     */
    @Schema(description = "是否启用（true-开启，false-关闭）")
    @NotNull(message = "启用状态不能为空")
    private Boolean enable;

}

