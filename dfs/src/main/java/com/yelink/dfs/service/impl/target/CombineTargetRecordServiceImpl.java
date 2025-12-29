package com.yelink.dfs.service.impl.target;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.CombineTargetRecordEntity;
import com.yelink.dfs.mapper.target.CombineTargetRecordMapper;
import com.yelink.dfs.service.target.CombineTargetRecordService;
import com.yelink.dfscommon.utils.PageUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/1/16
 */
@Slf4j
@Service
@AllArgsConstructor
public class CombineTargetRecordServiceImpl extends ServiceImpl<CombineTargetRecordMapper, CombineTargetRecordEntity> implements CombineTargetRecordService {


    @Override
    public Page<CombineTargetRecordEntity> getCombineHistory(CombineTargetRecordEntity entity) {
        LambdaQueryWrapper<CombineTargetRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CombineTargetRecordEntity::getDeviceId, entity.getDeviceId());
        WrapperUtil.like(queryWrapper, CombineTargetRecordEntity::getCombineTarget, entity.getCombineTarget());
        WrapperUtil.like(queryWrapper, CombineTargetRecordEntity::getKeyTargetName, entity.getKeyTargetName());
        WrapperUtil.like(queryWrapper, CombineTargetRecordEntity::getKeyValue, entity.getKeyValue());
        if (StringUtils.isNotEmpty(entity.getKeyStartDate()) && StringUtils.isNotEmpty(entity.getKeyEndDate())) {
            queryWrapper.between(CombineTargetRecordEntity::getKeyRecordTime, entity.getKeyStartDate(), entity.getKeyEndDate());
        }
        queryWrapper.orderByDesc(CombineTargetRecordEntity::getKeyRecordTime);

        List<CombineTargetRecordEntity> list = this.list(queryWrapper);
        Page<CombineTargetRecordEntity> page = new Page<>(entity.getCurrent(), entity.getSize(), list.size());
        // 分页处理
        List<CombineTargetRecordEntity> combineTargetRecordEntities = PageUtil.startPage(list, entity.getCurrent(), entity.getSize());
        page.setRecords(combineTargetRecordEntities);
        return page;
    }
}
