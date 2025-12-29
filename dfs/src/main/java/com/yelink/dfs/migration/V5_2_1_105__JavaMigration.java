package com.yelink.dfs.migration;

import com.yelink.dfs.constant.target.JingzhiVectorEnum;
import com.yelink.dfs.entity.oplog.OpLogMongoEntity;
import com.yelink.dfs.service.mongodb.MongodbService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.utils.ColumnUtil;
import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;


/**
 * @author idea
 */
@Slf4j
public class V5_2_1_105__JavaMigration extends BaseJavaMigration {

    /**
     * MongoDB集合名称
     */
    private static final String OPLOG_COLLECTION = "dfs_oper_log";

    @Override
    public void migrate(Context context) {
        // 初始化操作日志MongoDB时序数据库
        initOpLogMongoDatabase();
    }

    /**
     * 初始化操作日志MongoDB时序数据库
     */
    private void initOpLogMongoDatabase() {
        try {
            log.info("开始初始化操作日志MongoDB时序数据库...");

            MongodbService mongodbService = SpringUtil.getBean(MongodbService.class);

            // 创建时序数据库
            // timeField: operateTime（操作时间）
            // metaField: module（业务模块，用于分组）
            mongodbService.createTimeSeriesDataBase(
                    ColumnUtil.getField(OpLogMongoEntity::getOperateTime),
                    ColumnUtil.getField(OpLogMongoEntity::getModule),
                    OPLOG_COLLECTION);

            // 创建索引
            mongodbService.addIndex(ColumnUtil.getField(OpLogMongoEntity::getLogId), OPLOG_COLLECTION);
            mongodbService.addIndex(ColumnUtil.getField(OpLogMongoEntity::getUsername), OPLOG_COLLECTION);
            mongodbService.addIndex(ColumnUtil.getField(OpLogMongoEntity::getOpType), OPLOG_COLLECTION);
            mongodbService.addIndex(ColumnUtil.getField(OpLogMongoEntity::getObjectType), OPLOG_COLLECTION);
            mongodbService.addIndex(ColumnUtil.getField(OpLogMongoEntity::getObjectId), OPLOG_COLLECTION);

            log.info("操作日志MongoDB时序数据库初始化成功");
        } catch (Exception e) {
            log.error("操作日志MongoDB时序数据库初始化失败", e);
        }
    }

}

