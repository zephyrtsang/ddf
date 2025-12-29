package com.yelink.dfs.entity.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 角色绑定产线关系
 * @author: zhuangwq
 * @time: 2021/5/11
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class SysRoleBindLineEntity {
    private Integer id;
    private Integer lineId;
    private Integer roleId;
}
