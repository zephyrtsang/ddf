package com.yelink.dfs.entity.barcode.dto;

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
public class RuleStateDTO {

    /**
     * 字段
     */
    private Integer code;

    /**
     * 字段名
     */
    private String name;
}
