package com.yelink.dfs.utils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.service.common.UniqueCodeGeneratorService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.dfs.RuleSeqDTO;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.function.Function;

/**
 * 编码重复检查工具类
 *
 * 提供常用的编码重复检查方法，配合UniqueCodeGeneratorService使用
 * 支持批量预生成号码池，提前刷新序列号以避免并发冲突
 *
 * @author system
 * @date 2025-08-06
 */
public class CodeDuplicateCheckUtil {

    /**
     * 创建基于MyBatis-Plus的重复检查函数
     *
     * @param service MyBatis-Plus服务实例
     * @param fieldGetter 字段获取器（Lambda表达式）
     * @param <T> 实体类型
     * @param <R> 字段类型
     * @return 重复检查函数
     */
    public static <T, R> Function<String, Boolean> createMybatisPlusChecker(IService<T> service, SFunction<T, R> fieldGetter) {
        return code -> {
            if (!StringUtils.hasText(code)) {
                return false;
            }
            LambdaQueryWrapper<T> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(fieldGetter, code);
            return service.count(wrapper) > 0;
        };
    }


    /**
     * 生成唯一编码的便捷方法
     *
     * @param ruleSeqDTO 编码规则参数
     * @param service MyBatis-Plus服务实例
     * @param fieldGetter 字段获取器
     * @param <T> 实体类型
     * @param <R> 字段类型
     * @return 生成的唯一编码字符串
     */
    public static <T, R> String generateUniqueCode(RuleSeqDTO ruleSeqDTO,
            IService<T> service,
            SFunction<T, R> fieldGetter) {
        UniqueCodeGeneratorService uniqueCodeGeneratorService = SpringUtil.getBean(UniqueCodeGeneratorService.class);
        Function<String, Boolean> checker = createMybatisPlusChecker(service, fieldGetter);
        return uniqueCodeGeneratorService.generateUniqueCodeString(ruleSeqDTO, checker);
    }

    /**
     * 批量预生成号码池，提前刷新序列号以避免并发冲突
     * todo 该方法有个弊端：如果生成的号码池中存在几个和业务重复的编码，是不会跳号处理的
     * 核心优势：
     * 1. 使用UniqueCodeGeneratorService的批量生成功能
     * 2. 提前批量跳跃序列号，避免其他线程获取到旧的seq
     * 3. 一次性生成指定数量的唯一编码，减少数据库交互
     * 4. 内置重复检查机制，确保生成的编码唯一性
     *
     * @param ruleSeqDTO 编码规则参数
     * @param count 需要生成的编码数量
     * @param duplicateChecker 重复检查函数，返回true表示编码重复
     * @param <T> 实体类型
     * @return 预生成的唯一编码列表
     * @throws RuntimeException 当生成失败时抛出异常
     */
    public static <T> List<String> batchGenerateCodePool(RuleSeqDTO ruleSeqDTO, int count,
                                                        Function<String, Boolean> duplicateChecker) {
        UniqueCodeGeneratorService uniqueCodeGeneratorService = SpringUtil.getBean(UniqueCodeGeneratorService.class);
        try {
            return uniqueCodeGeneratorService.batchGenerateUniqueCodePool(ruleSeqDTO, count, duplicateChecker);
        } catch (Exception e) {
            throw new ResponseException("批量生成编码池失败：" + e.getMessage());
        }
    }

}
