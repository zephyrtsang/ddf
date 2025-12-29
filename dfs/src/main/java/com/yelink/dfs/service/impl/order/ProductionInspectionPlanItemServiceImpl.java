package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.ProductionInspectionPlanItemEntity;
import com.yelink.dfs.mapper.order.ProductionInspectionPlanItemMapper;
import com.yelink.dfs.service.order.ProductionInspectionPlanItemService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-06 18:04
 */
@Service
public class ProductionInspectionPlanItemServiceImpl extends ServiceImpl<ProductionInspectionPlanItemMapper, ProductionInspectionPlanItemEntity> implements ProductionInspectionPlanItemService {

    @Override
    public void deleteByPlanId(Integer planId) {
        QueryWrapper<ProductionInspectionPlanItemEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(ProductionInspectionPlanItemEntity::getProductionInspectionPlanId, planId);
        this.remove(wrapper);
    }

    @Override
    public List<ProductionInspectionPlanItemEntity> getByPlanId(Integer planId) {
        QueryWrapper<ProductionInspectionPlanItemEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(ProductionInspectionPlanItemEntity::getProductionInspectionPlanId, planId);
        return this.list(wrapper);
    }
}
