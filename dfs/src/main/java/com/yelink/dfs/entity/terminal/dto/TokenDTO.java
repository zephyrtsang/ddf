package com.yelink.dfs.entity.terminal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.constraints.NotNull;

/**
 * @author Chensn
 * @Date 2022-11-21
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TokenDTO {

    @NotNull
    @Schema(description = "授权类型,可为client_credentials、password、refresh_token", requiredMode = Schema.RequiredMode.REQUIRED)
    private String grant_type;

    @Schema(description = "用户名")
    private String username;
    @Schema(description = "密码")
    private String password;
    @Schema(description = "客户端id")
    private String client_id;
    @Schema(description = "客户端密钥")
    private String client_secret;
    @Schema(description = "刷新token")
    private String refresh_token;

}
