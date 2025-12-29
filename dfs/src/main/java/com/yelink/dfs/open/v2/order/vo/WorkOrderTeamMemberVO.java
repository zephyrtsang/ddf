package com.yelink.dfs.open.v2.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 工单绑定的班组成员列表
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderTeamMemberVO {
    /**
     * 关联资源id
     */
    @Schema(description = "班组成员角色id")
    private Integer teamRoleId;
    /**
     * 班组成员
     */
    @Schema(description = "班组成员")
    private String memberUserName;
}
