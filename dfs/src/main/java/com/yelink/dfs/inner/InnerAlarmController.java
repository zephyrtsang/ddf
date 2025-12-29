package com.yelink.dfs.inner;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.alarm.AlarmDealStateEnum;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.service.alarm.AlarmNotificationService;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfscommon.api.dfs.AlarmInterface;
import com.yelink.dfscommon.dto.DeviceReqDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description: 调用告警dfs统一接口
 * @Author: SQ
 * @Date: 2022/4/15 14:33
 * @Version:1.0
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerAlarmController extends BaseController implements AlarmInterface {

    private AlarmService alarmService;
    private AlarmNotificationService notificationService;

    @Override
    public ResponseData getAlarmByCodeId(String alarmCodeId) {
        return ResponseData.success(alarmService.getAlarmByCodeId(alarmCodeId));
    }

    @Override
    public ResponseData getAlarmById(Integer alarmId) {
        return ResponseData.success(alarmService.getById(alarmId));
    }

    /**
     * 当告警自动转工单规则被触发时，告警状态为处理中，并向告警处理人发送通知
     *
     * @param alarmId
     * @param dealName
     * @return
     */
    @Override
    public ResponseData afterTransformMaintain(Integer alarmId, String dealName, String responsiblePerson) {
        if (alarmId == null) {
            return ResponseData.success();
        }
        AlarmEntity alarmEntity = alarmService.getById(alarmId);
        if (alarmEntity == null) {
            return ResponseData.success();
        }
        alarmEntity.setDealState(AlarmDealStateEnum.DEALING_ALARM.getStateCode());
        if (StringUtils.isNotBlank(dealName)) {
            alarmEntity.setDealName(dealName);
        }
        alarmService.updateById(alarmEntity);
        //发送消息给处理人
        notificationService.maintainSendMessage(alarmEntity, responsiblePerson);
        return ResponseData.success();
    }

    @Override
    public ResponseData getAlarmListByDeviceId(DeviceReqDTO dto) {
        return ResponseData.success(alarmService.getAlarmListByDeviceId(dto.getDeviceId()));
    }
}
