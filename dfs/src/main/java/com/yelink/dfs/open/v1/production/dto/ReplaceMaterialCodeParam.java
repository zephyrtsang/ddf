package com.yelink.dfs.open.v1.production.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 物料替代方案的替代物料编码参数
 *
 * @author zhuangwq
 * @Date 2022-12-12 09:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReplaceMaterialCodeParam {

    /**
     * 替代物料编码
     */
    @Schema(description = "替代物料编码")
    private String replaceMaterialCode;

}
