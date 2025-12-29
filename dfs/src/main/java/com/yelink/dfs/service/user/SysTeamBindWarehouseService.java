package com.yelink.dfs.service.user;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.user.SysTeamBindWarehouseEntity;

import java.util.List;


/**
 * Service
 *
 * @author zhenghengqiu
 * @Date 2022-05-31 16:01
 */
public interface SysTeamBindWarehouseService extends IService<SysTeamBindWarehouseEntity> {


    /**
     * 根据用户-班组列表获取班组-仓库列表
     *
     * @param teamUserList 用户-班组列表
     * @return
     */
    List<SysTeamBindWarehouseEntity> getWarehouseByTeams(List<Integer> teamUserList);

    /**
     * 根据仓库id 获取班组id列表
     *
     * @param warehouseId
     * @return
     */
    List<Integer> getTeamsByWarehouseId(Integer warehouseId);

}
