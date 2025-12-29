package com.yelink.dfs.service.common;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.common.ColumnConfigurationDetailEntity;
import com.yelink.dfs.entity.common.ColumnConfigurationEntity;

import java.util.List;

/**
 * @description: 用户列信息接口
 * @author: Chenshuainan
 * @time: 2021/12/04
 */
public interface ColumnConfigurationService extends IService<ColumnConfigurationEntity> {
    /**
     * 通过用户名和类型查找对应的方案列表
     * @param userName
     * @param modularType
     * @return
     */
    ColumnConfigurationEntity getConfigurationByUser(String userName, String modularType);
    /**
     * 保存列配置信息
     *
     * @return
     */
    void saveEntity(ColumnConfigurationEntity columnConfigurationEntity);

    /**
     * 更新列配置信息
     *
     * @return
     */
    void updateEntity(ColumnConfigurationEntity columnConfigurationEntity);

    /**
     * 首次进入Tab页通过用户名和类型查找指定使用的配置方案
     * 当isDefault为TRUE时使用前端的列配置
     * 当isDefault为FALSE则查询配置的列配置信息中开启isUser为TRUE的配置
     * 否则还是取前端配置
     * @return
     */
    ColumnConfigurationDetailEntity getAppointConfiguration(String userName, String modularType);
    /**
     * 通过列配置详情id删除列配置
     * 如果列配置中不包含子项则需要把列配置删除
     *
     * @return
     */
    void deleteEntityByDetailId(Integer id);
    /**
     * 更新具体列配置信息
     *
     * @return
     */
    void updateEntityDetail(ColumnConfigurationDetailEntity columnConfigurationDetailEntity);

    void addDefaultColumn(String username);
}
