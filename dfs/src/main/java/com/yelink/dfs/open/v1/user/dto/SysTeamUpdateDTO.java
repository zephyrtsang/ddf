package com.yelink.dfs.open.v1.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class SysTeamUpdateDTO {

	private static final long serialVersionUID = 1L;

    /**
     * 班组ID
     */
	@Schema(description = "班组ID", requiredMode = Schema.RequiredMode.REQUIRED)
	private Integer id;

    /**
     * 班组类型 1-仓管，2-生管，3-生产，4-质检，5-维修，6-设备维护
     */
	@Schema(description = "班组类型 3-生产", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotNull(message = "班组类型不能为空")
	private Integer teamType;

    /**
     * 班组编号
     */
	@Schema(description = "班组编号", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank(message = "班组编号不能为空")
	private String teamCode;

    /**
     * 班组名称
     */
	@Schema(description = "班组名称", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank(message = "班组名称不能为空")
	private String teamName;

    /**
     * 备注
     */
	@Schema(description = "备注")
	private String remark;

    /**
     * 修改人
     */
	@Schema(description = "修改人")
	private String updateBy;

	/**
	 * 班组长账号
	 */
	@Schema(description = "班组长账号", requiredMode = Schema.RequiredMode.REQUIRED)
	private String leaderName;

	/**
	 * 新增关联的工作中心
	 */
	@Schema(description = "新增关联的工作中心")
	private List<Integer> addWorkCenterIds;

	/**
	 * 删除关联的工作中心
	 */
	@Schema(description = "删除关联的工作中心")
	private List<Integer> deleteWorkCenterIds;

}
