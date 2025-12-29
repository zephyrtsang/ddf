package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author sunwu
 * @Date 2022/12/23 16:27
 */
@FeignClient(value = "dfs", path = "/api")
public interface RecordDeviceDayCountInterface {

    /**
     * 获取设备当日的产量
     * @param deviceId
     * @return
     */
    @GetMapping("/inner/device/day/count")
    ResponseData getCompletedByDate(@RequestParam Integer deviceId);
}
