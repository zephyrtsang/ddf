package com.yelink.dfs.service.impl.furnace;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.SocketMessageType;
import com.yelink.dfs.constant.furnace.FurnaceStateEnum;
import com.yelink.dfs.constant.model.ModelIdEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.furnace.FurnaceEntity;
import com.yelink.dfs.entity.furnace.RefiningFurnaceRecordEntity;
import com.yelink.dfs.entity.furnace.SecondaryMaterialEntity;
import com.yelink.dfs.entity.furnace.dto.FurnaceDto;
import com.yelink.dfs.entity.furnace.dto.LaboratoryReportAndMaterialDto;
import com.yelink.dfs.entity.furnace.dto.SecondaryMaterialDto;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.order.RuleSeqEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.mapper.device.DeviceMapper;
import com.yelink.dfs.mapper.device.DeviceSensorMapper;
import com.yelink.dfs.mapper.furnace.FurnaceMapper;
import com.yelink.dfs.mapper.furnace.SecondaryMaterialMapper;
import com.yelink.dfs.mapper.model.FacilitiesMapper;
import com.yelink.dfs.service.device.IndicatorService;
import com.yelink.dfs.service.furnace.FurnaceCommonService;
import com.yelink.dfs.service.furnace.FurnaceService;
import com.yelink.dfs.service.furnace.LaboratoryReportService;
import com.yelink.dfs.service.furnace.RefiningFurnaceRecordService;
import com.yelink.dfs.service.furnace.SecondaryMaterialService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.order.RuleSeqService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfs.constant.rule.RuleTypeEnum;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import com.yelink.fakedata.entity.ReportDTO;
import com.yelink.inner.service.KafkaWebSocketPublisher;
import com.yelink.notice.constant.TopicEnum;
import com.yelink.notice.entity.MessageContent;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.yelink.dfs.constant.Constant.FURNACE;

/**
 * Service
 *
 * @author xiong
 * @Date 2021-08-03 12:02
 */
@Service
public class FurnaceServiceImpl extends ServiceImpl<FurnaceMapper, FurnaceEntity> implements FurnaceService {
    private static final String ELECTRIC_QUANTITY = "electricQuantity";
    private static final String STEEL_QUANTITY = "moltenSteelWeight";
    private static final String OXYGEN_QUANTITY = "oxygenConsumption";
    @Autowired
    private FurnaceMapper furnaceMapper;
    @Autowired
    private DeviceMapper deviceMapper;
    @Autowired
    private FacilitiesMapper facilitiesMapper;
    @Autowired
    private SecondaryMaterialMapper secondaryMaterialMapper;
    @Autowired
    private IndicatorService indicatorService;
    @Autowired
    private MaterialService materialService;
    @Autowired
    private DeviceSensorMapper deviceSensorMapper;
    @Autowired
    private WorkOrderService workOrderService;
    @Autowired
    private ModelService modelService;
    @Autowired
    private RuleSeqService ruleSeqService;
    @Autowired
    private FurnaceCommonService furnaceCommonService;
    @Autowired
    private RefiningFurnaceRecordService refiningFurnaceRecordService;
    @Autowired
    private LaboratoryReportService laboratoryReportService;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private SecondaryMaterialService secondaryMaterialService;
    @Autowired
    private KafkaWebSocketPublisher kafkaWebSocketPublisher;
    private static final String min = "分钟";

    @Override
    public Page<FurnaceEntity> getList(String furnaceCode, Integer deviceId, Integer fid, String workOrderNumber, Integer state, String startTime, String endTime, Integer current, Integer size) {
        Page<FurnaceEntity> page = new Page<>();
        LambdaQueryWrapper<FurnaceEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.like(wrapper, FurnaceEntity::getWorkOrderNumber, workOrderNumber);
        WrapperUtil.like(wrapper, FurnaceEntity::getFurnaceCode, furnaceCode);
        WrapperUtil.eq(wrapper, FurnaceEntity::getDeviceId, deviceId);
        WrapperUtil.eq(wrapper, FurnaceEntity::getFid, fid);
        WrapperUtil.eq(wrapper, FurnaceEntity::getState, state);
        if (StringUtils.isNotEmpty(startTime) && StringUtils.isNotEmpty(endTime)) {
            wrapper.between(FurnaceEntity::getStartTime, startTime, endTime);
        }
        wrapper.orderByDesc(FurnaceEntity::getId);
        if (current == null || size == null) {
            List<FurnaceEntity> list = furnaceMapper.selectList(wrapper);
            list.forEach(this::showNameAndState);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = furnaceMapper.selectPage(new Page<>(current, size), wrapper);
            page.getRecords().forEach(this::showNameAndState);
        }
        return page;
    }

    private void showNameAndState(FurnaceEntity entity) {
        DeviceEntity deviceEntity = deviceMapper.selectById(entity.getDeviceId());
        entity.setDeviceName(deviceEntity != null ? deviceEntity.getDeviceName() : null);
        String nameByCode = FurnaceStateEnum.getNameByCode(entity.getState());
        entity.setStateName(nameByCode);
    }

    @Override
    public String add(Integer fid, String userName) {
        //相同工位只能创建一个正在运行的炉次（同一个产线，同一个工位）
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.FURNACE_SYC_LOCK + fid, new Date(), 1, TimeUnit.MINUTES);
        if (lockStatus == null || !lockStatus) {
            log.error("该工位只能创建一个正在运行的炉次");
            throw new ResponseException(RespCodeEnum.ONLY_CREATE_ONE_FURNACE);
        }
        try {
            // 同个工位只能有一个正在运行的炉次号
            LambdaQueryWrapper<FurnaceEntity> furWrapper = new LambdaQueryWrapper<>();
            furWrapper.eq(FurnaceEntity::getFid, fid)
                    .eq(FurnaceEntity::getState, FurnaceStateEnum.RUNNING.getCode());
            if (this.count(furWrapper) > 0) {
                throw new ResponseException(RespCodeEnum.ONLY_CREATE_ONE_FURNACE);
            }
            // 根据工位ID获取设备ID
            LambdaQueryWrapper<DeviceEntity> qw = new LambdaQueryWrapper<>();
            qw.eq(DeviceEntity::getFid, fid);
            List<DeviceEntity> deviceEntities = deviceMapper.selectList(qw);
            if (CollectionUtils.isEmpty(deviceEntities)) {
                throw new ResponseException(RespCodeEnum.NOT_CREATE_FURNACE_DEVICE);
            }
            // 查询编码生成规则
            DeviceEntity deviceEntity = deviceEntities.get(0);
            String furnaceNum = null;
            Date date = new Date();
            //绑定该工位  当天正在投产状态下的工单(只会存在一个工单)
            WorkOrderEntity workOrderEntity = this.getInvestment(fid);
            if (workOrderEntity == null) {
                throw new ResponseException(RespCodeEnum.TARGET_RECORD_ORDER_NOT_FOUND);
            }
            if (workOrderEntity.getActualEndDate() == null &&
                    (workOrderEntity.getActualStartDate().getTime() <= date.getTime())) {
                ModelEntity modelEntity = modelService.getById(deviceEntity.getModelId());
                if (modelEntity != null) {
                    // V1.12.1 因为现在无法区分电炉1和电炉2，所以暂时取电炉工位位置信息进行生成编码规则
                    if (modelEntity.getCode().equals(ModelIdEnum.ELECTRIC_FURNACE_OLD.getCode())) {
                        furnaceNum = generateRule("7", deviceEntity);
                    } else if (modelEntity.getCode().equals(ModelIdEnum.ELECTRIC_FURNACE_NEW.getCode())) {
                        furnaceNum = generateRule("8", deviceEntity);
                    } else {
                        //当设备工位类型不正确时，设备模型错误，不能生成炉次号信息
                        throw new ResponseException(RespCodeEnum.CANNOT_FOUND_MODEL_ENTITY);
                    }
                } else {
                    throw new ResponseException(RespCodeEnum.CANNOT_FOUND_MODEL_ENTITY);
                }
            } else {
                throw new ResponseException(RespCodeEnum.NEED_TO_BE_WITHIN_RANGE);
            }
            FurnaceEntity build = FurnaceEntity.builder()
                    .furnaceCode(furnaceNum)
                    .workOrderNumber(workOrderEntity.getWorkOrderNumber())
                    .deviceId(deviceEntity.getDeviceId())
                    .deviceCode(deviceEntity.getDeviceCode())
                    .fid(fid)
                    .state(FurnaceStateEnum.RUNNING.getCode())
                    .createBy(userName)
                    .updateBy(userName)
                    .createTime(new Date())
                    .startTime(new Date())
                    .build();
            this.save(build);

            //添加BOM绑定的辅料
            furnaceCommonService.saveByWorkOrderProductCode(build.getWorkOrderNumber(), null, furnaceNum, fid, userName);

            //发送websocket消息,刷新炉次详情
            kafkaWebSocketPublisher.sendMessage(TopicEnum.FURNANCE_CODE_TOPIC.getTopic().replace("+", String.valueOf(fid)),
                    MessageContent.builder()
                            .time(new Date())
                            .messageType(SocketMessageType.FURNACE_CODE.getType())
                            .message(JSON.toJSONString(build))
                            .build());
            return furnaceNum;
        } finally {
            redisTemplate.delete(RedisKeyPrefix.FURNACE_SYC_LOCK + fid);
        }
    }

    /**
     * 炉次生成规则:这个地方暂时没有用到编码规则配置的实际字段，而是针对粤深钢单独编写
     */
    private String generateRule(String ruleType, DeviceEntity deviceEntity) {
        String furnaceNum;
        // 获取年份最后一位数
        String yearLast = DateUtil.format(Calendar.getInstance().getTime(), "yy").substring(1, 2);
        LambdaQueryWrapper<RuleSeqEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RuleSeqEntity::getRuleType, 7);
        RuleSeqEntity ruleSeqEntity = ruleSeqService.getOne(wrapper);
        if (ruleSeqEntity == null) {
            RuleSeqEntity seqEntity = RuleSeqEntity.builder()
                    .ruleType(ruleType)
                    .seq(1)
                    .build();
            ruleSeqService.save(seqEntity);
            furnaceNum = yearLast + FURNACE + deviceEntity.getPlace() + String.format("%05d", seqEntity.getSeq());
            // seq加1
            LambdaUpdateWrapper<RuleSeqEntity> uw = new LambdaUpdateWrapper<>();
            uw.eq(RuleSeqEntity::getRuleType, 7)
                    .set(RuleSeqEntity::getSeq, 2);
            ruleSeqService.update(uw);
        } else {
            furnaceNum = yearLast + FURNACE + deviceEntity.getPlace() + String.format("%05d", ruleSeqEntity.getSeq());
            // seq加1
            LambdaUpdateWrapper<RuleSeqEntity> uw = new LambdaUpdateWrapper<>();
            uw.eq(RuleSeqEntity::getRuleType, 7)
                    .set(RuleSeqEntity::getSeq, ruleSeqEntity.getSeq() + 1);
            ruleSeqService.update(uw);
        }
        return furnaceNum;
    }


    /**
     * 查询正在冶炼中的炉次
     */
    @Override
    public FurnaceEntity getRunningFurnaceEntity(Integer deviceId) {
        QueryWrapper<FurnaceEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(FurnaceEntity::getState, FurnaceStateEnum.RUNNING.getCode())
                .eq(FurnaceEntity::getDeviceId, deviceId)
                .orderByDesc(FurnaceEntity::getStartTime)
                .orderByDesc(FurnaceEntity::getId)
                .last("limit 1");
        return furnaceMapper.selectOne(wrapper);
    }

    @Override
    public WorkOrderEntity getInvestment(Integer fid) {
        // 获取产线
        FacilitiesEntity facilitiesEntity = facilitiesMapper.selectById(fid);
        // 绑定该工位 当天正在投产状态下的工单(只会存在一个工单)
        LambdaQueryWrapper<WorkOrderEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(WorkOrderEntity::getState, WorkOrderStateEnum.INVESTMENT.getCode())
                .eq(WorkOrderEntity::getLineId, facilitiesEntity.getProductionLineId())
                .orderByAsc(WorkOrderEntity::getCreateDate);
        List<WorkOrderEntity> list = workOrderService.list(qw);
        if (list.size() == 1) {
            return list.get(0);
        }
        if (list.size() > 1) {
            throw new ResponseException("存在多个投产状态的工单");
        }
        return null;
    }

    @Override
    public List<FurnaceEntity> getListByTime(String startTime, String endTime, Integer fid) {
        //通过时间范围获取相对应炉次信息、
        QueryWrapper<FurnaceEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().between(FurnaceEntity::getEndTime, startTime, endTime)
                .eq(FurnaceEntity::getFid, fid);
        List<FurnaceEntity> list = this.list(wrapper);
        list.forEach(this::showNameAndState);
        return list;
    }


    @Override
    public FurnaceEntity editFurnace(FurnaceEntity entity) {
        //先确认炉次是否已经确认
        FurnaceEntity furnaceEntity = this.getById(entity.getId());
        Boolean isConfirm = furnaceEntity.getIsConfirm();
        if (isConfirm) {
            throw new ResponseException(RespCodeEnum.FURNACE_IS_CONFIRM);
        }
        UpdateWrapper<FurnaceEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().eq(FurnaceEntity::getId, entity.getId())
                //新增修改炉次负责人
                .set(FurnaceEntity::getFurnaceUserId, entity.getFurnaceUserId())
                .set(FurnaceEntity::getIsConfirm, entity.getIsConfirm());
        boolean update = this.update(updateWrapper);
        if (update) {
            return entity;
        }
        return null;
    }

    @Override
    public FurnaceEntity getFurnaceDetail(Integer fid) {
        //找到该工位对应的炉次
        String furnaceCode = this.listFurnaceInStateByFid(fid);
        if (StringUtils.isBlank(furnaceCode)) {
            return new FurnaceEntity();
        }
        LambdaQueryWrapper<FurnaceEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.eq(wrapper, FurnaceEntity::getFid, fid);
        WrapperUtil.eq(wrapper, FurnaceEntity::getFurnaceCode, furnaceCode);
        FurnaceEntity entity = furnaceMapper.selectOne(wrapper);
        showNameAndState(entity);
        // 获取实时的氧气用量，当前炉次装入量，累计电耗，累计耗时
        Date endTime = new Date();
        Long time = DateUtil.getTime(entity.getStartTime(), endTime);
        entity.setCumulativeTime(MathUtil.divideDouble(time, 60 * 1000, 1).longValue());
        // 查到设备关联的采集设备，获取最新的sensorValue
        List<SensorEntity> sensorEntities = deviceSensorMapper.getSensorByDeviceId(entity.getDeviceId());
        for (SensorEntity sensorEntity : sensorEntities) {
            if (sensorEntity != null && sensorEntity.getSensorType().equals(SensorTypeCodeEnum.ELECTRIC_FURNACE_OLD.getCode())) {
                List<ReportDTO> dtos = JSONArray.parseArray(sensorEntity.getSensorValue(), ReportDTO.class);
                double electricQuantity = 0.0;
                double loadQuantity = 0.0;
                for (ReportDTO reportDTO : dtos) {
                    if (reportDTO.getEname().equals(ELECTRIC_QUANTITY)) {
                        //本炉累计耗电
                        if (reportDTO.getValue() != null) {
                            electricQuantity = (int) Math.round(reportDTO.getValue());
                        }
                        entity.setElectricQuantity(electricQuantity);
                    }
                    if (reportDTO.getEname().equals(STEEL_QUANTITY)) {
                        //当前炉次转入量
                        if (reportDTO.getValue() != null) {
                            loadQuantity = (int) Math.round(reportDTO.getValue());
                        }
                        entity.setLoadQuantity(loadQuantity);
                    }

                }
            }
        }
        //获取当前炉次最新的氧气用量
        IndicatorEntityDTO tableDTO = indicatorService.getFieldNameAndTableName(OXYGEN_QUANTITY);
        String fieldName = tableDTO.getFieldName();
        String tableName = tableDTO.getTableName();
        LambdaUpdateWrapper<DeviceEntity> deviceWrapper = new LambdaUpdateWrapper<>();
        deviceWrapper.eq(DeviceEntity::getFid, entity.getFid())
                .eq(DeviceEntity::getModelId, modelService.getIdByCode(ModelIdEnum.PARALLEL_FEEDING.getCode()));
        DeviceEntity deviceEntity = deviceMapper.selectOne(deviceWrapper);
        if (deviceEntity != null) {
            IndicatorEntityDTO dto = indicatorService.getNewVal(tableName, fieldName, deviceEntity.getDeviceId());
            double oxygenQuantity = 0.0;
            if (dto != null) {
                oxygenQuantity = MathUtil.round(Double.parseDouble(dto.getDataVal()), 1);
            }
            entity.setOxygenQuantity(oxygenQuantity);
            this.updateById(entity);
        }
        return entity;
    }

    /**
     * 查找正在生产状态的炉次
     *
     * @return
     * @author huangxiaocheng
     */
    @Override
    public List<String> listFurnaceInState(Integer fid) {
        LambdaQueryWrapper<FurnaceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FurnaceEntity::getFid, fid)
                .isNull(FurnaceEntity::getEndTime);
        List<FurnaceEntity> resultList = this.list(wrapper);
        List<String> collect = resultList.stream().map(FurnaceEntity::getFurnaceCode).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(collect)) {
            //电炉没有，查精炼炉
            LambdaQueryWrapper<RefiningFurnaceRecordEntity> refiningWrapper = new LambdaQueryWrapper<>();
            refiningWrapper.eq(RefiningFurnaceRecordEntity::getState, FurnaceStateEnum.RUNNING.getCode())
                    .eq(RefiningFurnaceRecordEntity::getRefiningFurnaceFid, fid);
            List<RefiningFurnaceRecordEntity> entities = refiningFurnaceRecordService.list(refiningWrapper);
            collect = entities.stream().map(RefiningFurnaceRecordEntity::getFurnaceCode).collect(Collectors.toList());
        } else {
            //查询精炼炉是否存在
            LambdaQueryWrapper<RefiningFurnaceRecordEntity> recordWrapper = new LambdaQueryWrapper<>();
            recordWrapper.ne(RefiningFurnaceRecordEntity::getState, FurnaceStateEnum.STOP.getCode())
                    .in(RefiningFurnaceRecordEntity::getFurnaceCode, collect);
            List<RefiningFurnaceRecordEntity> list = refiningFurnaceRecordService.list(recordWrapper);
            List<String> collect1 = list.stream().map(RefiningFurnaceRecordEntity::getFurnaceCode).collect(Collectors.toList());
            collect.removeAll(collect1);
        }
        return collect;
    }


    /**
     * 查找工位正在生产状态的炉次,只会有一个正在生产的炉次
     *
     * @return
     * @author huangxiaocheng
     */
    @Override
    public String listFurnaceInStateByFid(Integer fid) {
        LambdaQueryWrapper<FurnaceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNull(FurnaceEntity::getEndTime);
        wrapper.eq(FurnaceEntity::getFid, fid);
        FurnaceEntity furnaceEntity = this.getOne(wrapper);
        if (furnaceEntity == null) {
            return null;
        }
        return furnaceEntity.getFurnaceCode();
    }


    /**
     * 根据炉次获取工位名称列表
     *
     * @param furnaceCode
     * @return
     * @author huangxiaocheng
     */
    @Override
    public List<FacilitiesEntity> listFname(String furnaceCode) {
        LambdaQueryWrapper<FurnaceEntity> furnaceWrapper = new LambdaQueryWrapper<>();
        furnaceWrapper.eq(FurnaceEntity::getFurnaceCode, furnaceCode);
        furnaceWrapper.orderByDesc(FurnaceEntity::getCreateTime);
        List<FurnaceEntity> furnaceList = this.list(furnaceWrapper);
        if (CollectionUtils.isEmpty(furnaceList)) {
            return null;
        }
        List<FacilitiesEntity> result = new ArrayList<>();
        for (FurnaceEntity entity : furnaceList) {
            FacilitiesEntity facilitiesEntity = facilitiesMapper.selectById(entity.getFid());
            result.add(facilitiesEntity);
        }
        return result;
    }

    @Override
    public FurnaceEntity getDetail(Integer id) {
        FurnaceEntity furnaceEntity = this.getById(id);
        showNameAndState(furnaceEntity);
        return furnaceEntity;
    }

    @Override
    public List<SecondaryMaterialDto> getSecondaryMaterialTrace(String furnaceCode, Integer fid) {
        // 获取该炉次的辅料信息
        LambdaQueryWrapper<SecondaryMaterialEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(SecondaryMaterialEntity::getFurnaceCode, furnaceCode)
                .eq(SecondaryMaterialEntity::getFid, fid);
        List<SecondaryMaterialEntity> list = secondaryMaterialMapper.selectList(qw);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        Map<String, List<SecondaryMaterialEntity>> map = list.stream().collect(Collectors.groupingBy(SecondaryMaterialEntity::getMaterialCode));
        List<SecondaryMaterialDto> materialDto = new ArrayList<>();
        // 求和
        for (Map.Entry<String, List<SecondaryMaterialEntity>> entry : map.entrySet()) {
            Double weigh = 0.0;
            Double correctionValue = 0.0;
            LambdaQueryWrapper<MaterialEntity> materialWrapper = new LambdaQueryWrapper<>();
            materialWrapper.eq(MaterialEntity::getCode, entry.getKey());
            MaterialEntity one = materialService.getOne(materialWrapper);
            List<SecondaryMaterialEntity> value = entry.getValue();
            for (SecondaryMaterialEntity materialEntity : value) {
                if (materialEntity.getWeigh() != null) {
                    weigh += materialEntity.getWeigh();
                }
                if (materialEntity.getCorrectionValue() != null) {
                    correctionValue += materialEntity.getCorrectionValue();
                }
            }
            SecondaryMaterialDto dto = SecondaryMaterialDto.builder()
                    .materialCode(entry.getKey())
                    .materialName(one.getName())
                    .correctionValue(correctionValue)
                    .weigh(weigh)
                    .build();
            materialDto.add(dto);
        }

        return materialDto;
    }

    @Override
    public FurnaceDto getFurnaceNumAndTonnage() {
        FurnaceEntity furnaceEntity = getNewestFurnaceEntity();
        if (furnaceEntity == null) {
            return null;
        }
        String numStr = furnaceEntity.getFurnaceCode().substring(furnaceEntity.getFurnaceCode().length() - 3);
        // 电炉号从000开始
        int dayNum = Integer.parseInt(numStr);
        return FurnaceDto.builder()
                .dayNum(dayNum + 1)
                .dayTonnage(null)
                .build();
    }

    @Override
    public FurnaceDto getFurnaceNumAndTonnage(String furnaceCode, Integer fid) {
        // 获取当天之前最新的炉次
        FurnaceEntity notIncludeTodayEntity = furnaceMapper.getNewestFurnaceNotIncludeToday();
        String numStr = notIncludeTodayEntity == null ? Constant.ZERO_VALUE :
                notIncludeTodayEntity.getFurnaceCode().substring(notIncludeTodayEntity.getFurnaceCode().length() - 5);
        LambdaQueryWrapper<RuleSeqEntity> ruleSeqQw = new LambdaQueryWrapper<>();
        ruleSeqQw.eq(RuleSeqEntity::getRuleType, String.valueOf(7));
        RuleSeqEntity ruleSeqEntity = ruleSeqService.getOne(ruleSeqQw);
        Integer dayNum = ruleSeqEntity == null ? null : ruleSeqEntity.getSeq() - Integer.parseInt(numStr);
        return FurnaceDto.builder()
                .dayNum(dayNum)
                .dayTonnage(null)
                .build();
    }

    @Override
    public FurnaceEntity getNewestFurnaceEntity() {
        List<DeviceEntity> deviceEntities = deviceMapper.getDeviceByModelCode(ModelIdEnum.ELECTRIC_FURNACE_OLD.getCode());
        if (CollectionUtils.isEmpty(deviceEntities)) {
            throw new ResponseException(RespCodeEnum.NOT_CONFIG_CORRECT_MODEL_TABLE);
        }
        Integer fid = deviceEntities.get(0).getFid();
        // 获取该电炉工位最新的炉次信息
        LambdaQueryWrapper<FurnaceEntity> furWrapper = new LambdaQueryWrapper<>();
        furWrapper.eq(FurnaceEntity::getFid, fid)
                .isNull(FurnaceEntity::getEndTime);
        return this.getOne(furWrapper);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void submitToRefiningFurnace(String furnaceCode, Integer sequence, String username) {
        // 将炉次变为完成状态
        LambdaQueryWrapper<FurnaceEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FurnaceEntity::getFurnaceCode, furnaceCode);
        FurnaceEntity furnaceEntity = this.getOne(queryWrapper);
        //判断数据是否提交过了
        RefiningFurnaceRecordEntity recordEntity = refiningFurnaceRecordService.selectBy(furnaceCode, furnaceEntity.getFid());
        if (recordEntity != null) {
            throw new ResponseException(RespCodeEnum.FURNACE_IS_CONFIRM);
        }
        furnaceEntity.setEndTime(new Date());
        furnaceEntity.setState(FurnaceStateEnum.FINISH.getCode());
        furnaceEntity.setUpdateTime(new Date());
        this.updateById(furnaceEntity);
        // 查询工位信息
        FacilitiesEntity facilitiesEntity = facilitiesMapper.selectById(furnaceEntity.getFid());

        //将物料绑定sequece
        LambdaUpdateWrapper<SecondaryMaterialEntity> updateWrapper1 = new LambdaUpdateWrapper<>();
        updateWrapper1.eq(SecondaryMaterialEntity::getFurnaceCode, furnaceCode)
                .isNull(SecondaryMaterialEntity::getSeq);
        updateWrapper1.set(SecondaryMaterialEntity::getSeq, sequence);
        // 查询辅料信息
        LaboratoryReportAndMaterialDto newestTestAndMaterial = secondaryMaterialService.getNewestTestAndMaterial(furnaceEntity.getFid().toString(), sequence);

        // 查询出钢量
        List<SecondaryMaterialEntity> list = secondaryMaterialMapper.selectList(updateWrapper1);

        double refiningFurnaceTappingCapacityVal = 0.0;
        for (SecondaryMaterialEntity secondaryMaterialEntity : list) {
            if (secondaryMaterialEntity.getCorrectionValue() != null) {
                refiningFurnaceTappingCapacityVal = MathUtil.add(refiningFurnaceTappingCapacityVal, secondaryMaterialEntity.getCorrectionValue());
            }
        }
        Double tapValue;
        if (CollectionUtils.isEmpty(list)) {
            tapValue = 0.0;
        } else {
            tapValue = list.get(0).getTappingCapacityVal();
        }
        RefiningFurnaceRecordEntity refiningFurnaceRecordEntity = RefiningFurnaceRecordEntity.builder()
                .furnaceCode(furnaceEntity.getFurnaceCode())
                .workOrderNumber(furnaceEntity.getWorkOrderNumber())
                .deviceId(furnaceEntity.getDeviceId())
                .deviceCode(furnaceEntity.getDeviceCode())
                .fid(furnaceEntity.getFid())
                .startTime(new Date())
                .state(FurnaceStateEnum.STOP.getCode())
                .secondMaterials(newestTestAndMaterial.getMaterialEntities())
                .electricFurnaceTappingCapacityVal(MathUtil.add(refiningFurnaceTappingCapacityVal, tapValue == null ? 0.0 : tapValue))
                .refiningFurnaceTappingCapacityVal(MathUtil.add(refiningFurnaceTappingCapacityVal, tapValue == null ? 0.0 : tapValue))
                .createBy(username)
                .deviceName(facilitiesEntity.getFname())
                .createTime(new Date())
                .build();

        refiningFurnaceRecordService.save(refiningFurnaceRecordEntity);
        //1.12.1 使用新的websocket代码发送websocket消息到精炼炉
        kafkaWebSocketPublisher.sendMessage(TopicEnum.FURNANCE_TOPIC.getTopic(),
                MessageContent.builder()
                        .time(new Date())
                        .message(JSONObject.toJSONString(refiningFurnaceRecordEntity))
                        .build());

    }

}
