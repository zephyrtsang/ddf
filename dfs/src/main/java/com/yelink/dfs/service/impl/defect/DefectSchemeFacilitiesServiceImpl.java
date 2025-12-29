package com.yelink.dfs.service.impl.defect;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.defect.DefectSchemeFacilitiesEntity;
import com.yelink.dfs.mapper.defect.DefectSchemeFacilitiesMapper;
import com.yelink.dfs.service.defect.DefectSchemeFacilitiesService;
import org.springframework.stereotype.Service;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-20 19:41
 */
@Service
public class DefectSchemeFacilitiesServiceImpl extends ServiceImpl<DefectSchemeFacilitiesMapper, DefectSchemeFacilitiesEntity> implements DefectSchemeFacilitiesService {

    @Override
    public DefectSchemeFacilitiesEntity getSchemeByFid(Integer fid) {
        LambdaQueryWrapper<DefectSchemeFacilitiesEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DefectSchemeFacilitiesEntity::getFid,fid);
        return this.getOne(wrapper);
    }
}
