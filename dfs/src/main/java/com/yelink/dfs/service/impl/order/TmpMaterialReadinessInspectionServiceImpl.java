package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.tmp.TmpMaterialReadinessInspectionEntity;
import com.yelink.dfs.mapper.order.TmpMaterialReadinessInspectionMapper;
import com.yelink.dfs.service.order.TmpMaterialReadinessInspectionService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service
 *
 * @author xiong
 * @Date 2021-08-24 15:48
 */
@Service
@AllArgsConstructor
public class TmpMaterialReadinessInspectionServiceImpl extends ServiceImpl<TmpMaterialReadinessInspectionMapper, TmpMaterialReadinessInspectionEntity> implements TmpMaterialReadinessInspectionService {
    private TmpMaterialReadinessInspectionMapper inspectionMapper;

    @Override
    public Page<TmpMaterialReadinessInspectionEntity> getListByWorkOrderNumber(String workOrderNumber, Integer current, Integer size) {
        QueryWrapper<TmpMaterialReadinessInspectionEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(TmpMaterialReadinessInspectionEntity::getWorkOrderNumber, workOrderNumber);
        Page<TmpMaterialReadinessInspectionEntity> page = new Page<>();
        if (current == null || size == null) {
            List<TmpMaterialReadinessInspectionEntity> list = inspectionMapper.selectList(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = inspectionMapper.selectPage(new Page<>(current, size), wrapper);
        }
        return page;
    }

    @Override
    public TmpMaterialReadinessInspectionEntity getEntityByMaterial(String rawMaterialCode) {
        QueryWrapper<TmpMaterialReadinessInspectionEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(TmpMaterialReadinessInspectionEntity::getRawMaterialCode, rawMaterialCode)
                .orderByDesc(TmpMaterialReadinessInspectionEntity::getCreateTime)
                .orderByDesc(TmpMaterialReadinessInspectionEntity::getId)
                .last("limit 1");
        return inspectionMapper.selectOne(wrapper);
    }

    @Override
    public TmpMaterialReadinessInspectionEntity getEntityByWorkOrderAndMaterial(String workOrderNumber, String materialCode, String rawMaterialCode) {
        QueryWrapper<TmpMaterialReadinessInspectionEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(TmpMaterialReadinessInspectionEntity::getRawMaterialCode, rawMaterialCode)
                .eq(TmpMaterialReadinessInspectionEntity::getWorkOrderNumber, workOrderNumber)
                .eq(TmpMaterialReadinessInspectionEntity::getRawMaterialCode, rawMaterialCode);
        return inspectionMapper.selectOne(wrapper);

    }
}
