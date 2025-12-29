package com.yelink.dfs.entity.alarm.dto;

import com.yelink.dfs.entity.user.SysUserEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yangyang
 * @Date 2021/11/5 12:27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class UserVo {
    /**
     * 角色分类用户
     */
    private Integer id;
    private String nickname;
    private List<SysUserEntity> users;
}
