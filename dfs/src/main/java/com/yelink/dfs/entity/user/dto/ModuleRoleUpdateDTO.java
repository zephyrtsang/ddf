package com.yelink.dfs.entity.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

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
public class ModuleRoleUpdateDTO {

    /**
     * 模块编码
     */
    private String moduleCode;

    /**
     * 角色名
     */
    private List<String> roleNames;

}
