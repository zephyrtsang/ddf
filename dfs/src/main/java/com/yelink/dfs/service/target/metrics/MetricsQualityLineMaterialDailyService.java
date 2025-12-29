package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsQualityLineMaterialDailyEntity;

import java.util.List;


/**
 * Service
 *
 * @author shiqidi
 */
@DS(DsName.METRICS)
public interface MetricsQualityLineMaterialDailyService extends IService<MetricsQualityLineMaterialDailyEntity> {

    /**
     * 保存或更新 -> 通过唯一性
     * @param results 保存的数据
     */
    void saveOrUpdateBatchByUnique(List<MetricsQualityLineMaterialDailyEntity> results);

    /**
     * 批量删除, 通过uniCodes
     * @param uniCodes 唯一标识集合
     * @return 删除条数
     */
    int removeByUniCodes(List<String> uniCodes);
}
