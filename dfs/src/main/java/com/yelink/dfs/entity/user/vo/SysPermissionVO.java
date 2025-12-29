package com.yelink.dfs.entity.user.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @Date 2021-05-10 11:56
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SysPermissionVO {
    /**
     * 权限ID
     */
    private String functionId;
    /**
     * 操作功能（增删改查）
     */
    private String function;
    /**
     * 是否选择
     */
    private Boolean isChecked;
    /**
     * 权限路径
     */
    private String path;

    /**
     * 扩展字段 （换行-lineFeed）
     */
    private String extend;

    /**
     * 是否为系统字段
     */
    private Boolean isSysData;

}
