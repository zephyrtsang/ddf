package com.yelink.dfs.service.furnace;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.furnace.RefiningFurnaceRecordEntity;

import java.util.List;


/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-01 17:01
 */
public interface RefiningFurnaceRecordService extends IService<RefiningFurnaceRecordEntity> {
    /**
     * 通过选择的工位查询未确认的炉次列表信息
     *
     * @param fid
     * @return
     */
    List<RefiningFurnaceRecordEntity> getList(Integer fid);

    /**
     * 通过id查询精炼炉详细信息
     *
     * @param id
     * @return
     */
    RefiningFurnaceRecordEntity getDetail(Integer id);

    /**
     * 绑定精炼炉负责人
     *
     * @param entity
     * @return
     */
    Boolean updateBindingPrincipal(RefiningFurnaceRecordEntity entity);

    /**
     * 确认炉次
     *
     * @param entity
     * @return
     */
    Boolean updateIsConfirm(RefiningFurnaceRecordEntity entity);

    /**
     * 修改精炼炉出钢量
     * @param entity
     * @return
     */
    Boolean updateTappingCapacityVal(RefiningFurnaceRecordEntity entity);


    List<RefiningFurnaceRecordEntity> getListByTime(String startTime, String endTime);

    /**
     * 将选择的炉次修改到冶炼中状态
     * @param entity
     * @return
     */
    Boolean updateState(RefiningFurnaceRecordEntity entity);
    /**
     * 通过精炼炉的id查询正在冶炼的炉次（只会存在一个正在冶炼的炉次）
     * @param fid
     * @return
     */
    RefiningFurnaceRecordEntity getRunningFurnace(Integer fid);

    /**
     * 条件查询提交的精炼炉信息记录
     * @param furnaceCode
     * @param fid
     * @return
     */
    RefiningFurnaceRecordEntity selectBy(String furnaceCode, Integer fid);
}
