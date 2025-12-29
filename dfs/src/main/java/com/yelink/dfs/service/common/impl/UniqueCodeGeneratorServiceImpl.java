package com.yelink.dfs.service.common.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.yelink.dfs.constant.rule.RulePrefixEnum;
import com.yelink.dfs.entity.order.RuleSeqEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.UniqueCodeGeneratorService;
import com.yelink.dfs.service.order.RuleSeqService;
import com.yelink.dfs.service.rule.NumberRuleService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.rule.NumberCodeDTO;
import com.yelink.dfscommon.constant.dfs.rule.NumberRuleCodeDTO;
import com.yelink.dfscommon.constant.dfs.rule.NumberRulesConfigEntity;
import com.yelink.dfscommon.dto.dfs.RuleDetailDTO;
import com.yelink.dfscommon.dto.dfs.RuleSeqDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Function;

/**
 * 通用的唯一编码生成服务实现
 *
 * @author system
 * @date 2025-08-06
 */
@Slf4j
@Service
public class UniqueCodeGeneratorServiceImpl implements UniqueCodeGeneratorService {

    @Resource
    private NumberRuleService numberRuleService;
    @Resource
    private RuleSeqService ruleSeqService;
    @Resource
    private DictService dictService;

    /**
     * 默认的三阶段二分法搜索范围配置
     * 第一阶段：+1K（~10次搜索）- 处理轻度冲突
     * 第二阶段：+10K（~14次搜索）- 处理中度冲突
     * 第三阶段：+100K（~17次搜索）- 处理重度冲突
     * 总计最多41次搜索，覆盖100000个序列号
     */
    private static final int[] DEFAULT_SEARCH_RANGES = {1000, 10000, 100000};
    private static final String[] DEFAULT_STAGE_NAMES = {"第一阶段(+1K)", "第二阶段(+10K)", "第三阶段(+100K)"};

    /**
     * 使用二分法智能跳跃策略生成唯一编码
     * 采用三阶段扩大搜索范围，利用二分法的O(log n)复杂度实现高效大范围搜索
     *
     * 具体流程如下：
     * 1. 检查编码规则是否包含自增序号，如果没有则直接调用编码规则返回结果
     * 2. 先尝试少量重试（3-5次），如果成功则直接返回
     * 3. 如果重试失败，使用三阶段二分法搜索：
     *    - 第一阶段：在[当前序列号+1, 当前序列号+1000]区间内搜索（~10次）
     *    - 第二阶段：在[当前序列号+1001, 当前序列号+10000]区间内搜索（~14次）
     *    - 第三阶段：在[当前序列号+10001, 当前序列号+100000]区间内搜索（~17次）
     * 4. 找到可用序列号后，跳跃并刷新数据库序列号，确保下次从新位置开始
     * 5. 总搜索成本最多41次，但覆盖100000个序列号，成功率接近100%
     */
    @Override
    public NumberCodeDTO generateUniqueCodeWithJumpStrategy(RuleSeqDTO ruleSeqDTO, Function<String, Boolean> duplicateChecker, int maxRetries) {
        // 检查编码规则中是否没有人工输入的组成信息，但用户传了人工输入的内容
        if (!hasArtificialInputType(ruleSeqDTO) && hasUserProvidedArtificialInput(ruleSeqDTO)) {
            log.info("编码规则中没有人工输入的组成信息，但用户传了人工输入的内容，直接返回人工输入的内容，编码规则ID: {}", ruleSeqDTO.getId());
            return generateDirectArtificialCode(ruleSeqDTO, duplicateChecker);
        }

        // 检查编码规则是否包含自增序号
        if (!hasAutoIncrementType(ruleSeqDTO)) {
            log.info("编码规则不包含自增序号，直接调用编码规则返回结果，编码规则ID: {}", ruleSeqDTO.getId());
            return generateDirectCode(ruleSeqDTO, duplicateChecker);
        }

        Integer ruleId = ruleSeqDTO.getId();

        // 先尝试少量快速重试
        int quickRetries = Math.min(maxRetries > 0 ? maxRetries : 5, 5);
        log.info("开始快速重试 {} 次，编码规则ID: {}", quickRetries, ruleId);

        NumberCodeDTO result = tryGenerateWithRetries(ruleSeqDTO, duplicateChecker, quickRetries);

        if (result != null) {
            log.info("快速重试成功，编码生成: {}，编码规则ID: {}", result.getCode(), ruleId);
            // 获取到可用号码后，主动刷新序列号
            jumpSequenceNumber(ruleSeqDTO, 1);
            return result;
        }

        // 快速重试失败，获取当前序列号并使用二分法查找
        long currentSeqNumber = getCurrentSequenceNumber(ruleSeqDTO);
        log.info("快速重试失败，开始使用二分法智能跳跃策略，当前序列号: {}，编码规则ID: {}", currentSeqNumber, ruleId);

        // 使用二分法查找最理想的序列号
        Long optimalSeqNumber = findOptimalSequenceNumberWithBinarySearch(ruleSeqDTO, duplicateChecker, currentSeqNumber);

        if (optimalSeqNumber != null) {
            // 跳跃到找到的最理想序列号
            int jumpSize = (int) (optimalSeqNumber - currentSeqNumber);
            log.info("二分法找到最理想序列号: {}，跳跃大小: {}，编码规则ID: {}", optimalSeqNumber, jumpSize, ruleId);

            try {
                jumpSequenceNumber(ruleSeqDTO, jumpSize);
                result = tryGenerateWithRetries(ruleSeqDTO, duplicateChecker, 3);
                if (result != null) {
                    log.info("编码生成成功: {}，使用二分法优化跳跃，编码规则ID: {}", result.getCode(), ruleId);
                    // 获取到可用号码后，主动刷新序列号
                    jumpSequenceNumber(ruleSeqDTO, 1);
                    return result;
                }
            } catch (Exception e) {
                log.error("跳跃到最理想序列号失败，编码规则ID: {}", ruleId, e);
                throw new ResponseException("序列号跳跃失败，异常信息: " + e.getMessage());
            }
        }

        // 三阶段二分法搜索都未找到可用序列号，提示用户手动重置
        log.error("三阶段二分法搜索失败，已搜索100000个序列号仍未找到可用编码，编码规则ID: {}", ruleId);
        throw new ResponseException("编码生成失败！已使用三阶段二分法搜索100000个序列号仍未找到可用编码，请前往编码规则小程序手动重置初始值。");
    }

    /**
     * 在指定重试次数内尝试生成编码
     * @return 成功返回编码，失败返回null
     */
    private NumberCodeDTO tryGenerateWithRetries(RuleSeqDTO ruleSeqDTO, Function<String, Boolean> duplicateChecker, int maxRetries) {
        NumberCodeDTO result = null;
        int attempts = 0;

        while (attempts < maxRetries) {
            attempts++;

            try {
                // 生成编码
                result = numberRuleService.getSeqById(ruleSeqDTO);
                String generatedCode = result.getCode();

                log.debug("第{}次尝试生成编码: {}", attempts, generatedCode);

                // 检查是否重复
                if (!duplicateChecker.apply(generatedCode)) {
                    log.debug("编码生成成功，无重复: {}", generatedCode);
                    return result;
                }

                log.debug("编码重复，准备重试: {}", generatedCode);

                // 如果重复且未达到最大重试次数，更新序号并继续
                if (attempts < maxRetries) {
                    ruleSeqService.updateSeqEntity(ruleSeqDTO.getRelatedMap(), ruleSeqDTO.getId());
                }

            } catch (Exception e) {
                log.error("生成编码时发生异常，尝试次数: {}", attempts, e);

                // 如果是最后一次尝试，返回null表示失败
                if (attempts >= maxRetries) {
                    log.warn("达到最大重试次数: {}，准备进行序列号跳跃", maxRetries);
                    return null;
                }

                // 否则更新序号并继续重试
                try {
                    ruleSeqService.updateSeqEntity(ruleSeqDTO.getRelatedMap(), ruleSeqDTO.getId());
                } catch (Exception updateException) {
                    log.error("更新序号时发生异常", updateException);
                    return null;
                }
            }
        }

        // 达到最大重试次数，返回null
        String lastCode = result != null ? result.getCode() : "未知";
        log.warn("达到最大重试次数: {}，最后生成的编码: {}", maxRetries, lastCode);
        return null;
    }

    /**
     * 使用三阶段二分法查找最理想的序列号
     * 采用递进式扩大搜索范围：+1K → +10K → +100K
     * 利用二分法O(log n)复杂度，用最多41次搜索覆盖100000个序列号
     *
     * @param ruleSeqDTO 编码规则DTO
     * @param duplicateChecker 重复检查函数
     * @param originalSeqNumber 原始序列号
     * @return 找到的最理想序列号，如果未找到返回null
     */
    private Long findOptimalSequenceNumberWithBinarySearch(RuleSeqDTO ruleSeqDTO, Function<String, Boolean> duplicateChecker,
                                                          long originalSeqNumber) {
        return findOptimalSequenceNumberWithBinarySearch(ruleSeqDTO, duplicateChecker, originalSeqNumber,
                                                        DEFAULT_SEARCH_RANGES, DEFAULT_STAGE_NAMES);
    }

    /**
     * 使用多阶段二分法查找最理想的序列号（可配置搜索范围版本）
     * 支持自定义搜索范围，每个阶段使用二分法高效搜索
     *
     * @param ruleSeqDTO 编码规则DTO
     * @param duplicateChecker 重复检查函数
     * @param originalSeqNumber 原始序列号
     * @param searchRanges 搜索范围数组，例如 {1000, 10000, 100000}
     * @param stageNames 阶段名称数组，用于日志输出
     * @return 找到的最理想序列号，如果未找到返回null
     */
    private Long findOptimalSequenceNumberWithBinarySearch(RuleSeqDTO ruleSeqDTO, Function<String, Boolean> duplicateChecker,
                                                          long originalSeqNumber, int[] searchRanges, String[] stageNames) {
        Integer ruleId = ruleSeqDTO.getId();

        long searchStart = originalSeqNumber + 1;

        for (int i = 0; i < searchRanges.length; i++) {
            long searchEnd = originalSeqNumber + searchRanges[i];

            log.info("{}：在序列号范围 [{}, {}] 内使用二分法搜索，编码规则ID: {}", stageNames[i], searchStart, searchEnd, ruleId);

            Long result = binarySearchForAvailableSequence(ruleSeqDTO, duplicateChecker, searchStart, searchEnd);

            if (result != null) {
                log.info("{}找到可用序列号: {}，跳跃大小: {}，编码规则ID: {}", stageNames[i], result, result - originalSeqNumber, ruleId);
                return result;
            }

            // 下一阶段从当前阶段结束位置+1开始搜索
            searchStart = searchEnd + 1;

            log.info("{}未找到可用序列号，继续下一阶段搜索，编码规则ID: {}", stageNames[i], ruleId);
        }

        int maxRange = searchRanges[searchRanges.length - 1];
        log.warn("所有阶段二分法搜索失败，已搜索到序列号+{}仍未找到可用序列号，编码规则ID: {}", maxRange, ruleId);
        return null;
    }

    /**
     * 在指定范围内使用二分法搜索可用的序列号
     * 二分法时间复杂度O(log n)，即使大范围搜索也非常高效
     * 例如：搜索100000个序列号只需要约17次比较
     *
     * @param ruleSeqDTO 编码规则DTO
     * @param duplicateChecker 重复检查函数
     * @param left 搜索范围左边界（包含）
     * @param right 搜索范围右边界（包含）
     * @return 找到的最小可用序列号，如果未找到返回null
     */
    private Long binarySearchForAvailableSequence(RuleSeqDTO ruleSeqDTO, Function<String, Boolean> duplicateChecker,
                                                 long left, long right) {
        Integer ruleId = ruleSeqDTO.getId();

        log.debug("二分法搜索范围: [{}, {}]，编码规则ID: {}", left, right, ruleId);

        Long bestAvailableSeq = null;

        while (left <= right) {
            long mid = left + (right - left) / 2;

            log.debug("二分法测试序列号: {}", mid);

            // 测试当前序列号是否可用
            boolean isAvailable = testSequenceNumberAvailability(ruleSeqDTO, duplicateChecker, mid);

            if (isAvailable) {
                // 找到可用序列号，记录并继续向左搜索更小的可用序列号
                bestAvailableSeq = mid;
                right = mid - 1;
                log.debug("序列号 {} 可用，继续向左搜索更小的可用序列号", mid);
            } else {
                // 当前序列号不可用，向右搜索
                left = mid + 1;
                log.debug("序列号 {} 不可用，向右搜索", mid);
            }
        }

        return bestAvailableSeq;
    }

    /**
     * 测试指定序列号是否可用（不会产生重复编码）
     * 通过临时跳跃到目标序列号生成编码来测试可用性
     * 测试完成后会恢复到原始序列号，不影响正常流程
     *
     * @param ruleSeqDTO 编码规则DTO
     * @param duplicateChecker 重复检查函数
     * @param targetSeqNumber 目标序列号
     * @return true-可用（生成的编码不重复），false-不可用（生成的编码重复或失败）
     */
    private boolean testSequenceNumberAvailability(RuleSeqDTO ruleSeqDTO, Function<String, Boolean> duplicateChecker,
                                                  long targetSeqNumber) {
        try {
            // 备份当前序列号
            long currentSeqNumber = getCurrentSequenceNumber(ruleSeqDTO);

            // 临时跳跃到目标序列号进行测试
            int jumpSize = (int) (targetSeqNumber - currentSeqNumber);
            jumpSequenceNumber(ruleSeqDTO, jumpSize);

            // 测试生成编码
            boolean isAvailable = false;
            try {
                NumberCodeDTO testResult = numberRuleService.getSeqById(ruleSeqDTO);
                if (testResult != null && testResult.getCode() != null) {
                    // 检查生成的编码是否重复
                    isAvailable = !duplicateChecker.apply(testResult.getCode());
                }
            } catch (Exception e) {
                log.debug("测试序列号 {} 生成编码失败: {}", targetSeqNumber, e.getMessage());
            }

            // 恢复到原始序列号
            jumpSequenceNumber(ruleSeqDTO, -jumpSize);

            log.debug("序列号 {} 测试结果: {}", targetSeqNumber, isAvailable ? "可用" : "不可用");
            return isAvailable;

        } catch (Exception e) {
            log.error("测试序列号 {} 时发生异常", targetSeqNumber, e);
            return false;
        }
    }

    /**
     * 获取当前序列号
     * 通过生成一次编码来获取当前的序列号状态
     * 优先从seqMap中获取，向后兼容seq字段
     *
     * @param ruleSeqDTO 编码规则DTO
     * @return 当前序列号，获取失败返回0
     */
    private long getCurrentSequenceNumber(RuleSeqDTO ruleSeqDTO) {
        try {
            // 生成一次编码来获取当前的序列号信息
            NumberCodeDTO currentCode = numberRuleService.getSeqById(ruleSeqDTO);

            // 从seqMap中获取序列号，seqMap包含了所有自增序号的当前值
            if (currentCode.getSeqMap() != null && !currentCode.getSeqMap().isEmpty()) {
                // 获取第一个序列号值作为当前序列号（通常编码规则只有一个自增序号）
                Integer seqValue = currentCode.getSeqMap().values().iterator().next();
                log.debug("获取到当前序列号: {}", seqValue);
                return seqValue != null ? seqValue.longValue() : 0L;
            }

            // 如果seqMap为空，尝试使用seq字段（向后兼容）
            if (currentCode.getSeq() != null) {
                log.debug("从seq字段获取到当前序列号: {}", currentCode.getSeq());
                return currentCode.getSeq().longValue();
            }

//            log.warn("无法获取当前序列号，seqMap和seq字段都为空");
            return 0L;

        } catch (Exception e) {
            log.error("获取当前序列号失败", e);
            return 0L;
        }
    }

    /**
     * 主动跳跃序列号（一次性批量跳跃）
     * 调用RuleSeqService的jumpSeqEntity方法实现数据库序列号的批量更新
     * 跳跃后的序列号会持久化到数据库，确保下次请求从新位置开始
     */
    private void jumpSequenceNumber(RuleSeqDTO ruleSeqDTO, int jumpSize) {
        ruleSeqService.jumpSeqEntity(ruleSeqDTO.getRelatedMap(), ruleSeqDTO.getId(), jumpSize);
//        log.info("序列号跳跃完成，跳跃大小: {}", jumpSize);
    }

    /**
     * 直接生成编码（不包含自增序号的情况）
     * @param ruleSeqDTO 编码规则DTO
     * @param duplicateChecker 重复检查函数
     * @return 编码结果
     */
    private NumberCodeDTO generateDirectCode(RuleSeqDTO ruleSeqDTO, Function<String, Boolean> duplicateChecker) {
        try {
            // 直接调用编码生成服务获取编码内容
            NumberCodeDTO result = numberRuleService.getSeqById(ruleSeqDTO);
            String generatedCode = result.getCode();

            // 检查编码是否已存在
            if (duplicateChecker.apply(generatedCode)) {
                log.warn("编码已存在，编码: {}", generatedCode);
                throw new ResponseException("编码重复");
            }

            log.info("直接编码生成成功: {}", generatedCode);
            return result;
        } catch (ResponseException e) {
            // 重新抛出业务异常
            throw e;
        } catch (Exception e) {
            log.error("直接生成编码时发生异常，ID: {}", ruleSeqDTO.getId(), e);
            throw new ResponseException("生成编码失败: " + e.getMessage());
        }
    }

    /**
     * 检查编码规则是否包含自增序号
     * @param ruleSeqDTO 编码规则DTO
     * @return true-包含自增序号，false-不包含自增序号
     */
    private boolean hasAutoIncrementType(RuleSeqDTO ruleSeqDTO) {
        try {
            List<RuleDetailDTO> ruleDetailDTOs = getRuleDetailDTOs(ruleSeqDTO);
            if (ruleDetailDTOs == null || ruleDetailDTOs.isEmpty()) {
                return false;
            }

            // 检查是否包含自增序号类型
            boolean hasAutoIncrement = ruleDetailDTOs.stream()
                    .anyMatch(ruleDetail -> RulePrefixEnum.AUTO_INCREMENT_TYPE.getCode().equals(ruleDetail.getCode()));

            log.debug("编码规则ID: {}, 是否包含自增序号: {}", ruleSeqDTO.getId(), hasAutoIncrement);
            return hasAutoIncrement;

        } catch (Exception e) {
            log.error("检查编码规则是否包含自增序号时发生异常，ID: {}", ruleSeqDTO.getId(), e);
            return false;
        }
    }

    /**
     * 获取编码规则的组成信息
     * @param ruleSeqDTO 编码规则DTO
     * @return 组成信息列表
     */
    private List<RuleDetailDTO> getRuleDetailDTOs(RuleSeqDTO ruleSeqDTO) {
        // 获取编码规则配置
        NumberRulesConfigEntity numberRule = numberRuleService.getById(ruleSeqDTO.getId());
        if (numberRule == null) {
            log.warn("编码规则不存在，ID: {}", ruleSeqDTO.getId());
            return null;
        }

        // 检查组成信息是否为空
        if (!StringUtils.hasText(numberRule.getPrefixDetail())) {
            log.warn("编码规则组成信息为空，ID: {}", ruleSeqDTO.getId());
            return null;
        }

        // 解析组成信息
        List<RuleDetailDTO> ruleDetailDTOs = JSON.parseArray(numberRule.getPrefixDetail(), RuleDetailDTO.class);
        if (ruleDetailDTOs == null || ruleDetailDTOs.isEmpty()) {
            log.warn("编码规则组成信息解析为空，ID: {}", ruleSeqDTO.getId());
            return null;
        }

        return ruleDetailDTOs;
    }

    /**
     * 检查编码规则是否包含人工输入的组成信息
     * @param ruleSeqDTO 编码规则DTO
     * @return true-包含人工输入，false-不包含人工输入
     */
    private boolean hasArtificialInputType(RuleSeqDTO ruleSeqDTO) {
        try {
            List<RuleDetailDTO> ruleDetailDTOs = getRuleDetailDTOs(ruleSeqDTO);
            if (ruleDetailDTOs == null || ruleDetailDTOs.isEmpty()) {
                return false;
            }

            // 检查是否包含人工输入类型
            boolean hasArtificialInput = ruleDetailDTOs.stream()
                    .anyMatch(ruleDetail -> RulePrefixEnum.ARTIFICIAL_TYPE.getCode().equals(ruleDetail.getCode()));

            log.debug("编码规则ID: {}, 是否包含人工输入: {}", ruleSeqDTO.getId(), hasArtificialInput);
            return hasArtificialInput;

        } catch (Exception e) {
            log.error("检查编码规则是否包含人工输入时发生异常，ID: {}", ruleSeqDTO.getId(), e);
            return false;
        }
    }

    /**
     * 检查用户是否在numberMap中传入了人工输入的内容
     * @param ruleSeqDTO 编码规则DTO
     * @return true-用户传入了人工输入内容，false-用户没有传入人工输入内容
     */
    private boolean hasUserProvidedArtificialInput(RuleSeqDTO ruleSeqDTO) {
        if (ruleSeqDTO.getNumberMap() == null || ruleSeqDTO.getNumberMap().isEmpty()) {
            return false;
        }

        // 检查numberMap中是否包含人工输入的key，并且值不为空
        String artificialValue = ruleSeqDTO.getNumberMap().get(RulePrefixEnum.ARTIFICIAL_TYPE.getCode());
        boolean hasArtificialValue = StringUtils.hasText(artificialValue);

        log.debug("编码规则ID: {}, 用户是否传入人工输入内容: {}, 人工输入值: {}",
                ruleSeqDTO.getId(), hasArtificialValue, artificialValue);
        return hasArtificialValue;
    }

    /**
     * 直接返回用户传入的人工输入内容（不调用编码规则接口）
     * @param ruleSeqDTO 编码规则DTO
     * @param duplicateChecker 重复检查函数
     * @return 编码结果
     */
    private NumberCodeDTO generateDirectArtificialCode(RuleSeqDTO ruleSeqDTO, Function<String, Boolean> duplicateChecker) {
        try {
            // 获取用户传入的人工输入内容
            String artificialValue = ruleSeqDTO.getNumberMap().get(RulePrefixEnum.ARTIFICIAL_TYPE.getCode());

            // 检查编码是否已存在
            if (duplicateChecker.apply(artificialValue)) {
                log.warn("人工输入的编码已存在，编码: {}", artificialValue);
                throw new ResponseException("编码重复");
            }

            log.info("直接返回人工输入的编码: {}", artificialValue);

            // 构建返回结果
            return NumberCodeDTO.builder()
                    .code(artificialValue)
                    .build();

        } catch (ResponseException e) {
            // 重新抛出业务异常
            throw e;
        } catch (Exception e) {
            log.error("直接返回人工输入编码时发生异常，ID: {}", ruleSeqDTO.getId(), e);
            throw new ResponseException("生成编码失败: " + e.getMessage());
        }
    }

    /**
     * 批量生成唯一编码池，提前刷新序列号以避免并发冲突
     *
     * 正确的实现逻辑：
     * 1. 先获取一个编码以及对应的自增序列号seq
     * 2. 通过count需要新增的个数，先提前加上
     * 3. 刷新到记录seq的表里，占用序列号范围
     * 4. 基于预分配的序列号范围生成编码
     */
    @Override
    public List<String> batchGenerateUniqueCodePool(RuleSeqDTO ruleSeqDTO, int count, Function<String, Boolean> duplicateChecker) {
        if (count <= 0) {
            throw new IllegalArgumentException("生成数量必须大于0");
        }

        Integer ruleId = ruleSeqDTO.getId();
        // 检查编码规则中是否没有人工输入的组成信息，但用户传了人工输入的内容
        if (!hasArtificialInputType(ruleSeqDTO) && hasUserProvidedArtificialInput(ruleSeqDTO)) {
            // 如果只新增1个，允许往下进行，且如果只有人工输入，则直接返回人工输入的内容
            if (count == 1) {
                log.info("编码规则中没有人工输入的组成信息，但用户传了人工输入的内容，且只新增1个，直接返回人工输入的内容，编码规则ID: {}", ruleId);
                String artificialValue = ruleSeqDTO.getNumberMap().get(RulePrefixEnum.ARTIFICIAL_TYPE.getCode());

                // 检查编码是否已存在
                if (duplicateChecker.apply(artificialValue)) {
                    log.warn("人工输入的编码已存在，编码: {}", artificialValue);
                    throw new ResponseException("编码重复");
                }

                List<String> result = new ArrayList<>(1);
                result.add(artificialValue);
                return result;
            }

            log.info("编码规则中没有人工输入的组成信息，但用户传了人工输入的内容，不支持批量生成，编码规则ID: {}", ruleId);
            throw new ResponseException("人工输入编码不支持批量生成");
        }

        // 检查编码规则是否包含自增序号
        if (!hasAutoIncrementType(ruleSeqDTO)) {
            // 如果只生成1个，且为人工输入，则检验编码存不存在即可
            if (count == 1 && hasUserProvidedArtificialInput(ruleSeqDTO)) {
                log.info("编码规则不包含自增序号，但只生成1个且为人工输入，直接检验并返回，编码规则ID: {}", ruleId);
                String artificialValue = ruleSeqDTO.getNumberMap().get(RulePrefixEnum.ARTIFICIAL_TYPE.getCode());

                // 检查编码是否已存在
                if (duplicateChecker.apply(artificialValue)) {
                    log.warn("人工输入的编码已存在，编码: {}", artificialValue);
                    throw new ResponseException("编码重复");
                }

                List<String> result = new ArrayList<>(1);
                result.add(artificialValue);
                return result;
            }

            log.info("编码规则不包含自增序号，不支持批量生成，编码规则ID: {}", ruleId);
            throw new ResponseException("非自增序号编码规则不支持批量生成");
        }

        // 最多重试3次整个批次
        int maxBatchRetries = 20;

        for (int batchRetry = 0; batchRetry < maxBatchRetries; batchRetry++) {
            try {
                if (batchRetry > 0) {
                    log.warn("批次生成发现冲突，开始第{}次重新分配序列号范围，编码规则ID: {}", batchRetry + 1, ruleId);
                }

                List<String> codePool = new ArrayList<>(count);

                // 第一步：预分配序列号范围
                log.info("开始批量生成{}个编码，预分配序列号范围，编码规则ID: {}", count, ruleId);
                RuleSeqEntity ruleSeqEntity = new RuleSeqEntity();
                Map<Integer, Integer> seqMap = new HashMap<>();
                NumberRulesConfigEntity numberRule = numberRuleService.get(ruleId);
                List<RuleDetailDTO> ruleDetailDTOs = JSONArray.parseArray(numberRule.getPrefixDetail(), RuleDetailDTO.class);

                for (RuleDetailDTO ruleDetailDTO : ruleDetailDTOs) {
                    if (ruleDetailDTO.getCode().equals(RulePrefixEnum.AUTO_INCREMENT_TYPE.getCode())) {
                        Map<String, String> relatedMap = ruleSeqDTO.getRelatedMap();
                        String relationNumber = relatedMap == null ? null : relatedMap.getOrDefault(ruleDetailDTO.getAutoIncrementConfigureType(), null);
                        ruleSeqEntity = ruleSeqService.lambdaQuery()
                                .eq(com.baomidou.mybatisplus.core.toolkit.StringUtils.isNotBlank(relationNumber), RuleSeqEntity::getRelationNumber, relationNumber)
                                .isNull(com.baomidou.mybatisplus.core.toolkit.StringUtils.isBlank(relationNumber), RuleSeqEntity::getRelationNumber)
                                .eq(RuleSeqEntity::getRelationType, ruleDetailDTO.getAutoIncrementConfigureType())
                                .eq(RuleSeqEntity::getRuleType, numberRule.getType())
                                .eq(RuleSeqEntity::getUuid, ruleDetailDTO.getUuid()).one();
                        if (ruleSeqEntity == null) {
                            Date recordDate = dictService.getRecordDate(new Date());
                            ruleSeqEntity = RuleSeqEntity.builder()
                                    .relationNumber(relationNumber)
                                    .relationType(ruleDetailDTO.getAutoIncrementConfigureType())
                                    .createTime(recordDate).updateTime(recordDate)
                                    .ruleType(numberRule.getType())
                                    .uuid(ruleDetailDTO.getUuid())
                                    .seq(0)
                                    .build();
                            ruleSeqService.saveOrUpdate(ruleSeqEntity);
                            seqMap.put(ruleSeqEntity.getId(), ruleSeqEntity.getSeq() + count);
                        } else {
                            seqMap.put(ruleSeqEntity.getId(), ruleSeqEntity.getSeq() + count);
                        }
                    }
                }

                // 第二步：批量更新序列号，占用序列号范围
                List<RuleSeqEntity> updateList = new ArrayList<>();
                seqMap.forEach((k, v) -> updateList.add(RuleSeqEntity.builder().id(k).seq(v).build()));
                ruleSeqService.updateBatchById(updateList);
                log.info("已预分配{}个序列号范围，编码规则ID: {}", count, ruleId);

                // 第三步：基于预分配的序列号范围生成编码
                // 参考NumberRuleServiceImpl#getSeqById的逻辑，在遍历ruleDetailDTOs中进行预生成编码
                Map<String, String> numberMap = ruleSeqDTO.getNumberMap() == null ? new HashMap<>() : ruleSeqDTO.getNumberMap();

                boolean hasConflict = false;

                for (int i = 0; i < count; i++) {
                    List<NumberRuleCodeDTO> list = new ArrayList<>();

                    // 遍历ruleDetailDTOs，参考getSeqById的逻辑
                    for (RuleDetailDTO ruleDetailDTO : ruleDetailDTOs) {
                        RulePrefixEnum typeEnum = RulePrefixEnum.getEnumByCode(ruleDetailDTO.getCode());
                        switch (Objects.requireNonNull(typeEnum)) {
                            // 匹配时间规则
                            case CURRENTDATE_TYPE:
                                String dateStr = Constants.CUSTOM_FORMAT.equals(ruleDetailDTO.getRule()) ? ruleDetailDTO.getValue() :
                                    com.yelink.dfscommon.utils.DateUtil.format(new Date(), ruleDetailDTO.getRule());
                                list.add(NumberRuleCodeDTO.builder().code(ruleDetailDTO.getCode()).name(ruleDetailDTO.getName()).rule(ruleDetailDTO.getRule()).value(dateStr).build());
                                break;
                            // 匹配自增序号 - 基于预分配的序列号范围计算
                            case AUTO_INCREMENT_TYPE:
                                // 基于预分配的序列号范围计算当前序列号
                                int currentSeq = seqMap.get(ruleSeqEntity.getId()) - count + i + 1;

                                // 组装成预编码
                                String value = "";
                                if (ruleDetailDTO.getRule() != null) {
                                    value = String.format("%0" + ruleDetailDTO.getRule() + "d", currentSeq);
                                }
                                list.add(NumberRuleCodeDTO.builder()
                                    .name(RulePrefixEnum.AUTO_INCREMENT_TYPE.getType())
                                    .code(RulePrefixEnum.AUTO_INCREMENT_TYPE.getCode())
                                    .rule(ruleDetailDTO.getRule())
                                    .type(0)
                                    .value(value)
                                    .seq(currentSeq)
                                    .autoIncrementConfigureType(ruleDetailDTO.getAutoIncrementConfigureType())
                                    .uuid(ruleDetailDTO.getUuid())
                                    .initValue(Objects.isNull(ruleDetailDTO.getInitValue()) ? 1 : ruleDetailDTO.getInitValue())
                                    .build());
                                break;
                            // 匹配固定信息
                            case FIXED_TYPE:
                                list.add(NumberRuleCodeDTO.builder().name(RulePrefixEnum.FIXED_TYPE.getType()).rule("").code(RulePrefixEnum.FIXED_TYPE.getCode()).type(0).value(ruleDetailDTO.getRule()).build());
                                break;
                            // 匹配人工输入
                            case ARTIFICIAL_TYPE:
                                String artificialValue = numberMap.getOrDefault(RulePrefixEnum.ARTIFICIAL_TYPE.getCode(), "");
                                list.add(NumberRuleCodeDTO.builder().code(ruleDetailDTO.getCode()).name(ruleDetailDTO.getName()).rule(ruleDetailDTO.getRule()).value(artificialValue).build());
                                break;
                            default:
                                list.add(NumberRuleCodeDTO.builder().code(ruleDetailDTO.getCode()).name(ruleDetailDTO.getName()).rule(ruleDetailDTO.getRule()).value(ruleDetailDTO.getValue()).build());
                        }
                    }

                    // 拼接生成最终编码
                    StringBuilder codeBuilder = new StringBuilder();
                    for (NumberRuleCodeDTO codeDTO : list) {
                        codeBuilder.append(codeDTO.getValue());
                    }
                    String code = codeBuilder.toString();

                    // 检查是否与数据库中的编码重复
                    if (duplicateChecker.apply(code)) {
                        log.warn("预生成的编码与数据库重复: {}，编码规则ID: {}，第{}个，放弃当前批次", code, ruleId, i + 1);
                        hasConflict = true;
                        break;
                    }

                    // 检查本批次内是否重复
                    if (codePool.contains(code)) {
                        log.warn("本批次内编码重复: {}，编码规则ID: {}，第{}个，放弃当前批次", code, ruleId, i + 1);
                        hasConflict = true;
                        break;
                    }

                    codePool.add(code);
                    log.debug("预生成编码: {}，第{}个", code, i + 1);
                }

                // 如果没有冲突，返回成功结果
                if (!hasConflict) {
                    log.info("批量生成{}个编码成功，编码规则ID: {}", count, ruleId);
                    return codePool;
                }

                // 有冲突，继续下一次批次重试

            } catch (Exception e) {
                log.error("批量生成编码时发生异常，编码规则ID: {}，批次重试次数: {}", ruleId, batchRetry + 1, e);
                // 如果是最后一次重试，抛出异常
                if (batchRetry >= maxBatchRetries - 1) {
                    throw new ResponseException("批量生成编码失败: " + e.getMessage());
                }
                // 否则继续重试
            }
        }

        // 所有批次重试都失败
        log.error("批量生成编码失败，已重试{}次仍有冲突，编码规则ID: {}", maxBatchRetries, ruleId);
        throw new ResponseException("批量生成编码失败，多次重试仍有冲突，请稍后重试");
    }

}
