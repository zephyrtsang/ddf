package com.yelink.dfscommon.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ScanCodeRuleResolverDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 条码
     */
    @Schema(description = "条码")
    private String scanCode;

    /**
     * 标识code
     */
    @Schema(description = "标识code")
    private String ruleCode;

}
