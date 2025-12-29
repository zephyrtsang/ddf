package com.yelink.dfscommon.common.sort;

import cn.hutool.core.util.StrUtil;
import com.yelink.dfscommon.utils.FieldUtil;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * 可使用{@link SortField}进行排序的类
 *
 * @author shiqidi
 */
public interface Sortable {

    /**
     * 排序项列表
     *
     * @return 排序项列表
     */
    List<SortDTO> getSortList();

    /**
     * 子类中带有注解:@SortField 的字段名  驼峰 -> 下划线
     *
     * @return 获取服务中可供用来排序的字段
     */
    default Set<String> columnSet() {
        return FieldUtil.getAllDeclaredField(this).stream()
                .filter(e -> e.getAnnotation(SortField.class) != null)
                .map(e -> {
                    // 如有指定column，则不自动转换
                    SortField annotation = e.getAnnotation(SortField.class);
                    String column = annotation.column();
                    if (StringUtils.isEmpty(column)) {
                        column = StrUtil.toUnderlineCase(e.getName());
                    }
                    return column;
                })
                .collect(Collectors.toSet());
    }

    /**
     * 子类中带有注解:@SortField 的字段名
     * key：实体类字段，value：表字段
     *
     * @return 获取服务中可供用来排序的字段
     */
    default Map<String, String> columnMap() {
        Map<String, String> columnMap = new HashMap<>();
        FieldUtil.getAllDeclaredField(this).stream()
                .filter(e -> e.getAnnotation(SortField.class) != null)
                .forEach(e -> {
                    // 如有指定column，则不自动转换
                    SortField annotation = e.getAnnotation(SortField.class);
                    String column = annotation.column();
                    String tableColumn = annotation.tableColumn();
                    if (StringUtils.isEmpty(column)) {
                        column = e.getName();
                    }
                    if (StringUtils.isEmpty(tableColumn)) {
                        tableColumn = StrUtil.toUnderlineCase(column);
                    }
                    columnMap.put(column, tableColumn);
                });
        return columnMap;
    }
}
