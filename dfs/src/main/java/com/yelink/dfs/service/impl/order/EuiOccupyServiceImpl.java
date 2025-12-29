package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.order.OrderTypeEnum;
import com.yelink.dfs.entity.model.FacSensorEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.EuiOccupyEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.record.ReportDayCountEntity;
import com.yelink.dfs.mapper.order.EuiOccupyMapper;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.order.EuiOccupyService;
import com.yelink.dfs.service.order.RecordWorkOrderDayCountService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.CountService;
import com.yelink.dfs.service.target.record.ReportDayCountService;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service
 *
 * @author zhuang
 * @Date 2022-01-07 11:20
 */
@Slf4j
@Service
@AllArgsConstructor
public class EuiOccupyServiceImpl extends ServiceImpl<EuiOccupyMapper, EuiOccupyEntity> implements EuiOccupyService {

    private CommonService commonService;
    private ProductionLineService productionLineService;
    private DictService dictService;
    private WorkOrderService workOrderService;
    private CountService countService;
    private ReportDayCountService reportDayCountService;
    private RecordWorkOrderDayCountService recordWorkOrderDayCountService;


    @Override
    public void insertEuiOccupy(WorkOrderEntity entity, Date now) {
        //查出计数工位
        List<FacilitiesEntity> countFacilities = commonService.getLastFacilities(productionLineService.getById(entity.getLineId()));
        for (FacilitiesEntity lastFacility : countFacilities) {
            //查出计数设备
            FacSensorEntity counterFacSensor = commonService.getCounterFacSensor(lastFacility.getFid(), Constant.REPORT_LINE);
            if (counterFacSensor == null) {
                continue;
            }
            this.save(
                    EuiOccupyEntity.builder()
                            .eui(counterFacSensor.getEui())
                            .startTime(now)
                            .lineId(entity.getLineId())
                            .lineCode(entity.getLineCode())
                            .lineName(entity.getLineName())
                            .number(entity.getWorkOrderNumber())
                            .type(OrderTypeEnum.WORK_ORDER.getType())
                            .build()
            );
        }
    }

    /**
     * 填充结束时间
     *
     * @param entity
     * @param now
     */
    @Override
    public void updateEuiOccupy(WorkOrderEntity entity, Date now) {
        //查出计数工位
        List<FacilitiesEntity> countFacilities = commonService.getLastFacilities(productionLineService.getById(entity.getLineId()));
        for (FacilitiesEntity lastFacility : countFacilities) {
            //查出计数设备
            FacSensorEntity counterFacSensor = commonService.getCounterFacSensor(lastFacility.getFid(), Constant.REPORT_LINE);
            if (counterFacSensor == null) {
                continue;
            }
            LambdaQueryWrapper<EuiOccupyEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(EuiOccupyEntity::getNumber, entity.getWorkOrderNumber())
                    .eq(EuiOccupyEntity::getEui, counterFacSensor.getEui())
                    .isNull(EuiOccupyEntity::getEndTime)
                    .orderByDesc(EuiOccupyEntity::getId)
                    .last("limit 1");
            EuiOccupyEntity one = this.getOne(queryWrapper);

            if (one != null) {
                LambdaUpdateWrapper<EuiOccupyEntity> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.set(EuiOccupyEntity::getEndTime, now)
                        .eq(EuiOccupyEntity::getId, one.getId());
                this.update(updateWrapper);
            }
        }



    }


    /**
     * 开工时更新开工时间
     *
     * @param
     */
    @Override
    public void updateInvestTimeWhenReport(WorkOrderEntity workOrderEntity) {
        Date now = new Date();

        List<FacilitiesEntity> countFacilities = commonService.getLastFacilities(productionLineService.getById(workOrderEntity.getLineId()));
        //旧投产时间为点击投产的时间
        Date oldInvestTime = workOrderEntity.getOldInvestTime();

        Date newInvestTime = workOrderEntity.getActualStartDate();
        Date afterChangeInvestTime = newInvestTime;

        List<String> euiList = new ArrayList<>();
        List<EuiOccupyEntity> toBeUpdateEuiOccupy = new ArrayList<>();

        //计算出能提前的时间
        afterChangeInvestTime = advanceTime(workOrderEntity, newInvestTime, countFacilities, afterChangeInvestTime, euiList, toBeUpdateEuiOccupy);
        //每天数量
        LinkedHashMap<Date, Double> dateDoubleMap = new LinkedHashMap<>(16);
        List<Date> dateList = new ArrayList<>();
        if (afterChangeInvestTime != null) {

            dateList.add(afterChangeInvestTime);
            Date dateToAdd = dictService.getDayOutputBeginTime(DateUtil.addDate(afterChangeInvestTime, 1));
            while (dateToAdd.before(oldInvestTime)) {
                dateList.add(dateToAdd);
                dateToAdd = DateUtil.addDate(dateToAdd, 1);
            }
            dateList.add(oldInvestTime);
            Double total = 0.0;
            for (String eui : euiList) {
                for (int i = 0; i < dateList.size() - 1; i++) {
                    Date recordDate = dictService.getRecordDate(dateList.get(i));
                    Double count = countService.getCount(eui, null, dateList.get(i), dateList.get(i + 1));
                    //乘系数
                    count = count * (workOrderEntity.getCoefficient() == null ? 1 : workOrderEntity.getCoefficient());
                    total += count;
                    if (dateDoubleMap.containsKey(recordDate)) {
                        count += dateDoubleMap.get(recordDate);
                    }
                    dateDoubleMap.put(recordDate, count);
                }
            }
            //更新EuiOccupyEntity
            for (EuiOccupyEntity euiOccupyEntity : toBeUpdateEuiOccupy) {
                euiOccupyEntity.setStartTime(afterChangeInvestTime);
                this.updateById(euiOccupyEntity);
            }

            //1、生成自动报工记录
            ReportLineService reportLineService = SpringUtil.getBean(ReportLineService.class);
            reportLineService.saveOrUpdateReportLine(workOrderEntity, total, dictService.getRecordDate(now), now);
            //2、更新工单完成数
            Double progress = total / getQuantity(workOrderEntity);
            workOrderService.updateById(
                    WorkOrderEntity.builder().workOrderId(workOrderEntity.getWorkOrderId())
                            .finishCount(total).progress(progress).updateDate(now).build()
            );

            for (Map.Entry<Date, Double> entry : dateDoubleMap.entrySet()) {
                //3、更新工单每日完成数
                recordWorkOrderDayCountService.saveOrUpdateWorkOrderDayCount(workOrderEntity, entry.getValue(), null, entry.getKey());
                //4、插入每日报工数
                reportDayCountService.save(
                        ReportDayCountEntity.builder()
                                .lineId(workOrderEntity.getLineId())
                                .lineName(workOrderEntity.getLineName())
                                .workOrder(workOrderEntity.getWorkOrderNumber())
                                .autoCount(entry.getValue())
                                .finishCount(entry.getValue())
                                .reportDate(entry.getKey())
                                .reportLineId(-1)
                                .createTime(now)
                                .updateTime(now)
                                .build()
                );
            }
        }
    }

    private Date advanceTime(WorkOrderEntity workOrderEntity, Date newInvestTime, List<FacilitiesEntity> countFacilities, Date afterChangeInvestTime, List<String> euiList, List<EuiOccupyEntity> toBeUpdateEuiOccupy) {
        for (FacilitiesEntity lastFacility : countFacilities) {
            //查出计数设备
            FacSensorEntity counterFacSensor = commonService.getCounterFacSensor(lastFacility.getFid(), Constant.REPORT_LINE);
            euiList.add(counterFacSensor.getEui());

            //获取该计数器最后一次投产记录
            LambdaQueryWrapper<EuiOccupyEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(EuiOccupyEntity::getEui, counterFacSensor.getEui()).orderByDesc(EuiOccupyEntity::getId).last("limit 2");
            List<EuiOccupyEntity> euiOccupyList = list(wrapper);

            //如果最后一条记录的工单号是当前修改的工单，则说明该工单占用了计数器
            if (euiOccupyList.get(0).getNumber().equals(workOrderEntity.getWorkOrderNumber())) {
                toBeUpdateEuiOccupy.add(euiOccupyList.get(0));
                //倒数第二条是上次计数器占用的记录
                if (euiOccupyList.size() == 2 && euiOccupyList.get(1).getEndTime().after(newInvestTime)) {
                    //更新后的时间不能超过上次的结束时间
                    afterChangeInvestTime = euiOccupyList.get(1).getEndTime();
                    log.info("工单:{}占用计数器，时间改为：{}", euiOccupyList.get(1).getNumber(), DateUtil.dateTimeStr(euiOccupyList.get(1).getEndTime()));
                }
            } else {
                //该计数器上次投产后还在继续生产
                afterChangeInvestTime = null;
                break;
            }
        }
        return afterChangeInvestTime;
    }

    private Double getQuantity(WorkOrderEntity workOrderEntity) {
        Double packageQuantity = workOrderEntity.getPackageQuantity();
        Double planQuantity = workOrderEntity.getPlanQuantity();
        return packageQuantity != null ? packageQuantity : planQuantity;
    }
}
