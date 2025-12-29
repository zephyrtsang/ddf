package com.yelink.dfscommon.dto.dfs;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @Description: 编码规则界面交互实体类
 * @Author: sq
 * @Date: 2021/10/10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GenerateRuleDetailDTO {

    /**
     * 编码规则实体id
     */
    @NotNull(message = "编码规则实体id不能为空")
    @Schema(description = "编码规则实体id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer numberRulesId;

    /**
     * 前端填写的规则实际值
     */
    @NotNull(message = "编码规则详情不能为空")
    @Schema(description = "此对象为编码规则详情(/api/v2/open/number_rules/list?typeCode=)中，prefixDetail字段转换而来的对象", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<RuleDetailDTO> ruleDetailDTOs;

    /**
     * 按XX归一所需的map
     */
    @Schema(description = "编码规则归一方式所需的集合对象,key为归一方式组成信息的编码，value为具体的业务值\n" +
            "如果编码规则没有归一方式可以不传")
    private Map<String, String> relatedMap;

}
