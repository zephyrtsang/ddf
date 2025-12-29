package com.yelink.inner.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yelink.dfs.entity.oplog.OpLogEntity;
import com.yelink.dfs.entity.oplog.OpLogEvent;
import com.yelink.dfs.service.oplog.OpLogService;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 操作日志Kafka消息处理器
 * 
 * @author yelink
 * @version 2.0.0
 */
@Slf4j
@Component
@AllArgsConstructor
public class KafkaOpLogHandler {

    private final OpLogService opLogService;
    private final ObjectMapper objectMapper;

    /**
     * 处理操作日志消息
     *
     * @param records Kafka消息记录列表
     */
    public void handleOpLogMessages(List<ConsumerRecord<?, ?>> records) {
        if (records == null || records.isEmpty()) {
            return;
        }

        log.info("本次批量处理操作日志kafka消息数：{}", records.size());

        List<OpLogEntity> logs = new ArrayList<>();
        Set<Long> logIds = new HashSet<>();

        // 用于缓存用户的最近设备信息（避免重复查询）
        Map<String, DeviceInfo> userDeviceCache = new HashMap<>();

        for (ConsumerRecord<?, ?> record : records) {
            try {
                String message = (String) record.value();

                // 解析JSON消息
                OpLogEvent event = objectMapper.readValue(message, OpLogEvent.class);

                // 幂等性检查：防止重复消费
                if (logIds.contains(event.getLogId())) {
                    log.warn("Duplicate logId detected: {}, skipping", event.getLogId());
                    continue;
                }
                logIds.add(event.getLogId());

                // 转换为实体
                OpLogEntity entity = convertToEntity(event);

                // 🔥 补全设备信息和操作系统信息
                fillDeviceAndOsInfo(entity, userDeviceCache);

                logs.add(entity);

            } catch (Exception e) {
                log.error("Failed to parse oplog message: {}, error: {}", record.value(), e.getMessage(), e);
            }
        }

        // 批量保存到数据库
        if (!logs.isEmpty()) {
            try {
                int savedCount = opLogService.batchSave(logs);
                log.info("Successfully saved {} operation logs to database", savedCount);
            } catch (Exception e) {
                log.error("Failed to save operation logs to database", e);
                throw e; // 抛出异常，让Kafka重试
            }
        }
    }

    /**
     * 将操作日志事件转换为实体
     *
     * @param event 操作日志事件
     * @return 操作日志实体
     */
    private OpLogEntity convertToEntity(OpLogEvent event) {
        OpLogEntity entity = JacksonUtil.convertObject(event, OpLogEntity.class);
        // 设置创建时间
        if (entity.getCreateTime() == null) {
            entity.setCreateTime(new Date());
        }
        return entity;
    }

    /**
     * 补全设备信息和操作系统信息
     * <p>
     * 策略：
     * 1. 如果当前日志已有 device 和 os 信息，直接使用
     * 2. 如果缺失，从缓存中查找该用户的最近设备信息
     * 3. 如果缓存中没有，从数据库查询该用户最近一条有设备信息的日志
     * 4. 将查询结果缓存，避免重复查询
     *
     * @param entity 操作日志实体
     * @param userDeviceCache 用户设备信息缓存
     */
    private void fillDeviceAndOsInfo(OpLogEntity entity, Map<String, DeviceInfo> userDeviceCache) {
        // 如果已有完整的设备信息和操作系统信息，无需补全
        if (StringUtils.hasText(entity.getDevice()) && StringUtils.hasText(entity.getOs())) {
            log.debug("日志已有完整的设备信息，无需补全: username={}, device={}, os={}",
                    entity.getUsername(), entity.getDevice(), entity.getOs());
            return;
        }

        String username = entity.getUsername();
        if (!StringUtils.hasText(username)) {
            log.debug("用户名为空，无法补全设备信息");
            return;
        }

        // 1. 从缓存中查找
        DeviceInfo cachedInfo = userDeviceCache.get(username);
        if (cachedInfo != null) {
            applyDeviceInfo(entity, cachedInfo);
            log.debug("从缓存中补全设备信息: username={}, device={}, os={}",
                    username, cachedInfo.device, cachedInfo.os);
            return;
        }

        // 2. 从数据库查询该用户最近一条有设备信息的日志
        try {
            LambdaQueryWrapper<OpLogEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(OpLogEntity::getUsername, username)
                    .isNotNull(OpLogEntity::getDevice)
                    .isNotNull(OpLogEntity::getOs)
                    .ne(OpLogEntity::getDevice, "")
                    .ne(OpLogEntity::getOs, "")
                    .orderByDesc(OpLogEntity::getOperateTime)
                    .last("LIMIT 1");

            OpLogEntity latestLog = opLogService.getOne(wrapper);

            if (latestLog != null) {
                DeviceInfo deviceInfo = new DeviceInfo(
                        latestLog.getDevice(),
                        latestLog.getOs(),
                        latestLog.getBrowser()
                );

                // 缓存设备信息
                userDeviceCache.put(username, deviceInfo);

                // 应用到当前日志
                applyDeviceInfo(entity, deviceInfo);

                log.info("从数据库补全设备信息: username={}, device={}, os={}, browser={}",
                        username, deviceInfo.device, deviceInfo.os, deviceInfo.browser);
            } else {
                log.debug("未找到用户的历史设备信息: username={}", username);

                // 缓存空结果，避免重复查询
                userDeviceCache.put(username, DeviceInfo.EMPTY);
            }

        } catch (Exception e) {
            log.error("查询用户历史设备信息失败: username={}, error={}", username, e.getMessage(), e);
        }
    }

    /**
     * 应用设备信息到日志实体
     *
     * @param entity 日志实体
     * @param deviceInfo 设备信息
     */
    private void applyDeviceInfo(OpLogEntity entity, DeviceInfo deviceInfo) {
        if (deviceInfo == null || deviceInfo == DeviceInfo.EMPTY) {
            return;
        }

        // 只补全缺失的字段
        if (!StringUtils.hasText(entity.getDevice()) && StringUtils.hasText(deviceInfo.device)) {
            entity.setDevice(deviceInfo.device);
        }
        if (!StringUtils.hasText(entity.getOs()) && StringUtils.hasText(deviceInfo.os)) {
            entity.setOs(deviceInfo.os);
        }
        if (!StringUtils.hasText(entity.getBrowser()) && StringUtils.hasText(deviceInfo.browser)) {
            entity.setBrowser(deviceInfo.browser);
        }
    }

    /**
     * 设备信息内部类
     */
    private static class DeviceInfo {
        /** 空设备信息（用于标记查询过但没有结果） */
        static final DeviceInfo EMPTY = new DeviceInfo(null, null, null);

        final String device;
        final String os;
        final String browser;

        DeviceInfo(String device, String os, String browser) {
            this.device = device;
            this.os = os;
            this.browser = browser;
        }
    }
}

