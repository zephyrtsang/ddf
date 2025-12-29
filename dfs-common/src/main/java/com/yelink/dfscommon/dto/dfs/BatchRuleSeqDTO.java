package com.yelink.dfscommon.dto.dfs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 前端传递的编码规则实体类，后台根据传递的对象生成对应的编码
 * @author: zhuangwq
 * @create: 2022-09-22 16:34
 **/
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BatchRuleSeqDTO extends RuleSeqDTO {

    /**
     * 批量生成编码的个数
     */
    @Schema(description = "批量生成编码的个数")
    private Integer count;

    /**
     * 批量生成编码时是否自动更新自增序号
     */
    @Schema(description = "批量生成编码时是否自动更新自增序号（默认为是，如果为否，在生成编码后，" +
            "需调用/api/v1/open/numberRules/rule/seq/update/new的对外接口，手动更新自增序号）")
    private Boolean isAutoIncrement = true;

}
