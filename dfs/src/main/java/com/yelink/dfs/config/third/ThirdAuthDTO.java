package com.yelink.dfs.config.third;

import com.yelink.dfs.entity.user.SysUserEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description: 第三方认证实体
 * @Author: zengzhengfu
 * @Date: 2023/12/8
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ThirdAuthDTO {

    private SysUserEntity principal;
    private String token;

}
