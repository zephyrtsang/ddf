package com.yelink.dfs.service.impl.user;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.user.SysRoleBindPermissionEntity;
import com.yelink.dfs.mapper.user.SysRolePermissionMapper;
import com.yelink.dfs.service.user.SysRolePermissionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author idea
 */
@Slf4j
@Service
public class SysRolePermissionServiceImpl extends ServiceImpl<SysRolePermissionMapper, SysRoleBindPermissionEntity> implements SysRolePermissionService {

}
