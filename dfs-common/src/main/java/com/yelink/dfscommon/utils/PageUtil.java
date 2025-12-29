package com.yelink.dfscommon.utils;

import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 自定义List分页工具
 *
 * @author xiong
 */
public class PageUtil {

    /**
     * 开始分页
     *
     * @param list
     * @param pageNum  页码
     * @param pageSize 每页多少条数据
     * @return
     */
    public static <T> List<T> startPage(List<T> list, Integer pageNum, Integer pageSize) {
        if (CollectionUtils.isEmpty(list)) {
            return list;
        }
        int fromIndex = (pageNum - 1) * pageSize;
        List<T> pageList = new ArrayList<>();
        //最后一页数据不足时取真实个数
        if (list.size() - fromIndex > pageSize) {
            pageList = list.stream().skip(fromIndex).limit(pageSize).collect(Collectors.toList());
        }else {
            pageList = list.stream().skip(fromIndex).limit(list.size() - fromIndex<0?0:list.size() - fromIndex).collect(Collectors.toList());
        }
        return pageList;
    }
}
