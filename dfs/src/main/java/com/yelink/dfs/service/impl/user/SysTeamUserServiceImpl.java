package com.yelink.dfs.service.impl.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.mapper.user.SysTeamUserMapper;
import com.yelink.dfs.service.user.SysTeamUserService;
import com.yelink.dfscommon.entity.dfs.SysTeamUserEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhenghengqiu
 * @Date 2022-05-31 16:01
 */
@Service
public class SysTeamUserServiceImpl extends ServiceImpl<SysTeamUserMapper, SysTeamUserEntity> implements SysTeamUserService {

    @Override
    public List<SysTeamUserEntity> getTeamsByUserId(Integer id) {
        LambdaQueryWrapper<SysTeamUserEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysTeamUserEntity::getUserId, id);
        return this.list(queryWrapper);
    }

    @Override
    public List<Integer> getTeamIdsByUserId(Integer id) {
        LambdaQueryWrapper<SysTeamUserEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysTeamUserEntity::getUserId, id);
        List<SysTeamUserEntity> list = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        return list.stream().map(SysTeamUserEntity::getTeamId).collect(Collectors.toList());
    }

    @Override
    public List<Integer> getUsersByTeamIds(List<Integer> teamsIds) {
        if (CollectionUtils.isEmpty(teamsIds)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<SysTeamUserEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(SysTeamUserEntity::getTeamId, teamsIds);
        List<SysTeamUserEntity> list = this.list(queryWrapper);
        return list.stream().map(SysTeamUserEntity::getUserId).collect(Collectors.toList());
    }
}
