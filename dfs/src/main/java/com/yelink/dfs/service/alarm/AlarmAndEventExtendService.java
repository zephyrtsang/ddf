package com.yelink.dfs.service.alarm;


import com.yelink.dfs.entity.alarm.dto.AlarmDetailDTO;
import com.yelink.dfs.entity.model.ModelSnapshot;

import java.util.List;

/**
 * @author yangyang
 * @Date 2021/11/4 10:15
 */
public interface AlarmAndEventExtendService {

    /**
     * 通过上级内容获取当前字段的列表,给告警用的
     *
     * @param higherEname
     * @param higherValue
     * @param currentEname
     * @return
     */
    List<String> getCurrentListForAlarm(String higherEname, String higherValue, String currentEname);

    /**
     * 通过上级内容获取当前字段的列表,给事件用的
     *
     * @param higherEname
     * @param higherValue
     * @param currentEname
     * @return
     */
    List<String> getCurrentListForEvent(String higherEname, String higherValue, String currentEname);

    /**
     * 获取快照实体
     *
     * @param dtos
     * @return
     */
    ModelSnapshot getSnapshot(List<AlarmDetailDTO> dtos);
}
