package com.yelink.dfs.controller.target;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.oplog.constant.OperationType;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.dto.RecordManualCollectionDTO;
import com.yelink.dfs.entity.target.dto.TargetToAppDTO;
import com.yelink.dfs.entity.target.record.RecordManualCollectionEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.target.record.RecordManualCollectionService;
// import com.yelink.dfscommon.annotation.OperLog;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;


/**
 * 手动采集指标
 *
 * @author xiong
 * @Date 2021/5/21 16:42
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/manuals")
public class ManualAcquisitionController extends BaseController {
    private RecordManualCollectionService recordManualCollectionService;
    private DictService dictService;

    /**
     * 设备的手动采集指标列表
     *
     * @param deviceId
     * @param current
     * @param size
     * @return
     */
    @GetMapping("/list")
    public ResponseData targetList(@RequestParam(value = "deviceId") Integer deviceId,
                                   @RequestParam(value = "workOrderNumber", required = false) String workOrderNumber,
                                   @RequestParam(value = "current", required = false, defaultValue = "1") Integer current,
                                   @RequestParam(value = "size", required = false, defaultValue = "100") Integer size) {
        Page<RecordManualCollectionEntity> list = recordManualCollectionService.getList(deviceId, workOrderNumber, current, size);
        return success(list);
    }

    /**
     * 设备的指标列表
     *
     * @param deviceId
     * @param current
     * @param size
     * @return
     */
    @GetMapping("/all/target/list")
    public ResponseData getAllTargetList(@RequestParam(value = "deviceId") Integer deviceId,
                                         @RequestParam(value = "current", required = false) Integer current,
                                         @RequestParam(value = "size", required = false) Integer size) {
        TargetToAppDTO targetToAppDTO = recordManualCollectionService.getAllTargetList(deviceId, current, size);
        return success(targetToAppDTO);
    }


    /**
     * 新增某个设备的指标记录
     *
     * @param entity
     * @param bindingResult
     * @return
     */
    @PostMapping("/insert")
    // @OperLog(module = "设备管理", type = OperationType.ADD, desc = "新增了批次为#{batch}，时间为#{reportTime}的手动采集指标记录")
    @OpLog(module = "设备管理",
            opType = OperationType.ADD,
            objectType = "手动采集指标记录",
            detail = "新增了批次为#{batch}，时间为#{reportTime}的手动采集指标记录",
            serviceClass = RecordManualCollectionService.class,
            idField = "#result.id"
    )
    public ResponseData targetInsert(@RequestBody @Validated({RecordManualCollectionEntity.Insert.class}) RecordManualCollectionEntity entity,
                                     BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        String username = getUsername();
        entity.setCreateBy(username);
        //插入操作人
        entity.setOperator(username);
        entity.setCreateTime(new Date());
        RecordManualCollectionEntity result = recordManualCollectionService.addTarget(entity);
        return success(result);
    }

    /**
     * 修改某个设备的指标记录
     *
     * @param entity
     * @param bindingResult
     * @return
     */
    @PutMapping("/update")
    // @OperLog(module = "设备管理", type = OperationType.UPDATE, desc = "修改了批次为#{batch}，时间为#{reportTime}的手动采集指标记录")
    @OpLog(module = "设备管理",
            opType = OperationType.UPDATE,
            objectType = "手动采集指标记录",
            detail = "修改了批次为#{batch}，时间为#{reportTime}的手动采集指标记录",
            serviceClass = RecordManualCollectionService.class,
            idField = "#entity.id"
    )
    public ResponseData targetUpdate(@RequestBody @Validated({RecordManualCollectionEntity.Update.class})
                                             RecordManualCollectionEntity entity, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        String username = getUsername();
        entity.setUpdateBy(username);
        entity.setUpadteTime(new Date());
        RecordManualCollectionEntity result = recordManualCollectionService.editById(entity);
        return success(result);
    }

    /**
     * 获取某个设备的指标详情信息
     *
     * @param id
     * @return
     */
    @GetMapping("/detail/{id}")
    public ResponseData targetDetail(@PathVariable Integer id) {
        RecordManualCollectionEntity entity = recordManualCollectionService.getTargetDetail(id);
        return success(entity);
    }

    /**
     * 获取所有的手动采集指标名
     *
     * @param modelId
     * @return
     */
    @GetMapping("/all/target/name")
    public ResponseData getTargetName(@RequestParam(value = "modelId") Integer modelId) {
        List<RecordManualCollectionDTO> list = dictService.getTargetName(modelId);
        return success(list);
    }

    /**
     * 获取某个时间得设备的所有批次
     *
     * @param deviceId
     * @param batchTime
     * @return
     */
    @GetMapping("/equipment/batch")
    public ResponseData getBatch(@RequestParam(value = "deviceId") Integer deviceId,
                                 @RequestParam(value = "batchTime", required = false) String batchTime) {
        List<WorkOrderEntity> list = recordManualCollectionService.getBatchList(deviceId, batchTime);
        return success(list);
    }

    /**
     * 获取设备所有发放、投入、挂起、完成的批次
     *
     * @param deviceId
     * @return
     */
    @GetMapping("/device/order/{deviceId}")
    public ResponseData getDeviceOrder(@PathVariable Integer deviceId) {
        List<WorkOrderEntity> list = recordManualCollectionService.getDeviceOrder(deviceId);
        return success(list);
    }

    /**
     * 获取设备得所有批次信息（提供给模糊查询使用）
     *
     * @param deviceId
     * @return
     */
    @GetMapping("batch/list")
    public ResponseData getWorkOrderList(@RequestParam(value = "deviceId") Integer deviceId) {
        List<WorkOrderEntity> list = recordManualCollectionService.getWorkOrderList(deviceId);
        return success(list);
    }

    /**
     * 通过时间和批次查询到所添加的手动采集指标的记录
     *
     * @param deviceId
     * @param batchTime
     * @return
     */
    @GetMapping("/record")
    public ResponseData getRecord(@RequestParam(value = "batch") String batch,
                                  @RequestParam(value = "deviceId") Integer deviceId,
                                  @RequestParam(value = "batchTime") String batchTime) {
        RecordManualCollectionEntity entity = recordManualCollectionService.getRecord(batch, deviceId, batchTime);
        return success(entity);
    }

}
