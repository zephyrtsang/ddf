package com.yelink.dfs.entity.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 公共下拉选项实体
 * @author: zengfu
 * @create: 2020-07-02 14:21
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommonType {
    private Object code;
    private Object name;
    private Object type;
}
