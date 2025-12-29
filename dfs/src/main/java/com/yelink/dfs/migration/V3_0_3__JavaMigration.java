package com.yelink.dfs.migration;

import com.yelink.dfs.entity.device.dto.MetricsDocument;
import com.yelink.dfs.mapper.device.IndicatorMapper;
import com.yelink.dfs.service.mongodb.MongodbService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.utils.ColumnUtil;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;


/**
 * @Description: 创建设备状态表时间序列
 * @Author: zengzhengfu
 * @Date: 2024/2/23
 */
public class V3_0_3__JavaMigration extends BaseJavaMigration {

    @Override
    public void migrate(Context context) {
        MongodbService mongodbService = SpringUtil.getBean(MongodbService.class);
        IndicatorMapper indicatorMapper = SpringUtil.getBean(IndicatorMapper.class);
        String tableName = "dfs_record_device_state";
        mongodbService.createTimeSeriesDataBase(ColumnUtil.getField(MetricsDocument::getTime),
                ColumnUtil.getField(MetricsDocument::getDeviceId),
                tableName);
        mongodbService.addIndex(ColumnUtil.getField(MetricsDocument::getDeviceId), tableName);
        mongodbService.addIndex(ColumnUtil.getField(MetricsDocument::getTime), tableName);
    }


}
