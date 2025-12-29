package com.yelink.dfs.entity.terminal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: Pad权限绑定关系
 * @author: Chensn
 * @time: 2021/5/11
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class SysPadBindPermissionEntity {
    private Integer id;
    private String permissionId;
    private Integer padId;
}
