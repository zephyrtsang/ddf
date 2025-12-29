package com.yelink.dfs.service.impl.target;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.target.CombineTargetRuleEnum;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.target.CombineTargetEntity;
import com.yelink.dfs.entity.target.CombineTargetRecordEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.mapper.target.CombineTargetMapper;
import com.yelink.dfs.mapper.target.TargetModelMapper;
import com.yelink.dfs.service.device.IndicatorService;
import com.yelink.dfs.service.target.CombineTargetRecordService;
import com.yelink.dfs.service.target.CombineTargetRuleService;
import com.yelink.dfs.service.target.CombineTargetService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.PostConstruct;
import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/1/16
 */
@Slf4j
@Service
@AllArgsConstructor
public class CombineTargetServiceImpl extends ServiceImpl<CombineTargetMapper, CombineTargetEntity> implements CombineTargetService {

    private RedisTemplate<String, Object> redisTemplate;
    private IndicatorService indicatorService;
    private CombineTargetRuleService combineTargetRuleService;
    private CombineTargetRecordService combineTargetRecordService;
    private TargetModelMapper targetModelMapper;
    private static final Integer ZERO = 0;

    @FunctionalInterface
    interface MapFunction<A, B, C, D, E, F, R> {
        R apply(A a, B b, C c, D d, E e, F f);
    }

    /**
     * 组合指标的策略map
     */
    private Map<String, MapFunction<Integer, String, String, String, String, Boolean, IndicatorEntityDTO>> ruleMap;

    @PostConstruct
    public void combineTargetRuleInit() {
        ruleMap.put(CombineTargetRuleEnum.RECENT.getCode(), (deviceId, tableName, fieldName, startDate, endDate, isFirst) -> combineTargetRuleService.getRecentValue(deviceId, tableName, fieldName, startDate, endDate, isFirst));
        ruleMap.put(CombineTargetRuleEnum.FARTHEST.getCode(), (deviceId, tableName, fieldName, startDate, endDate, isFirst) -> combineTargetRuleService.getFarthestValue(deviceId, tableName, fieldName, startDate, endDate, isFirst));
        ruleMap.put(CombineTargetRuleEnum.AVG.getCode(), (deviceId, tableName, fieldName, startDate, endDate, isFirst) -> combineTargetRuleService.getAvgValue(deviceId, tableName, fieldName, startDate, endDate));
        ruleMap.put(CombineTargetRuleEnum.MAX.getCode(), (deviceId, tableName, fieldName, startDate, endDate, isFirst) -> combineTargetRuleService.getMaxValue(deviceId, tableName, fieldName, startDate, endDate));
        ruleMap.put(CombineTargetRuleEnum.MIN.getCode(), (deviceId, tableName, fieldName, startDate, endDate, isFirst) -> combineTargetRuleService.getMinValue(deviceId, tableName, fieldName, startDate, endDate));
    }

    @Override
    public List<CombineTargetEntity> getList(Integer modelId) {
        LambdaQueryWrapper<CombineTargetEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CombineTargetEntity::getModelId, modelId)
                .orderByDesc(CombineTargetEntity::getCreateTime);
        List<CombineTargetEntity> list = list(wrapper);
        for (CombineTargetEntity combineTargetEntity : list) {
            combineTargetEntity.setStrategyName(CombineTargetRuleEnum.getNameByCode(combineTargetEntity.getStrategy()));
        }
        return list;
    }

    @Override
    public void dealCombineTarget(String mainTargetIdAndDeviceId) throws ParseException {
        Boolean lock = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.COMBINE_TARGET_LOCK + mainTargetIdAndDeviceId, 0, 3, TimeUnit.SECONDS);
        if (lock == null || !lock) {
            return;
        }
        try {
            // 获取主指标的值(value 由 时间戳、指标值组成，通过 _ 分隔)
            String value = (String) redisTemplate.opsForValue().get(RedisKeyPrefix.COMBINE_TARGET_VALUE + mainTargetIdAndDeviceId);
            Map<String, Object> map = JacksonUtil.parseObject(value, new TypeReference<Map<String, Object>>() {
            });
            if (CollectionUtils.isEmpty(map) || map.get(Constant.TIME_KEY) == null) {
                return;
            }
            long keyTimeValue = (long) map.get(Constant.TIME_KEY);
            String keyTargetValue = (String) map.get(Constant.DATA_KEY);

            // 获取组合指标对象
            String[] split = mainTargetIdAndDeviceId.split(Constant.UNDERLINE);
            Integer mainTargetId = Integer.valueOf(split[0]);
            Integer deviceId = Integer.valueOf(split[1]);

            CombineTargetEntity combineTargetEntity = this.getById(mainTargetId);
            // 绑定关联指标
            bindRelatedTarget(keyTimeValue, keyTargetValue, combineTargetEntity, deviceId);
        } finally {
            // 删除缓存中的锁及主指标
            redisTemplate.delete(RedisKeyPrefix.COMBINE_TARGET_LOCK + mainTargetIdAndDeviceId);
            redisTemplate.delete(RedisKeyPrefix.COMBINE_TARGET_VALUE + mainTargetIdAndDeviceId);
        }

    }

    /**
     * 绑定关联指标
     */
    @Override
    public void bindRelatedTarget(long keyTimeValue, String keyTargetValue, CombineTargetEntity combineTargetEntity, Integer deviceId) throws ParseException {
        // 获取指标绑定的生产设备
        Date keyTargetTime = DateUtil.convertTimestamp2Date(keyTimeValue, DateUtil.DATETIME_FORMAT);
        // 获取关联指标的值
        IndicatorEntityDTO relatedDto = getRelatedTargetValue(keyTargetTime, combineTargetEntity, deviceId);
        // 根据规则对重复数据进行处理(覆盖 or 新增一条数据)
        coverOrAddRepeatData(keyTargetValue, combineTargetEntity.getKeyTarget(), combineTargetEntity, deviceId, relatedDto, keyTargetTime);
    }

    @Override
    public CombineTargetEntity edit(CombineTargetEntity entity, String username) {

        LambdaQueryWrapper<CombineTargetEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CombineTargetEntity::getKeyTarget, entity.getKeyTarget())
                .eq(CombineTargetEntity::getModelId, entity.getModelId())
                .eq(CombineTargetEntity::getRelatedTarget, entity.getRelatedTarget());
        CombineTargetEntity combineTargetEntity = this.getOne(queryWrapper);
        // 组合指标唯一性校验
        if (combineTargetEntity != null && !entity.getId().equals(combineTargetEntity.getId())) {
            throw new ResponseException(RespCodeEnum.COMBINATION_INDICATOR_ALREADY_EXISTS);
        }
        LambdaQueryWrapper<CombineTargetEntity> combineTargetQW = new LambdaQueryWrapper<>();
        combineTargetQW.eq(CombineTargetEntity::getCombineTarget, entity.getCombineTarget())
                .eq(CombineTargetEntity::getModelId, entity.getModelId());
        CombineTargetEntity combineTarget = this.getOne(combineTargetQW);
        // 组合指标名唯一性校验
        if (combineTarget != null && !entity.getId().equals(combineTarget.getId())) {
            throw new ResponseException(RespCodeEnum.DUPLICATE_COMBINATION_NAME);
        }
        // 组合指标中文名唯一性校验
        LambdaQueryWrapper<CombineTargetEntity> combineTargetNameQW = new LambdaQueryWrapper<>();
        combineTargetNameQW.eq(CombineTargetEntity::getCombineTargetName, entity.getCombineTargetName())
                .eq(CombineTargetEntity::getModelId, entity.getModelId());
        CombineTargetEntity combineTargetName = this.getOne(combineTargetNameQW);
        if (combineTargetName != null && !entity.getId().equals(combineTargetName.getId())) {
            throw new ResponseException(RespCodeEnum.DUPLICATE_COMBINATION_CNAME);
        }
        // 主指标是否存在校验
        LambdaUpdateWrapper<TargetModelEntity> keyTargetModelUW = new LambdaUpdateWrapper<>();
        keyTargetModelUW.eq(TargetModelEntity::getTargetName, entity.getKeyTarget())
                .eq(TargetModelEntity::getModelId, entity.getModelId());
        TargetModelEntity keyTargetModel = targetModelMapper.selectOne(keyTargetModelUW);
        if (keyTargetModel == null) {
            throw new ResponseException(RespCodeEnum.KEY_INDICATOR_DOES_NOT_EXIST);
        }
        // 关联指标是否存在校验
        LambdaUpdateWrapper<TargetModelEntity> relatedTargetModelUW = new LambdaUpdateWrapper<>();
        relatedTargetModelUW.eq(TargetModelEntity::getTargetName, entity.getRelatedTarget())
                .eq(TargetModelEntity::getModelId, entity.getModelId());
        TargetModelEntity relatedTargetModel = targetModelMapper.selectOne(relatedTargetModelUW);
        if (relatedTargetModel == null) {
            throw new ResponseException(RespCodeEnum.ASSOCIATED_METRIC_DOES_NOT_EXIST);
        }
        // 参与组合指标运算的指标采集设置为频率0
        keyTargetModelUW.set(TargetModelEntity::getFrequency, ZERO);
        targetModelMapper.update(keyTargetModel, keyTargetModelUW);
        relatedTargetModelUW.set(TargetModelEntity::getFrequency, ZERO);
        targetModelMapper.update(relatedTargetModel, relatedTargetModelUW);
//        redisTemplate.delete(RedisKeyPrefix.TARGET_METHOD_LIST);
        redisTemplate.expire(RedisKeyPrefix.TARGET_METHOD_LIST, 1, TimeUnit.SECONDS);
        redisTemplate.delete(RedisKeyPrefix.getTargetModelEntity(keyTargetModel.getTargetName()));
        redisTemplate.delete(RedisKeyPrefix.getTargetModelEntity(relatedTargetModel.getTargetName()));

        entity.setUpdateBy(username);
        entity.setUpdateTime(new Date());
        this.updateById(entity);
        return entity;
    }

    /**
     * 根据规则对重复数据进行处理(覆盖 or 新增一条数据)
     */
    private void coverOrAddRepeatData(String targetValue, String keyTargetName, CombineTargetEntity combineTargetEntity,
                                      Integer deviceId, IndicatorEntityDTO relatedDto, Date keyRecordTime) {
        String relatedValue = relatedDto == null ? "" : relatedDto.getDataVal();
        Date relatedTime = relatedDto == null ? null : DateUtil.parse(relatedDto.getTime(), DateUtil.DATETIME_FORMAT);
        if (combineTargetEntity.getRepeatDataDealMethod().equals(Constant.COVER_DATA)) {
            LambdaQueryWrapper<CombineTargetRecordEntity> recordWrapper = new LambdaQueryWrapper<>();
            recordWrapper.eq(CombineTargetRecordEntity::getDeviceId, deviceId)
                    .eq(CombineTargetRecordEntity::getKeyTarget, keyTargetName)
                    .eq(CombineTargetRecordEntity::getKeyValue, targetValue)
                    .eq(CombineTargetRecordEntity::getRelatedTarget, combineTargetEntity.getRelatedTarget());
            // 删除原数据，新增一条数据
            combineTargetRecordService.remove(recordWrapper);
            // 插入组合指标记录
            saveCombineTargetRecord(targetValue, keyTargetName, combineTargetEntity, deviceId, relatedValue,
                    keyRecordTime, relatedTime);
        } else if (combineTargetEntity.getRepeatDataDealMethod().equals(Constant.ADD_DATA)) {
            // 插入组合指标记录
            saveCombineTargetRecord(targetValue, keyTargetName, combineTargetEntity, deviceId, relatedValue,
                    keyRecordTime, relatedTime);
        }
    }

    /**
     * 插入组合指标记录
     */
    private void saveCombineTargetRecord(String targetValue, String keyTargetName, CombineTargetEntity combineTargetEntity,
                                         Integer deviceId, String relatedTargetValue, Date keyRecordTime, Date relatedRecordTime) {
        combineTargetRecordService.save(CombineTargetRecordEntity.builder()
                .deviceId(deviceId)
                .keyTarget(keyTargetName)
                .keyValue(targetValue)
                .keyTargetName(combineTargetEntity.getKeyTargetName())
                .keyRecordTime(keyRecordTime)
                .relatedTarget(combineTargetEntity.getRelatedTarget())
                .relatedValue(relatedTargetValue)
                .relatedTargetName(combineTargetEntity.getRelatedTargetName())
                .relatedRecordTime(relatedRecordTime)
                .combineTarget(combineTargetEntity.getCombineTarget())
                .combineTargetName(combineTargetEntity.getCombineTargetName())
                .time(new Date()).build());
    }

    /**
     * 获取关联指标的值
     */
    private IndicatorEntityDTO getRelatedTargetValue(Date keyTargetTime, CombineTargetEntity combineTargetEntity,
                                                     Integer deviceId) {
        // 获取时间范围内的所有数据，如果主指标先到，时间范围则取主指标之后，如果后到，时间范围则取主指标之前
        IndicatorEntityDTO dto = indicatorService.getFieldNameAndTableName(combineTargetEntity.getRelatedTarget());
        String fieldName = dto.getFieldName();
        String tableName = dto.getTableName();

        // 如果开始和结束时间都为0，则取最新的一条数据，否则按配置的时间单位参数进行查询
        if (combineTargetEntity.getStart() == 0 && combineTargetEntity.getEnd() == 0) {
            return indicatorService.getNewVal(tableName, fieldName, deviceId);
        } else {
            String startDate = null;
            String endDate = null;
            int start = combineTargetEntity.getFirst() ? combineTargetEntity.getStart() : -combineTargetEntity.getEnd();
            int end = combineTargetEntity.getFirst() ? combineTargetEntity.getEnd() : -combineTargetEntity.getStart();
            switch (combineTargetEntity.getUnit()) {
                case Constant.HOUR:
                    startDate = DateUtil.format(DateUtil.addHour(keyTargetTime, start), DateUtil.DATETIME_FORMAT);
                    endDate = DateUtil.format(DateUtil.addHour(keyTargetTime, end), DateUtil.DATETIME_FORMAT);
                    break;
                case Constant.MINUTE:
                    startDate = DateUtil.format(DateUtil.addMin(keyTargetTime, start), DateUtil.DATETIME_FORMAT);
                    endDate = DateUtil.format(DateUtil.addMin(keyTargetTime, end), DateUtil.DATETIME_FORMAT);
                    break;
                case Constant.SECOND:
                    startDate = DateUtil.format(DateUtil.addSec(keyTargetTime, start), DateUtil.DATETIME_FORMAT);
                    endDate = DateUtil.format(DateUtil.addSec(keyTargetTime, end), DateUtil.DATETIME_FORMAT);
                    break;
                default:
                    break;
            }
            // 时间范围内的数据根据规则进行数据绑定
            return ruleMap.get(combineTargetEntity.getStrategy()).apply(deviceId, tableName, fieldName, startDate, endDate, combineTargetEntity.getFirst());
        }
    }
}
