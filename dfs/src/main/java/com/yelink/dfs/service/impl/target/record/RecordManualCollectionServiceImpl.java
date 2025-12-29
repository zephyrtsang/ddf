package com.yelink.dfs.service.impl.target.record;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.device.DeviceTypeEnum;
import com.yelink.dfs.constant.target.ManualTargetConst;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.dto.RecordManualCollectionDTO;
import com.yelink.dfs.entity.target.dto.TargetToAppDTO;
import com.yelink.dfs.entity.target.record.RecordDeviceDayUnionEntity;
import com.yelink.dfs.entity.target.record.RecordManualCollectionEntity;
import com.yelink.dfs.entity.target.record.RecordYzjSpecialTargetEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.model.ModelMapper;
import com.yelink.dfs.mapper.target.record.RecordManualCollectionMapper;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.device.DeviceCalendarService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.order.OrderWorkOrderService;
import com.yelink.dfs.service.order.RecordWorkOrderDayCountService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.service.target.record.ModelSpecialStrategyContext;
import com.yelink.dfs.service.target.record.RecordDeviceDayUnionService;
import com.yelink.dfs.service.target.record.RecordManualCollectionService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.ams.AmsEventTypeEnum;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.Collections.EMPTY_LIST;
import static java.util.stream.Collectors.toList;

/**
 * Service
 *
 * @author xiong
 * @Date 2021-05-21 19:08
 */
@Service
@AllArgsConstructor
public class RecordManualCollectionServiceImpl extends ServiceImpl<RecordManualCollectionMapper, RecordManualCollectionEntity> implements RecordManualCollectionService {
    private RecordManualCollectionMapper recordManualCollectionMapper;
    private DeviceService deviceService;
    private FacilitiesService facilitiesService;
    private ProductionLineService productionLineService;
    private SysUserService sysUserService;
    private RecordDeviceDayUnionService deviceDayUnionService;
    private TargetModelService targetModelService;
    private WorkOrderService workOrderService;
    private CommonService commonService;
    private ModelMapper modelMapper;
    private ModelSpecialStrategyContext modelSpecialStrategyContext;
    private DeviceCalendarService deviceCalendarService;
    private RecordWorkOrderDayCountService workOrderDayCountService;
    private OrderWorkOrderService orderWorkOrderService;
    private MessagePushToKafkaService messagePushToKafkaService;

    @Override
    public Page<RecordManualCollectionEntity> getList(Integer deviceId, String workOrderNumber, Integer current, Integer size) {
        if (StringUtils.isNotEmpty(workOrderNumber)) {
            QueryWrapper<RecordManualCollectionEntity> wrapper = new QueryWrapper<>();
            wrapper.lambda().eq(RecordManualCollectionEntity::getDeviceId, deviceId)
                    .like(RecordManualCollectionEntity::getBatch, workOrderNumber)
                    .orderByDesc(RecordManualCollectionEntity::getCreateTime)
                    .orderByDesc(RecordManualCollectionEntity::getId);
            return getRecordManualCollectionEntityPage(current, size, wrapper);
        }
        QueryWrapper<RecordManualCollectionEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(RecordManualCollectionEntity::getDeviceId, deviceId)
                .orderByDesc(RecordManualCollectionEntity::getCreateTime)
                .orderByDesc(RecordManualCollectionEntity::getId);
        return getRecordManualCollectionEntityPage(current, size, wrapper);

    }

    private Page<RecordManualCollectionEntity> getRecordManualCollectionEntityPage(Integer current, Integer size, QueryWrapper<RecordManualCollectionEntity> wrapper) {
        if (current != null && size != null) {
            Page<RecordManualCollectionEntity> page = page(new Page<>(current, size), wrapper);
            // 转换上报内容的数据并且给前端展示操作人的中文名
            page.getRecords().forEach(this::transformation);
            return page;
        }
        List<RecordManualCollectionEntity> list = list(wrapper);
        // 转换上报内容的数据并且给前端展示操作人的中文名
        list.forEach(this::transformation);
        Page<RecordManualCollectionEntity> page = new Page<>(1, list.size(), list.size());
        page.setRecords(list);
        return page;
    }

    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.SERIALIZABLE)
    public RecordManualCollectionEntity addTarget(RecordManualCollectionEntity entity) {
        DeviceEntity device = deviceService.getById(entity.getDeviceId());
        if (!device.getTypeCode().equals(DeviceTypeEnum.ENVIRONMENT.getCode())) {
            //一个批次一天只能上报一条记录
            QueryWrapper<RecordManualCollectionEntity> wrapper = new QueryWrapper<>();
            wrapper.lambda().eq(RecordManualCollectionEntity::getReportTime, entity.getBatchTime())
                    .eq(RecordManualCollectionEntity::getDeviceId, entity.getDeviceId())
                    .eq(RecordManualCollectionEntity::getBatch, entity.getBatch());
            List<RecordManualCollectionEntity> list = recordManualCollectionMapper.selectList(wrapper);
            if (!CollectionUtils.isEmpty(list)) {
                throw new ResponseException(RespCodeEnum.MANUAL_TARGET_ADD_REPEAT);
            }
        }
        entity.setReportTime(entity.getBatchTime());
        //新增上报内容
        entity.setReportContent(JSON.toJSONString(entity.getReport()));
        checkOee(entity);
        //新增批次号
        boolean addTarget = save(entity);
        //更新子工单进度
        updateSubProgress(entity);
        entity.setReportContent(null);
        if (!addTarget) {
            return null;
        }

        //计算特殊指标
        calculationSpecialIndicators(entity);
        return entity;

    }

    /**
     * 计算特殊指标并存入数据
     *
     * @param entity
     */
    private void calculationSpecialIndicators(RecordManualCollectionEntity entity) {
        //找到device entity
        DeviceEntity deviceEntity = deviceService.getEntityById(entity.getDeviceId());
        //拿到model名字
        ModelEntity modelEntity = modelMapper.selectById(deviceEntity.getModelId());
        String modelName = modelEntity.getCode();
        //拿到批次号
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(entity.getBatch());
        if (workOrderEntity == null) {
            return;
        }
        String batchName = workOrderEntity.getWorkOrderName();
        //定义公共实体
        RecordYzjSpecialTargetEntity recordYzjSpecialTargetEntity = RecordYzjSpecialTargetEntity.builder()
                .batch(entity.getBatch())
                .batchName(batchName)
                .time(new Date())
                .build();
        //找到同一批次记录
        LambdaQueryWrapper<RecordManualCollectionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordManualCollectionEntity::getBatch, entity.getBatch());
        List<RecordManualCollectionEntity> manualCollectionEntities = this.list(wrapper);
        //分发计算策略
        modelSpecialStrategyContext.deal(recordYzjSpecialTargetEntity, manualCollectionEntities, modelName);

    }


    /**
     * 更新子工单进度
     */
    private void updateSubProgress(RecordManualCollectionEntity entity) {
        WorkOrderEntity subWorkOrder = workOrderService.getWorkOrderByNumber(entity.getBatch());
        Date batchTime = entity.getBatchTime();
        if (subWorkOrder == null) {
            return;
        }
        ProductionLineEntity lineEntity = productionLineService.getById(subWorkOrder.getLineId());
        //通过产线绑定的工位信息查询到相对应的最后的工位信息（存在多个最后工位（并行工位概念））
        List<FacilitiesEntity> lastFacilities = commonService.getLastFacilities(lineEntity);
        List<Integer> fids = lastFacilities.stream().map(FacilitiesEntity::getFid).collect(toList());
        //最后一个工位类型下绑定的设备列表
        List<DeviceEntity> bindDeviceList = deviceService.getDevicesByFids(fids);
        List<Integer> bindDeviceIds = bindDeviceList.stream().map(DeviceEntity::getDeviceId).collect(toList());
        //判断手动上报的设备是否在最后一个工位类型下绑定的设备列表中
        DeviceEntity device = deviceService.getById(entity.getDeviceId());
        if (bindDeviceList.stream().noneMatch(w -> w.getDeviceId().equals(device.getDeviceId()))) {
            return;
        }
        //累计求和得到最后一个工位类型下的所有设备的合格数以及生产数量
        List<RecordManualCollectionEntity> list = recordManualCollectionMapper.getRecordsByBatch(entity.getBatch(), bindDeviceIds);
        Double reportDateFinishTotal = 0.0;
        Double reportDateQualified = 0.0;
        Double finishTotal = 0.0;
        Double qualified = 0.0;
        for (RecordManualCollectionEntity manualCollectionEntity : list) {
            Date reportTime = manualCollectionEntity.getReportTime();
            JSONArray jsonArray = JSONObject.parseArray(manualCollectionEntity.getReportContent());
            //生产数量
            for (Object o : jsonArray) {
                JSONObject object = (JSONObject) o;
                if (object.getString(ColumnUtil.getField(RecordManualCollectionDTO::getEname)).equals(ManualTargetConst.PRODUCTION_QUANTITY)) {
                    String totalVal = object.getString(ColumnUtil.getField(RecordManualCollectionDTO::getValue));
                    if (StringUtils.isNotEmpty(totalVal)) {
                        Double total = Double.valueOf(totalVal);
                        finishTotal += total;
                        if (batchTime.getTime() == reportTime.getTime()) {
                            reportDateFinishTotal += total;
                        }
                    }
                }
                //  合格量
                if (object.getString(ColumnUtil.getField(RecordManualCollectionDTO::getEname)).equals(ManualTargetConst.QUALIFIED)) {
                    String qualifiedVal = object.getString(ColumnUtil.getField(RecordManualCollectionDTO::getValue));
                    if (StringUtils.isNotEmpty(qualifiedVal)) {
                        Double qualifiedValue = Double.valueOf(qualifiedVal);
                        qualified += qualifiedValue;
                        if (batchTime.getTime() == reportTime.getTime()) {
                            reportDateQualified += qualifiedValue;
                        }
                    }
                }
            }
        }
        Double unqualified = finishTotal - qualified;
        calculationAndUpdate(subWorkOrder, qualified, unqualified);
        //更新工单workOrderDayCount的记录
        workOrderDayCountService.saveOrUpdateWorkOrderDayCount(subWorkOrder, reportDateQualified, reportDateFinishTotal - reportDateQualified, batchTime);
    }


    /**
     * 工单计算更新操作
     *
     * @param workOrder
     * @param qualified
     * @param unqualified
     */
    private void calculationAndUpdate(WorkOrderEntity workOrder, Double qualified, Double unqualified) {
        //工单计划数量
        Double actualQuantity = workOrder.getPlanQuantity();
        //工单进度
        double progress = new BigDecimal(qualified / actualQuantity).setScale(4, BigDecimal.ROUND_HALF_UP).doubleValue();
        UpdateWrapper<WorkOrderEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().eq(WorkOrderEntity::getWorkOrderNumber, workOrder.getWorkOrderNumber())
                .set(WorkOrderEntity::getProgress, progress)
                .set(WorkOrderEntity::getFinishCount, qualified)
                .set(WorkOrderEntity::getUnqualified, unqualified);
        workOrderService.update(updateWrapper);
        //更新订单进度
        List<ProductOrderEntity> productOrderEntities = orderWorkOrderService.productOrderListByWorkId(workOrder);
        for (ProductOrderEntity productOrderEntity : productOrderEntities) {
            messagePushToKafkaService.pushNewMessage(productOrderEntity, Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.PRODUCT_ORDER_PROCESS_CAL);
        }
    }


    /**
     * 检查是否上报OEE相关内容
     *
     * @param entity
     */
    private void checkOee(RecordManualCollectionEntity entity) {
        String batch = entity.getBatch();
        Integer deviceId = entity.getDeviceId();
        Date batchTime = entity.getBatchTime();
        Map<String, Double> map = entity.getReport().stream().collect(Collectors
                .toMap(RecordManualCollectionDTO::getEname, RecordManualCollectionDTO::getValue));
        RecordDeviceDayUnionEntity dayUnion = null;
        if (map.containsKey(ManualTargetConst.PRODUCTION_QUANTITY)) {
            Double amount = map.get(ManualTargetConst.PRODUCTION_QUANTITY);
            dayUnion = RecordDeviceDayUnionEntity.builder().amount(amount).build();
            //OEE需要不合格量，只有合格量没有总量也算不了不合格量
            if (map.containsKey(ManualTargetConst.QUALIFIED)) {
                Double qualified = map.get(ManualTargetConst.QUALIFIED);
                double unqualified = amount - qualified;
                dayUnion.setUnqualified(unqualified);
            }
        }
        if (map.containsKey(ManualTargetConst.THEORETICAL_SPEED)) {
            Double speed = map.get(ManualTargetConst.THEORETICAL_SPEED);
            deviceCalendarService.changeTheoreticalSpeed(deviceId, batch, speed);
        }
        if (dayUnion != null) {
            dayUnion.setDeviceId(deviceId);
            dayUnion.setOrderNumber(batch);
            dayUnion.setRecordDate(DateUtil.getDayBegin(batchTime));
            //计算OEE
            deviceDayUnionService.calculateRate(dayUnion);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RecordManualCollectionEntity editById(RecordManualCollectionEntity entity) {
        if (!CollectionUtils.isEmpty(entity.getReport())) {
            entity.setReportContent(JSON.toJSONString(entity.getReport()));
            UpdateWrapper<RecordManualCollectionEntity> wrapper = new UpdateWrapper<>();
            wrapper.lambda().eq(RecordManualCollectionEntity::getId, entity.getId())
                    .set(RecordManualCollectionEntity::getReportTime, entity.getBatchTime())
                    .set(RecordManualCollectionEntity::getReportContent, JSON.toJSONString(entity.getReport()));
            if (!update(wrapper)) {
                throw new ResponseException(RespCodeEnum.OPERATION_FAIL);
            }
            //更新子工单进度
            updateSubProgress(entity);
            //更新父进度
            //updateProgress(entity);
            recordManualCollectionMapper.update(entity, wrapper);
            checkOee(entity);
            entity.setReportContent(null);
            //修改相关特殊指标
            calculationSpecialIndicators(entity);
            return entity;
        }
        return null;
    }

    @Override
    public List<WorkOrderEntity> getBatchList(Integer deviceId, String batchTime) {
        DeviceEntity deviceEntity = deviceService.getById(deviceId);
        if (deviceEntity != null) {
            FacilitiesEntity facilitiesEntity = facilitiesService.getById(deviceEntity.getFid());
            if (facilitiesEntity != null) {
                List<WorkOrderEntity> workOrders = workOrderService.getNumbersByLineId(facilitiesEntity.getProductionLineId(), batchTime);
                if (!(CollectionUtils.isEmpty(workOrders))) {
                    return workOrders;
                }
            }
        }
        return null;
    }

    @Override
    public TargetToAppDTO getAllTargetList(Integer deviceId, Integer current, Integer size) {
        DeviceEntity deviceEntity = deviceService.getEntityById(deviceId);
        //获取某个设备的自动采集指标以及对应的最新的指标值
        List<IndicatorEntityDTO> indicatorEntityDTOList = targetModelService.getLatestValue(deviceId, deviceEntity.getModelId());
        //获取手动采集指标
        RecordManualCollectionEntity recordManualCollectionEntity = this.getLatestValue(deviceId);

        return TargetToAppDTO.builder()
                .autoTargetList(indicatorEntityDTOList)
                .manualTarget(recordManualCollectionEntity)
                .build();
    }

    @Override
    public RecordManualCollectionEntity getRecord(String batch, Integer deviceId, String batchTime) {
        QueryWrapper<RecordManualCollectionEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(RecordManualCollectionEntity::getDeviceId, deviceId)
                .eq(RecordManualCollectionEntity::getBatch, batch)
                .eq(RecordManualCollectionEntity::getReportTime, batchTime)
                .orderByDesc(RecordManualCollectionEntity::getCreateTime)
                .orderByDesc(RecordManualCollectionEntity::getId)
                .last("limit 1");
        RecordManualCollectionEntity entity = this.getOne(wrapper);
        if (entity != null) {
            transformation(entity);
            return entity;
        }
        return null;
    }

    /**
     * 获取最新的手动采集指标记录
     *
     * @param deviceId
     * @return
     */
    private RecordManualCollectionEntity getLatestValue(Integer deviceId) {
        QueryWrapper<RecordManualCollectionEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(RecordManualCollectionEntity::getDeviceId, deviceId)
                .orderByDesc(RecordManualCollectionEntity::getCreateTime)
                .orderByDesc(RecordManualCollectionEntity::getId)
                .last("limit 1");
        RecordManualCollectionEntity recordManualCollectionEntity = getOne(wrapper);
        transformation(recordManualCollectionEntity);
        return recordManualCollectionEntity;

    }

    @Override
    public RecordManualCollectionEntity getTargetDetail(Integer id) {
        RecordManualCollectionEntity recordManualCollectionEntity = this.getById(id);
        if (recordManualCollectionEntity != null) {
            // 转换上报内容的数据并且给前端展示操作人的中文名
            transformation(recordManualCollectionEntity);
            return recordManualCollectionEntity;
        }
        return null;
    }


    /**
     * 转换上报内容的数据并且给前端展示操作人的中文名
     *
     * @param recordManualCollectionEntity
     */
    private void transformation(RecordManualCollectionEntity recordManualCollectionEntity) {
        if (recordManualCollectionEntity == null) {
            return;
        }
        Object parse = JSONObject.parse(recordManualCollectionEntity.getReportContent());
        recordManualCollectionEntity.setReport((List<RecordManualCollectionDTO>) parse);
        recordManualCollectionEntity.setReportContent(null);
        SysUserEntity userEntity = sysUserService.lambdaQuery().eq(SysUserEntity::getUsername, recordManualCollectionEntity.getOperator()).one();
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(recordManualCollectionEntity.getBatch());
        if (userEntity != null && workOrderEntity != null) {
            recordManualCollectionEntity.setOperatorName(userEntity.getNickname());
            recordManualCollectionEntity.setBatchName(workOrderEntity.getWorkOrderName());
        }
    }

    /**
     * 获取设备某个指标一天的平均值
     *
     * @param deviceId
     * @param targetName
     * @param time
     * @return
     */
    private Double getNumberOneDay(Integer deviceId, String targetName, Date time) {
        LambdaQueryWrapper<RecordManualCollectionEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RecordManualCollectionEntity::getReportTime, time);
        queryWrapper.eq(RecordManualCollectionEntity::getDeviceId, deviceId);
        List<RecordManualCollectionEntity> list = recordManualCollectionMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        Double totalNumber = 0.0;
        for (RecordManualCollectionEntity entity : list) {
            List<RecordManualCollectionDTO> parse = JSON.parseArray(entity.getReportContent(), RecordManualCollectionDTO.class);
            for (RecordManualCollectionDTO recordManualCollectionDTO : parse) {
                if (targetName.equalsIgnoreCase(recordManualCollectionDTO.getEname())) {
                    totalNumber += recordManualCollectionDTO.getValue();
                }
            }
        }
        return totalNumber / (list.size());
    }


    @Override
    public List getWorkOrderList(Integer deviceId) {
        LambdaQueryWrapper<RecordManualCollectionEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RecordManualCollectionEntity::getDeviceId, deviceId);
        List<RecordManualCollectionEntity> list = recordManualCollectionMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(list)) {
            return EMPTY_LIST;
        }
        HashSet<WorkOrderEntity> workOrderSet = new HashSet<>();
        list.forEach(recordManualCollectionEntity -> {
            WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(recordManualCollectionEntity.getBatch());
            if (workOrderEntity == null) {
                return;
            }
            workOrderSet.add(workOrderEntity);
        });
        return new ArrayList<>(workOrderSet);
    }

    @Override
    public List<WorkOrderEntity> getDeviceOrder(Integer deviceId) {
        List<WorkOrderEntity> workOrders = new ArrayList<>();
        DeviceEntity deviceEntity = deviceService.getById(deviceId);
        if (deviceEntity != null) {
            FacilitiesEntity facilitiesEntity = facilitiesService.getById(deviceEntity.getFid());
            if (facilitiesEntity != null) {
                workOrders = workOrderService.getOrdersByLineId(facilitiesEntity.getProductionLineId());
            }
        }
        return workOrders;
    }


}
