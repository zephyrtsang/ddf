package com.yelink.dfs.service.impl.target.device;

import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.target.TargetModelEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 每天实时用水能耗(首班时间算起)
 * @author shiqidi
 */
@Slf4j
@Service(MethodConst.DAILY_WATER_CONSUMPTION_CONSTANT_FROM_ZERO_HOUR_AUTO_COLLECT)
public class WaterConsumptionConstantFromZeroHourImpl extends WaterConsumptionConstantImpl {

    @Async
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deal(TargetModelEntity targetModel) {
        super.dealFromZeroHour(targetModel);
    }
}
