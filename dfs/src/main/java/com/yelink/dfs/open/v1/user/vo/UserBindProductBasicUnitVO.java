package com.yelink.dfs.open.v1.user.vo;

import com.yelink.dfscommon.dto.dfs.push.WorkCenterVO;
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
public class UserBindProductBasicUnitVO {

	@Schema(description = "用户名")
	private String username;

	@Schema(description = "姓名")
	private String nickname;

	@Schema(description = "用户角色id")
	private Integer roleId;

	@Schema(description = "该角色关联的工作中心列表")
	private List<WorkCenterVO> workCenterVOS;

}
