package com.yelink.dfs.service.event;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.alarm.dto.ExceptionManagerDetailVO;
import com.yelink.dfs.entity.alarm.dto.ExceptionManagerListDTO;
import com.yelink.dfs.entity.event.EventRecordEntity;
import com.yelink.dfs.entity.event.dto.DebugMachineDTO;
import com.yelink.dfs.entity.event.dto.EventInsertDTO;
import com.yelink.dfs.entity.event.dto.EventPageDTO;
import com.yelink.dfs.entity.event.dto.EventUpdateDTO;
import com.yelink.dfs.entity.event.dto.PadTempDTO;

import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2022-01-07 11:52
 */
public interface EventRecordService extends IService<EventRecordEntity> {

    /**
     * 获取事件分页
     * @param dto 入参
     * @return 分页
     */
    Page<EventRecordEntity> listEvent(EventPageDTO dto);


    /**
     * 获取事件详情
     *
     * @param id
     * @return
     */
    EventRecordEntity showEventDetail(Integer id);


    /**
     * 点击调机结束，选中调机事件
     *
     * @param dto
     * @param userName
     * @return
     */
    void endDebug(DebugMachineDTO dto, String userName);

    /**
     * 通过工单获取事件列表
     *
     * @param workOrderNumber
     * @return
     */
    List<EventRecordEntity> getEventsByWorkOrder(String workOrderNumber);

    /**
     * 获取取【事件记录】里有记录该工单的最新的”备注”信息
     *
     * @param workOrders
     * @return
     */
    Map<String, String> getRemarksByWorkOrders(List<String> workOrders);

    /**
     * 在移动端上添加事件管理
     *
     * @param dto
     */
    void addEventRecordAtPad(PadTempDTO dto);

    /**
     * 异常管理：小程序（单报工，订单报工，扫码报工）添加事件
     * @param dto 入参
     */
    void addByExceptionManager(EventInsertDTO dto);
    /**
     * 异常管理：更新事件
     * @param dto 入参
     */
    void updateByExceptionManager(EventUpdateDTO dto);

    /**
     * 异常明细
     * @param id 告警id
     * @return 明细
     */
    ExceptionManagerDetailVO exceptionDetail(Integer id);

    /**
     * 异常管理：列表
     * @param dto 入参
     * @return 异常管列表
     */
    List<ExceptionManagerDetailVO> listByExceptionManager(ExceptionManagerListDTO dto);


}
