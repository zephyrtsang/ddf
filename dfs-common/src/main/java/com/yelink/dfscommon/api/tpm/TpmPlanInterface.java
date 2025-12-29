package com.yelink.dfscommon.api.tpm;

import com.yelink.dfscommon.annotation.ExceptionCatch;
import com.yelink.dfscommon.dto.tpm.DeviceDetectionPlanDTO;
import com.yelink.dfscommon.dto.tpm.DeviceDetectionTaskDTO;
import com.yelink.dfscommon.dto.tpm.DeviceInspectPlanDTO;
import com.yelink.dfscommon.dto.tpm.DeviceInspectTaskDTO;
import com.yelink.dfscommon.dto.tpm.DeviceMaintainPlanDTO;
import com.yelink.dfscommon.dto.tpm.DeviceMaintainTaskDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @author lzc
 */
@FeignClient(value = "tpm", path = "/maintain")
public interface TpmPlanInterface {

    /**
     * 查询点检计划列表
     * @param deviceDetectionPlanDTO
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/v1/open/device/detection/plan/list")
    ResponseData getDeviceDetectionPlanList(@RequestBody DeviceDetectionPlanDTO deviceDetectionPlanDTO);

    /**
     * 查询点检任务列表
     * @param deviceDetectionTaskDTO
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/v1/open/device/detection/task/list")
    ResponseData getDeviceDetectionTaskList(@RequestBody DeviceDetectionTaskDTO deviceDetectionTaskDTO);

    /**
     * 查询巡检计划列表
     * @param deviceInspectPlanDTO
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/v1/open/device/inspect/plan/list")
    ResponseData getDeviceInspectPlanList(@RequestBody DeviceInspectPlanDTO deviceInspectPlanDTO);

    /**
     * 查询巡检任务列表
     * @param deviceInspectTaskDTO
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/v1/open/device/inspect/task/list")
    ResponseData getDeviceInspectTaskList(@RequestBody DeviceInspectTaskDTO deviceInspectTaskDTO);

    /**
     * 查询保养计划列表
     * @param deviceMaintainPlanDTO
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/v1/open/device/maintain/plan/list")
    ResponseData getDeviceMaintainPlanList(@RequestBody DeviceMaintainPlanDTO deviceMaintainPlanDTO);

    /**
     * 查询保养任务列表
     * @param deviceMaintainTaskDTO
     * @return
     */
    @ExceptionCatch
    @RequestMapping("/v1/open/device/maintain/task/list")
    ResponseData getDeviceMaintainTaskList(@RequestBody DeviceMaintainTaskDTO deviceMaintainTaskDTO);

}
