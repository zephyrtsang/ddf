package com.yelink.dfs.open.v2.rule.dto;

import com.yelink.dfscommon.dto.dfs.GenerateRuleDetailDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description: 编码规则界面交互实体类
 * @Author: sq
 * @Date: 2021/10/10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BatchGenerateRuleDetailDTO extends GenerateRuleDetailDTO {

    /**
     * 批量生成编码的个数
     */
    @Schema(description = "批量生成编码的个数(不填默认为1)")
    private Integer count = 1;

    /**
     * 批量生成编码时是否自动更新自增序号
     */
    @Schema(description = "批量生成编码时是否自动更新自增序号（默认为是，如果为否，在生成编码后，" +
            "需调用/api/v2/open/number_rules/rule/seq/update的对外接口，手动更新自增序号）")
    private Boolean isAutoIncrement = true;

}
