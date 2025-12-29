package com.yelink.dfs.open.v2.common.config.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @description 物料扩展字段VO
 * @Date 2021/5/26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ColumnConfSelectDTO {

    @Schema(description = "模块类型编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String modelType;

    @Schema(description = "用户名")
    private String username;


}
