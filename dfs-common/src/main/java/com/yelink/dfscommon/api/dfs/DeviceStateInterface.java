package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.dfs.DeviceFaultDailyDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author shiqidi
 * 调用dfs设备状态接口
 */
@FeignClient(value = "dfs", path = "/api")
public interface DeviceStateInterface {


    /**
     * 更新设备状态的每日统计
     * @param dto 入参
     * @return
     */
    @PostMapping("/inner/device-state-daily/update")
    ResponseData setDeviceFaultDaily(@RequestBody DeviceFaultDailyDTO dto);
}
