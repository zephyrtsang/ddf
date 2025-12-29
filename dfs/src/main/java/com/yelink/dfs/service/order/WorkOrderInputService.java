package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderInputEntity;
import com.yelink.dfs.open.v2.order.dto.InputQueryDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderInputAddDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderInputUpdateDTO;

import java.util.List;


/**
 * 工单投入数Service
 *
 * @author Chensn
 * @Date 2022-06-21 09:59
 */
public interface WorkOrderInputService extends IService<WorkOrderInputEntity> {

    /**
     * 生成工单投入数记录
     *
     * @param entity
     * @return
     */
    boolean saveWorkOrderInput(WorkOrderInputEntity entity, String username);


    /**
     * 获取工单投入数记录
     *
     * @param workOrderNumber 工单号
     * @return
     */
    List<WorkOrderInputEntity> getWorkOrderInputList(String workOrderNumber);

    /**
     * 更新投入数
     *
     * @param dto
     * @return
     */
    boolean updateWorkOrderInput(WorkOrderInputUpdateDTO dto) ;

    /**
     * 查询投入记录列表
     * @param dto
     * @return
     */
    Page<WorkOrderInputEntity> getList(InputQueryDTO dto);

    /**
     * 批量更新
     * @param list
     * @param username
     */
    List<Integer> batchAdd(List<WorkOrderInputAddDTO> list, String username);

    /**
     * 批量添加
     * @param list
     * @param username
     */
    void batchUpdate(List<WorkOrderInputUpdateDTO> list, String username);
}
