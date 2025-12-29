package com.yelink.dfscommon.utils;

import com.alibaba.fastjson.JSON;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author zhuang
 * @description: 赋值参数到集合中
 * @time 2022/4/6 11:44
 */
public class CollectionCopyUtils {

    public static <T> List<T> copyList(List list, Class<T> tClass) {
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        return JSON.parseArray(JSON.toJSONString(list), tClass);
    }


}
