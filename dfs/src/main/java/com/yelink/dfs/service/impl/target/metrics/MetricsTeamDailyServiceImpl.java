package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsTeamDailyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsTeamDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsTeamDailyService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author shiqidi
 */
@Service
@AllArgsConstructor
public class MetricsTeamDailyServiceImpl extends ServiceImpl<MetricsTeamDailyMapper, MetricsTeamDailyEntity> implements MetricsTeamDailyService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsTeamDailyEntity> results, Date recordDate) {
        List<MetricsTeamDailyEntity> existRecords = lambdaQuery().eq(MetricsTeamDailyEntity::getRecordDate, recordDate).list();
        Map<Integer, Integer> existTeamIdMap = existRecords.stream().collect(Collectors.toMap(MetricsTeamDailyEntity::getTeamId, MetricsTeamDailyEntity::getId));

        for(MetricsTeamDailyEntity r: results) {
            Integer teamId = r.getTeamId();
            if(existTeamIdMap.containsKey(teamId)) {
                r.setId(existTeamIdMap.get(teamId));
            }
        }
    }
}
