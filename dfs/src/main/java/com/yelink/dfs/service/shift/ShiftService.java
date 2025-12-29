package com.yelink.dfs.service.shift;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.shift.ShiftDTO;
import com.yelink.dfs.entity.shift.ShiftEntity;
import com.yelink.dfs.open.v1.shift.dto.ShiftInsertDTO;
import com.yelink.dfs.open.v1.shift.dto.ShiftUpdateDTO;

import com.yelink.dfs.open.v2.shift.dto.ShiftQueryDTO;
import com.yelink.dfs.open.v2.shift.dto.ShiftInsertOrUpdateDTO;
import com.yelink.dfs.open.v2.shift.vo.ShiftBatchInsertResultVO;
import com.yelink.dfs.open.v2.shift.vo.ShiftBatchUpdateResultVO;
import com.yelink.dfs.open.v2.shift.vo.ShiftBatchDeleteResultVO;
import com.yelink.dfs.open.v2.shift.vo.ShiftSyncResultVO;
import com.yelink.dfscommon.dto.dfs.TimeDTO;
import com.yelink.dfs.open.v1.shift.dto.ShiftSelectDTO;

import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-05-21 14:14
 */
public interface ShiftService extends IService<ShiftEntity> {

    /**
     * 查询查询班次配置
     *
     * @param shiftType
     * @param currentPage
     * @param size
     * @return
     */
    Page<ShiftEntity> getList(String shiftType, Integer currentPage, Integer size);

    /**
     * 按id查询
     *
     * @param id
     * @return
     */
    ShiftEntity selectById(Integer id);

    /**
     * 添加班次配置，班次类型重复则抛出异常
     *
     * @param shiftEntity
     * @return
     */
    boolean addEntity(ShiftEntity shiftEntity);

    /**
     * 修改班次配置
     *
     * @param shiftEntity
     * @return
     */
    boolean updateEntity(ShiftEntity shiftEntity);

    /**
     * 通过id删除班次配置
     *
     * @param id
     * @return
     */
    boolean delEntity(Integer id);

    /**
     * 获取当前班次
     *
     * @return
     */
    ShiftDTO getShitByCurrentTime();

    /**
     * 获取当前班次
     *
     * @param date
     * @return
     */
    ShiftDTO getShitByTime(Date date);

    /**
     * 获取一段时间内的休息时间
     * @param startDate
     * @param endDate
     * @return
     */
    List<TimeDTO> getStopShitByTime(Date startDate, Date endDate);
    /**
     * 获取最近的工作时间
     * @param date
     * @return
     */
     ShiftDTO getWorkShitByTime(Date date,Date shiftDate,Integer i);

    /**
     * 判断是否在同一个班次的同一个时间段
     *
     * @param previousShiftDTO
     * @param shift
     * @return
     */
    boolean isChangeShiftTime(ShiftDTO previousShiftDTO, ShiftDTO shift);

    List<ShiftDTO> listAll(Date time);

    List<ShiftEntity> list2(ShiftSelectDTO dto);

    Map<Integer, ShiftEntity> getIdMap(List<Integer> ids);

    Page<ShiftEntity> pageV2(ShiftQueryDTO dto);

    void batchAddShift(List<ShiftInsertDTO> dtos);

    void batchUpdateShift(List<ShiftUpdateDTO> dtos);

    /**
     * 批量新增班次V2（返回详细结果）
     * 注意：已存在的班次类型会返回失败信息
     *
     * @param dtos 班次新增DTO列表
     * @return 批量新增结果，包含成功和失败的详细信息
     */
    ShiftBatchInsertResultVO batchInsertShiftsV2(List<ShiftInsertDTO> dtos);


    /**
     * 批量更新班次V2（返回详细结果）
     * 注意：只更新已存在的班次，不存在的班次会返回失败信息
     *
     * @param dtos 班次更新DTO列表
     * @return 批量更新结果，包含成功和失败的详细信息
     */
    ShiftBatchUpdateResultVO batchUpdateShiftsV2(List<ShiftUpdateDTO> dtos);

    /**
     * 批量删除班次V2（返回详细结果）
     * 注意：删除前会进行完整的业务校验，删除失败会返回失败信息
     *
     * @param shiftTypes 班次类型列表
     * @return 批量删除结果，包含成功和失败的详细信息
     */
    ShiftBatchDeleteResultVO batchDeleteShiftsV2(List<String> shiftTypes);

    /**
     * 同步班次
     *
     * @param dtos 需要同步的班次列表
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    ShiftSyncResultVO syncShifts(List<ShiftInsertOrUpdateDTO> dtos);
}
