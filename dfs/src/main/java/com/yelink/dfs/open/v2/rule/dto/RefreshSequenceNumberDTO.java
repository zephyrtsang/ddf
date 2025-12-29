package com.yelink.dfs.open.v2.rule.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 刷新序列号DTO
 * 
 * @author AI Assistant
 * @date 2025-08-18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RefreshSequenceNumberDTO {

    /**
     * 编码规则ID（与ruleType二选一）
     */
    @Schema(description = "编码规则ID，与ruleType二选一", example = "123")
    private Integer ruleId;

    /**
     * 编码规则类型（与ruleId二选一）
     * 传入类型时，系统自动使用该类型下的默认编码规则
     */
    @Schema(description = "编码规则类型，与ruleId二选一，系统自动使用该类型下的默认编码规则", example = "21")
    private String ruleType;

    /**
     * 归一参数映射
     * 用于编码规则的归一逻辑，如按工单归一、按供应商归一等
     */
    @Schema(description = "归一参数映射，用于编码规则的归一逻辑", 
                     example = "{\"workOrder\": \"WO20250818001\", \"supplier\": \"SUP001\"}")
    private Map<String, String> groupingParams;

    /**
     * 目标序列号值（与targetSeqValues二选一）
     * 用于单个序列号刷新，会将编码规则中所有自增序号都设置为此值
     */
    @Schema(description = "目标序列号值，与targetSeqValues二选一，用于单个序列号刷新", example = "100")
    @Min(value = 0, message = "目标序列号值必须大于等于0")
    private Integer targetSeqValue;

    /**
     * 目标序列号值映射（与targetSeqValue二选一）
     * key: 编码规则中自增序号的UUID
     * value: 对应的目标序列号值
     * 用于批量序列号刷新，可直接使用批量生成接口返回的seqMap
     */
    @Schema(description = "目标序列号值映射，与targetSeqValue二选一，key为编码规则中自增序号的UUID，value为对应的目标序列号值",
                     example = "{\"uuid-12345-67890\": 100, \"uuid-98765-43210\": 50}")
    private Map<String, Integer> targetSeqValues;
}
