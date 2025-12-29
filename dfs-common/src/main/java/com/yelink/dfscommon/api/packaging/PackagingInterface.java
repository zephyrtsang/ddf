package com.yelink.dfscommon.api.packaging;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfscommon.dto.DateRangeReq;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 至美包装模块对外接口
 *
 * @author xiong
 * @Date 2022/1/6 16:18
 */


@FeignClient(value = "dfs-packaging", path = "/packaging")
public interface PackagingInterface {

    /**
     * 新增水墨领用记录
     *
     * @param object
     * @return
     */
    @PostMapping("/collection/record/save")
    ResponseData save(@RequestBody JSONObject object);


    /**
     * 工单投产时插入调机记录
     *
     * @param workOrderNumber 工单号
     * @param workOrderName   工单名
     * @param startTime       调机开始时间
     * @return
     */
    @PostMapping("/debug/machine/record/save")
    ResponseData debugMachineSave(@RequestParam String workOrderNumber,
                                  @RequestParam String workOrderName,
                                  @RequestParam String startTime);

    /**
     * 结束工单调机
     *
     * @param workOrderNumber
     * @param endTime
     * @return
     */
    @PostMapping("/debug/machine/record/end")
    ResponseData endDebug(@RequestParam String workOrderNumber,
                          @RequestParam String endTime);

    /**
     * 根据工单号获取对应的调机时长
     *
     * @param workOrderNumber
     * @return
     */
    @GetMapping("/record/time")
    ResponseData getRecordTime(@RequestParam String workOrderNumber);

    /**
     * 通过工单号获取调机记录列表
     *
     * @param orderNumbers
     * @return
     */
    @GetMapping("/debug/list/work")
    ResponseData getDebugListByWorkOrders(@RequestParam(value = "orderNumbers") String orderNumbers);

    /**
     * 查询指定时间段内的调机记录列表
     *
     * @param req req
     * @return
     */
    @RequestMapping("/debug/list/debugMachineRecord")
    ResponseData listDebugMachineRecord(@RequestBody DateRangeReq req);

    /**
     * 保存调机车速记录
     *
     * @param workOrderNumber
     * @param lindId
     * @param deviceId
     * @param speed
     * @return ResponseData
     */
    @PostMapping("/save/machineSpeedRecord")
    ResponseData saveMachineSpeedRecord(@RequestParam String workOrderNumber,
                                        @RequestParam(required = false) Integer lindId,
                                        @RequestParam(required = false) Integer deviceId,
                                        @RequestParam Double speed);

    /**
     * 查询全部的调机车速记录
     *
     * @return ResponseData
     */
    @GetMapping("/list/machineSpeedRecord")
    ResponseData listMachineSpeedRecord();

}
