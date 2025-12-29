package com.yelink.dfs.entity.screen.dto;

import com.yelink.dfs.entity.alarm.AlarmEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @author huangxiaocheng
 * @description: 生产大屏告警模块返回实体
 * @time 2021/7/22 20:32
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductionAlarmDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 各类告警数量
     */
    private Map<String, Long> map;

    /**
     * 告警列表
     */
    private List<AlarmEntity> list;
}
