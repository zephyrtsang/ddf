package com.yelink.dfs.controller.target.diagram;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.target.TargetDictEntity;
import com.yelink.dfs.entity.target.dto.BatchAndTargetValDTO;
import com.yelink.dfs.entity.target.dto.EquipmentAnalysisDTO;
import com.yelink.dfs.entity.target.dto.ManualTargetAnalysisDTO;
import com.yelink.dfs.entity.target.dto.MaterialAndBatchDTO;
import com.yelink.dfs.entity.target.dto.TargetDiagramDTO;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

/**
 * @author xiong
 * 指标曲线图绘制
 * @Date 2021/5/27 10:00
 */
@RestController
@RequestMapping("/diagrams")
@AllArgsConstructor
@Slf4j
public class DiagramController extends BaseController {
    private DeviceService deviceService;
    private TargetModelService targetModelService;
    private GridService gridService;


    /**
     * 获取某个设备指标的记录
     *
     * @param deviceId
     * @param targetName
     * @return
     */
    @GetMapping("/one")
    public ResponseData getTargetDiagram(@RequestParam(value = "deviceId") Integer deviceId,
                                         @RequestParam(value = "modelId") Integer modelId,
                                         @RequestParam(value = "targetName") String targetName) {
        TargetDiagramDTO targetDiagramDTO = deviceService.getTargetDiagram(deviceId, targetName, modelId);
        return success(targetDiagramDTO);

    }

    /**
     * 获取某个车间指标的记录
     *
     * @param
     * @return
     */
    @GetMapping("/grid/all/target")
    public ResponseData getTargetDiagramByGrid(@RequestParam(value = "gridId") Integer gridId,
                                               @RequestParam(value = "modelId") Integer modelId) {
        List<TargetDiagramDTO> dtos = gridService.getTargetDiagram(gridId, modelId);
        return success(dtos);
    }

    /**
     * 设备分析（设备详情tab）
     *
     * @param deviceId
     * @param targetName
     * @param startDate
     * @param endDate
     * @param batch
     * @param cycle
     * @return
     */
    @GetMapping("/more")
    public ResponseData getMoreTargetDiagram(@RequestParam(value = "deviceId") Integer deviceId,
                                             @RequestParam(value = "modelId") Integer modelId,
                                             @RequestParam(value = "targetName") String targetName,
                                             @RequestParam(value = "batch", required = false) String batch,
                                             @RequestParam(value = "startDate", required = false) String startDate,
                                             @RequestParam(value = "endDate", required = false) String endDate,
                                             @RequestParam(value = "cycle", required = false) Integer cycle) {
        EquipmentAnalysisDTO equipmentAnalysisDTO = deviceService.getMoreTargetDiagram(deviceId, targetName, startDate, endDate, batch, cycle, modelId);
        return success(equipmentAnalysisDTO);

    }

    /**
     * 设备分析（手动采集指标）
     *
     * @param deviceId
     * @param targetName
     * @param startDate
     * @param endDate
     * @return
     */
    @GetMapping("/manual/target")
    public ResponseData getManualTarget(@RequestParam(value = "deviceId") Integer deviceId,
                                        @RequestParam(value = "targetName") String targetName,
                                        @RequestParam(value = "startDate", required = false) String startDate,
                                        @RequestParam(value = "endDate", required = false) String endDate) {
        ManualTargetAnalysisDTO dto = deviceService.getManualTarget(deviceId, targetName, startDate, endDate);
        return ResponseData.success(dto);
    }

    /**
     * 获取所有周期名称以及相对应的code
     *
     * @return
     */
    @GetMapping("/all/cycle")
    public ResponseData getAllCycle() {
        return success(deviceService.getAllCycle());
    }

    /**
     * 配置采集指标是否展示
     *
     * @param entity
     * @return
     */
    @PutMapping("/set/display")
    public ResponseData setDisplay(@RequestBody @Validated({DeviceEntity.Update.class}) DeviceEntity entity) {
        DeviceEntity result = deviceService.setDisplayById(entity);
        return success(result);
    }


    /**
     * 获取某个设备的指标名信息（生产数据&设备管理数据）
     *
     * @param deviceId
     * @param targetType
     * @return
     */
    @GetMapping("/show/target/name")
    public ResponseData getShowTargetId(@RequestParam(value = "deviceId") Integer deviceId,
                                        @RequestParam(value = "targetType") Integer targetType) {
        List<TargetDictEntity> list = deviceService.getShowTargetId(deviceId, targetType);
        return success(list);
    }

    /**
     * 获取某类设备的自动采集指标列表
     *
     * @param deviceId
     * @return
     */
    @GetMapping("/set/ids")
    public ResponseData getTargetSetIds(@RequestParam(value = "deviceId") Integer deviceId,
                                        @RequestParam(value = "targetType") Integer targetType) {
        List<TargetDictEntity> list = deviceService.getTargetSetIds(deviceId, targetType);
        return success(list);
    }

    /**
     * 获取某类设备的自动采集指标列表
     *
     * @param modelId
     * @return
     */
    @GetMapping("/get/target/ids")
    public ResponseData getTargetIds(@RequestParam(value = "modelId") Integer modelId,
                                     @RequestParam(value = "targetType") Integer targetType) {
        List<TargetDictEntity> list = targetModelService.getTargetIds(modelId, targetType);
        return success(list);
    }

    /**
     * 获取产品对应的批次信息
     *
     * @return
     */
    @GetMapping("/get/material/batch")
    public ResponseData getMaterialAndBatch(@RequestParam(value = "deviceId") Integer deviceId) {
        List<MaterialAndBatchDTO> list = deviceService.getMaterialAndBatch(deviceId);
        return success(list);
    }

    /**
     * 获取指标详细列表
     *
     * @param deviceCode
     * @param targetName
     * @param startDate
     * @param endDate
     * @param cycle
     * @return
     */
    @GetMapping("/target/details/list")
    public ResponseData getTargetDetailsList(@RequestParam(value = "deviceCode") String deviceCode,
                                             @RequestParam(value = "targetName") String targetName,
                                             @RequestParam(value = "startDate", required = false) String startDate,
                                             @RequestParam(value = "endDate", required = false) String endDate,
                                             @RequestParam(value = "cycle") Integer cycle) {

        if (StringUtils.isBlank(startDate) && StringUtils.isBlank(endDate)) {
            //默认查现在以前一天数据
            Date end = new Date(), start = DateUtil.addDate(end, -1);
            startDate = DateUtil.dateTimeStr(start);
            endDate = DateUtil.dateTimeStr(end);
        }
        DeviceEntity deviceEntity = deviceService.lambdaQuery().eq(DeviceEntity::getDeviceCode, deviceCode).one();
        if (deviceEntity == null) {
            return success();
        }
        BatchAndTargetValDTO dto = deviceService.getTargetDetailsList(deviceEntity.getDeviceId(), targetName, startDate, endDate, cycle);
        return success(dto);
    }

}
