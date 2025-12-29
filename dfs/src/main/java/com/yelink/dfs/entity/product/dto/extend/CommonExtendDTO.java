package com.yelink.dfs.entity.product.dto.extend;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author xiong
 * @Date 2022/1/17 15:06
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CommonExtendDTO {
    /**
     * 颜色规格
     */
    private String colorSpecification;
    /**
     * TB面
     */
    private Boolean tbSurface;
    /**
     * 拼版数
     */
    private Integer makeUpQuantity;

}
