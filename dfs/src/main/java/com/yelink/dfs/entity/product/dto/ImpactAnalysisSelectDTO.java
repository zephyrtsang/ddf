package com.yelink.dfs.entity.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @Description 工艺数据分析返回dto
 * @Date 2023/2/1 16:05
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ImpactAnalysisSelectDTO {

    /**
     * 工艺编号
     */
    private String craftCode;

    /**
     * 单据类型
     */
    private String orderType;

    /**
     * 当前页
     */
    private Integer current;

    /**
     * 当前页条数
     */
    private Integer size;

    /**
     * bom编号
     */
    private String bomNum;
}
