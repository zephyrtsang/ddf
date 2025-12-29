package com.yelink.dfs.open.v1.alarm;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.alarm.AlarmNoticeEntity;
import com.yelink.dfs.entity.alarm.dto.AlarmCycleDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmLevelTimeDTO;
import com.yelink.dfs.service.alarm.AlarmNoticeService;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author xiong
 * @Date 2021/3/6 17:36
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/alarmnotices")
@Tag(name = "设备设施中心/V1/告警通知接口")
public class AlarmNoticeOpenController extends BaseController {
    private AlarmNoticeService alarmNoticeService;

    @Parameters({
            @Parameter(name = "alarmLevel", description = "告警等级"),
            @Parameter(name = "userId", description = "用户ID"),
            @Parameter(name = "type", description = "类型")
    })
    @Operation(summary = "查询告警通知列表")
    @GetMapping("/list")
    public Result<List<AlarmNoticeEntity>> list(@RequestParam(value = "alarm_level", required = false) Integer alarmLevel,
                             @RequestParam(value = "user_id", required = false) String userId,
                             @RequestParam(value = "type", required = false) String type) {
        List<AlarmNoticeEntity> list = alarmNoticeService.list(alarmLevel, userId, type);
        return Result.success(list);
    }

    /**
     * 告警通知设置修改
     *
     * @param entity
     * @return
     */
    @Operation(summary = "告警通知设置修改", description = "告警通知设置修改")
    @PostMapping("/update")
    public Result<AlarmNoticeEntity> editNotice(@RequestBody AlarmNoticeEntity entity) {
        entity.setUpdateBy(getUsername());
        AlarmNoticeEntity alarmNoticeEntity = alarmNoticeService.editNotice(entity);
        return Result.success(alarmNoticeEntity);
    }


    /**
     * 告警等级时长设置
     *
     * @param alarmLevelTimeDTO
     * @return
     */
    @Operation(summary = "告警等级时长设置", description = "告警等级时长设置")
    @PostMapping("/update/level")
    public Result<AlarmNoticeEntity> editLevelTime(@RequestBody AlarmLevelTimeDTO alarmLevelTimeDTO) {
        AlarmNoticeEntity alarmNoticeEntity = alarmNoticeService.editLevelTime(alarmLevelTimeDTO, getUsername());
        return Result.success(alarmNoticeEntity);
    }

    /**
     * 获取告警等级时长
     *
     * @return
     */
    @Operation(summary = "获取告警等级时长", description = "获取告警等级时长")
    @GetMapping("/level/time/list")
    public Result<List<AlarmLevelTimeDTO>> getLevelTime() {
        List<AlarmLevelTimeDTO> dtos = alarmNoticeService.getLevelTime();
        return Result.success(dtos);
    }

    /**
     * 告警周期设置（告警周期、恢复周期）
     *
     * @param alarmCycleDTO
     * @return
     */
    @Operation(summary = "告警周期设置（告警周期、恢复周期）", description = "告警周期设置（告警周期、恢复周期）")
    @PostMapping("/update/cycle")
    public Result<Boolean> editAlarmCycle(@RequestBody AlarmCycleDTO alarmCycleDTO) {
        if (alarmCycleDTO == null) {
            return Result.fail();
        }
        Boolean result = alarmNoticeService.editAlarmCycle(alarmCycleDTO, getUsername());
        return Result.success(result);
    }

}
