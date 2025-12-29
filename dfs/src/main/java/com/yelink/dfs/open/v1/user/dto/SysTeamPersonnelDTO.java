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
public class SysTeamPersonnelDTO {

	/**
	 * 班组ids
	 */
	@Schema(description = "班组ids", requiredMode = Schema.RequiredMode.REQUIRED)
	private String teamIds;
	/**
	 * 组员和临时组员ids
	 */
	@Schema(description = "组员和临时组员ids", requiredMode = Schema.RequiredMode.REQUIRED)
	private String userIds;
	/**
	 *班组长ids
	 */
	@Schema(description = "班组长ids", requiredMode = Schema.RequiredMode.REQUIRED)
	private String leaderIds;
	/**
	 *工单号/作业工单号
	 */
	@Schema(description = "工单号/作业工单号")
	private String orderNumber;
	/**
	 *是否有开启作业工单
	 */
	@Schema(description = "是否有开启作业工单")
	private Boolean isOperation;
}
