package com.yelink.dfs.service.impl.metrics;

import com.yelink.dfs.metrics.service.CommonMetricsService;
import com.yelink.dfs.service.impl.target.SdkMethodServiceImpl;
import com.yelink.dfs.service.target.TargetAlarmService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.metrics.api.MetricsApi;
import com.yelink.metrics.api.dto.MetricsUpsertDTO;
import com.yelink.metrics.api.dto.TriggerCallbackDTO;
import com.yelink.metrics.api.dto.common.CommonMaterialEntity;
import com.yelink.metrics.api.time.DailyVO;
import com.yelink.metrics.api.time.MonthlyVO;
import com.yelink.metrics.api.time.WeeklyVO;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.List;

/**
 * @author idea
 */
@Service
public class MetricsApiImpl implements MetricsApi {
    @Resource
    private TargetAlarmService targetAlarmService;

    @Resource
    private TargetModelService targetModelService;

    @Resource
    private SdkMethodServiceImpl sdkMethodService;

    @Resource
    private CommonMetricsService commonMetricsService;

    @Override
    public void triggerCallback(TriggerCallbackDTO o) {
        targetModelService.triggerCallback(o);
    }

    @Override
    public void refreshMetrics(MetricsUpsertDTO dto) {
        targetModelService.refreshMetrics(dto);
    }

    @Override
    public DailyVO getDaily() {
        return sdkMethodService.getDailyVO();
    }

    @Override
    public WeeklyVO getWeekly() {
        return sdkMethodService.getWeeklyVO();
    }

    @Override
    public MonthlyVO getMonthly() {
        return sdkMethodService.getMonthlyVO();
    }

    @Override
    public Collection<CommonMaterialEntity> getCommonMaterialEntitys(List<String> materialCodes) {
        return commonMetricsService.getCommonMaterialEntitys(materialCodes);
    }
}
