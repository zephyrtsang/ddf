package com.yelink.dfs.service.user;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.user.SysRoleProductionBasicUnitEntity;

import java.util.List;


/**
 * Service
 *
 * @author zhenghengqiu
 * @Date 2022-05-31 16:01
 */
public interface SysRoleProductionBasicUnitService extends IService<SysRoleProductionBasicUnitEntity> {


    /**
     *  获取权限隔离ID列表
     * @param roleIds
     * @return
     */
    List<String> getIsolationIdsByRoleIds(List<Integer> roleIds);

    /**
     * 查询列表
     * @param roleIds
     * @param type
     * @param workCenterId
     * @return
     */
    List<SysRoleProductionBasicUnitEntity> getList(List<Integer> roleIds, String type, Integer workCenterId);
}
