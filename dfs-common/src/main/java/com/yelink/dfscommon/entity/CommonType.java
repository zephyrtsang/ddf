package com.yelink.dfscommon.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 公共下拉选项实体
 * @author: zengfu
 * @create: 2020-07-02 14:21
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommonType {
    private Object id;
    private Object code;
    private Object name;
    private Object type;
    private List<CommonType> list;

    public static <T extends CommonEnumInterface> List<CommonType> covertToList(Class<T> clazz) {
        T[] enumConstants = clazz.getEnumConstants();
        if(enumConstants == null) {
            return Collections.emptyList();
        }
        return Arrays.stream(enumConstants).map(
                e-> CommonType.builder().code(e.getCode()).name(e.getName()).build()
        ).collect(Collectors.toList());
    }
}
