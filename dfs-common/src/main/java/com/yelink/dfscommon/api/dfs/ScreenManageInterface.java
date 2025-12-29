package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.ScreenTagDeviceDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 大屏管理涉及dfs相关接口
 *
 * @author sunwu
 * @Date 2022/5/26 18:46
 */
@FeignClient(value = "dfs", path = "/api")
public interface ScreenManageInterface {

    /**
     * 设备详情组件, 大屏关联 tag与设备
     *
     * @param screenTagDeviceDTO
     * @return
     */
    @PostMapping("/inner/screenManage/addRelationScreenTagDevices")
    ResponseData addRelationScreenTagDevices(@RequestBody ScreenTagDeviceDTO screenTagDeviceDTO);

    /**
     * 设备详情组件, 删除大屏关联 tag与设备
     *
     * @param screenId
     * @return
     */
    @DeleteMapping("/inner/screenManage/deleteRelationScreenTagDevices")
    ResponseData deleteRelationScreenTagDevices(@RequestParam(value = "screenId") Integer screenId);

    /**
     * 设备详情组件, 查询大屏关联 tag与设备
     *
     * @param screenId
     * @return
     */
    @GetMapping("/inner/screenManage/selectRelationScreenTagDevices")
    ResponseData selectRelationScreenTagDevices(@RequestParam(value = "screenId") Integer screenId);

    /**
     * 查询设备列表
     *
     * @param current    current
     * @param size       size
     * @param deviceName 设备名称,用于模糊查找
     * @return ResponseData
     */
    @RequestMapping("/inner/screenManage/device/list")
    ResponseData deviceList(@RequestParam Integer current,
                            @RequestParam Integer size,
                            @RequestParam(required = false) String deviceName);

    /**
     * 查询设备指标
     *
     * @param modelId    gid
     * @param targetName 指标中文名称,模糊查找
     * @return ResponseData
     */
    @RequestMapping("/inner/screenManage/device/target/list")
    ResponseData deviceTargetList(@RequestParam Integer modelId,
                                  @RequestParam(required = false) String targetName);

    /**
     * 查询该设备对应指标信息
     *
     * @param deviceId    设备id
     * @param targetNames 指标名s
     * @return Map<String, Object> 指标名:指标值
     */
    @RequestMapping("/inner/screenManage/device/target")
    ResponseData deviceTarget(@RequestParam Integer deviceId,
                              @RequestBody List<String> targetNames);

}
