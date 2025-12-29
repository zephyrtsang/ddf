package com.yelink.dfs.controller.target;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.target.dto.LinkageToYangzjDTO;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author xiong
 * @Date 2021/7/6 17:38
 * 联动产线
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/linkages")
public class LinkageProductionLineController extends BaseController {
    private DeviceService deviceService;

    /**
     * 产线联动（同一类设备下得指标数据对比）
     *
     * @return
     */
    @GetMapping("/linkage/line")
    public ResponseData getLinkageList(@RequestParam(value = "device") Integer device) {
        LinkageToYangzjDTO dto = deviceService.getLinkageList(device);
        return ResponseData.success(dto);
    }


}
