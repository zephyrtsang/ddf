package com.yelink.dfs.entity.sys;

import lombok.Data;

/**
 * @author zhuang
 * @description dfs库中不能删除的表列表
 * @Date 2021/4/25
 */
@Data
public class CleanableTableVo {
    private Integer id;
    private String tableName;
}
