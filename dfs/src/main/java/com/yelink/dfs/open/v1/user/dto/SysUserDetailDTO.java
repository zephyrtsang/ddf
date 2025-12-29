package com.yelink.dfs.open.v1.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/12/12
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SysUserDetailDTO {

    /**
     * id
     */
    @Schema(description = "id")
    private Integer id;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String username;

    /**
     * 用户中文名
     */
    @Schema(description = "用户中文名")
    private String nickname;

}
