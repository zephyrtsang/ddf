package com.yelink.dfscommon.utils;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/5/23 11:17
 */
@Data
@NoArgsConstructor
public class PageData<T> {
    private Integer current;
    private Integer size;
    private Integer total;
    private List<T> records;

    public PageData(Integer current, Integer size, Integer total, List<T> records) {
        this.current = current;
        this.total = total;
        this.size = size;
        this.records = records;
    }

}
