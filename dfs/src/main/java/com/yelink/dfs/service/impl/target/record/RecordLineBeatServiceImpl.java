package com.yelink.dfs.service.impl.target.record;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.record.RecordLineBeatEntity;
import com.yelink.dfs.mapper.target.record.RecordLineBeatMapper;
import com.yelink.dfs.service.target.record.RecordLineBeatService;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-09-08 20:11
 */
@Service
public class RecordLineBeatServiceImpl extends ServiceImpl<RecordLineBeatMapper, RecordLineBeatEntity> implements RecordLineBeatService {


    @Override
    public List<RecordLineBeatEntity> getLineBeat(Integer lineId, String start, String end) {
        LambdaQueryWrapper<RecordLineBeatEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordLineBeatEntity::getLineId, lineId)
                .between(RecordLineBeatEntity::getTime, start, end);
        List<RecordLineBeatEntity> list = this.list(wrapper);
        List<RecordLineBeatEntity> collect = new ArrayList<>();
        if (!CollectionUtils.isEmpty(list)) {
            collect = list.stream().filter(o -> o.getBeat5min() != null)
                    .sorted(Comparator.comparing(RecordLineBeatEntity::getTime)).collect(Collectors.toList());
        }
        return collect;
    }

    @Override
    public RecordLineBeatEntity getLastByLineId(Integer lineId) {
        return this.lambdaQuery()
                .eq(RecordLineBeatEntity::getLineId, lineId)
                .orderByDesc(RecordLineBeatEntity::getTime)
                .orderByDesc(RecordLineBeatEntity::getId)
                .last("limit 1").one();
    }

}
