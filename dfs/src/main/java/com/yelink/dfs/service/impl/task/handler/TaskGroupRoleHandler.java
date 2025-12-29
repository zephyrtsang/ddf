package com.yelink.dfs.service.impl.task.handler;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.entity.user.SysRoleEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.entity.user.SysUserRoleEntity;
import com.yelink.dfs.service.user.SysRoleService;
import com.yelink.dfs.service.user.SysUserRoleService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.sdk.task.constant.TaskGroupTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * 角色用户组
 * @author idea
 */
@Slf4j
@Service
public class TaskGroupRoleHandler implements TaskGroupHandler{

    @Resource
    private SysRoleService roleService;
    @Resource
    private SysUserRoleService userRoleService;
    @Resource
    private SysUserService userService;
    @Override
    public TaskGroupTypeEnum groupEnum() {
        return TaskGroupTypeEnum.ROLE;
    }

    @Override
    public void verifyGroup(Map<String, List<String>> groups) {
        List<String> usernames = groups.values().stream().flatMap(Collection::stream).distinct().collect(Collectors.toList());
        List<SysUserEntity> users = userService.getListByUserNames(usernames);
        Map<String, Integer> userNameIdMap = users.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getId));
        // 角色
        List<SysRoleEntity> roles = roleService.lambdaQuery().in(SysRoleEntity::getName, groups.keySet()).list();
        Map<String, SysRoleEntity> roleNameMap = roles.stream().collect(Collectors.toMap(SysRoleEntity::getName, Function.identity()));

        for (Map.Entry<String, List<String>> group : groups.entrySet()) {
            String roleName = group.getKey();
            SysRoleEntity role = roleNameMap.get(roleName);
            if(role == null) {
                throw new ResponseException(String.format("角色：[%s]不存在", roleName));
            }
            // 该角色的用户
            List<SysUserRoleEntity> ruleUsers = userRoleService.lambdaQuery().eq(SysUserRoleEntity::getRoleId, role.getId()).list();
            Set<Integer> existUserIdSet = ruleUsers.stream().map(SysUserRoleEntity::getUserId).collect(Collectors.toSet());
            for (String inputUsername : group.getValue()) {
                Integer userId = userNameIdMap.get(inputUsername);
                if(userId == null) {
                    throw new ResponseException(String.format("用户：[%s]不存在", inputUsername));
                }
                if(!existUserIdSet.contains(userId)) {
                    throw new ResponseException(String.format("用户：[%s]不属于角色：[%s]", inputUsername, roleName));
                }
            }
        }
    }

    @Override
    public List<String> visibleRang(String username) {
        SysUserEntity user = userService.getUserByUsername(username);
        if(user == null) {
            return Collections.emptyList();
        }
        List<SysUserRoleEntity> userRoles = userRoleService.lambdaQuery().eq(SysUserRoleEntity::getUserId, user.getId()).list();
        List<Integer> roleIds = userRoles.stream().map(SysUserRoleEntity::getRoleId).distinct().collect(Collectors.toList());
        if(CollUtil.isEmpty(roleIds)) {
            return Collections.emptyList();
        }
        return roleService.listByIds(roleIds).stream().map(SysRoleEntity::getName).collect(Collectors.toList());
    }
}

