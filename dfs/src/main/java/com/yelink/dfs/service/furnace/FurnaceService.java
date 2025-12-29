package com.yelink.dfs.service.furnace;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.furnace.FurnaceEntity;
import com.yelink.dfs.entity.furnace.dto.FurnaceDto;
import com.yelink.dfs.entity.furnace.dto.SecondaryMaterialDto;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;

import java.util.List;


/**
 * Service
 *
 * @author xiong
 * @Date 2021-08-03 12:02
 */
public interface FurnaceService extends IService<FurnaceEntity> {
    /**
     * 炉次信息列表
     *
     * @param deviceId
     * @param workOrderNumber
     * @param startTime
     * @param endTime
     * @param current
     * @param size
     * @return
     */
    Page<FurnaceEntity> getList(String furnaceCode, Integer deviceId,Integer fid, String workOrderNumber, Integer state, String startTime, String endTime, Integer current, Integer size);

    /**
     * 新增炉次（开始炉次）
     *
     * @return
     */
    String add(Integer fid, String userName);


    /**
     * 修改炉次确认信息
     *
     * @param entity
     * @return
     */
    FurnaceEntity editFurnace(FurnaceEntity entity);

    /**
     * 指定工位的炉次详情
     *
     * @param fid
     * @return
     */
    FurnaceEntity getFurnaceDetail(Integer fid);


    /**
     * 查找正在生产状态的炉次
     *
     * @return
     * @author huangxiaocheng
     */
    List<String> listFurnaceInState(Integer fid);

    /**
     * 查找工位正在生产状态的炉次
     *
     * @return
     * @author huangxiaocheng
     */
    String listFurnaceInStateByFid(Integer fid);

    /**
     * 根据炉次获取工位名称列表
     *
     * @param furnaceCode
     * @return
     * @author huangxiaocheng
     */
    List<FacilitiesEntity> listFname(String furnaceCode);

    /**
     * 通过id查询某个炉次的详细信息
     *
     * @param id
     * @return
     */
    FurnaceEntity getDetail(Integer id);


    /**
     * 炉次追溯--累计辅料用量
     *
     * @param furnaceCode
     * @param fid
     * @return
     */
    List<SecondaryMaterialDto> getSecondaryMaterialTrace(String furnaceCode, Integer fid);

    /**
     * 获取当前冶炼中电炉信息（第几炉及对应吨数）
     * 仅电炉
     *
     * @param
     * @return
     */
    FurnaceDto getFurnaceNumAndTonnage();

    /**
     * 获取当前冶炼中炉信息（第几炉及对应吨数）
     * 电炉/精炼炉
     *
     * @param
     * @return
     */
    FurnaceDto getFurnaceNumAndTonnage(String furnaceCode, Integer fid);

    /**
     * 获取该工位最新的炉次信息
     */
    FurnaceEntity getNewestFurnaceEntity();

    /**
     * 提交粗炼炉数据到精炼炉室
     */
    void submitToRefiningFurnace(String furnaceCode, Integer sequence,String username);

    /**
     * 查询正在冶炼中的炉次
     */
    FurnaceEntity getRunningFurnaceEntity(Integer deviceId);

    /**
     * 绑定该工位 当天正在投产状态下的工单(只会存在一个工单)
     */
    WorkOrderEntity getInvestment(Integer fid);

    /**
     * 通过时间范围查询相对应炉次信息
     *
     * @param startTime
     * @param endTime
     * @return
     */
    List<FurnaceEntity> getListByTime(String startTime, String endTime,Integer fid);

}
