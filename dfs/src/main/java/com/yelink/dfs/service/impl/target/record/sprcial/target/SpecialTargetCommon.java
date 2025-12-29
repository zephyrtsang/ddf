package com.yelink.dfs.service.impl.target.record.sprcial.target;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.entity.target.record.RecordYzjSpecialTargetEntity;
import com.yelink.dfs.mapper.target.record.RecordYzjSpecialTargetMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author huangxiaocheng
 * @description: 特殊指标计算公共方法
 * @time 2021/7/5 11:12
 */
@Slf4j
@AllArgsConstructor
@Service
public class SpecialTargetCommon {
    private RecordYzjSpecialTargetMapper recordYzjSpecialTargetMapper;

    /**
     * 查询批次对应指标值是否存在，存在修改，不存在新增
     *
     * @param entity
     */
    public void insertSpecialTarget(RecordYzjSpecialTargetEntity entity) {
        LambdaQueryWrapper<RecordYzjSpecialTargetEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordYzjSpecialTargetEntity::getBatch, entity.getBatch());
        wrapper.eq(RecordYzjSpecialTargetEntity::getTargetName, entity.getTargetName());
        RecordYzjSpecialTargetEntity recordYzjSpecialTargetEntity = recordYzjSpecialTargetMapper.selectOne(wrapper);
        if (recordYzjSpecialTargetEntity == null) {
            recordYzjSpecialTargetMapper.insert(entity);
        } else {
            recordYzjSpecialTargetEntity.setValue(entity.getValue());
            recordYzjSpecialTargetEntity.setTime(entity.getTime());
            recordYzjSpecialTargetMapper.updateById(recordYzjSpecialTargetEntity);
        }

    }
}
