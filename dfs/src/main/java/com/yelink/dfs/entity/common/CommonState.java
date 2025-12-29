package com.yelink.dfs.entity.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhuang
 * @description 状态下拉选项实体
 * @Date 2021/4/21
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommonState {
    /**
     * 编码
     */
    @Schema(description = "编码")
    private int code;
    /**
     * 名称
     */
    @Schema(description = "名称")
    private String name;
}
