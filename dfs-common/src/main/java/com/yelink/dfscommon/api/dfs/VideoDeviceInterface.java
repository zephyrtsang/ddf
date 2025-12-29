package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 视频设备相关接口 YelinkVideoController
 *
 * @author sunwu
 * @Date 2022/5/25 11:34
 */
@FeignClient(value = "dfs", path = "/api")
public interface VideoDeviceInterface {

    /**
     * 查询所有摄像头信息
     *
     * @return ResponseData
     */
    @GetMapping("/videos/all")
    ResponseData all();

    /**
     * 分页查询摄像头信息
     *
     * @param current 页码
     * @param size    条数
     * @return ResponseData
     */
    @GetMapping("/videos/list")
    ResponseData list(@RequestParam(value = "currentPage", required = false, defaultValue = "1") Integer current,
                      @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer size);

    /**
     * 视频回放
     *
     * @param netIden    网络标识
     * @param startTime  yyyy-MM-dd HH:mm:ss
     * @param endTime    yyyy-MM-dd HH:mm:ss
     * @param deviceCode 设备id
     * @return ResponseData
     */
    @GetMapping("/videos/back/play")
    ResponseData getVideoPlayback(@RequestHeader(value = "Request-Network-Source", required = false) String netIden,
                                  @RequestParam(value = "startTime") String startTime,
                                  @RequestParam(value = "endTime") String endTime,
                                  @RequestParam(value = "deviceCode") String deviceCode);

    /**
     * 直播
     *
     * @param netIden    网络标识
     * @param deviceCode 设备id
     * @return ResponseData
     */
    @GetMapping("/videos/live/play")
    ResponseData getVideoPlayback(@RequestHeader(value = "Request-Network-Source", required = false) String netIden,
                                  @RequestParam(value = "deviceCode") String deviceCode);

}
