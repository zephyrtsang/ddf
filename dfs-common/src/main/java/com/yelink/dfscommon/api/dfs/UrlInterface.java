package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author huangxiaocheng
 * @description: 直接用url调用的接口
 * @time 2021/7/9 16:18
 */
@FeignClient(value = "dfs", path = "/api")
public interface UrlInterface {
    /**
     * 修改指标参考配置
     *
     * @param o
     * @return
     */
    @PutMapping("/specialTarget/reference/edit")
    ResponseData editReference(@RequestBody Object o);

    /**
     * 获取批次列表
     *
     * @return
     */
    @RequestMapping("/specialTarget/batch/list")
    ResponseData getBatchList();

    /**
     * 获取灯检页面的批次列表
     *
     * @return
     */
    @RequestMapping("/specialTarget/batch/lamp/list")
    ResponseData getBatchLampList();

    /**
     * 获取灯检页面的批次列表
     *
     * @return
     */
    @RequestMapping("/specialTarget/batch/sterilization/list")
    ResponseData getBatchSterilizationList();

    /**
     * 根据model名字拿到id
     *
     * @param modelName
     * @return
     */
    @GetMapping("/models/get/id/{modelName}")
    ResponseData getIdByCode(@PathVariable(value = "modelName") String modelName);


    /**
     * 根据modelId拿到设备
     *
     * @param modelId
     * @return
     */
    @GetMapping("/devices/list/model/{modelId}")
    ResponseData getByModelId(@PathVariable(value = "modelId") Integer modelId);

    /**
     * 获取设备维修记录列表
     *
     * @param
     * @return
     */
    @GetMapping("/maintains/record/list")
    ResponseData getMaintainRecordList(@RequestParam(value = "current", required = false) Integer current,
                                       @RequestParam(value = "size", required = false) Integer size,
                                       @RequestParam(value = "deviceCode", required = false) String deviceCode,
                                       @RequestParam(value = "repairStartTime", required = false) String repairStartTime,
                                       @RequestParam(value = "repairEndTime", required = false) String repairEndTime,
                                       @RequestParam(value = "finishStartTime", required = false) String finishStartTime,
                                       @RequestParam(value = "finishEndTime", required = false) String finishEndTime,
                                       @RequestParam(value = "faultType", required = false) Integer faultType);

//    /**
//     * 新增设备维修记录
//     *
//     * @param
//     * @return
//     */
//    @PostMapping("/maintains/record/add")
//    ResponseData addMaintainRecord(@RequestBody JSONObject maintenanceRecordEntity);

//    /**
//     * 编辑设备维修记录
//     *
//     * @param
//     * @return
//     */
//    @PutMapping("/maintains/record/update")
//    ResponseData updateMaintainRecord(@RequestBody JSONObject maintenanceRecordEntity);
//
//    /**
//     * 删除设备维修记录
//     *
//     * @param
//     * @return
//     */
//    @DeleteMapping("/maintains/record/delete/{id}")
//    ResponseData removeMaintainRecord(@PathVariable(value = "id") Integer id);

    /**
     * 获取维修记录详情
     *
     * @param
     * @return
     */
    @GetMapping("/maintains/record/detail/{id}")
    ResponseData getMaintainRecordDetailById(@PathVariable(value = "id") Integer id);

    /**
     * 获取维修记录单类型
     *
     * @param
     * @return
     */
    @GetMapping("/maintains/record/type")
    ResponseData getMaintainRecordType();

    /**
     * 获取维修工单列表
     *
     * @param
     * @return
     */
    @GetMapping("/maintains/order/list")
    ResponseData getMaintainOrderList(@RequestParam(value = "current", required = false) Integer current,
                                      @RequestParam(value = "size", required = false) Integer size,
                                      @RequestParam(value = "deviceCode", required = false) String deviceCode,
                                      @RequestParam(value = "state", required = false) Integer state);

//    /**
//     * 新建维修工单
//     *
//     * @param
//     * @return
//     */
//    @PostMapping("/maintains/order/add")
//    ResponseData addMaintainOrder(@RequestBody JSONObject maintenanceOrderEntity);
//
//    /**
//     * 编辑维修工单
//     *
//     * @param
//     * @return
//     */
//    @PutMapping("/maintains/order/update")
//    ResponseData updateMaintainOrder(@RequestBody JSONObject maintenanceOrderEntity);

    /**
     * 删除设备维修工单
     *
     * @param
     * @return
     */
    @DeleteMapping("/maintains/order/delete/{id}")
    ResponseData removeMaintainOrder(@PathVariable(value = "id") Integer id);

    /**
     * 获取设备维修工单详情
     *
     * @param
     * @return
     */
    @GetMapping("/maintains/order/detail/{id}")
    ResponseData getMaintainOrderDetail(@PathVariable(value = "id") Integer id);

    /**
     * 获取维修类型
     *
     * @param
     * @return
     */
    @GetMapping("/maintains/order/state")
    ResponseData getMaintainOrderState();

}
