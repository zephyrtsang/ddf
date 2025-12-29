package com.yelink.dfs.open.v2.alarm;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.alarm.dto.AlarmAddDTO;
import com.yelink.dfs.open.v1.alarm.dto.BatchRecoveryAlarmDTO;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * @author idea
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/alarms")
@Tag(name = "设备设施中心/V2/告警接口")
public class AlarmOpenV2Controller extends BaseController {

    private AlarmService alarmService;


    @PostMapping("/add")
    @Operation(summary = "告警新增(v2)")
    public Result<?> manualAddAlarm(@RequestBody @Valid AlarmAddDTO dto) {
        alarmService.add(dto);
        return Result.success();
    }
    @PutMapping("/batch/recovery/alarm")
    @Operation(summary = "批量手动恢复告警(v2)")
    public Result<?> batchRecoveryAlarm2(@RequestBody @Valid BatchRecoveryAlarmDTO dto) {
        alarmService.batchRecoveryAlarm2(dto);
        return Result.success();
    }

}
