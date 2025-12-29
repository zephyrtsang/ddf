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
public class SeparatorDTO {

    /**
     * 符号
     */
    private String code;

    /**
     * 符号名称
     */
    private String name;

}
