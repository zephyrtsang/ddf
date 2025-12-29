package com.yelink.dfscommon.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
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
public class ScanCodeRuleGetDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 标识code
     */
    @Schema(description = "标识code", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "标识code不能为空")
    private String code;

}
