package com.yelink.dfs.open.v1.mongodb.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description: 条件
 * @Author: zengzhengfu
 * @Date: 2023/12/19
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConditionDTO {
    /**
     * 字段名
     */
    @Schema(description = "字段名")
    private String field;
    /**
     * 比较运算符
     */
    @Schema(description = "比较运算符")
    private String operator;
    /**
     * 值
     */
    @Schema(description = "值")
    private Object value;
}
