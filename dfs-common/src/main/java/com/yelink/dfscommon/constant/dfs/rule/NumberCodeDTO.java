package com.yelink.dfscommon.constant.dfs.rule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author yijx
 * @Date 2021/9/28 11:05
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class NumberCodeDTO {
    /**
     * 编码规则组成信息
     */
    private List<NumberRuleCodeDTO> prefixValueList;

    /**
     * 编码
     */
    private String code;

    /**
     * 序列号(已废弃,请使用seqMap)
     * @deprecated
     */
    @Deprecated
    private Integer seq;

    /**
     * 序列号Map
     * key: uuid (用于标识不同的AUTO_INCREMENT_TYPE)
     * value: 对应的seq值
     */
    private Map<String, Integer> seqMap;

    /**
     * 获取拼接的字符串
     *
     * @return
     */
    public String getCode() {
        if (StringUtils.hasText(code)) {
            return code;
        }
        StringBuilder stringBuilder = new StringBuilder();
        if (!CollectionUtils.isEmpty(prefixValueList)) {
            prefixValueList.forEach(prefix -> stringBuilder.append(prefix.getValue()));
        }
        return stringBuilder.toString();
    }

    /**
     * 编码规则类型名称
     */
    private String ruleTypeName;

}
