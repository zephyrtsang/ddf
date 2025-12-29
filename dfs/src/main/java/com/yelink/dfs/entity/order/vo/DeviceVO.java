package com.yelink.dfs.entity.order.vo;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 前端传生产追溯信息实体类
 * @author: zhuangwq
 * @create: 2021-09-06 12:34
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceVO {

    private String deviceCode;
    private String deviceName;
    private Integer deviceId;
    private Page<TargetModelEntity> targetModelList;
    private Page<AlarmEntity> alarmList;

}
