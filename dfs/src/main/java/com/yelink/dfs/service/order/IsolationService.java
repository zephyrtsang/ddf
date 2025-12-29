package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.pack.PackageOrderEntity;
import com.yelink.dfscommon.dto.IsolationDTO;

import java.util.List;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-07-20 19:08
 */
public interface IsolationService {

    /**
     * 数据隔离，只能查询角色绑定工作中心下的工单
     *
     * @param username
     * @param wrapper
     * @return false为无任何权限
     */
    Boolean dataIsolation(String username, LambdaQueryWrapper<WorkOrderEntity> wrapper);

    /**
     * 数据隔离，只能查询角色绑定工作中心下的包装工单
     *
     * @param username
     * @param wrapper
     * @return false为无任何权限
     */
    Boolean packageDataIsolation(String username, LambdaQueryWrapper<PackageOrderEntity> wrapper);

    /**
     * 数据隔离，根据用户名获取隔离信息
     *
     * @param username
     * @return
     */
    IsolationDTO getIsolationDTO(String username);

    /**
     * 获取隔离的生产基本单元id列表
     * @param username
     * @param type
     * @param workCenterId
     * @return
     */
    IsolationDTO getIsolationDTO(String username, String type, Integer workCenterId);

    /**
     * 获取数据隔离产线id列表
     *
     * @param username
     * @return
     */
    List<Integer> getIsolationLineIds(String username);

    /**
     * 获取数据隔离工作中心id列表
     *
     * @param username
     * @return
     */
    List<Integer> getIsolationWorkCenterIds(String username);
}
