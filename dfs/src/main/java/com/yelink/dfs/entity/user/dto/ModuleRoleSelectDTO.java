package com.yelink.dfs.entity.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 导入方式添加的用户信息
 * @author: shuang
 * @time: 2022/10/21
 */
@Builder
@Data
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
public class ModuleRoleSelectDTO {

    /**
     * 当前页
     */
    private Integer current;

    /**
     * 当前页条数
     */
    private Integer size;

    /**
     * 模块编码
     */
    private String moduleCode;

}
