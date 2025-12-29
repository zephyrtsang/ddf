package com.yelink.dfs.entity.product.dto.extend;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 物料至美颜色规格扩展字段
 *
 * @author xiong
 * @Date 2022/1/6 11:36
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialZhiMeiColourDTO {
    /**
     * 颜色规格
     */
    private String colorSpecification;
    /**
     * 颜色
     */
    private String color;

}
