package com.yelink.dfs.entity.terminal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: Pad角色绑定关系
 * @author: Chensn
 * @time: 2022/1/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class SysPadBindRoleEntity {
    private Integer id;
    private Integer padId;
    private Integer roleId;
}
