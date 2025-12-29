package com.yelink.dfs.service.user;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.entity.dfs.SysTeamUserEntity;

import java.util.List;


/**
 * Service
 *
 * @author zhenghengqiu
 * @Date 2022-05-31 16:01
 */
public interface SysTeamUserService extends IService<SysTeamUserEntity> {

    /**
     * 获取班组关联关系列表
     *
     * @param id 用户id
     * @return
     */
    List<SysTeamUserEntity> getTeamsByUserId(Integer id);

    /**
     * 获取班组id列表
     *
     * @param id 用户id
     * @return
     */
    List<Integer> getTeamIdsByUserId(Integer id);

    /**
     * 根据班组ids 获取用户ids
     *
     * @param teamsIds 班组ids
     * @return
     */
    List<Integer> getUsersByTeamIds(List<Integer> teamsIds);

}
