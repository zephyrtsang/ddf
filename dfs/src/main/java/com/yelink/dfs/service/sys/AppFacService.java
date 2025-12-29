package com.yelink.dfs.service.sys;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.dto.InstanceDTO;
import com.yelink.dfs.entity.sys.AppFacEntity;
import com.yelink.dfs.open.v1.locationMachine.dto.AppFacResultDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.AppFacSelectDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.AppLineSelectDTO;

import java.util.List;

/**
 * @author yangyang
 * @Date 2022/4/11 15:22
 */
public interface AppFacService extends IService<AppFacEntity> {
    /**
     * 列表分页查询
     *
     * @param current
     * @param size
     * @return
     */
    Page<AppFacEntity> getList(Integer current, Integer size);

    /**
     * 获取(车间下的产线模型、产线模型下的工位模型，工位模型下的工位实例)
     *
     * @return
     */
    List<InstanceDTO> getModelFacTrueList();


    /**
     * 批量新增
     *
     * @param appIds
     * @param username
     * @return
     */
    void add(List<String> appIds, String username);

    /**
     * 获取详情
     *
     * @param id
     * @return
     */
    AppFacEntity getByAppFacId(Integer id);

    /**
     * 根据小程序id获取对应的产线、工位
     *
     * @param workOrderNumber
     * @param lineId
     * @param appId
     * @return
     */
    List<InstanceDTO> getByAppId(String appId, Integer lineId, String workOrderNumber);

    /**
     * 查询工位机产线列表
     *
     * @param appLineSelectDTO
     * @return
     */
    List<ProductionLineEntity> selectProductionLine(AppLineSelectDTO appLineSelectDTO);


    /**
     * 查询工位列表
     *
     * @param appId
     * @param lineId
     * @param workOrderNumber
     * @return
     */
    List<AppFacResultDTO> listFac(String appId,Integer lineId,String workOrderNumber);
    /**
     * 编辑
     *
     * @param appFacEntity
     * @return
     */
    void updateAppFac(AppFacEntity appFacEntity);

    /**
     * 删除
     * @param id
     */
    void removeEntityById(Integer id);

    /**
     * 根据用户查询工位的产线列表
     * @param appLineSelectDTO
     * @return
     */
    List<ProductionLineEntity> selectProductionLineByUser(AppLineSelectDTO appLineSelectDTO);

    /**
     * 根据用户查询工位列表
     * @param appFacSelectDTO
     * @return
     */
    List<AppFacResultDTO> listFacByUser(AppFacSelectDTO appFacSelectDTO);
}
