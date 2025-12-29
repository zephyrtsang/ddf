package com.yelink.dfs.open.v1.alarm;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.alarm.dto.PadUpdateAlarmExtendDTO;
import com.yelink.dfs.open.v1.alarm.dto.AlarmDTO;
import com.yelink.dfs.open.v1.alarm.dto.AlarmDetailDTO;
import com.yelink.dfs.open.v1.alarm.dto.RecoveryAlarmDTO;
import com.yelink.dfs.open.v1.alarm.dto.UpdateAlarmDTO;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;


/**
 * @Description: 告警对外接口
 * @Author: zengzhengfu
 * @Date: 2022/6/15
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/alarms")
@Tag(name = "设备设施中心/V1/告警接口")
public class AlarmOpenController extends BaseController {

    private AlarmService alarmService;

    /**
     * 告警列表
     *
     * @return
     */
    @Operation(summary = "告警列表")
    @PostMapping("/list")
    public Result<PageResult<AlarmEntity>> list(@RequestBody AlarmDTO dto) {
        return Result.success(alarmService.alarmOpenList(dto));
    }


    /**
     * 通过告警Id查询告警信息
     *
     * @param id
     * @return
     */
    @GetMapping("/select/{id}")
    @Operation(summary = "通过告警Id查询告警信息")
    @Parameter(name = "id", description = "告警id")
    public Result<AlarmEntity> selectById(@PathVariable Integer id) {
        AlarmEntity entity = alarmService.getById(id);
        if (entity == null) {
            return Result.fail(RespCodeEnum.ALARM_FAIL2SEL);
        }
        alarmService.showStateAndName(Collections.singletonList(entity));
        return Result.success(entity);
    }

    /**
     * 通过告警编码查询告警信息
     *
     * @return
     */
    @PostMapping("/detail")
    @Operation(summary = "通过告警聚合码查询告警信息")
    public Result<AlarmEntity> getDetail(@RequestBody AlarmDetailDTO param) {
        AlarmEntity alarmEntity = alarmService.lambdaQuery().eq(AlarmEntity::getAggregateCode, param.getAggregateCode()).one();
        if (Objects.isNull(alarmEntity)) {
            return Result.success(AlarmEntity.builder().build());
        }
        AlarmEntity entity = alarmService.getById(alarmEntity.getAlarmId());
        return Result.success(entity);
    }

    /**
     * 告警新增
     *
     * @param alarmEntity
     * @return
     */
    @PostMapping("/add")
    @Operation(summary = "告警新增")
    public Result manualAddAlarm(@RequestBody AlarmEntity alarmEntity) {
        String username = getUsername();
        alarmEntity.setCreateBy(username);
        alarmEntity.setCreateTime(new Date());
        alarmService.add(alarmEntity);
        return Result.success(alarmEntity);
    }

    @PostMapping("/update")
    @Operation(summary = "告警新增")
    public Result manualUpdateAlarm(@RequestBody @Validated UpdateAlarmDTO dto) {
        alarmService.updateAlarm(dto);
        return Result.success();
    }

    /**
     * 批量手动恢复告警
     *
     * @param list
     * @return
     */
    @PutMapping("/recovery/alarm")
    @Operation(summary = "批量手动恢复告警(旧版)")
    @Deprecated
    public Result batchRecoveryAlarm(@RequestBody List<RecoveryAlarmDTO> list) {
        String username = getUsername();
        alarmService.batchRecoveryAlarm(JacksonUtil.convertArray(list, AlarmEntity.class), username);
        return Result.success();
    }

    @PostMapping("/pad/edit/extend")
    public ResponseData editEventRecordExtendAtPad(@RequestBody @Validated PadUpdateAlarmExtendDTO dto) {
        alarmService.editEventRecordExtendAtPad(dto);
        return success();
    }


    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_alarm
            kafka消息method参数说明：
            alarm.add：新增告警
            alarm.update：修改告警
            """,
            parameters = {
                    @Parameter(name = "topic", description = "event_alarm"),
                    @Parameter(name = "新增告警", description = "alarm.add"),
                    @Parameter(name = "修改告警", description = "alarm.update"),
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<AlarmEntity>> message() {
        return KafkaMessageResult.success();
    }

}
