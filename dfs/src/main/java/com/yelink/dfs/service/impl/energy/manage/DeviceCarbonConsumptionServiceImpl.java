package com.yelink.dfs.service.impl.energy.manage;

import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.energy.manage.BaseDeviceConsumptionEntity;
import com.yelink.dfs.entity.energy.manage.DeviceCarbonConsumptionEntity;
import com.yelink.dfs.entity.target.dto.BatchAndTargetValDTO;
import com.yelink.dfs.mapper.energy.manage.DeviceCarbonConsumptionMapper;
import com.yelink.dfs.service.energy.manage.DeviceCarbonConsumptionService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.utils.DateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author idea
 */
@Service
public class DeviceCarbonConsumptionServiceImpl extends BaseDeviceConsumptionServiceImpl<DeviceCarbonConsumptionMapper, DeviceCarbonConsumptionEntity> implements DeviceCarbonConsumptionService {

    @Override
    public BatchAndTargetValDTO carbonDayList(String deviceIds, String startDate, String endDate) {
        Date start = DateUtil.parseDateTime(startDate);
        Date end = DateUtil.parseDateTime(endDate);
        List<Date> betweenDate = DateUtil.getBetweenDate(start, end);
        List<DeviceCarbonConsumptionEntity> list = lambdaQuery()
                .between(DeviceCarbonConsumptionEntity::getRecordDate, start, end)
                .in(StringUtils.isNotBlank(deviceIds), DeviceCarbonConsumptionEntity::getDeviceId, StringUtils.isNotBlank(deviceIds) ? deviceIds.split(Constants.SEP) : null)
                .orderByDesc(DeviceCarbonConsumptionEntity::getRecordDate)
                .list();

        Map<String, DeviceCarbonConsumptionEntity> dateStrMap = list.stream()
                // 出现相同取最新的
                .collect(Collectors.toMap(BaseDeviceConsumptionEntity::getRecordDateStr, Function.identity(), (v1, v2) -> v1));
        List<IndicatorEntityDTO> targetList = betweenDate.stream().map(date -> {
            String dateStr = DateUtil.dateStr(date);
            IndicatorEntityDTO r = new IndicatorEntityDTO();
            r.setTime(dateStr);
            //
            DeviceCarbonConsumptionEntity e = dateStrMap.get(dateStr);
            if (e != null) {
                r.setDeviceId(e.getDeviceId());
                r.setDataVal(Optional.ofNullable(e.getConsumption()).map(Objects::toString).orElse(null));
            }
            return r;
        }).collect(Collectors.toList());
        return BatchAndTargetValDTO.builder().targetList(targetList).build();
    }
}
