package com.yelink.dfscommon.api.dfs;


import com.yelink.dfscommon.dto.DeviceReqDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "dfs", path = "/api")
public interface AlarmInterface {

    /**
     * 通过告警ID查询告警
     *
     * @param alarmCodeId
     * @return
     */
    @GetMapping("/inner/alarm/getAlarmByCodeId")
    ResponseData getAlarmByCodeId(@RequestParam(value = "alarmCodeId") String alarmCodeId);

    @GetMapping("/inner/alarm/getAlarmById")
    ResponseData getAlarmById(@RequestParam(value = "alarmId") Integer alarmId);

    /**
     * 告警完成转工单之后处理的业务
     *
     * @param alarmId
     * @param dealName
     * @param responsiblePerson
     * @return
     */
    @GetMapping("/inner/alarm/maintain/")
    ResponseData afterTransformMaintain(@RequestParam(value = "alarmId") Integer alarmId,
                                        @RequestParam(value = "dealName") String dealName,
                                        @RequestParam(value = "responsiblePerson") String responsiblePerson);

    /**
     * 通过设备ID查询告警
     *
     * @param dto
     * @return
     */
    @RequestMapping("/inner/alarm/list")
    ResponseData getAlarmListByDeviceId(@RequestBody DeviceReqDTO dto);
}
