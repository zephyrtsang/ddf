package com.yelink.dfs.open.v2.permission.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description:
 * @author: shuang
 * @time: 2020/4/15
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class UserWebSelectDTO {

    /**
     * 用户名，默认登录用户
     */
    @Schema(description = "用户名，不填则默认为当前登录用户")
    private String username;
}
