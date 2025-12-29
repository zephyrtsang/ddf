package com.yelink.dfs.open.v1.alarm;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.alarm.AlarmDefinitionEntity;
import com.yelink.dfs.entity.alarm.dto.AlarmDefinitionExcelDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmDefinitionVo;
import com.yelink.dfs.open.v1.alarm.dto.AlarmDefinitionDetailDTO;
import com.yelink.dfs.service.alarm.AlarmDefinitionService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.ExcelTemplateImportUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;


/**
 * @author yangyang
 * @Date 2021/11/2 19:28
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/definition")
@Tag(name = "设备设施中心/V1/告警定义接口")
public class AlarmDefinitionOpenController extends BaseController {
    private AlarmDefinitionService alarmDefinitionService;

    /**
     * 获取告警定义中的告警级别
     *
     * @param
     * @return
     */
    @Operation(summary = "获取告警定义中的告警级别", description = "获取告警定义中的告警级别")
    @GetMapping("/type")
    public Result<List<CommonType>> getAlarmDefinitionLevel() {
        return Result.success(alarmDefinitionService.getAlarmDefinitionLevel());
    }


    /**
     * 获取告警定义中的数据来源
     *
     * @param
     * @return
     */
    @Operation(summary = "获取告警定义中的数据来源", description = "获取告警定义中的数据来源")
    @GetMapping("/data/sources")
    public Result<List<CommonType>> getAlarmDataSources() {
        return Result.success(alarmDefinitionService.getAlarmDataSources());
    }

    /**
     * 查询告警定义列表
     *
     * @param size
     * @param current
     * @param alarmClassifyName
     * @param alarmLevelName
     * @return
     */
    @Parameters({
            @Parameter(name = "size", description = "每页个数"),
            @Parameter(name = "current", description = "当前页"),
            @Parameter(name = "alarmClassifyName", description = "告警分类名称"),
            @Parameter(name = "alarmLevelName", description = "告警级别名称")
    })
    @Operation(summary = "查询告警定义列表", description = "查询告警定义列表")
    @GetMapping("/list")
    public Result<PageResult<AlarmDefinitionEntity>> list(@RequestParam(defaultValue = "100", value = "size") Integer size,
                                                          @RequestParam(defaultValue = "1", value = "current") Integer current,
                                                          @RequestParam(value = "alarmClassifyName", required = false) String alarmClassifyName,
                                                          @RequestParam(value = "alarmLevelName", required = false) String alarmLevelName,
                                                          @RequestParam(value = "alarmDefinitionName", required = false) String alarmDefinitionName) {
        return Result.success(alarmDefinitionService.listByPage(size, current, alarmClassifyName, alarmLevelName, alarmDefinitionName));
    }

    /**
     * 通过设备分类id查询绑定的告警定义列表
     *
     * @param deviceModelId
     * @return
     */
    @GetMapping("/list/by/model")
    @Operation(summary = "通过设备分类id查询绑定的告警定义列表")
    @Parameter(name = "deviceModelId", description = "设备模型id")
    public Result<List<AlarmDefinitionEntity>> listByModelId(@RequestParam(value = "deviceModelId", required = false) Integer deviceModelId) {
        return Result.success(alarmDefinitionService.listByModelId(deviceModelId));
    }

    /**
     * 通过告警类型获取所有告警定义
     *
     * @return
     */
    @Operation(summary = "通过告警类型id获取所有告警定义", description = "通过告警类型获取所有告警定义")
    @GetMapping("/all")
    @Parameter(name = "alarmClassifyId", description = "告警分类id")
    public Result<List<AlarmDefinitionVo>> list(@RequestParam(value = "alarmClassifyId", required = false) Integer alarmClassifyId) {
        return Result.success(alarmDefinitionService.getAllList(alarmClassifyId, null));
    }

    /**
     * 获取告警定义中的告警定义ID
     *
     * @param
     * @return
     */
    @Operation(summary = "获取告警定义中的告警定义ID", description = "获取告警定义中的告警定义ID")
    @GetMapping("/definitions/id")
    public Result<List<AlarmDefinitionVo>> getAlarmDefinitionId() {
        return Result.success(alarmDefinitionService.getAlarmDefinitionId());
    }


    /**
     * 新增告警定义
     *
     * @param entity
     * @return
     */
    @Operation(summary = "新增告警定义", description = "新增告警定义")
    @PostMapping("/add")
    public Result addAlarmDefinition(@RequestBody AlarmDefinitionEntity entity) {
        entity.setCreateBy(getUsername());
        entity.setCreateTime(new Date());
        if (entity.getAlarmClassifyId() == null) {
            throw new ResponseException(RespCodeEnum.ALARM_CLASSIFY_ID_IS_NULL);
        }
        alarmDefinitionService.saveAlarmDefinition(entity);
        return Result.success();
    }


    /**
     * 修改告警定义
     *
     * @param entity
     * @return
     */
    @Operation(summary = "修改告警定义", description = "修改告警定义")
    @PutMapping("/update")
    public Result update(@RequestBody AlarmDefinitionEntity entity) {
        String username = getUsername();
        entity.setUpdateBy(username);
        entity.setUpdateTime(new Date());
        if (entity.getAlarmClassifyId() == null) {
            throw new ResponseException(RespCodeEnum.ALARM_CLASSIFY_ID_IS_NULL);
        }
        alarmDefinitionService.updateAlarmDefinition(entity);
        return Result.success();
    }

    /**
     * 告警定义导入前预览
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "file", description = "")
    })
    @Operation(summary = "告警定义导入前预览", description = "告警定义导入前预览")
    @PostMapping("/alarm/definition/preview")
    public Result<JSONObject> previewBeforeImport(MultipartFile file) throws IOException {
        JSONObject jsonObjects = alarmDefinitionService.importExcel(file);
        return Result.success(jsonObjects);
    }

    /**
     * 保存导入的告警定义
     *
     * @return
     */
    @Operation(summary = "保存导入的告警定义", description = "保存导入的告警定义")
    @PostMapping("/alarm/definition/import")
    public Result importDefineList(@RequestBody List<AlarmDefinitionExcelDTO> alarmDefinitionExcelDTOS) {
        alarmDefinitionService.saveDefinitionImport(alarmDefinitionExcelDTOS);
        return Result.success();
    }

    /**
     * 告警定义模板下载
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "response", description = "")
    })
    @Operation(summary = "告警定义模板下载", description = "告警定义模板下载")
    @GetMapping("/excel/export")
    public void download(HttpServletResponse response) throws IOException {
        byte[] bytes = ExcelUtil.exportDefaultExcel("classpath:template/alarmDefinition.xlsx");
        ExcelTemplateImportUtil.responseToClient(response, bytes, "告警定义模板" + Constant.XLSX);
    }

    /**
     * 根据code查询告警定义
     *
     * @param
     * @return
     */
    @Operation(summary = "根据编码查询告警定义", description = "根据编码查询告警定义")
    @PostMapping("/alarm/definition/detail")
    public Result<AlarmDefinitionEntity> getAlarmDefinition(@RequestBody AlarmDefinitionDetailDTO param) {
        AlarmDefinitionEntity alarmDefinitionEntity = alarmDefinitionService.getDefinitionByCode(param.getAlarmDefinitionCode());
        return Result.success(alarmDefinitionEntity);
    }

}
