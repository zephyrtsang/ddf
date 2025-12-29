package com.yelink.dfs.entity.terminal.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author Chensn
 * @Date 2021-05-10 11:56
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PadPermissionVO {
    /**
     * Pad id
     */
    private Integer id;
    /**
     * Pad-Mac地址
     */
    private String mac;
    /**
     * Pad权限说明
     */
    private String description;
    /**
     * Pad名称
     */
    private String name;
    /**
     * 是否开启免密登录
     */
    private Integer freeLogin;
    /**
     * Pad ID
     */
    private List<String> permissionId;
    /**
     * Pad权限
     */
    private List<String> permissionList;
}
