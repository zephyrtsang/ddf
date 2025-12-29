package com.yelink.dfs.open.v1.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhenghengqiu
 * @Date 2022-05-31 15:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SysTeamBindDTO {

	/**
	 * 班组ID
	 */
	@Schema(description = "班组ID", requiredMode = Schema.RequiredMode.REQUIRED)
	private Integer id;

	/**
	 * 用户ids
	 */
	@Schema(description = "用户ids")
	private String userIds;
}
