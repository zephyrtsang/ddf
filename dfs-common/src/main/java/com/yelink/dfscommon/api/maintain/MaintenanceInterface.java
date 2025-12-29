package com.yelink.dfscommon.api.maintain;

import com.yelink.dfscommon.dto.DeviceReqDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * @author xiong
 * @description: 维修工单接口
 * @time 2021/7/9 11:35
 */
@FeignClient(value = "tpm", path = "/maintain")
public interface MaintenanceInterface {

    /**
     * 获取设备故障维修记录
     *
     * @param deviceCodes
     * @param start
     * @param end
     * @return
     */
    @RequestMapping("/inner/maintenance/record")
    ResponseData getMaintenanceRecord(@RequestParam(value = "deviceCodes") String deviceCodes,
                                      @RequestParam(value = "start") String start,
                                      @RequestParam(value = "end") String end);

    /**
     * 通过告警获取维修工单
     *
     * @param alarmIds
     * @return
     */
    @RequestMapping(value = "/inner/maintenance/order/alarm", method = RequestMethod.POST)
    ResponseData getMaintenanceOrdersByAlarmIds(@RequestParam String alarmIds);

    /**
     * 通过设备ID获取本次维保到期时间
     *
     * @param dto
     * @return
     */
    @RequestMapping(value = "/inner/maintenance/time")
    ResponseData getMaintenanceTime(@RequestBody DeviceReqDTO dto);


}
