package com.yelink.dfs.service.impl.energy.manage;

import com.yelink.dfs.entity.energy.manage.DeviceEnergyConsumptionConstantEntity;
import com.yelink.dfs.entity.energy.manage.DeviceShiftEnergyConsumptionEntity;
import com.yelink.dfs.entity.shift.ShiftCountEntity;
import com.yelink.dfs.entity.shift.ShiftEntity;
import com.yelink.dfs.mapper.energy.manage.DeviceEnergyConsumptionConstantMapper;
import com.yelink.dfs.service.energy.manage.DeviceEnergyConsumptionConstantService;
import com.yelink.dfs.service.energy.manage.DeviceShiftEnergyConsumptionService;
import com.yelink.dfs.service.shift.ShiftCountService;
import com.yelink.dfs.service.shift.ShiftService;
import com.yelink.dfscommon.dto.ShiftEnergyConsumptionDTO;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-08-26 21:44
 */
@Service
@AllArgsConstructor
public class DeviceEnergyConsumptionConstantServiceImpl extends BaseDeviceConsumptionConstantServiceImpl<DeviceEnergyConsumptionConstantMapper, DeviceEnergyConsumptionConstantEntity> implements DeviceEnergyConsumptionConstantService {

    private ShiftService shiftService;
    private DeviceShiftEnergyConsumptionService deviceShiftEnergyConsumptionService;
    private ShiftCountService shiftCountService;



    @Override
    public List<ShiftEnergyConsumptionDTO> getShiftConsumption(List<Long> dateList, List<Integer> deviceIdList) {
        ArrayList<Date> dateArrayList = new ArrayList<>();
        for (Long timestamp : dateList) {
            dateArrayList.add(new Date(timestamp));
        }

        List<ShiftEnergyConsumptionDTO> dto = new ArrayList<>();
        List<ShiftEntity> list = shiftService.list();
        //查询班次电耗按日期分组
        List<DeviceShiftEnergyConsumptionEntity> consumptionEntities = deviceShiftEnergyConsumptionService.lambdaQuery()
                .in(DeviceShiftEnergyConsumptionEntity::getRecordDate, dateArrayList)
                .in(!CollectionUtils.isEmpty(deviceIdList), DeviceShiftEnergyConsumptionEntity::getDeviceId, deviceIdList).list();

        LinkedHashMap<Long, List<DeviceShiftEnergyConsumptionEntity>> energyCollect = consumptionEntities.stream()
                .collect(Collectors.groupingBy(o -> o.getRecordDate().getTime(), LinkedHashMap::new, Collectors.toList()));

        //查询班次产量按日期分组
        List<ShiftCountEntity> shiftCountEntities = shiftCountService.lambdaQuery()
                .in(ShiftCountEntity::getRecordDate, dateArrayList).list();

        LinkedHashMap<Long, List<ShiftCountEntity>> countCollect = shiftCountEntities.stream()
                .collect(Collectors.groupingBy(o -> o.getRecordDate().getTime(), LinkedHashMap::new, Collectors.toList()));


        for (Long timestamp : dateList) {
            //获取当天能源记录
            List<DeviceShiftEnergyConsumptionEntity> dateConsumptionEntities = energyCollect.get(timestamp);
            if (CollectionUtils.isEmpty(dateConsumptionEntities)) {
                dateConsumptionEntities = new ArrayList<>();
            }

            //按班次分组
            LinkedHashMap<Integer, List<DeviceShiftEnergyConsumptionEntity>> groupByShiftEnergy = dateConsumptionEntities.stream()
                    .collect(Collectors.groupingBy(DeviceShiftEnergyConsumptionEntity::getShiftId, LinkedHashMap::new, Collectors.toList()));

            //获取当天产量记录
            List<ShiftCountEntity> dateShiftCountEntities = countCollect.get(timestamp);
            if (CollectionUtils.isEmpty(dateShiftCountEntities)) {
                dateShiftCountEntities = new ArrayList<>();

            }
            //按班次分组
            LinkedHashMap<Integer, List<ShiftCountEntity>> groupByShiftCount = dateShiftCountEntities.stream()
                    .collect(Collectors.groupingBy(ShiftCountEntity::getShiftId, LinkedHashMap::new, Collectors.toList()));

            for (ShiftEntity shift : list) {

                List<ShiftCountEntity> countEntities = groupByShiftCount.get(shift.getId());
                double meteringWeightNet = 0.0;
                if (!CollectionUtils.isEmpty(countEntities)) {
                    meteringWeightNet = countEntities.stream().filter(o -> o.getFinishCount() != null)
                            .mapToDouble(ShiftCountEntity::getFinishCount).sum();
                }

                List<DeviceShiftEnergyConsumptionEntity> entities = groupByShiftEnergy.get(shift.getId());
                double shiftConsumption = 0.0;
                if (!CollectionUtils.isEmpty(entities)) {
                    shiftConsumption = entities.stream().filter(o -> o.getConsumption() != null)
                            .mapToDouble(DeviceShiftEnergyConsumptionEntity::getConsumption).sum();
                }

                dto.add(
                        ShiftEnergyConsumptionDTO.builder().time(new Date(timestamp))
                                .electricityConsumption(shiftConsumption)
                                .shiftType(shift.getShiftType())
                                .shiftId(shift.getId())
                                .meteringWeightNet(meteringWeightNet)
                                .consumptionPerTon(meteringWeightNet == 0 ? 0 : shiftConsumption / (meteringWeightNet / 1000))
                                .build()
                );
            }
        }

        return dto;
    }
}
