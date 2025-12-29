package com.yelink.dfs.entity.code.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Set;

/**
 * @author yangyang
 * @Description 打印流水码的打印条件
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RelevanceCodeSetDTO {

    /**
     * 单品码列表
     */
    @Schema(description = "单品码列表")
    private Set<String> relevanceCodes;
}
