package com.yelink.dfs.service.impl.quality;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.quality.QualityEntity;
import com.yelink.dfs.mapper.quality.QualityMapper;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.quality.QualityService;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-10 17:00
 */
@Service
@AllArgsConstructor
public class QualityServiceImpl extends ServiceImpl<QualityMapper, QualityEntity> implements QualityService {

    private QualityMapper qualityMapper;
    private FacilitiesService facilitiesService;
    private ProductionLineService productionLineService;
    private WorkOrderService workOrderService;

    @Override
    public List<WorkOrderEntity> getWorkOrderList() {
        return workOrderService.list();
    }

    @Override
    public Page<QualityEntity> selectList(Integer current, Integer size, String workOrder) {
        QueryWrapper<QualityEntity> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<QualityEntity> lambda = queryWrapper.lambda();
        WrapperUtil.eq(lambda, QualityEntity::getWorkOrder, workOrder);
        Page<QualityEntity> page = qualityMapper.selectPage(new Page<>(current, size), queryWrapper);
        if (page.getRecords().size() > 0) {
            page.getRecords().forEach(this::conversionCodeField);
        }
        return page;
    }

    /**
     * 赋值代码的实际含义字段
     *
     * @param qualityEntity
     */
    private void conversionCodeField(QualityEntity qualityEntity) {
        // 获取产线名称
        FacilitiesEntity facilityEntity = facilitiesService.getOne(new QueryWrapper<FacilitiesEntity>().lambda()
                .eq(FacilitiesEntity::getFid, qualityEntity.getFid()));
        // 获取工位名称
        ProductionLineEntity lineEntity = productionLineService.getOne(new QueryWrapper<ProductionLineEntity>().lambda()
                .eq(ProductionLineEntity::getProductionLineId, qualityEntity.getLineId()));
        if (facilityEntity != null) {
            qualityEntity.setFName(facilityEntity.getFname());
        }
        if (lineEntity != null) {
            qualityEntity.setLineName(lineEntity.getName());
        }
    }

    @Override
    public QualityEntity getEntityById(Integer id) {
        QualityEntity entity = qualityMapper.selectById(id);
        conversionCodeField(entity);
        return entity;
    }

}
