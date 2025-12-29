package com.yelink.dfs.inner;

import com.alibaba.fastjson.JSON;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.service.target.DeviceAutoOeeService;
import com.yelink.dfscommon.api.dfs.DeviceAutoOeeInterface;
import com.yelink.dfscommon.dto.DeviceDTO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/6/22
 */
@AllArgsConstructor
@RestController
@Slf4j
public class InnerDeviceAutoOeeController extends BaseController implements DeviceAutoOeeInterface {

    private DeviceAutoOeeService deviceAutoOeeService;

    @Override
    public void dealOee(DeviceDTO deviceDTO, long date) {
        deviceAutoOeeService.dealOee(JSON.parseObject(JSON.toJSONString(deviceDTO), DeviceEntity.class), new Date(date));
    }
}
