package com.yelink.dfs.service.impl.target.limit;

import com.google.common.collect.Maps;
import com.yelink.dfs.constant.target.TargetLimitActionEnum;
import com.yelink.dfs.constant.target.TargetLimitTypeEnum;
import com.yelink.dfs.entity.target.TargetLimitConfigEntity;
import com.yelink.dfs.service.target.TargetLimitConfigService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

/**
 * 指标限制器
 * @author idea
 */
@Slf4j
public abstract class AbstractTargetLimitHandler implements ApplicationRunner {

    @Resource
    protected RedisTemplate<String, String> redisTemplate;

    @Resource
    protected TargetLimitConfigService targetLimitConfigService;

    /**
     * 限制器的唯一名称
     * @return 唯一名称
     */
    abstract protected String uniName();

    /**
     * 获取可通行的标识
     * @param uniCodes 唯一标识：如工单号
     * @param targetLimitType 指标限制的类型：与限制器(AbstractTargetLimitHandler的实现类)单独隔离开。如工单下不同的指标，可以读取不同的配置
     * @return 可通行的标识
     */
    public Set<String> accessUniCodes(List<String> uniCodes, TargetLimitTypeEnum targetLimitType) {
        Set<String> forbidSet = this.forbidUniCodes(uniCodes, targetLimitType);
        return uniCodes.stream().filter(e -> !forbidSet.contains(e)).collect(Collectors.toSet());
    }
    /**
     * 获取标识集合禁行
     * @param uniCodes 唯一标识：如工单号
     * @param targetLimitType 指标限制的类型：与限制器(AbstractTargetLimitHandler的实现类)单独隔离开。如工单下不同的指标，可以读取不同的配置
     * @return 禁行的标识集合
     */
    public Set<String> forbidUniCodes(List<String> uniCodes, TargetLimitTypeEnum targetLimitType) {
        // 先获最近一次更新的时间
        Map<String, Date> updateTimeMap = getRedisKeyDateMap(uniCodes, TargetLimitActionEnum.UPDATE);
        List<TargetLimitInstance> limitInstances = new ArrayList<>();
        Date now = new Date();
        // 与配置对比
        if(!CollectionUtils.isEmpty(updateTimeMap)) {
            List<TargetLimitConfigEntity> limitConfigs = targetLimitConfigService.listByType(targetLimitType);
            if(!CollectionUtils.isEmpty(limitConfigs)) {
                // 优化：最近没有更新时间, 则赋予当前时间, 并落入缓存。 避免往后找不到配置项，会一直触发指标
                preHandleUpdateMap(updateTimeMap);
                // 排序
                List<TargetLimitConfigEntity> sortConfigs = limitConfigs.stream()
                        .sorted(Comparator.comparing(TargetLimitConfigEntity::getLastDurationS))
                        .collect(toList());
                for(int i = 0; i < sortConfigs.size(); i++) {
                    TargetLimitConfigEntity limitConfig = sortConfigs.get(i);
                    // 下限
                    long down = limitConfig.getLastDurationS();
                    // 上限
                    long up;
                    // 最后一个?
                    if(i == sortConfigs.size() -1) {
                        up = Long.MAX_VALUE;
                    }else {
                        up = sortConfigs.get(i + 1).getLastDurationS();
                    }
                    List<TargetLimitInstance> instances = updateTimeMap.entrySet().stream().filter(entry -> {
                        // 已经保证value绝对有值
                        long deltaLastUpdateTimeS = (now.getTime() - entry.getValue().getTime()) / 1000;
                        return deltaLastUpdateTimeS < up && deltaLastUpdateTimeS >= down;
                    }).map(entry -> TargetLimitInstance.builder()
                            .uniCode(entry.getKey())
                            .config(limitConfig)
                            .build()
                    ).collect(toList());
                    limitInstances.addAll(instances);
                }
            }
        }
        //
        Map<String, TargetLimitConfigEntity> uniCodeConfigMap = limitInstances.stream()
                .collect(Collectors.toMap(TargetLimitInstance::getUniCode, TargetLimitInstance::getConfig));

        // 最近执行的时间
        Map<String, Date> execTimeMap = getRedisKeyDateMap(uniCodes, TargetLimitActionEnum.EXEC);
        // 根据更新频率, 筛选放行的数据
        List<String> forbiddenUniCodes = new ArrayList<>();
        for(Map.Entry<String, Date> execTimeEntry: execTimeMap.entrySet()) {
            String uniCode = execTimeEntry.getKey();
            Date lastExecTime = execTimeEntry.getValue();
            if(lastExecTime == null) {
                log.debug("uniCode: {}, 最近未执行过, 本次放行", uniCode);
                continue;
            }
            TargetLimitConfigEntity targetLimitConfig = uniCodeConfigMap.get(uniCode);
            if(targetLimitConfig == null) {
                // 会导致没有最近更新时间的项被执行！
                log.debug("uniCode: {}, 匹配不到限制规则, 本次放行", uniCode);
                continue;
            }
            Long calFrequencyS = targetLimitConfig.getCalFrequencyS();
            if(calFrequencyS == null) {
                forbiddenUniCodes.add(uniCode);
                log.debug("uniCode: {}, 对应限制规则: {}的计算频率不存在, 本次禁行", uniCode, targetLimitConfig);
                continue;
            }
            long deltaLastExecTimeS = (now.getTime() - lastExecTime.getTime()) / 1000;
            if(deltaLastExecTimeS >= calFrequencyS) {
                log.debug("uniCode: {}, 规则: {}, 最近一次执行时间：{} >= 计算频率, 本次放行", uniCode, targetLimitConfig, lastExecTime);
            }else {
                forbiddenUniCodes.add(uniCode);
                log.debug("uniCode: {}, 规则: {}, 最近一次执行时间：{} < 计算频率, 本次禁行", uniCode, targetLimitConfig, lastExecTime);
            }
        }
        // 放行的redis要刷新
        redisTemplate.opsForValue().multiSet(
                execTimeMap.keySet().stream()
                        // 不在禁止范围内的
                        .filter(e -> !forbiddenUniCodes.contains(e))
                        .collect(toMap(e -> buildRedisPrefix(TargetLimitActionEnum.EXEC, e), e -> DateUtil.dateTimeStr(now)))
        );
        return new HashSet<>(forbiddenUniCodes);
    }

    /**
     * 获取 标识-时间 的map
     * @param originKeys 标识集合：如工单号
     * @param action 操作行为
     * @return map<标识, 时间>
     */
    protected Map<String, Date> getRedisKeyDateMap(List<String> originKeys, TargetLimitActionEnum action) {
        List<String> keys = originKeys.stream().map(e -> buildRedisPrefix(action, e)).collect(toList());
        List<String> times = redisTemplate.opsForValue().multiGet(keys);
        if (CollectionUtils.isEmpty(times)) {
            return Maps.newHashMap();
        } else {
            Map<String, Date> result = new HashMap<>(keys.size());
            for (int i = 0; i < times.size(); i++) {
                result.put(originKeys.get(i), Optional.ofNullable(times.get(i)).map(e ->  DateUtil.parse(e, DateUtil.DATETIME_FORMAT)).orElse(null));
            }
            return result;
        }
    }

    protected String buildRedisPrefix(TargetLimitActionEnum action, String code) {
        return action.getRedisPrefix() + uniName() + ":" + code;
    }

    /**
     * 定时任务：固定间隔 + 随机延迟
     * 每次执行后大约等 5.83 ~ 6.16 小时再执行下一次
     */
    @Scheduled(fixedDelayString = "#{T(java.util.concurrent.ThreadLocalRandom).current().nextInt(21000000, 22200000)}")
    protected void startTask() {
        refreshUpdateTimeMap();
    }

    /**
     * 获取最新的数据
     * @return 最新的数据
     */
    abstract protected Collection<OriginData> buildLatestData();
    /**
     * 刷新更新时间的缓存
     */
    private void refreshUpdateTimeMap() {
        Collection<OriginData> lastData = buildLatestData();
        // 过滤没有更新时间的，交给 this.preHandleUpdateMap去处理（减少无用处理）
        List<OriginData> filterLastData = lastData.stream().filter(e -> e.getUpdateTime() != null).collect(toList());
        List<String> uniCodes = filterLastData.stream().map(OriginData::getCode).distinct().collect(toList());
        // 获取之前的缓存里的
        Map<String, Date> cacheMap = getRedisKeyDateMap(uniCodes, TargetLimitActionEnum.UPDATE);
        // 构建需要更新的数据
        Map<String, String> updateMap = filterLastData.stream().filter(e -> {
            Date updateTime = e.getUpdateTime();
            Date cacheTime = cacheMap.get(e.getCode());
            // 缓存没有 --> 更新缓存
            if (cacheTime == null) {
                return true;
            }
            // 查出的 > 缓存的 --> 更新缓存
            return updateTime.after(cacheTime);
        }).collect(toMap(
                e -> buildRedisPrefix(TargetLimitActionEnum.UPDATE, e.getCode()),
                e -> DateUtil.dateTimeStr(e.getUpdateTime())
        ));
        redisTemplate.opsForValue().multiSet(updateMap);
    }
    private void preHandleUpdateMap(Map<String, Date> cacheMap) {
        Date now = new Date();
        Map<String, String> updateMap = cacheMap.entrySet().stream()
                .filter(entry -> entry.getValue() == null)
                .collect(toMap(
                        entry -> buildRedisPrefix(TargetLimitActionEnum.UPDATE, entry.getKey()),
                        entry -> DateUtil.dateTimeStr(now)
                ));
        redisTemplate.opsForValue().multiSet(updateMap);
        cacheMap.forEach((k,v)-> {
            if(v == null) {
                cacheMap.put(k, now);
            }
        });
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try {
            refreshUpdateTimeMap();
        }catch (Exception e) {
            log.error("启动系统时[刷新更新时间的缓存]异常，但不影响启动。", e);
        }

    }


    @Data
    @Builder
    @ToString
    @NoArgsConstructor
    @AllArgsConstructor
    private static class TargetLimitInstance {
        private String uniCode;
        private TargetLimitConfigEntity config;
    }
    @Data
    @Builder
    @ToString
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OriginData {
        private String code;
        private Date updateTime;
    }
}
