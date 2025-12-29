package com.yelink.dfs.entity.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yejiarun
 * @date 2021/8/4 19:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class InspectCompareDTO {

    /**
     * 字段
     */
    private String code;

    /**
     * 字段名
     */
    private String name;

    /**
     * 字段类型
     */
    private String type;
}
