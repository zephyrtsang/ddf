package com.yelink.dfs.service.impl.order;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.rule.RulePrefixEnum;
import com.yelink.dfs.entity.order.RuleSeqEntity;
import com.yelink.dfs.entity.rule.AutoIncrementConfigEntity;
import com.yelink.dfs.mapper.order.RuleSeqMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.order.RuleSeqService;
import com.yelink.dfs.service.rule.NumberRuleService;
import com.yelink.dfs.service.rule.RuleAutoIncrementConfigService;
import com.yelink.dfscommon.constant.dfs.rule.NumberRulesConfigEntity;
import com.yelink.dfscommon.dto.dfs.RuleDetailDTO;
import com.yelink.dfscommon.utils.DateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Service
 *
 * @author yijx
 * @Date 2021-09-26 15:28
 */
@Service

public class RuleSeqServiceImpl extends ServiceImpl<RuleSeqMapper, RuleSeqEntity> implements RuleSeqService {
    @Autowired
    private RuleSeqMapper ruleSeqMapper;
    @Autowired
    private DictService dictService;
    @Autowired
    private NumberRuleService numberRuleService;
    @Autowired
    private RuleAutoIncrementConfigService ruleAutoIncrementConfigService;

    @Override
    public Integer getSeqAddOne(String type, RuleDetailDTO ruleDetailDTO, String relationNumber, String relationType, Integer id) {
        // 不取首班时间，取自然日时间
        Date recordDate = DateUtil.formatToDate(new Date(), DateUtil.DATETIME_FORMAT_ZERO);
        // 获取唯一的序列号，如果找不到则新增一条记录（通过uuid、关联单号、关联单号类型、编码规则类型来确认唯一）
        RuleSeqEntity seqEntity = getRuleSeqEntity(type, ruleDetailDTO, relationNumber, recordDate);
        int seq = seqEntity.getSeq() + 1;

        // 获取自增序号配置
        AutoIncrementConfigEntity config = ruleAutoIncrementConfigService.getByCode(relationType);
        if (config == null) {
            // 如果没有配置，直接在数据库加1
            ruleSeqMapper.seqAddOne(type, seq, relationNumber, relationType, ruleDetailDTO.getUuid());
            return seq;
        }

        // 新版本允许配置起始值
        int initValue = Objects.isNull(ruleDetailDTO.getInitValue()) ? 1 : ruleDetailDTO.getInitValue();

        // 根据配置代码判断归一方式
        switch (config.getCode()) {
            case "day":
                //判断时间是否超出当天
                if (!DateUtil.formatToDate(seqEntity.getCreateTime(), DateUtil.DATETIME_FORMAT_ZERO).equals(recordDate)) {
                    //跨天归1
                    this.lambdaUpdate().eq(RuleSeqEntity::getId, seqEntity.getId())
                            .set(RuleSeqEntity::getSeq, initValue)
                            .set(RuleSeqEntity::getCreateTime, recordDate)
                            .set(RuleSeqEntity::getUpdateTime, recordDate)
                            .update();
                    seq = initValue;
                } else {
                    // 数据库+1
                    ruleSeqMapper.seqAddOne(type, seq, relationNumber, relationType, ruleDetailDTO.getUuid());
                }
                break;
            case "month":
                //判断时间是否超出当月
                if (DateUtil.getMonthOfMonth(seqEntity.getCreateTime()) != DateUtil.getMonthOfMonth(recordDate)) {
                    //跨月归1
                    this.lambdaUpdate().eq(RuleSeqEntity::getId, seqEntity.getId())
                            .set(RuleSeqEntity::getSeq, initValue)
                            .set(RuleSeqEntity::getCreateTime, recordDate)
                            .set(RuleSeqEntity::getUpdateTime, recordDate)
                            .update();
                    seq = initValue;
                } else {
                    // 数据库+1
                    ruleSeqMapper.seqAddOne(type, seq, relationNumber, relationType, ruleDetailDTO.getUuid());
                }
                break;
            case "year":
                //判断时间是否超出当年
                if (DateUtil.getYearOfYear(seqEntity.getCreateTime()) != DateUtil.getYearOfYear(recordDate)) {
                    //跨年归1
                    this.lambdaUpdate().eq(RuleSeqEntity::getId, seqEntity.getId())
                            .set(RuleSeqEntity::getSeq, initValue)
                            .set(RuleSeqEntity::getCreateTime, recordDate)
                            .set(RuleSeqEntity::getUpdateTime, recordDate)
                            .update();
                    seq = initValue;
                } else {
                    // 数据库+1
                    ruleSeqMapper.seqAddOne(type, seq, relationNumber, relationType, ruleDetailDTO.getUuid());
                }
                break;
            default:
                // 除了按时间归一外，其他情况均在数据库加1
                ruleSeqMapper.seqAddOne(type, seq, relationNumber, relationType, ruleDetailDTO.getUuid());
        }
        return seq;
    }

    @Override
    public Integer getSeq(NumberRulesConfigEntity numberRulesConfigEntity, RuleDetailDTO ruleDetailDTO, String relationNumber) {
        // 不取首班时间，取自然日时间
        Date recordDate = DateUtil.formatToDate(new Date(), DateUtil.DATETIME_FORMAT_ZERO);
        // 获取唯一的序列号，如果找不到则新增一条记录（通过uuid、关联单号、关联单号类型、编码规则类型来确认唯一）
        RuleSeqEntity seqEntity = getRuleSeqEntity(numberRulesConfigEntity.getType(), ruleDetailDTO, relationNumber, recordDate);
        int seq = seqEntity.getSeq() + 1;

        // 获取自增序号配置
        AutoIncrementConfigEntity config = ruleAutoIncrementConfigService.getByCode(ruleDetailDTO.getAutoIncrementConfigureType());
        if (config == null) {
            return seq;
        }

        // 新版本允许配置起始值
        int initValue = Objects.isNull(ruleDetailDTO.getInitValue()) ? 0 : ruleDetailDTO.getInitValue() - 1;

        // 根据配置代码判断归一方式
        switch (config.getCode()) {
            case "day":
                //判断时间是否超出当天
                if (!DateUtil.formatToDate(seqEntity.getCreateTime(), DateUtil.DATETIME_FORMAT_ZERO).equals(recordDate)) {
                    //跨天归1
                    this.lambdaUpdate().eq(RuleSeqEntity::getId, seqEntity.getId())
                            .set(RuleSeqEntity::getSeq, initValue)
                            .set(RuleSeqEntity::getCreateTime, recordDate)
                            .set(RuleSeqEntity::getUpdateTime, recordDate)
                            .update();
                    seq = initValue + 1;
                }
                break;
            case "month":
                //判断时间是否超出当月
                if (DateUtil.getMonthOfMonth(seqEntity.getCreateTime()) != DateUtil.getMonthOfMonth(recordDate)) {
                    //跨月归1
                    this.lambdaUpdate().eq(RuleSeqEntity::getId, seqEntity.getId())
                            .set(RuleSeqEntity::getSeq, initValue)
                            .set(RuleSeqEntity::getCreateTime, recordDate)
                            .set(RuleSeqEntity::getUpdateTime, recordDate)
                            .update();
                    seq = initValue + 1;
                }
                break;
            case "year":
                //判断时间是否超出当年
                if (DateUtil.getYearOfYear(seqEntity.getCreateTime()) != DateUtil.getYearOfYear(recordDate)) {
                    //跨年归1
                    this.lambdaUpdate().eq(RuleSeqEntity::getId, seqEntity.getId())
                            .set(RuleSeqEntity::getSeq, initValue)
                            .set(RuleSeqEntity::getCreateTime, recordDate)
                            .set(RuleSeqEntity::getUpdateTime, recordDate)
                            .update();
                    seq = initValue + 1;
                }
                break;
            default:
                // 默认不做判断
        }
        return seq;
    }

    /**
     * 获取唯一的序列号，如果找不到则新增一条记录（通过uuid、关联单号、关联单号类型、编码规则类型来确认唯一）
     * 兼容历史数据：如果uuid为空，relationNumber不为空，则为历史按单据归一的数据，我们要做的就是要找到它
     * 使用数据库唯一约束和INSERT ... ON DUPLICATE KEY UPDATE来避免并发插入重复数据
     */
    private RuleSeqEntity getRuleSeqEntity(String type, RuleDetailDTO ruleDetailDTO, String relationNumber, Date recordDate) {
        // 新版本允许配置起始值
        int initValue = Objects.isNull(ruleDetailDTO.getInitValue()) ? 0 : ruleDetailDTO.getInitValue() - 1;

        // 构建查询条件
        QueryWrapper<RuleSeqEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(RuleSeqEntity::getRuleType, type)
                .eq(RuleSeqEntity::getUuid, ruleDetailDTO.getUuid());
        if (StringUtils.isNoneBlank(relationNumber, ruleDetailDTO.getAutoIncrementConfigureType())) {
            queryWrapper.lambda()
                    .eq(RuleSeqEntity::getRelationNumber, relationNumber)
                    .eq(RuleSeqEntity::getRelationType, ruleDetailDTO.getAutoIncrementConfigureType());
        } else {
            queryWrapper.lambda().isNull(RuleSeqEntity::getRelationNumber);
        }

        // 先尝试查询是否已存在
        RuleSeqEntity existingEntity = this.getOne(queryWrapper);
        if (existingEntity != null) {
            // 如果存在记录且序号大于等于配置的初始值，直接返回
            if (existingEntity.getSeq() >= initValue) {
                return existingEntity;
            }
            // 如果存在记录但序号小于初始值，更新为初始值
            existingEntity.setSeq(initValue);
            existingEntity.setUpdateTime(recordDate);
            this.updateById(existingEntity);
            return existingEntity;
        }

        // 不存在记录，构建要插入的实体
        RuleSeqEntity seqEntity = RuleSeqEntity.builder()
                .ruleType(type)
                .seq(initValue)
                .createTime(recordDate)
                .updateTime(recordDate)
                .uuid(ruleDetailDTO.getUuid())
                .relationNumber(StringUtils.isNoneBlank(relationNumber) ? relationNumber : null)
                .relationType(ruleDetailDTO.getAutoIncrementConfigureType())
                .build();

        // 使用数据库的INSERT ... ON DUPLICATE KEY UPDATE来处理并发问题
        ruleSeqMapper.insertOrUpdate2(seqEntity);

        // 重新查询获取最新的记录（包含自增ID）
        List<RuleSeqEntity> ruleSeqEntities = this.list(queryWrapper);
        return ruleSeqEntities.get(0);
    }

    @Override
    public void updateSeqEntity(Map<String, String> relatedMap, Integer numberRulesId) {
        NumberRulesConfigEntity numberRule = numberRuleService.getById(numberRulesId);
        if (numberRule == null) {
            return;
        }
        updateSeqEntity(relatedMap, numberRule, null);
    }

    @Override
    public void updateSeqEntity(Map<String, String> relatedMap, Integer numberRulesId, Boolean isCheckTimesNeedAddOne) {
        NumberRulesConfigEntity numberRule = numberRuleService.getById(numberRulesId);
        if (numberRule == null) {
            return;
        }
        updateSeqEntity(relatedMap, numberRule, isCheckTimesNeedAddOne);
    }

    @Override
    public void updateSeqEntity(Map<String, String> relatedMap, NumberRulesConfigEntity numberRule, Boolean isCheckTimesNeedAddOne) {
        // 编码规则有自动生成序号的，才加1
        List<RuleDetailDTO> ruleDetailDTOs = JSONArray.parseArray(numberRule.getPrefixDetail(), RuleDetailDTO.class);
        for (RuleDetailDTO ruleDetailDTO : ruleDetailDTOs) {
            if (ruleDetailDTO.getCode().equals(RulePrefixEnum.AUTO_INCREMENT_TYPE.getCode()) ||
                    // 按校验次数自增序号，当前仅在质检小程序有效
                    (ruleDetailDTO.getCode().equals(RulePrefixEnum.CHECK_TIMES.getCode()) && isCheckTimesNeedAddOne != null && isCheckTimesNeedAddOne)
            ) {
                String relationNumber = relatedMap == null ? null : relatedMap.getOrDefault(ruleDetailDTO.getAutoIncrementConfigureType(), null);
                RuleSeqEntity ruleSeqEntity = this.lambdaQuery()
                        .eq(StringUtils.isNotBlank(relationNumber), RuleSeqEntity::getRelationNumber, relationNumber)
                        .isNull(StringUtils.isBlank(relationNumber), RuleSeqEntity::getRelationNumber)
                        .eq(RuleSeqEntity::getRelationType, ruleDetailDTO.getAutoIncrementConfigureType())
                        .eq(RuleSeqEntity::getRuleType, numberRule.getType())
                        .eq(RuleSeqEntity::getUuid, ruleDetailDTO.getUuid()).one();

                if (ruleSeqEntity == null) {
                    Date recordDate = dictService.getRecordDate(new Date());
                    // 使用 insertOrUpdate 避免并发插入重复数据
                    RuleSeqEntity newEntity = RuleSeqEntity.builder()
                            .relationNumber(relationNumber)
                            .relationType(ruleDetailDTO.getAutoIncrementConfigureType())
                            .createTime(recordDate)
                            .updateTime(recordDate)
                            .ruleType(numberRule.getType())
                            .uuid(ruleDetailDTO.getUuid())
                            .seq(1)
                            .build();
                    ruleSeqMapper.insertOrUpdate2(newEntity);
                } else {
                    ruleSeqEntity.setSeq(ruleSeqEntity.getSeq() + 1);
                    this.updateById(ruleSeqEntity);
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public void updateSeqEntityWithNewTra(Map<String, String> relatedMap, Integer numberRulesId, Boolean isCheckTimesNeedAddOne) {
        this.updateSeqEntity(relatedMap, numberRulesId, isCheckTimesNeedAddOne);
    }

    @Override
    public String getSeqByCheckTime(RuleDetailDTO ruleDetailDTO, String ruleType, String relationType) {
        // 获取工厂开工时间
        Date recordDate = dictService.getRecordDate(new Date());
        // 获取序列号
        RuleSeqEntity ruleSeqEntity = this.lambdaQuery()
                .eq(RuleSeqEntity::getRuleType, ruleType)
                .eq(RuleSeqEntity::getRelationType, relationType)
                .eq(RuleSeqEntity::getUuid, ruleDetailDTO.getUuid())
                .one();
        if (ruleSeqEntity == null) {
            ruleSeqEntity = RuleSeqEntity.builder()
                    .ruleType(ruleType)
                    .seq(0)
                    .createTime(recordDate).updateTime(recordDate)
                    .uuid(ruleDetailDTO.getUuid())
                    .relationType(relationType)
                    .build();
            // 使用 insertOrUpdate 避免并发插入重复数据
            ruleSeqMapper.insertOrUpdate2(ruleSeqEntity);
            // 重新查询获取插入后的记录（包含自增ID）
            ruleSeqEntity = this.lambdaQuery()
                    .eq(RuleSeqEntity::getRuleType, ruleType)
                    .eq(RuleSeqEntity::getRelationType, relationType)
                    .eq(RuleSeqEntity::getUuid, ruleDetailDTO.getUuid())
                    .one();
        }
        int seq = ruleSeqEntity.getSeq() + 1;

        // 获取自增序号配置
        AutoIncrementConfigEntity config = ruleAutoIncrementConfigService.getByCode(ruleDetailDTO.getAutoIncrementConfigureType());
        if (config != null) {
            // 根据配置代码判断归一方式
            switch (config.getCode()) {
                case "day":
                    //判断时间是否超出当天
                    if (!DateUtil.formatToDate(ruleSeqEntity.getCreateTime(), DateUtil.DATETIME_FORMAT_ZERO).equals(recordDate)) {
                        //跨天归1
                        this.lambdaUpdate().eq(RuleSeqEntity::getId, ruleSeqEntity.getId())
                                .set(RuleSeqEntity::getSeq, 1)
                                .set(RuleSeqEntity::getCreateTime, recordDate)
                                .set(RuleSeqEntity::getUpdateTime, recordDate)
                                .update();
                        seq = 1;
                    }
                    break;
                case "month":
                    //判断时间是否超出当月
                    if (DateUtil.getMonthOfMonth(ruleSeqEntity.getCreateTime()) != DateUtil.getMonthOfMonth(recordDate)) {
                        //跨月归1
                        this.lambdaUpdate().eq(RuleSeqEntity::getId, ruleSeqEntity.getId())
                                .set(RuleSeqEntity::getSeq, 1)
                                .set(RuleSeqEntity::getCreateTime, recordDate)
                                .set(RuleSeqEntity::getUpdateTime, recordDate)
                                .update();
                        seq = 1;
                    }
                    break;
                case "year":
                    //判断时间是否超出当年
                    if (DateUtil.getYearOfYear(ruleSeqEntity.getCreateTime()) != DateUtil.getYearOfYear(recordDate)) {
                        //跨年归1
                        this.lambdaUpdate().eq(RuleSeqEntity::getId, ruleSeqEntity.getId())
                                .set(RuleSeqEntity::getSeq, 1)
                                .set(RuleSeqEntity::getCreateTime, recordDate)
                                .set(RuleSeqEntity::getUpdateTime, recordDate)
                                .update();
                        seq = 1;
                    }
                    break;
                default:
                    // 默认不做判断
            }
        }

        // 格式化序列号，和其他组成信息拼接成编码
        String value = "";
        if (ruleDetailDTO.getRule() != null) {
            value = String.format("%0" + ruleDetailDTO.getRule() + "d", seq);
        }
        return value;
    }


    /**
     * 根据uuid设置自增序列
     */
    @Override
    public void ruleSeqSetSeq(String uuid, Integer value) {
        LambdaUpdateWrapper<RuleSeqEntity> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.eq(RuleSeqEntity::getUuid, uuid).set(RuleSeqEntity::getSeq, value);
        this.update(lambdaUpdateWrapper);
    }

    @Override
    public void refreshSeq(Map<String, String> relatedMap, Integer numberRulesId, Map<String, Integer> seqMap) {
        NumberRulesConfigEntity numberRulesConfigEntity = numberRuleService.getById(numberRulesId);
        if (numberRulesConfigEntity == null) {
            return;
        }
        List<RuleDetailDTO> ruleDetailDTOS = JSON.parseArray(numberRulesConfigEntity.getPrefixDetail(), RuleDetailDTO.class);

        for (Map.Entry<String, Integer> entry : seqMap.entrySet()) {
            String uuid = entry.getKey();
            Integer seq = entry.getValue();
            if (StringUtils.isBlank(uuid)) {
                continue;
            }
            // 获取指定uuid的自增序号配置
            RuleDetailDTO targetRule = ruleDetailDTOS.stream()
                    .filter(dto -> RulePrefixEnum.AUTO_INCREMENT_TYPE.getCode().equals(dto.getCode()))
                    .filter(dto -> uuid.equals(dto.getUuid()))
                    .findFirst()
                    .orElse(null);
            if (targetRule == null) {
                continue;
            }
            // 获取关联单号
            String relationNumber = relatedMap == null ? null : relatedMap.getOrDefault(targetRule.getAutoIncrementConfigureType(), null);
            // 更新序号
            this.lambdaUpdate()
                    .eq(RuleSeqEntity::getUuid, uuid)
                    .isNull(StringUtils.isBlank(relationNumber), RuleSeqEntity::getRelationNumber)
                    .eq(StringUtils.isNotBlank(relationNumber), RuleSeqEntity::getRelationNumber, relationNumber)
                    .set(RuleSeqEntity::getSeq, seq)
                    .set(RuleSeqEntity::getUpdateTime, new Date())
                    .update();
        }
    }

    @Override
    public void jumpSeqEntity(Map<String, String> relatedMap, Integer numberRulesId, int jumpSize) {
        NumberRulesConfigEntity numberRule = numberRuleService.getById(numberRulesId);
        if (numberRule == null) {
            return;
        }

        // 编码规则有自动生成序号的，才进行跳跃
        List<RuleDetailDTO> ruleDetailDTOs = JSONArray.parseArray(numberRule.getPrefixDetail(), RuleDetailDTO.class);
        for (RuleDetailDTO ruleDetailDTO : ruleDetailDTOs) {
            if (ruleDetailDTO.getCode().equals(RulePrefixEnum.AUTO_INCREMENT_TYPE.getCode())) {
                String relationNumber = relatedMap == null ? null : relatedMap.getOrDefault(ruleDetailDTO.getAutoIncrementConfigureType(), null);

                // 直接批量更新序列号，一次性跳跃指定大小
                this.lambdaUpdate()
                        .eq(StringUtils.isNotBlank(relationNumber), RuleSeqEntity::getRelationNumber, relationNumber)
                        .isNull(StringUtils.isBlank(relationNumber), RuleSeqEntity::getRelationNumber)
                        .eq(RuleSeqEntity::getRelationType, ruleDetailDTO.getAutoIncrementConfigureType())
                        .eq(RuleSeqEntity::getRuleType, numberRule.getType())
                        .eq(RuleSeqEntity::getUuid, ruleDetailDTO.getUuid())
                        .setSql("seq = seq + " + jumpSize)  // 直接在SQL中进行加法运算
                        .set(RuleSeqEntity::getUpdateTime, new Date())
                        .update();
            }
        }
    }
}
