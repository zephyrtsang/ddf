package com.yelink.dfs.open.v1.alarm;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.alarm.AlarmNotificationEntity;
import com.yelink.dfs.entity.alarm.dto.AlarmNotificationSelectDTO;
import com.yelink.dfs.service.alarm.AlarmNotificationService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * @author xiong
 * @Date 2021/3/6 17:36
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/alarm/notice")
@Tag(name = "设备设施中心/V1/告警通知规则定义接口")
public class AlarmNotificationOpenController extends BaseController {
    private AlarmNotificationService notificationService;

    /**
     * 查询告警通知规则列表
     *
     */
    @GetMapping("/list")
    @Operation(summary = "查询告警通知规则列表")
    public Result<PageResult<AlarmNotificationEntity>> getList(@RequestBody AlarmNotificationSelectDTO dto) {
        Page<AlarmNotificationEntity> page = notificationService.getList(dto);
        return Result.success(page);
    }

    /**
     * 获取告警通知设置详情
     *
     * @param
     * @return
     */
    @GetMapping("/detail/{id}")
    @Operation(summary = "获取告警通知设置详情")
    @Parameter(name = "id", description = "告警通知规则id")
    public Result<AlarmNotificationEntity> getNotification(@PathVariable Integer id) {
        AlarmNotificationEntity entity = notificationService.getNotificationById(id);
        return Result.success(entity);
    }


    /**
     * 新增告警通知设置
     *
     * @param
     * @return
     */
    @PostMapping("/add")
    @Operation(summary = "新增告警通知设置")
    public Result addNotification(@RequestBody AlarmNotificationEntity entity) {
        entity.setCreateBy(getUsername());
        notificationService.addNotification(entity);
        return Result.success();
    }

    /**
     * 修改告警通知设置
     *
     * @param
     * @return
     */
    @PutMapping("/update")
    @Operation(summary = "修改告警通知设置")
    public Result updateNotification(@RequestBody AlarmNotificationEntity entity) {
        entity.setUpdateBy(getUsername());
        notificationService.updateNotification(entity);
        return Result.success();
    }

    /**
     * 删除告警通知设置
     *
     * @param
     * @return
     */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除告警通知设置")
    @Parameter(name = "id", description = "告警通知设置id")
    public Result removeNotification(@PathVariable Integer id) {
        notificationService.removeNotificationById(id);
        return Result.success();
    }


}
