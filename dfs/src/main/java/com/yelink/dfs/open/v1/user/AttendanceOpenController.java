package com.yelink.dfs.open.v1.user;

import com.yelink.dfs.entity.attendance.dto.AttendanceRecordDTO;
import com.yelink.dfs.entity.attendance.vo.AttendanceRecordVO;
import com.yelink.dfs.service.attendance.AttendanceRecordService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 对外的考勤接口
 * @author idea
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/attendance")
@Tag(name = "工作中心/V1/考勤打卡接口")
public class AttendanceOpenController {

    @Resource
    private AttendanceRecordService attendanceRecordService;

    @Operation(summary = "考勤打卡分页")
    @PostMapping("/record/list")
    public Result<PageResult<AttendanceRecordVO>> recordList(@RequestBody @Validated AttendanceRecordDTO dto) {
        dto.setSmartCal(true);
        return Result.success(attendanceRecordService.recordList(dto));
    }

    @Operation(summary = "考勤打卡分页")
    @PostMapping("/record/page")
    public Result<PageResult<AttendanceRecordVO>> page(@RequestBody @Validated AttendanceRecordDTO dto) {
        return Result.success(attendanceRecordService.recordList(dto));
    }

}
