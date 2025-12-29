package com.yelink.dfs.entity.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2022/8/4 20:12
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ProcedureFlowTypeDTO {

    /**
     * 编码
     */
    private String code;
    /**
     * 名称
     */
    private String name;
    /**
     * 单位
     */
    private String unit;

}
