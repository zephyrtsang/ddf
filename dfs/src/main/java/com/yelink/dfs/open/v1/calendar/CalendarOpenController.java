package com.yelink.dfs.open.v1.calendar;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.work.calendar.WeekEnum;
import com.yelink.dfs.entity.work.calendar.WorkCalendarDownEntity;
import com.yelink.dfs.entity.work.calendar.WorkCalendarEntity;
import com.yelink.dfs.open.v1.calendar.dto.CalendarSelectDTO;
import com.yelink.dfs.open.v1.calendar.dto.WorkCalendarDTO;
import com.yelink.dfs.open.v1.calendar.dto.WorkCalendarDownDTO;
import com.yelink.dfs.open.v1.calendar.dto.WorkCalendarDownInsertDTO;
import com.yelink.dfs.open.v1.calendar.dto.WorkCalendarDownUpdateDTO;
import com.yelink.dfs.open.v1.calendar.dto.WorkCalendarInsertDTO;
import com.yelink.dfs.open.v1.calendar.dto.WorkCalendarUpdateDTO;
import com.yelink.dfs.service.work.calendar.WorkCalendarDownService;
import com.yelink.dfs.service.work.calendar.WorkCalendarService;
import com.yelink.dfscommon.constant.EnumDTO;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


/**
 * @author shiqidi
 */
@Tag(name = "配置中心/V1/日历接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/calendars")
public class CalendarOpenController extends BaseController {

    private WorkCalendarService workCalendarService;
    private WorkCalendarDownService workCalendarDownService;


    /**
     * #################班次管理##################
     */
    @Operation(summary = "分页查询日历列表", description = "工作日历")
    @PostMapping("/page")
    public Result<PageResult<WorkCalendarDTO>> list(@RequestBody @Validated CalendarSelectDTO dto) {

        String modelType = dto.getModelType();
        String instanceCode = dto.getInstanceCode();
        Integer current = dto.getCurrent();
        Integer size = dto.getSize();
        Page<WorkCalendarEntity> page = workCalendarService.getListByTypeAndCode(modelType, instanceCode, current, size);

        return Result.covertPageSuccess(page, WorkCalendarDTO::convertToDto);
    }


    @Operation(summary = "查询作日历详情", description = "工作日历")
    @Parameters({
            @Parameter(name = "calendarId", description = "工作日历id")
    })
    @GetMapping("/detail/{calendarId}")
    public Result<WorkCalendarDTO> getCalendarDetail(@PathVariable Integer calendarId) {
        WorkCalendarEntity entity = workCalendarService.getDetailById(calendarId);
        WorkCalendarDTO dto = WorkCalendarDTO.convertToDto(entity);
        return Result.success(dto);
    }

    @Operation(summary = "新增工作日历", description = "工作日历")
    @PostMapping("/add")
    public Result<?> addCalendar(@RequestBody @Validated WorkCalendarInsertDTO dto) {
        WorkCalendarEntity entity = dto.convertToEntity();
        entity.setCreateTime(new Date());
        workCalendarService.addCalendar(entity);
        return Result.success();
    }


    @Operation(summary = "更新工作日历", description = "工作日历")
    @PutMapping("/update")
    public Result<?> updateCalendar(@RequestBody @Validated WorkCalendarUpdateDTO dto) {
        WorkCalendarEntity entity = dto.convertToEntity();
        entity.setUpdateTime(new Date());
        workCalendarService.updateCalendar(entity);
        return Result.success();
    }

    @Parameters({
            @Parameter(name = "calendarId", description = "工作日历id")
    })
    @Operation(summary = "删除工作日历", description = "工作日历")
    @DeleteMapping("/delete/{calendarId}")
    public Result<?> deleteCalendar(@PathVariable Integer calendarId) {
        workCalendarService.remove(calendarId);
        return Result.success();
    }


    /**
     * #################停产计划##################
     */
    @Operation(summary = "分页查询日历停产计划", description = "停产计划")
    @PostMapping("/down/page")
    public Result<PageResult<WorkCalendarDownDTO>> downList(@RequestBody @Validated CalendarSelectDTO dto) {
        String modelType = dto.getModelType();
        String instanceCode = dto.getInstanceCode();
        Integer current = dto.getCurrent();
        Integer size = dto.getSize();

        Page<WorkCalendarDownEntity> page = workCalendarDownService.getListByTypeAndCode(modelType, instanceCode, current, size);
        return Result.covertPageSuccess(page, WorkCalendarDownDTO::convertToDto);
    }


    @Operation(summary = "查询停产计划详情", description = "停产计划")
    @Parameters({
            @Parameter(name = "calendarDownId", description = "停产计划id")
    })
    @PostMapping("/detail/{calendarDownId}")
    public Result<WorkCalendarDownDTO> getCalendarDownDetail(@PathVariable Integer calendarDownId) {
        WorkCalendarDownEntity entity = workCalendarDownService.getDetailById(calendarDownId);
        WorkCalendarDownDTO dto = WorkCalendarDownDTO.convertToDto(entity);
        return Result.success(dto);
    }


    @Operation(summary = "新增停产计划", description = "停产计划")
    @PostMapping("/down/add")
    public Result<?> addCalendarDown(@RequestBody @Validated WorkCalendarDownInsertDTO dto) {
        WorkCalendarDownEntity entity = dto.convertToEntity();
        entity.setCreateTime(new Date());
        workCalendarDownService.addCalendarDown(entity);
        return Result.success();
    }


    @Operation(summary = "更新停产计划", description = "停产计划")
    @PutMapping("/down/update")
    public Result<?> updateCalendarDown(@RequestBody @Validated WorkCalendarDownUpdateDTO dto) {
        WorkCalendarDownEntity entity = dto.convertToEntity();
        entity.setUpdateTime(new Date());
        workCalendarDownService.updateCalendarDown(entity);
        return Result.success();
    }

    @Parameters({
            @Parameter(name = "calendarDownId", description = "停产计划主键")
    })
    @Operation(summary = "删除停产计划", description = "停产计划")
    @DeleteMapping("/down/delete/{calendarDownId}")
    public Result<?> deleteCalendarDown(@PathVariable Integer calendarDownId) {
        workCalendarDownService.remove(calendarDownId);
        return Result.success();
    }


    /**
     * #################枚举类##################
     */
    @Operation(summary = "星期枚举")
    @GetMapping("/weeks")
    public Result<List<EnumDTO>> getWeeks() {
        List<EnumDTO> list = Arrays.stream(WeekEnum.values())
                .map(weekEnum -> EnumDTO.builder()
                        .code(weekEnum.getCode())
                        .name(weekEnum.getName())
                        .build())
                .collect(Collectors.toList());
        return Result.success(list);
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            workCalendar.add：新增日历
            workCalendar.update：修改日历
            workCalendar.delete：删除日历""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增日历", description = "workCalendar.add"),
                    @Parameter(name = "修改日历", description = "workCalendar.update"),
                    @Parameter(name = "删除日历", description = "workCalendar.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<WorkCalendarEntity>> message() {
        return KafkaMessageResult.success();
    }


    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            workCalendarDown.add：新增停产计划
            workCalendarDown.update：修改停产计划
            workCalendarDown.delete：删除停产计划""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增停产计划", description = "workCalendarDown.add"),
                    @Parameter(name = "修改停产计划", description = "workCalendarDown.update"),
                    @Parameter(name = "删除停产计划", description = "workCalendarDown.delete")
            })
    @GetMapping("/kafka/message2")
    public KafkaMessageResult<NewMessageEntity<WorkCalendarDownEntity>> message2() {
        return KafkaMessageResult.success();
    }

}







