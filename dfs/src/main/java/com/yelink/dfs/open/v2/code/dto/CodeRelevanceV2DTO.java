package com.yelink.dfs.open.v2.code.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author huangxiaocheng
 * @Date 2022-04-13 11:32
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CodeRelevanceV2DTO {

    private static final long serialVersionUID = 1L;

    /**
     * 条码号
     */
	@TableField(value = "code")
	@Schema(description = "条码号", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank
	private String code;

    /**
     * 关联条码
     */
	@TableField(value = "relevance_code")
	@Schema(description = "关联条码", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank
	private String relevanceCode;

}
