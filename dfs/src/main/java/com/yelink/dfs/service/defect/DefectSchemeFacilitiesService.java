package com.yelink.dfs.service.defect;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.defect.DefectSchemeFacilitiesEntity;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-20 19:41
 */
public interface DefectSchemeFacilitiesService extends IService<DefectSchemeFacilitiesEntity> {

    DefectSchemeFacilitiesEntity getSchemeByFid(Integer fid);
}
