package com.yelink.dfs.open.v2.rule.dto;

import com.yelink.dfscommon.constant.dfs.rule.NumberCodeDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 简化的批量编码生成结果DTO
 * 
 * @author AI Assistant
 * @date 2025-08-18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SimpleBatchGenerateResultDTO {

    /**
     * 生成成功的编码列表
     */
    @Schema(description = "生成成功的编码列表")
    private List<String> codes;

    /**
     * 详细信息列表（当includeDetails=true时返回）
     */
    @Schema(description = "详细信息列表，包含编码组成信息")
    private List<NumberCodeDTO> details;

    /**
     * 请求生成数量
     */
    @Schema(description = "请求生成数量")
    private Integer requestedCount;

    /**
     * 实际生成数量
     */
    @Schema(description = "实际生成数量")
    private Integer actualCount;

    /**
     * 是否全部成功
     */
    @Schema(description = "是否全部成功")
    private Boolean allSuccess;

    /**
     * 序列号映射信息
     * key: 编码规则中自增序号的UUID
     * value: 对应的序列号值
     * 用于调用方了解编码规则对应的序列号和UUID，方便调用新接口刷新序列号
     */
    @Schema(description = "序列号映射信息，key为编码规则中自增序号的UUID，value为对应的序列号值")
    private Map<String, Integer> seqMap;

}
