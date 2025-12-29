package com.yelink.dfs.open.v2.rule.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Map;

/**
 * 用于刷新编码规则自增序号
 *
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class NumberRuleSeqRefreshSeqDTO {

    /**
     * 编码规则实体id
     */
    @Schema(description = "所选择的编码规则id实例")
    private Integer numberRulesId;

    /**
     * 按XX归一所需的map
     */
    @Schema(description = "编码规则按XX归一所需的map")
    private Map<String, String> relatedMap;

    /**
     * 需要刷新序号的UUID和值的映射
     * key: uuid
     * value: 需要设置的序号值
     */
    @Schema(description = "需要刷新序号的UUID和值的映射，可从获取编码规则的接口中获取")
    private Map<String, Integer> seqMap;

}
