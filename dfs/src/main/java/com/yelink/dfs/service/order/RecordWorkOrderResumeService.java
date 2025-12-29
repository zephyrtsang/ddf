package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.RecordWorkOrderResumeEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderResumeSelectDTO;
import com.yelink.dfs.entity.order.vo.WorkOrderResumeVO;

import java.util.List;


/**
 * 工单履历
 * @author shiqidi
 */
public interface RecordWorkOrderResumeService extends IService<RecordWorkOrderResumeEntity> {

    /**
     * 批量查各个工单最近一条数据
     * @param workOrderNumbers 工单集合
     * @return 工单列表
     */
    List<RecordWorkOrderResumeEntity> batchQueryLast(List<String> workOrderNumbers);

    /**
     * 处理 保存或更新
     * @param workOrder 工单号
     * @param lastResume 最近一条履历
     * @param username 操作员
     */
    void deal(WorkOrderEntity workOrder, RecordWorkOrderResumeEntity lastResume, String username);

    /**
     * 处理 保存或更新
     * @param workOrder 工单号
     * @param username 操作员
     */
    void deal2(WorkOrderEntity workOrder, String username);

    /**
     * 分页查询
     * @param dto 入参
     * @return 分页结果
     */
    Page<WorkOrderResumeVO> getPage(WorkOrderResumeSelectDTO dto);
}
