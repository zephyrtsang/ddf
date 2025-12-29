package com.yelink.dfs.controller.target;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.mapper.device.IndicatorMapper;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.device.IndicatorService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfscommon.pojo.ResponseData;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.TreeSet;
import java.util.stream.Collectors;


/**
 * @author xiong
 * 自动采集指标
 * @Date 2021/5/25 14:20
 */
@RestController
@RequestMapping("/automatics")
@AllArgsConstructor
@Slf4j
public class AutomaticAcquisitionController extends BaseController {
    private TargetModelService targetModelService;
    private IndicatorMapper indicatorMapper;
    private WorkOrderService workOrderService;
    private MaterialService materialService;
    private final CommonService commonService;
    private final IndicatorService indicatorService;

    /**
     * 获取某个设备的自动采集指标
     *
     * @param modelId
     * @param current
     * @param size
     * @return
     */
    @GetMapping("/list")
    public ResponseData getAutoTargetsByDevice(
            @RequestParam(value = "modelId") Integer modelId,
            @RequestParam(value = "deviceId") Integer deviceId,
            @RequestParam(value = "current", required = false) Integer current,
            @RequestParam(value = "size", required = false) Integer size) {
        Page<TargetModelEntity> list = targetModelService.getList(modelId, deviceId, current, size);
        return success(list);
    }

    /**
     * 该设备最新的指标值(关联该设备模型的指标)
     *
     * @param modelId  模型id
     * @param deviceId 属于该设备模型的设备id
     */
    @GetMapping("/latest/target/value")
    public ResponseData getTargetValue(@RequestParam Integer modelId, @RequestParam Integer deviceId) {
        // 获取对应自动采集指标的最新值
        List<IndicatorEntityDTO> latestValues = new ArrayList<>();
        //获取设备的所有自动采集指标名
        List<TargetModelEntity> list = targetModelService.lambdaQuery()
                .eq(TargetModelEntity::getModelId, modelId)
                .list();
        if (!CollectionUtils.isEmpty(list)) {
            for (TargetModelEntity target : list) {
                IndicatorEntityDTO indicatorEntityDTO = commonService.getLatestTargetValue(deviceId, target.getTargetName());
                indicatorEntityDTO = Objects.nonNull(indicatorEntityDTO) ? indicatorEntityDTO : IndicatorEntityDTO.builder().build();
                indicatorEntityDTO.setDeviceId(deviceId);
                indicatorEntityDTO.setTargetName(target.getTargetName());
                indicatorEntityDTO.setTargetCname(target.getTargetCnname());
                indicatorEntityDTO.setUnit(target.getUnit());
                latestValues.add(indicatorEntityDTO);
            }
        }
        return success(latestValues);
    }

    /**
     * 查询某个指标的历史记录
     *
     * @param
     * @return
     */
    @GetMapping("/history")
    public ResponseData getHistory(@RequestParam(value = "targetName") String targetName,
                                   @RequestParam(value = "targetCname", required = false) String targetCname,
                                   @RequestParam(value = "deviceId") Integer deviceId,
                                   @RequestParam(value = "current", required = false) Integer current,
                                   @RequestParam(value = "size", required = false) Integer size,
                                   @RequestParam(value = "startDate", required = false) String startDate,
                                   @RequestParam(value = "endDate", required = false) String endDate,
                                   @RequestParam(value = "workOrderNumber", required = false) String workOrderNumber,
                                   @RequestParam(value = "materialName", required = false) String materialName) {
        Page<IndicatorEntityDTO> page = targetModelService.getHistoryList(deviceId, targetName, current, size, startDate, endDate, workOrderNumber, materialName);
        List<IndicatorEntityDTO> list = setTargetName(page.getRecords(), targetName, targetCname);
        page.setRecords(list);
        return success(page);
    }

    /**
     * 导出指标数据
     *
     * @param
     * @return
     */
    @GetMapping("/history/export")
    public void export(@RequestParam(value = "targetName") String targetName,
                       @RequestParam(value = "targetCname") String targetCname,
                       @RequestParam(value = "deviceId") Integer deviceId,
                       @RequestParam(value = "current") Integer current,
                       @RequestParam(value = "startDate", required = false) String startDate,
                       @RequestParam(value = "endDate", required = false) String endDate,
                       @RequestParam(value = "workOrderNumber", required = false) String workOrderNumber,
                       @RequestParam(value = "materialName", required = false) String materialName,
                       HttpServletResponse response) throws IOException {
        int size = Integer.MAX_VALUE;
        Page<IndicatorEntityDTO> page = targetModelService.getHistoryList(deviceId, targetName, current, size, startDate, endDate, workOrderNumber, materialName);
        List<IndicatorEntityDTO> list = setTargetName(page.getRecords(), targetName, targetCname);
        targetModelService.export(response, list);
    }

    /**
     * 模糊查询指标对应的物料名
     *
     * @param
     * @return
     */
    @GetMapping("/get/materialName")
    public ResponseData getMaterialName(@RequestParam(value = "targetName") String targetName,
                                        @RequestParam(value = "deviceId") Integer deviceId,
                                        @RequestParam(value = "startDate", required = false) String startDate,
                                        @RequestParam(value = "endDate", required = false) String endDate,
                                        @RequestParam(value = "materialName") String materialName) {
        IndicatorEntityDTO dto = indicatorService.getFieldNameAndTableName(targetName);
        String tableName = dto.getTableName();

        List<String> list = indicatorMapper.getBatch(startDate, endDate, tableName, deviceId);
        TreeSet<String> strings = new TreeSet<>();
        for (String batch : list) {
            WorkOrderEntity workOrderByNumber = workOrderService.getSimpleWorkOrderByNumber(batch);
            MaterialEntity materialEntity = materialService.getMaterialEntityByCode(workOrderByNumber.getMaterialCode());
            strings.add(materialEntity.getName());
        }
        List<String> collect = strings.stream().filter(i -> i.contains(materialName)).collect(Collectors.toList());
        return success(collect);
    }

    /**
     * 模糊查询指标对应的工单
     *
     * @param
     * @return
     */
    @GetMapping("/get/workOrderNumber")

    public ResponseData getWorkOrderNumber(@RequestParam(value = "targetName") String targetName,
                                           @RequestParam(value = "deviceId") Integer deviceId,
                                           @RequestParam(value = "startDate", required = false) String startDate,
                                           @RequestParam(value = "endDate", required = false) String endDate,
                                           @RequestParam(value = "workOrderNumber") String workOrderNumber) {
        IndicatorEntityDTO dto = indicatorService.getFieldNameAndTableName(targetName);
        String tableName = dto.getTableName();
        List<String> list = indicatorMapper.getBatch(startDate, endDate, tableName, deviceId);
        List<String> collect = list.stream().filter(batch -> batch.contains(workOrderNumber)).collect(Collectors.toList());
        return success(collect);
    }

    /**
     * 填充指标名
     *
     * @param
     * @return
     */
    private List<IndicatorEntityDTO> setTargetName(List<IndicatorEntityDTO> list, String targetName, String targetCname) {
        list.forEach(indicatorEntityDTO -> {
            indicatorEntityDTO.setTargetName(targetName);
            indicatorEntityDTO.setTargetCname(targetCname);
        });
        return list;
    }
}
