package com.yelink.dfs.entity.code.dto;

import com.yelink.dfs.entity.code.ScanCodeRuleResolverEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ScanCodeRuleFieldDTO {

    @Schema(hidden = true)
    private static final long serialVersionUID = 1L;

    /**
     * 序号
     */
    @Schema(description = "序号")
    private Integer seq;

    /**
     * 字段编码
     */
    @Schema(description = "字段编码")
    private String fieldCode;

    /**
     * 自定义规则列表
     */
    @Schema(description = "自定义规则列表")
    private List<ScanCodeRuleResolverEntity> resolverEntities;

}
