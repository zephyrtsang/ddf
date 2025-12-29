package com.yelink.dfscommon.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhuang
 * @description 删除单据的查询条件
 * @Date 2021/4/22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FilteringCriteriaDto {

    /**
     * 筛选字段
     */
    @Schema(description = "筛选字段")
    private String code;

    /**
     * 筛选类型
     */
    @Schema(description = "筛选类型")
    private String type;

    /**
     * 筛选值
     */
    @Schema(description = "筛选值")
    private String value;

}
