package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.model.dto.WorkCenterScheduleDTO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.OrderWorkOrderScheduleDTO;
import com.yelink.dfs.entity.order.tmp.TmpMaterialReadinessInspectionEntity;
import com.yelink.dfs.entity.order.tmp.TmpWorkOrderScheduleEntity;
import com.yelink.dfs.entity.order.vo.CapacityLoadVo;
import com.yelink.dfs.entity.order.vo.DateTreeVO;
import com.yelink.dfs.entity.order.vo.MaterialInventoryVO;
import com.yelink.dfs.entity.order.vo.WorkOrderScheduleSumVO;
import com.yelink.dfscommon.dto.CommonTableDTO;
import com.yelink.dfscommon.entity.ams.dto.ReverseMaterialDTO;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-12-21 17:42
 */
public interface TmpWorkOrderScheduleService extends IService<TmpWorkOrderScheduleEntity> {

    /**
     * 工单排程下发
     *
     * @param entity
     * @return
     */
    void issue(WorkOrderEntity entity);

    /**
     * 排程修改
     *
     * @param entity
     * @return
     */
    void scheduleUpdate(WorkOrderEntity entity);

    /**
     * 获取工单排程列表
     *
     * @param dto
     * @return
     */
    Page<TmpWorkOrderScheduleEntity> getWorkOrderScheduleList(OrderWorkOrderScheduleDTO dto, String username);

    /**
     * 工单排程导出（可条件过滤）
     *
     * @param response
     */
    void scheduleExport(String gridCodes, HttpServletResponse response);

    /**
     * 工单排程新增
     *
     * @param list
     * @param username
     * @return
     */
    void scheduleInsert(List<WorkOrderEntity> list, String username, String workOrderNumber);


    /**
     * 工单排程-获取齐套详情计算的进度
     *
     * @param
     * @return
     */
    String getMaterialCompletenessProgress();

    /**
     * 工单排程--获取数量总数
     *
     * @return
     */
    WorkOrderScheduleSumVO getWorkOrderScheduleSum(OrderWorkOrderScheduleDTO dto);

    /**
     * 工单排程-获取客户名称
     */
    List<String> getOrderCusNames(OrderWorkOrderScheduleDTO dto);

    /**
     * 工单排程-获取包装方式
     */
    List<String> getOrderPackingMethod(OrderWorkOrderScheduleDTO dto);

    /**
     * 工单排程-获取产线名称
     */
    List<String> getAllLineName(OrderWorkOrderScheduleDTO dto);

    /**
     * 工单排程-获取物料名称列表
     */
    List<String> getMaterialNameList(OrderWorkOrderScheduleDTO dto);

    /**
     * 工单排程-获取物料编码列表
     */
    List<String> getMaterialCodeList(OrderWorkOrderScheduleDTO dto);

    /**
     * 获取日期树
     *
     * @param date 前端传递的时间字段
     * @return
     */
    DateTreeVO getDateTree(OrderWorkOrderScheduleDTO dto, String date);

    /**
     * 物料齐备性检查
     */
    void materialInspection();

    /**
     * 查看某个工单的物料齐套详情
     *
     * @param workOrderNumber
     * @param current
     * @param size
     * @return
     */
    Page<TmpMaterialReadinessInspectionEntity> inspectDetails(String workOrderNumber, Integer current, Integer size);

    /**
     * 产能负荷
     *
     * @return
     */
    List<CapacityLoadVo> getCapacityLoad();

    /**
     * 工单倒排配置--物料配置
     *
     * @param
     * @return
     */
    void scheduleMaterialConfInReverse(List<ReverseMaterialDTO> dtos);

    /**
     * 工单排程--获取倒排的拓展字段（中文名和英文名）
     *
     * @param
     * @return
     */
    List<CommonTableDTO> getScheduleReverseExtendFieldData();

    /**
     * 工单排程--获取某倒排列的物料名称列表（用于过滤）
     *
     * @param
     * @return
     */
    List<String> getScheduleReverseMaterialNameList(OrderWorkOrderScheduleDTO dto, String fieldName);

    /**
     * 工单排程--获取物料的当前库存、可用库存（只有通过物料齐备性计算的物料才有可用库存）
     *
     * @param
     * @return
     */
    MaterialInventoryVO getScheduleMaterialInventory(String workOrderNumber, String materialName);

    /**
     * 工单倒排配置--物料配置计算的进度
     *
     * @param
     * @return
     */
    String getScheduleReverseMaterialProgress();

    /**
     * 获取状态除了完成、关闭、取消的以及指定车间的生产订单
     * 新增功能：导入后通过关联查询将订单-工单整合成一个临时表进行展示
     *
     * @param gridCodes            车间编码
     * @param isConcludeInComplete 订单是否齐套
     * @return
     */
    Page<TmpWorkOrderScheduleEntity> getBindGridList(String gridCodes, Boolean isConcludeInComplete);

}
