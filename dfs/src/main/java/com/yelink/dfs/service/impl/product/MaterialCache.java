package com.yelink.dfs.service.impl.product;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yelink.dfs.constant.DictTypeEnum;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.common.config.MatchMethodEnum;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.dto.MaterialCacheSelectDTO;
import com.yelink.dfs.event.PerMinute;
import com.yelink.dfs.event.listener.PerMinuteListener;
import com.yelink.dfs.mapper.product.MaterialMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

/**
 * 物料缓存
 * @author idea
 */
@Slf4j
@Service
public class MaterialCache implements ApplicationRunner, PerMinuteListener {

    @Resource
    private MaterialMapper materialMapper;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Resource
    private DictService dictService;

    /**
     *  考虑到多个缓存列表必须保持一致，这里用读写锁
     */
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    /**
     * 物料相关缓存
     */
    private final List<String> CODE_CACHE = new ArrayList<>();
    private final List<String> NAME_CACHE = new ArrayList<>();



    @Override
    public void run(ApplicationArguments args) throws Exception {
        this.refreshCache();
    }

    /**
     * 单机刷新物料缓存
     */
    public void refreshCache() {
        redisTemplate.opsForValue().set(RedisKeyPrefix.MATERIAL_CACHE, 0, 1, TimeUnit.HOURS);
        // 防止aop失效
        if(SpringUtil.getBean(MaterialCache.class).isDisableCache()) {
            return;
        }
        lock.writeLock().lock();
        try {
            CODE_CACHE.clear();
            NAME_CACHE.clear();
            List<MaterialEntity> materials = materialMapper.selectList(Wrappers.query());
            // 保证顺序一致
            for (MaterialEntity material : materials) {
                CODE_CACHE.add(material.getCode());
                NAME_CACHE.add(material.getName());
            }
        }finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * 查询物料缓存
     * @param dto 查询入参
     * @return 物料编码集合
     */
    public List<String> query(MaterialCacheSelectDTO dto) {
        lock.readLock().lock();
        try {
            // 所有的配对（索引）集合
            List<List<Integer>> matchIndexList = new ArrayList<>();
            // 名称
            if(StringUtils.isNotBlank(dto.getLikeName())) {
                List<Integer> matchIndex = new ArrayList<>();
                for (int i = 0; i < NAME_CACHE.size(); i++) {
                    String name = NAME_CACHE.get(i);
                    if(match(name, dto.getLikeName(), dto.toNameMatchMethod())) {
                        matchIndex.add(i);
                    }
                }
                matchIndexList.add(matchIndex);
            }
            // 编码
            if(StringUtils.isNotBlank(dto.getLikeCode())) {
                List<Integer> matchIndex = new ArrayList<>();
                for (int i = 0; i < CODE_CACHE.size(); i++) {
                    String code = CODE_CACHE.get(i);
                    if(match(code, dto.getLikeCode(), dto.toCodeMatchMethod())) {
                        matchIndex.add(i);
                    }
                }
                matchIndexList.add(matchIndex);
            }

            // 没有配对集合，即没有查询条件，返回所有
            if(CollUtil.isEmpty(matchIndexList)) {
                return CODE_CACHE;
            }else {
                // 所有集合的交集
                List<Integer> resultIndex = new ArrayList<>(matchIndexList.get(0));
                if(matchIndexList.size() > 1) {
                    for (int i = 1; i < matchIndexList.size(); i++) {
                        List<Integer> other = matchIndexList.get(i);
                        // 交集
                        resultIndex.retainAll(other);
                    }
                }
                return resultIndex.stream().map(CODE_CACHE::get).collect(Collectors.toList());
            }
        }finally {
            lock.readLock().unlock();
        }
    }

    private boolean match(String target, String param, MatchMethodEnum matchMethod) {
        switch (matchMethod) {
            case LIKE:
                return target.contains(param);
            case LIKE_RIGHT:
                return target.startsWith(param);
            default:
                return false;
        }
    }

    /**
     * 通知所有主机刷新缓存
     */
    public void noticeInstanceRefreshCache() {
        // 通过对 key 过期的监听
        redisTemplate.expire(RedisKeyPrefix.MATERIAL_CACHE, 1, TimeUnit.SECONDS);
    }

    /**
     * 是否关闭缓存
     * @return boolean
     */
    public boolean isDisableCache() {
        Object o = redisTemplate.opsForValue().get(RedisKeyPrefix.MATERIAL_CACHE_SWITCH);
        if(!(o instanceof Boolean)) {
            return !refreshSwitch();
        }else {
            return !(boolean)o;
        }
    }

    /**
     * 刷新缓存开关
     * @return 是否关闭
     */
    public boolean refreshSwitch() {
        String dictStr = RedisKeyPrefix.MATERIAL_CACHE;
        List<DictEntity> dictList = dictService.lambdaQuery()
                .eq(DictEntity::getCode, dictStr)
                .eq(DictEntity::getName, dictStr)
                .eq(DictEntity::getType, DictTypeEnum.CACHE_SWITCH.getType())
                .list();
        DictEntity dict;
        if(CollUtil.isEmpty(dictList)) {
            dict = DictEntity.builder().code(dictStr).name(dictStr).type(DictTypeEnum.CACHE_SWITCH.getType()).value(Constants.TRUE_STR).build();
            dictService.save(dict);
        }else {
            dict = dictList.get(0);
            if(dictList.size() > 1) {
                List<Integer> removeIds = dictList.stream().skip(1).map(DictEntity::getId).collect(Collectors.toList());
                dictService.removeByIds(removeIds);
            }
        }
        boolean curV = Constants.TRUE_STR.equals(dict.getValue());
        Object oldV = redisTemplate.opsForValue().get(RedisKeyPrefix.MATERIAL_CACHE_SWITCH);
        // 如果开关有变化,且开关打开：刷新物料缓存
        if(!Objects.equals(curV, oldV) && curV) {
            this.noticeInstanceRefreshCache();
        }
        redisTemplate.opsForValue().set(RedisKeyPrefix.MATERIAL_CACHE_SWITCH, curV);
        return curV;
    }

    @Override
    public void perMinuteTrigger(PerMinute event) {
        this.refreshSwitch();
    }
}
