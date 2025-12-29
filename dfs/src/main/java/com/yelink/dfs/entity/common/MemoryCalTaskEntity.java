package com.yelink.dfs.entity.common;

import com.yelink.dfs.entity.target.CountEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @Description: 内存计算定时任务
 * @Author: zengzhengfu
 * @Date: 2022/3/20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MemoryCalTaskEntity {
    private String eui;
    private CountEntity entity;
}
