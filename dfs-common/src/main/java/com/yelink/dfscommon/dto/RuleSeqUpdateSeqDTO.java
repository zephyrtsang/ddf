package com.yelink.dfscommon.dto;

import com.yelink.dfscommon.dto.dfs.GenerateRuleDetailDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Map;

/**
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RuleSeqUpdateSeqDTO extends GenerateRuleDetailDTO {

    /**
     * 需要刷新序号的UUID和值的映射
     * key: uuid
     * value: 需要设置的序号值
     */
    @Schema(description = "需要刷新序号的UUID和值的映射")
    private Map<String, Integer> seqMap;

    /**
     * 单个UUID(已废弃,请使用seqMap)
     * @deprecated
     */
    @Deprecated
    @Schema(description = "自动生成序号所需id，用于找到对应的自增序号(已废弃,请使用seqMap)")
    private String uuid;

    /**
     * 单个值(已废弃,请使用seqMap)
     * @deprecated
     */
    @Deprecated
    @Schema(description = "单个值(已废弃,请使用seqMap)")
    private Integer value;
}
