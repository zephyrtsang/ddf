package com.yelink.dfs.service.oplog.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.entity.oplog.OpLogEntity;
import com.yelink.dfs.entity.oplog.OpLogMongoEntity;
import com.yelink.dfs.mapper.oplog.OpLogMapper;
import com.yelink.dfs.open.v1.mongodb.dto.ConditionDTO;
import com.yelink.dfs.open.v1.mongodb.dto.SortDTO;
import com.yelink.dfs.service.mongodb.MongodbService;
import com.yelink.dfs.service.oplog.OpLogArchiveService;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 操作日志归档服务实现
 * <p>
 * 功能：
 * 1. 定时归档 - 每天凌晨2点执行归档任务
 * 2. 冷热数据分离 - MySQL存储0-6个月热数据，MongoDB存储6个月以上冷数据
 * 3. MongoDB集成 - 使用时序数据库，自动过期
 * 
 * @author yelink
 * @version 2.0.0
 */
@Slf4j
@Service
public class OpLogArchiveServiceImpl implements OpLogArchiveService {

    @Resource
    private OpLogMapper opLogMapper;

    @Resource
    private MongodbService mongodbService;

    @Resource
    private MongoTemplate mongoTemplate;

    /**
     * 热数据保留天数（6个月）
     */
    private static final int HOT_DATA_DAYS = 180;

    /**
     * 每批次归档的数量
     */
    private static final int BATCH_SIZE = 1000;

    /**
     * MongoDB集合名称
     */
    private static final String MONGO_COLLECTION = "dfs_oper_log";

    /**
     * 执行归档任务
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int archiveOldLogs() {
        // 计算归档边界时间（6个月前）
        Date archiveBoundary = DateUtil.addDate(new Date(), -HOT_DATA_DAYS);
        String archiveBoundaryStr = DateUtil.format(archiveBoundary, DateUtil.DATETIME_FORMAT);

        log.info("开始归档任务，归档边界时间：{}", archiveBoundaryStr);

        int totalArchived = 0;
        boolean hasMore = true;

        while (hasMore) {
            // 分批查询需要归档的日志
            List<OpLogEntity> logsToArchive = queryLogsToArchive(archiveBoundary, BATCH_SIZE);

            if (logsToArchive.isEmpty()) {
                break;
            }

            // 归档到MongoDB
            int archived = archiveBatch(logsToArchive);
            totalArchived += archived;

            log.info("已归档批次：{}条日志，累计：{}", archived, totalArchived);

            // 如果本批次数量小于批次大小，说明已经没有更多数据了
            if (logsToArchive.size() < BATCH_SIZE) {
                hasMore = false;
            }
        }

        log.info("归档任务完成，总计归档：{}条日志", totalArchived);
        return totalArchived;
    }

    /**
     * 手动归档指定时间范围的日志
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int archiveLogsByTimeRange(String startTime, String endTime) {
        log.info("开始手动归档任务，时间范围：{} 至 {}", startTime, endTime);

        int totalArchived = 0;
        boolean hasMore = true;

        while (hasMore) {
            // 分批查询指定时间范围的日志
            LambdaQueryWrapper<OpLogEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.between(OpLogEntity::getOperateTime, startTime, endTime)
                    .orderByAsc(OpLogEntity::getOperateTime)
                    .last("LIMIT " + BATCH_SIZE);

            List<OpLogEntity> logsToArchive = opLogMapper.selectList(wrapper);

            if (logsToArchive.isEmpty()) {
                break;
            }

            // 归档到MongoDB
            int archived = archiveBatch(logsToArchive);
            totalArchived += archived;

            log.info("已归档批次：{}条日志，累计：{}", archived, totalArchived);

            if (logsToArchive.size() < BATCH_SIZE) {
                hasMore = false;
            }
        }

        log.info("手动归档任务完成，总计归档：{}条日志", totalArchived);
        return totalArchived;
    }

    /**
     * 查询需要归档的日志
     */
    private List<OpLogEntity> queryLogsToArchive(Date archiveBoundary, int limit) {
        LambdaQueryWrapper<OpLogEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(OpLogEntity::getOperateTime, archiveBoundary)
                .orderByAsc(OpLogEntity::getOperateTime)
                .last("LIMIT " + limit);

        return opLogMapper.selectList(wrapper);
    }

    /**
     * 归档一批日志
     */
    private int archiveBatch(List<OpLogEntity> logs) {
        if (logs == null || logs.isEmpty()) {
            return 0;
        }

        try {
            // 1. 转换为MongoDB实体
            List<OpLogMongoEntity> mongoEntities = logs.stream().map(this::convertToMongoEntity).toList();
            mongoTemplate.insertAll(mongoEntities);

            // 3. 从MySQL删除已归档的日志
            List<Long> idsToDelete = logs.stream().map(OpLogEntity::getId).toList();

            int deleted = opLogMapper.deleteBatchIds(idsToDelete);

            log.debug("已归档{}条日志到MongoDB，并从MySQL删除{}条日志",
                    mongoEntities.size(), deleted);

            return mongoEntities.size();

        } catch (Exception e) {
            log.error("归档批次失败", e);
            throw new RuntimeException("归档批次失败", e);
        }
    }

    /**
     * 转换为MongoDB实体
     */
    private OpLogMongoEntity convertToMongoEntity(OpLogEntity entity) {
        OpLogMongoEntity mongoEntity = new OpLogMongoEntity();
        BeanUtils.copyProperties(entity, mongoEntity);
        mongoEntity.setId(null); // MongoDB会自动生成_id
        mongoEntity.setArchiveTime(new Date());

        return mongoEntity;
    }

    /**
     * 获取归档统计信息
     */
    @Override
    public ArchiveStatistics getArchiveStatistics() {
        ArchiveStatistics statistics = new ArchiveStatistics();

        try {
            // 1. 统计热数据数量（MySQL）
            long hotDataCount = opLogMapper.selectCount(null);
            statistics.setHotDataCount(hotDataCount);

            // 2. 查询最早的热数据时间
            LambdaQueryWrapper<OpLogEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.orderByAsc(OpLogEntity::getOperateTime).last("LIMIT 1");
            OpLogEntity earliestHotLog = opLogMapper.selectOne(wrapper);
            if (earliestHotLog != null && earliestHotLog.getOperateTime() != null) {
                statistics.setEarliestHotDataTime(
                        DateUtil.format(earliestHotLog.getOperateTime(), DateUtil.DATETIME_FORMAT)
                );
            }

            // 3. 统计冷数据数量（MongoDB）
            long coldDataCount = mongoTemplate.count(new Query(), MONGO_COLLECTION);
            statistics.setColdDataCount(coldDataCount);

            // 4. 查询最早的冷数据时间
            Query query = new Query();
            query.with(org.springframework.data.domain.Sort.by(
                    org.springframework.data.domain.Sort.Direction.ASC, "operate_time"
            )).limit(1);
            OpLogMongoEntity earliestColdLog = mongoTemplate.findOne(query, OpLogMongoEntity.class, MONGO_COLLECTION);
            if (earliestColdLog != null && earliestColdLog.getOperateTime() != null) {
                statistics.setEarliestColdDataTime(
                        DateUtil.format(earliestColdLog.getOperateTime(), DateUtil.DATETIME_FORMAT)
                );
            }

            // 5. 查询最后归档时间
            Query lastArchiveQuery = new Query();
            lastArchiveQuery.with(org.springframework.data.domain.Sort.by(
                    org.springframework.data.domain.Sort.Direction.DESC, "archive_time"
            )).limit(1);
            OpLogMongoEntity lastArchivedLog = mongoTemplate.findOne(
                    lastArchiveQuery, OpLogMongoEntity.class, MONGO_COLLECTION
            );
            if (lastArchivedLog != null && lastArchivedLog.getArchiveTime() != null) {
                statistics.setLastArchiveTime(
                        DateUtil.format(lastArchivedLog.getArchiveTime(), DateUtil.DATETIME_FORMAT)
                );
            }

        } catch (Exception e) {
            log.error("获取归档统计信息失败", e);
        }

        return statistics;
    }
}

