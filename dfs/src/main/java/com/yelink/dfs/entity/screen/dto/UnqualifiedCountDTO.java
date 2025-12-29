package com.yelink.dfs.entity.screen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author huangxiaocheng
 * @description: 设备停机记录
 * @time 2021/7/20 10:05
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class UnqualifiedCountDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 不良项目名称
     */
    private String abnormalName;

    /**
     * 不良数量
     */
    private Integer count;

    /**
     * 占比
     */
    private Double rate;


}
