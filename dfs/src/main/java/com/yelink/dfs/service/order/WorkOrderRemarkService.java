package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderRemarkEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderRemarkInsertDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderRemarkUpdateDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderRemarkQueryDTO;

import java.util.List;


/**
 *
 * @author idea
 */
public interface WorkOrderRemarkService extends IService<WorkOrderRemarkEntity> {

    /**
     * 列表
     *
     * @param workOrderNumber
     * @return
     */
    List<WorkOrderRemarkEntity> listWorkOrderRemark(String workOrderNumber);

    /**
     * 添加工单备注
     * @param dto 入参
     */
    WorkOrderRemarkEntity add(WorkOrderRemarkInsertDTO dto);

    /**
     * 更新工单备注
     * @param dto 入参
     */
    void edit(WorkOrderRemarkUpdateDTO dto);

    /**
     * 查询工单生产备注列表
     * @param dto
     * @return
     */
    Page<WorkOrderRemarkEntity> getList(WorkOrderRemarkQueryDTO dto);

    /**
     * 批量添加工单生产备注
     * @param list
     * @return
     */
    List<Integer> batchAdd(List<WorkOrderRemarkInsertDTO> list);

    /**
     * 批量修改工单生产备注
     * @param list
     */
    void batchUpdate(List<WorkOrderRemarkUpdateDTO> list);
}
