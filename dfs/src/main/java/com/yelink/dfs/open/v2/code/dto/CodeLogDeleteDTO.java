package com.yelink.dfs.open.v2.code.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author huangxiaocheng
 * @Date 2022-04-13 11:32
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CodeLogDeleteDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 条码日志ID列表
     */
	@Schema(description = "条码日志ID列表", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotEmpty
	private List<Integer> ids;

}
