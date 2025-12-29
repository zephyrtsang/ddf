package com.yelink.dfs.utils;


import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author sunwu
 * @description: 通用工具
 * @date 2021/8/17 16:32
 */

@Slf4j
public class CommonUtil {

    public static String getAlarmKey(String aggregateCode, String type) {
        //通过前缀+告警聚合码生成一个唯一的key
        return RedisKeyPrefix.ALARM + type + aggregateCode;
    }

    /**
     * 用于前端界面，两个多选框，但是作用的对象是同一个
     * @param ids id集合字符串1
     * @param ids2 id集合字符串2
     * @return 合并后的集合字符串
     */
    public static String combineIdStr(String ids, String ids2) {
        List<String> arr1 = StringUtils.isEmpty(ids)? Collections.emptyList() : Arrays.asList(ids.split(Constant.SEP));
        List<String> arr2 = StringUtils.isEmpty(ids2)? Collections.emptyList() : Arrays.asList(ids2.split(Constant.SEP));
        Collection<String> r;
        if(CollUtil.isNotEmpty(arr1) && CollUtil.isNotEmpty(arr2)) {
            r = CollUtil.intersectionDistinct(arr1, arr2);
            // 插入一个不存在的数，避免误认为什么都没有选
            r.add("-1");
        }else if(CollUtil.isNotEmpty(arr1)) {
            r = arr1;
        }else {
            r = arr2;
        }
        return r.stream().filter(StringUtils::isNotEmpty).collect(Collectors.joining(Constant.SEP));
    }

    /**
     * 获取重复的元素集
     * @param collection 输入集合
     * @param mapper 元素的映射方法
     * @return 元素集
     * @param <T> 输入集合的类型
     * @param <K> 元素类型
     */
    @SuppressWarnings("unchecked")
    public static <T, K> Set<K> duplicateElement(Collection<T> collection, Function<T, K> mapper) {
        // 用于替代 null
        final Object nullKey = new Object();
        return collection.stream()
                .map(t -> {
                    K key = mapper.apply(t);
                    return key == null ? (K) nullKey : key;
                })
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .filter(e -> e.getValue() > 1)
                .map(Map.Entry::getKey)
                // 映射回真正的 null
                .map(k -> nullKey.equals(k) ? null : k)
                .collect(Collectors.toSet());
    }
}
