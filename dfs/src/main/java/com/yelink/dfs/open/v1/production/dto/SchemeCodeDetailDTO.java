package com.yelink.dfs.open.v1.production.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 物料替代方案的方案编号参数
 *
 * @author zhuangwq
 * @Date 2022-12-12 09:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SchemeCodeDetailDTO {

    /**
     * 方案编码
     */
    @Schema(description = "方案编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String schemeCode;

}
