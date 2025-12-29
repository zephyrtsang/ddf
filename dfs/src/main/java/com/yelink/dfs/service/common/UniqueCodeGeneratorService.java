package com.yelink.dfs.service.common;

import com.yelink.dfscommon.constant.dfs.rule.NumberCodeDTO;
import com.yelink.dfscommon.dto.dfs.RuleSeqDTO;

import java.util.List;
import java.util.function.Function;

/**
 * 通用的唯一编码生成服务
 *
 * 采用三阶段二分法智能跳跃策略解决编码重复问题：
 * 1. 快速重试：先进行3-5次快速重试，大部分情况下直接成功
 * 2. 三阶段二分法搜索：
 *    - 第一阶段：在+1K范围内搜索（~10次搜索）
 *    - 第二阶段：在+10K范围内搜索（~14次搜索）
 *    - 第三阶段：在+100K范围内搜索（~17次搜索）
 * 3. 总搜索成本最多41次，覆盖100000个序列号，成功率接近100%
 * 4. 利用二分法O(log n)复杂度，实现高效大范围搜索
 *
 * @author system
 * @date 2025-08-06
 */
public interface UniqueCodeGeneratorService {

    /**
     * 使用三阶段二分法智能跳跃策略生成唯一编码
     *
     * 核心特性：
     * - 快速重试优先：先尝试3-5次快速重试
     * - 智能二分搜索：三阶段递进式搜索（1K→10K→100K）
     * - 高效算法：O(log n)复杂度，最多41次搜索覆盖100K序列号
     * - 序列号连续性：始终找到最小可用序列号
     * - 高成功率：接近100%的编码生成成功率
     *
     * @param ruleSeqDTO 编码规则参数，包含规则ID、关联信息、人工输入等
     * @param duplicateChecker 重复检查函数，返回true表示编码重复，false表示可用
     * @param maxRetries 快速重试次数，建议3-5次，<=0时默认为5次
     * @return 生成的唯一编码对象，包含编码字符串和序列号信息
     * @throws RuntimeException 当三阶段搜索100K序列号后仍未找到可用编码时抛出异常
     */
    NumberCodeDTO generateUniqueCodeWithJumpStrategy(RuleSeqDTO ruleSeqDTO, Function<String, Boolean> duplicateChecker, int maxRetries);

    /**
     * 生成唯一编码字符串（使用默认快速重试次数5次）
     *
     * 便捷方法，直接返回编码字符串而非完整的NumberCodeDTO对象
     *
     * @param ruleSeqDTO 编码规则参数
     * @param duplicateChecker 重复检查函数，返回true表示编码重复
     * @return 生成的唯一编码字符串
     */
    default String generateUniqueCodeString(RuleSeqDTO ruleSeqDTO, Function<String, Boolean> duplicateChecker) {
        NumberCodeDTO result = generateUniqueCodeWithJumpStrategy(ruleSeqDTO, duplicateChecker, 5);
        return result.getCode();
    }

    /**
     * 批量生成唯一编码池，提前刷新序列号以避免并发冲突
     * <p>
     * 核心优势：
     * 1. 先获取当前序列号，计算需要的序列号范围
     * 2. 提前批量跳跃序列号，避免其他线程获取到重叠的序列号范围
     * 3. 基于预分配的序列号范围生成编码，避免重复调用序列号更新逻辑
     * 4. 内置重复检查机制，确保生成的编码唯一性
     *
     * @param ruleSeqDTO       编码规则参数
     * @param count            需要生成的编码数量
     * @param duplicateChecker 重复检查函数，返回true表示编码重复
     * @return 预生成的唯一编码列表
     * @throws RuntimeException 当生成失败时抛出异常
     */
    List<String> batchGenerateUniqueCodePool(RuleSeqDTO ruleSeqDTO, int count, Function<String, Boolean> duplicateChecker);
}
