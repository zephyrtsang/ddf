package com.yelink.dfs.service.model;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfscommon.entity.dfs.FacCalEuiEntity;

import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:05
 */
public interface FacCalEuiService extends IService<FacCalEuiEntity> {
    /**
     * 设置关键工位的关键设备
     *
     * @param facilitiesEntity
     */
    void isKeyFac(FacilitiesEntity facilitiesEntity);

    /**
     * 设置工位的关键设备
     *
     * @param fid
     * @param lineId
     * @param type
     */
    void setByType(Integer fid, Integer lineId, String type);

    /**
     * 通过工位删除
     *
     * @param fid
     */
    void deleteByFid(Integer fid);

    /**
     * 刷新产线下所有工位的关键设备
     *
     * @param lineId
     */
    void refreshByLine(Integer lineId);

    /**
     * 刷新车间下所有工位下的关键设备
     *
     * @param gid
     */
    void refreshByGid(Integer gid);

    /**
     * 刷新指定工位类型下所有工位下的关键设备
     *
     * @param modelId
     */
    void refreshFacInputByModelId(Integer modelId);

    /**
     * 删除指定工位类型下所有工位下的关键设备
     *
     * @param modelId
     */
    void deleteByModelId(Integer modelId);

    /**
     * 通过eui查询是否有绑定关系
     *
     * @param eui
     * @return
     */
    long getCountByEui(String eui);

    /**
     * 通过eui查询绑定关系
     *
     * @param eui
     * @param targetName
     * @return
     */
    List<FacCalEuiEntity> getListByEui(String eui, String targetName);

    /**
     * 通过设备id刷新工位关键设备
     *
     * @param modelId
     */
    void refreshByDeviceModelId(Integer modelId);
}
