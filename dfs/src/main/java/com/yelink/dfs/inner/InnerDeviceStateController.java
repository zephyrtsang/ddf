package com.yelink.dfs.inner;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.target.metrics.dto.DeviceStateFaultDailyDTO;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.target.metrics.MetricsDeviceStateDailyService;
import com.yelink.dfscommon.api.dfs.DeviceStateInterface;
import com.yelink.dfscommon.dto.dfs.DeviceFaultDailyDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;


/**
 * @author idea
 */
@RestController
@Slf4j
public class InnerDeviceStateController extends BaseController implements DeviceStateInterface {
    @Resource
    private MetricsDeviceStateDailyService metricsDeviceStateDailyService;
    @Resource
    private DeviceService deviceService;
    @Resource
    private DictService dictService;

    @Override
    public ResponseData setDeviceFaultDaily(DeviceFaultDailyDTO dto) {
        if(dto.getDeviceCode() != null && dto.getUpdateTime() != null) {
            DeviceEntity device = deviceService.getByDeviceCode(dto.getDeviceCode());
            if(device != null ) {
                metricsDeviceStateDailyService.saveOrUpdateDailyFault(
                        DeviceStateFaultDailyDTO.builder()
                                .deviceId(device.getDeviceId())
                                .deltaFault(dto.getDeltaFault())
                                .recordDate(dictService.getRecordDate(dto.getUpdateTime()))
                                .build()
                );
            }
        }
        return ResponseData.success();
    }
}
