package com.yelink.dfs.service.impl.model;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.model.FacAbnormalTypeEntity;
import com.yelink.dfs.mapper.model.FacAbnormalTypeMapper;
import com.yelink.dfs.service.model.FacAbnormalTypeService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-07-28 16:10
 */
@Service
public class FacAbnormalTypeServiceImpl extends ServiceImpl<FacAbnormalTypeMapper, FacAbnormalTypeEntity> implements FacAbnormalTypeService {

    /**
     * 获取工位类型和工艺对应的不良类型
     *
     * @param modelId
     * @param craftCode
     * @return
     */
    @Override
    public List<FacAbnormalTypeEntity> listType(String modelId, String craftCode) {
        LambdaQueryWrapper<FacAbnormalTypeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FacAbnormalTypeEntity::getModelId, modelId);
        wrapper.eq(FacAbnormalTypeEntity::getCraftCode, craftCode);
        wrapper.orderByDesc(FacAbnormalTypeEntity::getCreateDate);
        return this.list(wrapper);
    }
}
