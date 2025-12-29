package com.yelink.dfs.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.order.WorkOrderTeamEntity;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;

import java.util.List;

/**
 * SysTeamMapper
 *
 * @author zhenghengqiu
 * @Date 2022-05-31 15:59
 */
public interface SysTeamMapper extends BaseMapper<SysTeamEntity> {

    /**
     * 获取默认投产班组的详请
     *
     * @param teamIds 班组ids
     */
    List<WorkOrderTeamEntity> getDefaultPersonnelList(List<Integer> teamIds);

    /**
     * 根据用户ID查询岗位信息
     * @param userIdList
     * @return
     */
    List<WorkOrderTeamEntity> getPostInfos(List<Integer> userIdList);

    Page<SysTeamEntity> getList(String sql, Page<Object> page);
}
