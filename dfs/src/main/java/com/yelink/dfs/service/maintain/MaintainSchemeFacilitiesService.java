package com.yelink.dfs.service.maintain;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.maintain.MaintainSchemeFacilitiesEntity;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-19 10:35
 */
public interface MaintainSchemeFacilitiesService extends IService<MaintainSchemeFacilitiesEntity> {

    /**
     * 通过工位id查询维修方案关联关系
     *
     * @param fid
     * @return
     */
    MaintainSchemeFacilitiesEntity getSchemeByFid(Integer fid);

    /**
     * 通过工位id查询维修方案关联关系
     *
     * @param fids
     * @return
     */
    List<MaintainSchemeFacilitiesEntity> getSchemeByFids(List<Integer> fids);
}
