package com.yelink.dfs.service.impl.defect;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.defect.DefectMaintainEntity;
import com.yelink.dfs.mapper.defect.DefectMaintainMapper;
import com.yelink.dfs.service.defect.DefectMaintainService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service
 *
 * @author wuzp
 * @Date 2023-09-01 15:37
 */
@Service
@AllArgsConstructor
public class DefectMaintainServiceImpl  extends ServiceImpl<DefectMaintainMapper, DefectMaintainEntity> implements  DefectMaintainService {

    @Override
    public void saveByDefectId(Integer defectId, List<Integer> maintainIds) {
        this.baseMapper.delete(new LambdaQueryWrapper<DefectMaintainEntity>().eq(DefectMaintainEntity::getDefectId,defectId));
        if (!CollUtil.isNotEmpty(maintainIds)) {
            return;
        }
        List<DefectMaintainEntity> saves = new ArrayList<>();
        for(Integer maintainId : maintainIds) {
            saves.add(DefectMaintainEntity.builder()
                    .defectId(defectId)
                    .maintainId(maintainId)
                    .build());
        }
        this.saveBatch(saves);
    }

    @Override
    public void saveByMaintainId(Integer maintainId, List<Integer> defectIds) {
        this.baseMapper.delete(new LambdaQueryWrapper<DefectMaintainEntity>().eq(DefectMaintainEntity::getMaintainId,maintainId));
        if (!CollUtil.isNotEmpty(defectIds)) {
            return;
        }
        List<DefectMaintainEntity> saves = new ArrayList<>();
        for(Integer defectId : defectIds) {
            saves.add(DefectMaintainEntity.builder()
                    .defectId(defectId)
                    .maintainId(maintainId)
                    .build());
        }
        this.saveBatch(saves);
    }

    @Override
    public List<DefectMaintainEntity> listByDefectId(Integer defectId) {
        LambdaQueryWrapper<DefectMaintainEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DefectMaintainEntity::getDefectId, defectId);
        return this.baseMapper.selectList(wrapper);
    }

    @Override
    public List<DefectMaintainEntity> listByMaintainId(Integer maintainId) {
        LambdaQueryWrapper<DefectMaintainEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DefectMaintainEntity::getMaintainId, maintainId);
        return this.baseMapper.selectList(wrapper);
    }

    @Override
    public void deleteByDefectId(Integer defectId) {
        this.baseMapper.delete(new LambdaQueryWrapper<DefectMaintainEntity>().eq(DefectMaintainEntity::getDefectId,defectId));
    }

    @Override
    public void deleteByMaintainId(Integer maintainId) {
        this.baseMapper.delete(new LambdaQueryWrapper<DefectMaintainEntity>().eq(DefectMaintainEntity::getMaintainId,maintainId));
    }
}
