package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.DeviceDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/6/22
 */
@FeignClient(value = "dfs", path = "/api")
public interface DeviceAutoOeeInterface {

    /**
     * 计算设备oee
     *
     * @param deviceDTO
     * @param date
     */
    @RequestMapping("/inner/device/oee/calculate")
    void dealOee(@RequestBody DeviceDTO deviceDTO, @RequestParam("date") long date);
}
