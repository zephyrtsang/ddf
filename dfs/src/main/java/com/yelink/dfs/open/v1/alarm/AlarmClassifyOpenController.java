package com.yelink.dfs.open.v1.alarm;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.alarm.AlarmClassifyEntity;
import com.yelink.dfs.entity.alarm.dto.AlarmClassifyDescDTO;
import com.yelink.dfs.open.v1.alarm.dto.AlarmClassifyDetailDTO;
import com.yelink.dfs.open.v1.alarm.dto.AlarmClassifyInsertDTO;
import com.yelink.dfs.open.v1.alarm.dto.AlarmClassifyPageDTO;
import com.yelink.dfs.service.alarm.AlarmClassifyService;
import com.yelink.dfs.service.alarm.AlarmDefinitionService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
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

import java.util.Date;
import java.util.List;
import java.util.Objects;


/**
 * @author yangyang
 * @Date 2021/11/2 19:29
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/classify")
@Tag(name = "设备设施中心/V1/告警类型定义接口")
public class AlarmClassifyOpenController extends BaseController {

    private AlarmClassifyService alarmClassifyService;
    private AlarmDefinitionService alarmDefinitionService;

    /**
     * 查询告警类型中的关键字段列表
     *
     * @param
     * @return
     */
    @Operation(summary = "查询告警类型中的关键字段列表", description = "查询告警类型中的关键字段列表")
    @GetMapping("/type")
    public Result<List<AlarmClassifyDescDTO>> getAlarmClassifyField() {
        return Result.success(alarmClassifyService.getAlarmClassifyField());
    }

    /**
     * 查询告警类型列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/list")
    @Operation(summary = "查询告警类型列表", description = "查询告警类型列表")
    public Result<PageResult<AlarmClassifyEntity>> list(@RequestBody AlarmClassifyPageDTO dto) {
        return Result.success(alarmClassifyService.listByPage(dto.getSize(), dto.getCurrent(), dto.getAlarmClassifyName()));
    }

    /**
     * 新增告警类型
     *
     * @param dto
     * @return
     */
    @Operation(summary = "新增告警类型", description = "新增告警类型")
    @PostMapping("/add")
    public Result addAlarmClassify(@RequestBody AlarmClassifyInsertDTO dto) {
        AlarmClassifyEntity entity = JacksonUtil.convertObject(dto, AlarmClassifyEntity.class);
        entity.setCreateBy(getUsername());
        entity.setCreateTime(new Date());
        alarmClassifyService.addAlarmClassify(entity);
        return Result.success();
    }

    /**
     * 查询告警类型详情
     *
     * @param
     * @return
     */
    @Operation(summary = "查询告警类型详情", description = "查询获取告警类型详情")
    @GetMapping("/detail/{id}")
    @Parameter(name = "id", description = "告警类型id")
    public Result<AlarmClassifyEntity> getAlarmClassifyDetail(@PathVariable("id") Integer id) {
        return Result.success(alarmClassifyService.getAlarmClassifyDetail(id));
    }

    /**
     * 查询告警类型详情
     *
     * @param
     * @return
     */
    @Operation(summary = "查询告警类型详情", description = "查询获取告警类型详情")
    @PostMapping("/detail")
    public Result<AlarmClassifyEntity> getAlarmClassifyDetail(@RequestBody AlarmClassifyDetailDTO param) {
        AlarmClassifyEntity classifyEntity = alarmClassifyService.lambdaQuery().eq(AlarmClassifyEntity::getAlarmClassifyCode, param.getAlarmClassifyCode()).one();
        if (Objects.isNull(classifyEntity)) {
            return Result.success(AlarmClassifyEntity.builder().build());
        }
        return Result.success(alarmClassifyService.getAlarmClassifyDetail(classifyEntity.getAlarmClassifyId()));
    }

    /**
     * 编辑告警类型
     *
     * @param entity
     * @return
     */
    @Operation(summary = "编辑告警类型", description = "编辑告警类型")
    @PutMapping("/update")
    public Result updateAlarmClassify(@RequestBody AlarmClassifyEntity entity) {
        entity.setUpdateBy(getUsername());
        entity.setUpdateTime(new Date());
        alarmClassifyService.updateAlarmClassify(entity);
        return Result.success();
    }

    /**
     * 删除告警类型
     *
     * @return
     */
    @Operation(summary = "删除告警类型", description = "删除告警类型")
    @DeleteMapping("/delete/{id}")
    @Parameter(name = "id", description = "告警类型id")
    public Result<Boolean> deleteAlarmClassify(@PathVariable Integer id) {
        Boolean remove = alarmDefinitionService.removeAlarmClassifyById(id);
        return Result.success(remove);
    }
}
