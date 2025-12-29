package com.yelink.dfs.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.terminal.AppsEntity;
import com.yelink.dfs.entity.user.SysPermissionEntity;
import com.yelink.dfs.entity.user.SysRoleAppEntity;
import com.yelink.dfs.entity.user.SysRoleBindPermissionEntity;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

/**
 * @author idea
 */
@Repository
public interface SysRoleAppMapper extends BaseMapper<SysRoleAppEntity> {


}
