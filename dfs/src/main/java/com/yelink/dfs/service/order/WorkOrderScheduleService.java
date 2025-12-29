package com.yelink.dfs.service.order;

import com.asyncexcel.core.model.ExcelTask;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yelink.dfs.entity.common.CommonState;
import com.yelink.dfs.entity.model.dto.ScheduleBasicUnitDTO;
import com.yelink.dfs.entity.model.dto.ScheduleBasicUnitDTOV2;
import com.yelink.dfs.entity.model.dto.ScheduleBasicUnitTotalDTO;
import com.yelink.dfs.entity.model.dto.ScheduleDTO;
import com.yelink.dfs.entity.model.dto.ScheduleWorkOrderDTO;
import com.yelink.dfs.entity.model.dto.WorkCenterScheduleDTO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderCreateDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderScheduleDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderScheduleSelectDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderScheduleTotalDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderScheduleUpdateDTO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-12-21 17:42
 */
public interface WorkOrderScheduleService {

    /**
     * 获取工作中心列表（统计待排产、已排程数量）
     *
     * @return
     */
    List<WorkCenterScheduleDTO> listWorkCenter();

    /**
     * 获取工作中心下的生产基本单元列表
     * @param workCenterId
     * @return
     */
    List<ScheduleBasicUnitTotalDTO>  listWorkCenterBasicUnit(Integer workCenterId, String planStartTime, String planEndTime,String productionResourceType);

    /**
     * 导入生产工单
     *
     * @param workCenterId
     */
    void importSchedule(Integer workCenterId);

    /**
     * 查询工单列表
     */
    List<WorkOrderEntity> listWorkOrder(WorkOrderScheduleSelectDTO selectDTO);

    /**
     * 获取工作中心下待排产工单列表
     *
     * @param workOrderScheduleSelectDTO
     * @return
     */
    List<WorkOrderScheduleDTO> listWorkOrderPending(WorkOrderScheduleSelectDTO workOrderScheduleSelectDTO);

    /**
     * 获取生产基本单元下已排产工单列表
     *
     * @param scheduleBasicUnitDTOS
     * @param scheduleList
     * @return
     */
    List<WorkOrderScheduleTotalDTO> listWorkOrderAlready(List<ScheduleBasicUnitDTO> scheduleBasicUnitDTOS, String planStartTime, String planEndTime, List<Integer> scheduleList);

    /**
     * 修改工单排程计划
     *
     * @param workOrderUpdateDTOS
     * @param username
     * @return
     */
     void workOrderUpdate(List<WorkOrderScheduleUpdateDTO> workOrderUpdateDTOS, String username);




    /**
     * 获取排程状态枚举
     * @return
     */
    List<CommonState> getAllState();

    /**
     * 获取生产基本单元指定时间内的已排产列表
     *
     * @param workCenterId
     * @param productionBasicUnitId
     * @param startTime
     * @param endTime
     * @return
     */
    List<WorkOrderEntity> listForCapacityUtilizationRate(Integer workCenterId, Integer productionBasicUnitId, Date startTime, Date endTime);

    /**
     * 拆分生产工单
     *
     * @param workOrderCreateDTOS
     * @param username
     */
    List<WorkOrderScheduleDTO> createFromWorkOrder(List<WorkOrderCreateDTO> workOrderCreateDTOS, String username);

    /**
     * 获取已排产时间列表
     *
     * @param workCenterId
     * @return
     */
    List<String> listTimeAlready(Integer workCenterId);

    /**
     * 工单取消拆分
     * @param workOrderId
     * @param username
     * @return
     */
    WorkOrderEntity cancelSplit(Integer workOrderId, String username);

    Long exportTask(ScheduleDTO scheduleBasicUnitDTOS , String username);

    IPage<ExcelTask> taskPage(Integer current, Integer size);

    ExcelTask taskById(Long taskId);

    void uploadListExportTemplate(MultipartFile file, String username) throws IOException;
    
    List<WorkOrderScheduleTotalDTO> listWorkOrderAlreadyV2(ScheduleWorkOrderDTO scheduleBasicUnitDTOS, String planStartTime, String planEndTime);
}
