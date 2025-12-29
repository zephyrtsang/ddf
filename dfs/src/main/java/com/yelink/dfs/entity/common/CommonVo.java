package com.yelink.dfs.entity.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhuang
 * @description 物料、bom状态改变时，通用返回的对象
 * @Date 2021/4/22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommonVo {
    private Integer id;
    private Integer state;
    private String code;
    private String name;
}
