package com.yelink.dfs.service.impl.target.device;

import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.target.TargetModelEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description: 每天实时能耗(0点算起)
 * @Author: zengzhengfu
 * @Date: 2022/5/30
 */
@Slf4j
@Service(MethodConst.DAILY_ENERGY_CONSUMPTION_CONSTANT_FROM_ZERO_HOUR_AUTO_COLLECT)
public class EnergyConsumptionConstantFromZeroHourImpl extends EnergyConsumptionConstantImpl {

    @Async
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deal(TargetModelEntity targetModel) {
        super.dealFromZeroHour(targetModel);
    }
}
