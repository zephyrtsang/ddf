package com.yelink.dfs.entity.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 密码重置DTO
 *
 * @author Chensn
 * @Date 2022-09-17 15:37
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ResetPasswordDTO {
    /**
     * 新密码
     */
    String newPassword;
    /**
     * 重置账户
     */
    String userAccount;

}
