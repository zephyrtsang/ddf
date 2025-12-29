package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderPlanEntity;
import com.yelink.dfs.open.v1.workOrder.dto.WorkOrderPlanScheduleWriteBackDTO;
import com.yelink.dfscommon.common.service.ImportDataExtendService;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-07-20 19:08
 */
public interface WorkOrderPlanService extends IService<WorkOrderPlanEntity>, ImportDataExtendService {

    /**
     * 创建工单计划
     *
     * @param workOrderEntity
     */
    void createWorkOrderPlan(WorkOrderEntity workOrderEntity);

    /**
     * 创建工单计划
     *
     * @param workOrderEntity
     */
    void saveWorkOrderPlan(WorkOrderEntity workOrderEntity);

    /**
     * 更新工单计划
     *
     * @param workOrderEntity
     */
    void updateWorkOrderPlan(WorkOrderEntity workOrderEntity);

    /**
     * 通过工单获取指定日期的计划量
     *
     * @param workOrders
     * @param date
     * @return
     */
    Double getPlanQuantityByOrders(List<String> workOrders, Date date);

    /**
     * 通过工单获取指定日期的计划量
     *
     * @param workOrder
     * @param date
     * @return
     */
    Double getPlanQuantityByOrder(String workOrder, Date date);

    /**
     * 通过工单查询日计划
     *
     * @param workOrderNumber
     * @param achievementRate 算达成率
     * @return
     */
    List<WorkOrderPlanEntity> getByWorkOrderNumber(String workOrderNumber, boolean achievementRate);

    /**
     * 通过工单批量查询日计划
     * @param workOrderNumbers 工单列表
     * @param achievementRate 算达成率
     * @return Map
     */

    Map<String, List<WorkOrderPlanEntity>> getByWorkOrderNumbers(Collection<String> workOrderNumbers, boolean achievementRate);

    void execDailyImportTask(String fileName, InputStream inputStream, String operator, String importProgressKey);

    /**
     * 排程回写
     * @param dto 入参
     * @return 结果
     */
    List<String> scheduleWriteBack(WorkOrderPlanScheduleWriteBackDTO dto);

    /**
     * 新增生产计划
     *
     * @param entity 生产计划实体
     * @return 是否成功
     */
    Boolean addPlan(WorkOrderPlanEntity entity);

    /**
     * 修改生产计划
     *
     * @param entity 生产计划实体
     * @return 是否成功
     */
    Boolean editPlan(WorkOrderPlanEntity entity);

    /**
     * 删除生产计划
     *
     * @param id 计划id
     * @return 是否成功
     */
    Boolean deletePlan(Integer id);

    /**
     * 下载生产订单日计划导入模板（日期为动态列），返回模板二进制内容
     */
    byte[] downloadDailyPlanTemplate(LocalDate startDate, LocalDate endDate);

}
