package com.yelink.dfs.inner;

import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.constant.target.TargetConst;
import com.yelink.dfs.constant.target.TargetLimitTypeEnum;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.shift.ShiftDTO;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.impl.target.device.BaseConsumptionConstantImpl;
import com.yelink.dfs.service.impl.target.device.EnergyConsumptionConstantImpl;
import com.yelink.dfs.service.impl.target.device.GasConsumptionConstantImpl;
import com.yelink.dfs.service.impl.target.limit.ProductOrderTargetLimitHandler;
import com.yelink.dfs.service.shift.ShiftService;
import com.yelink.dfscommon.api.dfs.TargetInterface;
import com.yelink.dfscommon.entity.dfs.target.ConsumptionEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.DateUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

/**
 * @author shiqidi
 */
@Slf4j
@RestController
public class InnerTargetController implements TargetInterface {

    @Resource
    private ProductOrderTargetLimitHandler productOrderTargetLimitHandler;
    @Resource
    private DeviceService deviceService;
    @Resource(name = MethodConst.DAILY_ENERGY_CONSUMPTION_CONSTANT_AUTO_COLLECT)
    private EnergyConsumptionConstantImpl energyConsumption;

    @Resource(name = MethodConst.DAILY_GAS_CONSUMPTION_CONSTANT_AUTO_COLLECT)
    private GasConsumptionConstantImpl gasConsumption;
    @Resource
    private ShiftService shiftService;
    @Resource
    private DictService dictService;

    @Override
    public ResponseData forbidProductOrders(List<String> orderNumbers) {
        return ResponseData.success(productOrderTargetLimitHandler.forbidUniCodes(orderNumbers, TargetLimitTypeEnum.PRODUCT_ORDER));
    }

    @Override
    public ResponseData fakerTargetConsumption(ConsumptionEntity consumption) {
        List<DeviceEntity> devices = deviceService.listByIds(consumption.getDeviceIds());
        // 构造指标所需要的数据
        Date targetTime = consumption.getNestTime();
        ShiftDTO shiftDTO = shiftService.getShitByTime(targetTime);
        Date recordDate = dictService.getRecordDate(targetTime);

        BaseConsumptionConstantImpl.CalIncrement calIncrement = BaseConsumptionConstantImpl.CalIncrement.builder()
                .currentVal(consumption.getNestValue())
                .increment(consumption.getNestValue() - consumption.getPreValue())
                .latestTargetValue(IndicatorEntityDTO.builder()
                        .dataVal(consumption.getNestValue().toString())
                        .time(DateUtil.dateTimeStr(consumption.getNestTime()))
                        .build()
                )
                .penultimateTargetValue(IndicatorEntityDTO.builder()
                        .dataVal(consumption.getPreValue().toString())
                        .time(DateUtil.dateTimeStr(consumption.getPreTime()))
                        .build()
                )
                .build();
        // 插入数据
        for (DeviceEntity device : devices) {
            switch (consumption.getTargetName()) {
                case TargetConst.DAILY_ENERGY_CONSUMPTION:
                    energyConsumption.dealTarget(device, shiftDTO, targetTime, recordDate, calIncrement);
                    break;
                case TargetConst.DAILY_GAS_CONSUMPTION:
                    gasConsumption.dealTarget(device, shiftDTO, targetTime, recordDate, calIncrement);
                    break;
                default:
            }
        }
        return ResponseData.success();
    }
}
