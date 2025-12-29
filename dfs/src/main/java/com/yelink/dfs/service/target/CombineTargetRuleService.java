package com.yelink.dfs.service.target;

import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.service.device.IndicatorService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;


/**
 * @author zhuang
 * @description 组合指标的业务处理对象
 * @Date 2022/5/10
 */
@Service
@AllArgsConstructor
public class CombineTargetRuleService {

    private IndicatorService indicatorService;

    /**
     * 获取时间最近的一条数据
     */
    public IndicatorEntityDTO getRecentValue(Integer deviceId, String tableName, String fieldName, String startDate, String endDate, Boolean isFirst) {
        return indicatorService.getRecentValue(deviceId, tableName, fieldName, startDate, endDate, isFirst);
    }

    /**
     * 获取时间最远的一条数据
     */
    public IndicatorEntityDTO getFarthestValue(Integer deviceId, String tableName, String fieldName, String startDate, String endDate, Boolean isFirst) {
        return indicatorService.getFarthestValue(deviceId, tableName, fieldName, startDate, endDate, isFirst);
    }

    /**
     * 获取平均值，时间取最新的那一条数据
     */
    public IndicatorEntityDTO getAvgValue(Integer deviceId, String tableName, String fieldName, String startDate, String endDate) {
        return indicatorService.getAvgValue(deviceId, tableName, fieldName, startDate, endDate);
    }

    /**
     * 获取最大值
     */
    public IndicatorEntityDTO getMaxValue(Integer deviceId, String tableName, String fieldName, String startDate, String endDate) {
        return indicatorService.getMaxValue(deviceId, tableName, fieldName, startDate, endDate);
    }

    /**
     * 获取最小值
     */
    public IndicatorEntityDTO getMinValue(Integer deviceId, String tableName, String fieldName, String startDate, String endDate) {
        return indicatorService.getMinValue(deviceId, tableName, fieldName, startDate, endDate);
    }
}
