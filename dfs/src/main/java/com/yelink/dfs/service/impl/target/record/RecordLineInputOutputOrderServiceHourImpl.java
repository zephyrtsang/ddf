package com.yelink.dfs.service.impl.target.record;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.record.RecordLineInputOutputOrderHourEntity;
import com.yelink.dfs.mapper.target.record.RecordLineInputOutputOrderHourMapper;
import com.yelink.dfs.service.target.record.RecordLineInputOutputOrderHourService;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;

/**
 * Service
 *
 * @author xiong
 * @Date 2021-10-19 14:24
 */
@Service
@AllArgsConstructor
public class RecordLineInputOutputOrderServiceHourImpl extends ServiceImpl<RecordLineInputOutputOrderHourMapper, RecordLineInputOutputOrderHourEntity> implements RecordLineInputOutputOrderHourService {

    @Override
    public List<RecordLineInputOutputOrderHourEntity> getInputOutput(Integer lineId, List<Integer> lineIds, Date startHour, Date endHour) {
        LambdaQueryWrapper<RecordLineInputOutputOrderHourEntity> wrapper = new LambdaQueryWrapper<>();
        if (!CollectionUtils.isEmpty(lineIds)) {
            wrapper.in(RecordLineInputOutputOrderHourEntity::getLineId, lineIds);
        }
        WrapperUtil.eq(wrapper, RecordLineInputOutputOrderHourEntity::getLineId, lineId);
        wrapper.between(RecordLineInputOutputOrderHourEntity::getTime, startHour, endHour)
                .orderByAsc(RecordLineInputOutputOrderHourEntity::getTime);
        return this.list(wrapper);
    }
}
