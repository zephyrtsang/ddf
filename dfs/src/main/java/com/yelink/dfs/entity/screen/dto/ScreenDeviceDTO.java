package com.yelink.dfs.entity.screen.dto;

import com.yelink.dfs.entity.alarm.dto.AlarmVo;
import com.yelink.dfs.entity.device.vo.ScreenRecordDeviceOeeVo;
import com.yelink.dfscommon.vo.ScreenTargetModelVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;
import java.util.Map;

/**
 * @author zhuangweiqin
 * @date 2021/6/1 15:06
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ScreenDeviceDTO {
    private Integer deviceId;
    private String deviceCode;
    private String deviceName;
    private String deviceStateName;
    private Integer deviceState;
    private String modelName;
    private String modelImg;
    private List<ScreenTargetModelVo> targetList;
    private List<AlarmVo> alarmVos;
    private Map<String, ScreenRecordDeviceOeeVo> oeeLine;
    /**
     * 告警汇总，777：轻微告警，888：一般告警，999：严重告警
     */
    private Map<Integer, Long> alarmMap;
    private Double oee;
}
