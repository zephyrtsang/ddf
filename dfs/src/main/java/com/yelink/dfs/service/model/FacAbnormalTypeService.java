package com.yelink.dfs.service.model;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.model.FacAbnormalTypeEntity;

import java.util.List;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-07-28 16:10
 */
public interface FacAbnormalTypeService extends IService<FacAbnormalTypeEntity> {

    /**
     * 获取工位类型和工艺对应的不良类型
     *
     * @param modelId
     * @param craftCode
     * @return
     */
    List<FacAbnormalTypeEntity> listType(String modelId, String craftCode);
}
