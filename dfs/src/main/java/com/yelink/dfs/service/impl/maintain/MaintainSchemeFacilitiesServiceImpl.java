package com.yelink.dfs.service.impl.maintain;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.maintain.MaintainSchemeFacilitiesEntity;
import com.yelink.dfs.mapper.maintain.MaintainSchemeFacilitiesMapper;
import com.yelink.dfs.service.maintain.MaintainSchemeFacilitiesService;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-19 10:35
 */
@Service
public class MaintainSchemeFacilitiesServiceImpl extends ServiceImpl<MaintainSchemeFacilitiesMapper, MaintainSchemeFacilitiesEntity> implements MaintainSchemeFacilitiesService {

    @Override
    public MaintainSchemeFacilitiesEntity getSchemeByFid(Integer fid) {
        LambdaQueryWrapper<MaintainSchemeFacilitiesEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaintainSchemeFacilitiesEntity::getFid, fid);
        return this.getOne(wrapper);
    }

    @Override
    public List<MaintainSchemeFacilitiesEntity> getSchemeByFids(List<Integer> fids) {
        List<MaintainSchemeFacilitiesEntity> result = new ArrayList<>();
        if (CollectionUtils.isEmpty(fids)) {
            return result;
        }
        LambdaQueryWrapper<MaintainSchemeFacilitiesEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(MaintainSchemeFacilitiesEntity::getFid, fids);
        return this.list(wrapper);
    }
}
