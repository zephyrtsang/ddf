package com.yelink.inner.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/8/7
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataDTO<T> {
    private static final long serialVersionUID = 1L;

    /**
     * 数组
     */
    private List<T> items;
    /**
     * 总条数
     */
    private int total;

}
