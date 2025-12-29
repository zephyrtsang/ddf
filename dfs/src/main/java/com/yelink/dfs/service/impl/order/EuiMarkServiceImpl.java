package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.EuiMarkEntity;
import com.yelink.dfs.mapper.order.EuiMarkMapper;
import com.yelink.dfs.service.order.EuiMarkService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * Service
 *
 * @author zhuang
 * @Date 2022-01-07 11:20
 */
@Service
@AllArgsConstructor
public class EuiMarkServiceImpl extends ServiceImpl<EuiMarkMapper, EuiMarkEntity> implements EuiMarkService {

    @Override
    public List<EuiMarkEntity> getEuiMarkByIdAndType(Integer id, String type) {
        LambdaQueryWrapper<EuiMarkEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EuiMarkEntity::getType, type).eq(EuiMarkEntity::getRecordId, id);
        return list(wrapper);
    }


    @Override
    public void removeEuiMarkByIdAndType(Integer recordId, String type) {
        LambdaQueryWrapper<EuiMarkEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EuiMarkEntity::getType, type).eq(EuiMarkEntity::getRecordId, recordId);
        remove(wrapper);
    }


    @Override
    public void saveOrUpdateEuiMark(String eui, Integer currentCountId, Date now, Integer recordId, String type) {
        LambdaQueryWrapper<EuiMarkEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EuiMarkEntity::getRecordId, recordId)
                .eq(EuiMarkEntity::getEui, eui)
                .eq(EuiMarkEntity::getType, type);
        EuiMarkEntity euiMarkEntity = EuiMarkEntity.builder()
                .recordId(recordId)
                .countId(currentCountId)
                .eui(eui)
                .type(type)
                .countRecordTime(now).build();
        EuiMarkEntity one = getOne(queryWrapper);
        if (one == null) {
            save(euiMarkEntity);
        } else {
            euiMarkEntity.setId(one.getId());
            updateById(euiMarkEntity);
        }
    }

}
