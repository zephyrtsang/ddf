package com.yelink.dfs.service.impl.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.user.SysTeamBindWarehouseEntity;
import com.yelink.dfs.mapper.user.SysTeamBindWarehouseMapper;
import com.yelink.dfs.service.user.SysTeamBindWarehouseService;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SysTeamBindWarehouseServiceImpl extends ServiceImpl<SysTeamBindWarehouseMapper, SysTeamBindWarehouseEntity> implements SysTeamBindWarehouseService {


    @Override
    public List<SysTeamBindWarehouseEntity> getWarehouseByTeams(List<Integer> teamList) {
        if (CollectionUtils.isEmpty(teamList)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<SysTeamBindWarehouseEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(SysTeamBindWarehouseEntity::getTeamId, teamList);
        return this.list(queryWrapper);
    }

    @Override
    public List<Integer> getTeamsByWarehouseId(Integer warehouseId) {
        LambdaQueryWrapper<SysTeamBindWarehouseEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysTeamBindWarehouseEntity::getWarehouseId, warehouseId);
        return this.list(queryWrapper).stream().map(SysTeamBindWarehouseEntity::getTeamId).collect(Collectors.toList());

    }
}
