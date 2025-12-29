package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderTeamEntity;

import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-07-20 19:08
 */
public interface WorkOrderTeamService extends IService<WorkOrderTeamEntity> {

    /**
     * 保存工单投产班组成员信息
     *
     * @param workOrderEntity
     */
    void add(WorkOrderEntity workOrderEntity);

    /**
     * 根据工单号查询班组成员信息
     * @param workOrderNumber
     * @return
     */
    List<WorkOrderTeamEntity> getWorkOrderTeams(String workOrderNumber);

    Map<String, List<WorkOrderTeamEntity>> getWorkOrderTeams(List<String>  workOrderNumbers);
}
