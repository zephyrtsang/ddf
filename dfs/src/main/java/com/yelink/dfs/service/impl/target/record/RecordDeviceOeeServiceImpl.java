package com.yelink.dfs.service.impl.target.record;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceOeeEntity;
import com.yelink.dfs.open.v1.device.dto.DeviceOeeChartDTO;
import com.yelink.dfs.open.v1.device.dto.DeviceOeeDTO;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.target.metrics.MetricsDeviceOeeService;
import com.yelink.dfs.service.target.record.RecordDeviceOeeService;
import com.yelink.dfs.utils.OeeUtil;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author yejiarun
 * @Date 2021-06-03 20:08
 */
@Service
@AllArgsConstructor
public class RecordDeviceOeeServiceImpl implements RecordDeviceOeeService {

    private MetricsDeviceOeeService metricsDeviceOeeService;
    private DictService dictService;
    private DeviceService deviceService;

    @Override
    public Page<MetricsDeviceOeeEntity> oeeList(DeviceOeeChartDTO dto) {
        Page<MetricsDeviceOeeEntity> page = dto.buildPage();
        DeviceEntity device = deviceService.getById(dto.getDeviceId());
        if(device != null) {
            metricsDeviceOeeService.page(page, Wrappers.lambdaQuery(MetricsDeviceOeeEntity.class)
                    .eq(MetricsDeviceOeeEntity::getDeviceId, dto.getDeviceId())
                    .ge(dto.getStart() != null, MetricsDeviceOeeEntity::getRecordDate, dto.getStart())
                    .le(dto.getEnd() != null, MetricsDeviceOeeEntity::getRecordDate, dto.getEnd())
                    .orderByAsc(MetricsDeviceOeeEntity::getRecordDate)
            );
            page.getRecords().forEach(e -> e.setDeviceName(device.getDeviceName()));
        }
        return page;
    }

    @Override
    public Map<String, MetricsDeviceOeeEntity> getOeeChart(DeviceOeeChartDTO dto) {
        List<MetricsDeviceOeeEntity> list = metricsDeviceOeeService.lambdaQuery()
                .eq(MetricsDeviceOeeEntity::getDeviceId, dto.getDeviceId())
                .ge(dto.getStart() != null, MetricsDeviceOeeEntity::getRecordDate, dto.getStart())
                .le(dto.getEnd() != null, MetricsDeviceOeeEntity::getRecordDate, dto.getEnd())
                .orderByAsc(MetricsDeviceOeeEntity::getRecordDate)
                .list();

        LinkedHashMap<String, List<MetricsDeviceOeeEntity>> listMap = new LinkedHashMap<>();
        Map<String, MetricsDeviceOeeEntity> linkedHashMap = new LinkedHashMap<>();
        // 默认按天
        String dateType = StringUtils.isBlank(dto.getDateType())? Constant.DATE_TYPE_DAY : dto.getDateType();
        //按天查看
        if (Constant.DATE_TYPE_DAY.equals(dateType)) {
            SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT);
            linkedHashMap = list.stream().collect(Collectors.toMap(o -> format.format(o.getRecordDate()), o -> o, (o1, o2) -> o2, LinkedHashMap::new));
            return linkedHashMap;
        }
        //按周查看
        if (Constant.DATE_TYPE_WEEK.equals(dateType)) {
            Calendar calendar = Calendar.getInstance();
            listMap = list.stream().collect(Collectors.groupingBy(entity -> {
                calendar.setTime(entity.getRecordDate());
                return "第" + calendar.get(Calendar.WEEK_OF_YEAR) + "周";
            }, LinkedHashMap::new, Collectors.toList()));
        }
        //按月查看
        if (Constant.DATE_TYPE_MONTH.equals(dateType)) {
            listMap = list.stream().collect(Collectors.groupingBy(entity -> (entity.getRecordDate().getMonth() + 1) + "月份",
                    LinkedHashMap::new, Collectors.toList()));
        }
        for (Map.Entry<String, List<MetricsDeviceOeeEntity>> entry : listMap.entrySet()) {
            String key = entry.getKey();
            List<MetricsDeviceOeeEntity> entities = entry.getValue();
            double theoreticalSpeed = entities.stream().filter(o -> o.getTheoreticalSpeed() != null).mapToDouble(MetricsDeviceOeeEntity::getTheoreticalSpeed).min().orElse(0.0);
            double amount = entities.stream().filter(o -> o.getAmount() != null).mapToDouble(MetricsDeviceOeeEntity::getAmount).sum();
            double unqualified = entities.stream().filter(o -> o.getUnqualified() != null).mapToDouble(MetricsDeviceOeeEntity::getUnqualified).sum();
            double loadTime = entities.stream().filter(o -> o.getLoadTime() != null).mapToDouble(MetricsDeviceOeeEntity::getLoadTime).sum();
            double runTime = entities.stream().filter(o -> o.getRunTime() != null).mapToDouble(MetricsDeviceOeeEntity::getRunTime).sum();

            MetricsDeviceOeeEntity build = MetricsDeviceOeeEntity.builder()
                    .theoreticalSpeed(theoreticalSpeed)
                    .amount(amount)
                    .unqualified(unqualified)
                    .loadTime(loadTime)
                    .runTime(runTime)
                    .build();
            // 良品率(质量=良品数/总产量)
            double yield = 0d;
            double totalAmount = amount+ unqualified;
            if (totalAmount != 0) {
                yield = OeeUtil.calculateYield(totalAmount, unqualified);
                build.setYield(yield);
            }
            // 可用性(时间开动率)=开动时间/负荷时间
            double timeEfficiency = 0d;
            if (loadTime != 0) {
                timeEfficiency = OeeUtil.calculateTimeEfficiency(runTime, loadTime);
                build.setTimeEfficiency(timeEfficiency);
            }
            // 性能开动率 = 总产量/（理论生产速度*开动时间)
            double performance = 0d;
            if (theoreticalSpeed != 0 && runTime != 0) {
                performance = OeeUtil.calculatePerformance(totalAmount, theoreticalSpeed, runTime);
                build.setPerformance(performance);
            }
            // OEE = 良品率*可用性*性能开动率
            double oee = OeeUtil.calculateOee(performance, timeEfficiency, yield);
            build.setOee(oee);
            linkedHashMap.put(key, build);
        }
        return linkedHashMap;

    }

    @Override
    public MetricsDeviceOeeEntity getOneByDate(Integer deviceId, Date date) {
        LambdaQueryWrapper<MetricsDeviceOeeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MetricsDeviceOeeEntity::getDeviceId, deviceId)
                .eq(MetricsDeviceOeeEntity::getRecordDate, date);
        return metricsDeviceOeeService.getOne(wrapper);
    }

    @Override
    public List<MetricsDeviceOeeEntity> deviceOee(DeviceOeeDTO deviceOeeDTO) {
        Date date = deviceOeeDTO.getDate();
        if (date == null) {
            date = dictService.getRecordDate(new Date());
        }

        LambdaQueryWrapper<MetricsDeviceOeeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MetricsDeviceOeeEntity::getRecordDate, date);

        String deviceCodes = deviceOeeDTO.getDeviceCodes();
        if (StringUtils.isNotBlank(deviceCodes)) {
            List<DeviceEntity> deviceEntities = deviceService.getByDeviceCodes(deviceCodes);
            List<Integer> collect = deviceEntities.stream().map(DeviceEntity::getDeviceId).collect(Collectors.toList());
            wrapper.in(MetricsDeviceOeeEntity::getDeviceId, collect);
        }

        return metricsDeviceOeeService.list(wrapper);
    }

    @Override
    public List<MetricsDeviceOeeEntity> getListByDate(List<Integer> deviceIds, Date date, String selectColumns) {
        QueryWrapper<MetricsDeviceOeeEntity> qw = new QueryWrapper<>();
        if (StringUtils.isNotBlank(selectColumns)) {
            qw.select(selectColumns);
        }
        qw.lambda().in(MetricsDeviceOeeEntity::getDeviceId, deviceIds).eq(MetricsDeviceOeeEntity::getRecordDate, date);
        return metricsDeviceOeeService.list(qw);
    }
}
