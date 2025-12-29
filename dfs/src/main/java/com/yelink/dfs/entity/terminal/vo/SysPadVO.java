package com.yelink.dfs.entity.terminal.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author: Chensn
 * @time: 2021/12/21
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SysPadVO {

    /**
     * Pad MAC地址
     */
    private List<String> macList;

    /**
     * Pad描述
     */
    private String description;

    /**
     * 权限列表
     */
    private List<Integer> permissionList;

}
