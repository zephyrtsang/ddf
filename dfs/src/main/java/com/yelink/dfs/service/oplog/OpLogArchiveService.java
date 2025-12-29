package com.yelink.dfs.service.oplog;

import lombok.Data;
import lombok.RequiredArgsConstructor;

/**
 * 操作日志归档服务接口
 * <p>
 * 功能：
 * 1. 定时归档 - 将超过6个月的热数据归档到MongoDB
 * 2. 冷热数据分离 - MySQL存储热数据，MongoDB存储冷数据
 * 3. MongoDB集成 - 使用时序数据库存储归档数据
 *
 * @author yelink
 * @version 2.0.0
 */
public interface OpLogArchiveService {

    /**
     * 执行归档任务
     * <p>
     * 将超过指定天数的操作日志从MySQL归档到MongoDB
     *
     * @return 归档的日志数量
     */
    int archiveOldLogs();

    /**
     * 手动归档指定时间范围的日志
     *
     * @param startTime 开始时间（格式：yyyy-MM-dd HH:mm:ss）
     * @param endTime   结束时间（格式：yyyy-MM-dd HH:mm:ss）
     * @return 归档的日志数量
     */
    int archiveLogsByTimeRange(String startTime, String endTime);

    /**
     * 获取归档统计信息
     *
     * @return 统计信息（包括热数据数量、冷数据数量等）
     */
    ArchiveStatistics getArchiveStatistics();

    /**
     * 归档统计信息
     */
    @Data
    @RequiredArgsConstructor
    class ArchiveStatistics {
        /**
         * 热数据数量（MySQL）
         */
        private long hotDataCount;

        /**
         * 冷数据数量（MongoDB）
         */
        private long coldDataCount;

        /**
         * 最早的热数据时间
         */
        private String earliestHotDataTime;

        /**
         * 最早的冷数据时间
         */
        private String earliestColdDataTime;

        /**
         * 最后归档时间
         */
        private String lastArchiveTime;

    }
}

