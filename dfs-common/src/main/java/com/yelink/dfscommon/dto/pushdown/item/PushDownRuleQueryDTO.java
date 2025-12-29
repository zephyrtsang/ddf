package com.yelink.dfscommon.dto.pushdown.item;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 下推规则查询DTO
 * 根据上游单据类型和下游单据类型查询下推规则列表
 *
 * @author idea
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PushDownRuleQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 上游单据类型编码
     */
    @Schema(description = "上游单据类型编码")
    @NotBlank(message = "上游单据类型编码不能为空")
    private String upstreamOrderCategory;

    /**
     * 下游单据类型编码
     */
    @Schema(description = "下游单据类型编码")
    @NotBlank(message = "下游单据类型编码不能为空")
    private String downstreamOrderCategory;

}

