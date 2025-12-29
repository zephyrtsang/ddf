package com.yelink.dfs.open.v1.mongodb.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @Description: 排序
 * @Author: zengzhengfu
 * @Date: 2023/12/19
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SortDTO {
    /**
     * 字段名
     */
    @Schema(description = "字段名")
    private String field;
    /**
     * 排序 asc-升序/desc-降序
     */
    @Schema(description = "排序 asc-升序/desc-降序")
    private String method;
}
