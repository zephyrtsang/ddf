package com.yelink.dfs.open.v1.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhenghengqiu
 * @Date 2022-05-31 15:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SysTeamPageDTO {

	/**
	 * 班组类型
	 */
	@Schema(description = "班组类型 3-生产")
	private Integer teamType;
	@Schema(description = "班组类型,多个逗号分割")
	private String teamTypes;

	/**
	 * 班组编号
	 */
	@Schema(description = "班组编号")
	private String teamCode;

	/**
	 * 班组名称
	 */
	@Schema(description = "班组名称（支持模糊查询）")
	private String teamName;

	/**
	 * 页码
	 */
	@Schema(description = "当前页")
	private Integer current;
	/**
	 * 页数
	 */
	@Schema(description = "每页显示条数")
	private Integer size;

	/**
	 * 班组长账号
	 */
	@Schema(description = "班组长账号")
	private String leaderName;

	/**
	 * 班组长账号或班组成员账号
	 */
	@Schema(description = "班组长账号或班组成员账号")
	private String userName;

	/**
	 * 多个班组编号
	 */
	@Schema(description = "多个班组编号")
	private List<String> teamCodes;

	/**
	 * 班组类型名称(精准查询)
	 */
	@Schema(description = "班组类型名称(精准查询)")
	private String fullTypeDefName;


	/**
	 * 班组类型名称(精准查询)
	 */
	@Schema(description = "工作中心id")
	private Integer workCenterId;
}
