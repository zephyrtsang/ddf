package com.yelink.dfs.service.impl.sensor;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.model.FacilitiesTypeEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.device.DeviceSensorEntity;
import com.yelink.dfs.entity.device.dto.SensorImportDTO;
import com.yelink.dfs.entity.model.FacSensorEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.sensor.SensorProductEntity;
import com.yelink.dfs.entity.sensor.SensorRecordDocument;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.alarm.AlarmMapper;
import com.yelink.dfs.mapper.device.DeviceSensorMapper;
import com.yelink.dfs.mapper.model.FacSensorMapper;
import com.yelink.dfs.mapper.sensor.SensorMapper;
import com.yelink.dfs.open.v1.device.dto.IotDeviceFunctionDTO;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.common.config.BusinessConfigValueService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.sensor.SensorProductService;
import com.yelink.dfs.service.sensor.SensorService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.SensorValueTemp;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.inner.constant.iot.IotConstant;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataAccessException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SessionCallback;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:16
 */
@Slf4j
@Service
public class SensorServiceImpl extends ServiceImpl<SensorMapper, SensorEntity> implements SensorService {

    private static final String NORMAL = "正常";
    @Resource
    private DeviceSensorMapper deviceSenorMapper;
    @Resource
    @Lazy
    private SensorMapper sensorMapper;
    @Resource
    @Lazy
    private FacSensorMapper facSensorMapper;
    @Resource
    @Lazy
    private AlarmMapper alarmMapper;
    @Resource
    @Lazy
    private RedisTemplate redisTemplate;
    @Resource
    @Lazy
    private MessagePushToKafkaService kafkaService;
    @Resource
    @Lazy
    private SysUserService sysUserService;
    @Resource
    @Lazy
    private DeviceService deviceService;
    @Resource
    @Lazy
    private SensorProductService sensorProductService;
    @Resource
    @Lazy
    protected UserAuthenService userAuthenService;
    @Resource
    @Lazy
    private ImportDataRecordService importDataRecordService;
    @Resource
    @Lazy
    private ImportProgressService importProgressService;
    @Resource
    private MongoTemplate mongoTemplate;
    @Resource
    @Lazy
    private BusinessConfigValueService businessConfigValueService;


//    @Override
//    public void add(SensorEntity sensorEntity) {
//        repeatNameCheck(sensorEntity);
//        //建设备
//        sensorEntity.setSensorTypeName(SensorTypeCodeEnum.getNameByCode(sensorEntity.getSensorType()));
//        this.saveOrUpdateByEui(sensorEntity);
//    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByEui(String eui) {
        SensorEntity sensorEntity = getByEui(eui);
        if (sensorEntity == null) {
            throw new ResponseException(RespCodeEnum.SENSOR_NOT_EXIST);
        }

        //删除设备
        QueryWrapper<SensorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SensorEntity::getEui, eui);
        this.remove(queryWrapper);

        //删除关联信息
        QueryWrapper<FacSensorEntity> facSensorWrapper = new QueryWrapper<>();
        facSensorWrapper.lambda().eq(FacSensorEntity::getEui, eui);
        facSensorMapper.delete(facSensorWrapper);

        QueryWrapper<DeviceSensorEntity> deviceSensorWrapper = new QueryWrapper<>();
        deviceSensorWrapper.lambda().eq(DeviceSensorEntity::getEui, eui);
        deviceSenorMapper.delete(deviceSensorWrapper);
        //推送消息
        kafkaService.pushNewMessage(sensorEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.SENSOR_EQUIPMENT_DELETE_MESSAGE);
    }

    @Override
    public Page<SensorEntity> listByPage(int pageSize, int currentPage, String eui, String name, String sensorType) {
        StringBuilder sb = new StringBuilder();

        if (StringUtils.isNotBlank(sensorType)) {
            String[] split = sensorType.split(Constant.SEP);
            for (String str : split) {
                if (StringUtils.isNotBlank(str)) {
                    sb.append(str).append(Constant.SEP);
                }
            }
            sb.deleteCharAt(sb.length() - 1);
        }
        Page<SensorEntity> page = sensorMapper.sensorList(new Page<>(currentPage, pageSize), eui, name, sb.toString());
        showName(page.getRecords());
        return page;
    }

    @Override
    public void showName(List<SensorEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Map<String, String> nickNames = sysUserService.getUserNameNickMap(null);
        for (SensorEntity entity : list) {
            entity.setCreateByName(nickNames.get(entity.getCreateBy()));
            entity.setUpdateByName(nickNames.get(entity.getUpdateBy()));
        }
    }

    @Override
    public Page<SensorEntity> screenList(int pageSize, int currentPage) {
        //名称和备注(设施状态)、位置都是设施的
        int[] codeArray = new int[]{
                SensorTypeCodeEnum.WRISTBAND.getCode(),
                SensorTypeCodeEnum.COUNTER_SENSOR.getCode(),
                SensorTypeCodeEnum.TEMPERATURE_AND_HUMIDITY_SENSOR.getCode()
        };

        return sensorMapper.screenList(
                new Page<>(currentPage, pageSize),
                FacilitiesTypeEnum.CUBICLE.getCode(), FacilitiesTypeEnum.PRODUCE.getCode(),
                codeArray
        );
    }

    @Override
    public Page<SensorEntity> saftyList(int pageSize, int currentPage) {
        //名称（工位名称）、位置都是设施的
        int[] codeArray = new int[]{
                SensorTypeCodeEnum.WRISTBAND.getCode(),
                SensorTypeCodeEnum.TEMPERATURE_AND_HUMIDITY_SENSOR.getCode()
        };

        Page<SensorEntity> page = sensorMapper.safetyList(
                new Page<>(currentPage, pageSize),
                FacilitiesTypeEnum.SECURITY.getCode(),
                codeArray
        );
        for (SensorEntity entity : page.getRecords()) {
            QueryWrapper<AlarmEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda()
                    .eq(AlarmEntity::getFid, entity.getFid())
                    .orderByDesc(AlarmEntity::getCreateTime)
                    .orderByDesc(AlarmEntity::getAlarmId)
                    .last("limit 1");
            AlarmEntity alarmEntity = alarmMapper.selectOne(queryWrapper);
            entity.setDes(alarmEntity == null ? NORMAL : alarmEntity.getAlarmDes());
        }
        return page;
    }

    @Override
    public void addEntity(SensorEntity sensorEntity) {
        repeatNameCheck(sensorEntity);
        LambdaQueryWrapper<SensorEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SensorEntity::getEui, sensorEntity.getEui());
        SensorEntity entity = sensorMapper.selectOne(wrapper);
        if (entity != null) {
            throw new ResponseException(RespCodeEnum.SENSOR_EUI_DUPLICATE);
        }
        //设置设备类型，请求iot获取productkey
        setSensorType(sensorEntity);

        sensorMapper.insert(sensorEntity);
        //推送消息
        kafkaService.pushNewMessage(sensorEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.SENSOR_EQUIPMENT_ADD_MESSAGE);
    }

    /**
     * 设置采集器类型
     *
     * @param sensorEntity
     */
    private void setSensorType(SensorEntity sensorEntity) {
        try {
            List<IotDeviceFunctionDTO> functionDTOList = JacksonUtil.getResponseArray(
                    deviceService.getProductKeyByEuis(IotConstant.FUNCTION_TYPE_ATTRIBUTES, sensorEntity.getEui()), IotDeviceFunctionDTO.class);
            if (CollectionUtils.isEmpty(functionDTOList)) {
                return;
            }
            IotDeviceFunctionDTO iotDeviceFunctionDTO = functionDTOList.get(0);
            String productKey = iotDeviceFunctionDTO.getProductKey();

            List<SensorProductEntity> list = sensorProductService.lambdaQuery().like(SensorProductEntity::getProductKey, productKey).list();
            if (CollectionUtils.isEmpty(list)) {
                return;
            }
            SensorProductEntity sensorProductEntity = list.get(0);
            sensorEntity.setSensorType(sensorProductEntity.getSensorTypeCode());
            sensorEntity.setSensorTypeName(SensorTypeCodeEnum.getNameByCode(sensorProductEntity.getSensorTypeCode()));
        } catch (Exception e) {
            //设置采集器类型异常
            log.error("创建采集器设置类型异常", e);
        }
    }

    private void repeatNameCheck(SensorEntity sensorEntity) {
        QueryWrapper<SensorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SensorEntity::getName, sensorEntity.getName());
        if (count(queryWrapper) > 0) {
            throw new ResponseException(RespCodeEnum.SENSOR_NAME_DUPLICATE);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSensor(SensorEntity sensorEntity) {
        QueryWrapper<SensorEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(SensorEntity::getEui, sensorEntity.getEui());
        SensorEntity old = sensorMapper.selectOne(qw);
        if (!sensorEntity.getName().equals(old.getName())) {
            repeatNameCheck(sensorEntity);
        }
        //更新设备
        sensorEntity.setSensorTypeName(SensorTypeCodeEnum.getNameByCode(sensorEntity.getSensorType()));
        this.updateByEui(sensorEntity);
        if (sensorEntity.getSensorType() != null) {
            //更新绑定的设备类型
            UpdateWrapper<FacSensorEntity> updateWrapper = new UpdateWrapper<>();
            updateWrapper.lambda().eq(FacSensorEntity::getEui, sensorEntity.getEui());
            facSensorMapper.update(FacSensorEntity.builder().sensorType(sensorEntity.getSensorType()).build(), updateWrapper);
        }
        //推送消息
        kafkaService.pushNewMessage(sensorEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.SENSOR_EQUIPMENT_UPDATE_MESSAGE);
    }


    @Override
    public void sensorAccessNet(SensorEntity sensorEntity) {
        //如果传感器不存在则入网
        if (countByEui(sensorEntity.getEui()) == 0) {
            this.save(sensorEntity);
        } else {
            //更新设备状态信息
            this.updateByEui(sensorEntity);
        }
    }

    @Override
    public void measureMessage(SensorEntity sensorEntity) {
        //1、插入设备数据记录（心跳表）
        SensorRecordDocument build = getSensorRecordBySensorEntity(sensorEntity);
        /*try {
            sensorRecordMapper.insert(build);
        } catch (UncategorizedSQLException e) {
            //无分区时创建分区
            sensorMapper.addPartition();
            sensorRecordMapper.insert(build);
        }*/

        //使用mongodb存储
        SensorRecordDocument document = JSON.parseObject(JSON.toJSONString(build), SensorRecordDocument.class);
        mongoTemplate.insert(document);

        //设置缓存
        redisTemplate.opsForValue().set(RedisKeyPrefix.getLatestSensorRecordKey(sensorEntity.getEui()), JSON.toJSONString(build));
        updateSensorTable(sensorEntity);

    }

    @Override
    public void measureBatchMessage(List<SensorEntity> sensorEntities) {
        List<SensorRecordDocument> sensorRecordEntities = getSensorRecordEntitiesAndSaveRedis(sensorEntities);
        //使用mongodb存储
        String iotDataSave = businessConfigValueService.getValueByRedis(ConfigConstant.IOT_DATA_SAVE);
        //不是none则存入
        if (!ConfigConstant.IOT_DATA_SAVE_NONE.equals(iotDataSave)) {
            List<SensorRecordDocument> documents = JacksonUtil.convertArray(sensorRecordEntities, SensorRecordDocument.class);
            mongoTemplate.insertAll(documents);
        }
    }

    @Async
    @Override
    public void getSensorRecordEntitiesAndSaveRedisAsync(List<SensorEntity> sensorEntities) {
        getSensorRecordEntitiesAndSaveRedis(sensorEntities);
    }

    @Override
    public List<SensorRecordDocument> getSensorRecordEntitiesAndSaveRedis(List<SensorEntity> sensorEntities) {
        List<SensorRecordDocument> sensorRecordEntities = new ArrayList<>();
        for (SensorEntity sensorEntity : sensorEntities) {
            sensorRecordEntities.add(getSensorRecordBySensorEntity(sensorEntity));
            updateSensorTable(sensorEntity);
        }

        //设置缓存
        redisTemplate.executePipelined(new SessionCallback() {
            @Override
            public Object execute(RedisOperations operations) throws DataAccessException {
                for (SensorRecordDocument entity : sensorRecordEntities) {
                    redisTemplate.opsForValue().set(RedisKeyPrefix.getLatestSensorRecordKey(entity.getEui()), JSON.toJSONString(entity));
                }
                return null;
            }
        });
        return sensorRecordEntities;
    }


    @Override
    public List<SensorEntity> getListBySensorType(String sensorType) {
        List<SensorEntity> sensorEntities = this.lambdaQuery().eq(SensorEntity::getSensorTypeName, sensorType).list();
        return sensorEntities;
    }

    @Override
    public List<SensorEntity> getTableExistEnumList() {
        QueryWrapper<SensorEntity> wrapper = new QueryWrapper<>();
        wrapper.select("distinct sensor_type, sensor_type_name");
        return sensorMapper.selectList(wrapper);
    }

    @Override
    public List<SensorEntity> getByEuiNames(String euiNames) {
        LambdaQueryWrapper<SensorEntity> queryWrapper = new LambdaQueryWrapper<>();
        List<String> names = Arrays.asList(euiNames.split(Constant.SEP));
        if (!CollectionUtils.isEmpty(names)) {
            return new ArrayList<>();
        }
        queryWrapper.in(SensorEntity::getName, names);
        return this.list(queryWrapper);
    }

    @Override
    public void excelImport(MultipartFile file, String username) {
        //加锁
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.SENSOR_IMPORT_LOCK, new Date(), 5, TimeUnit.MINUTES);
        if (lockStatus == null || !lockStatus) {
            log.info("获取redis同步锁失败");
            throw new ResponseException(RespCodeEnum.IMPORT_OPREATION_NOT_RE);
        }
        ImportProgressDTO build = ImportProgressDTO.builder().progress(Double.valueOf(Constant.ZERO_VALUE)).build();
        redisTemplate.opsForValue().set(RedisKeyPrefix.SENSOR_IMPORT_PROGRESS, JSONObject.toJSONString(build), 5, TimeUnit.MINUTES);
        String fileName = file.getOriginalFilename();
        //1、判断导入文件的合法性
        ExcelUtil.checkImportExcelFile(file);
        try (InputStream inputStream = file.getInputStream()) {
            List<SensorImportDTO> deviceImports = EasyExcelUtil.read(inputStream, SensorImportDTO.class, 0, 2);
            dealDeviceImport(deviceImports);
            int successCount = (int) deviceImports.stream().filter(e -> StringUtils.isEmpty(e.getReason())).count();
            int totalCount = deviceImports.size();
            int failCount = totalCount - successCount;
            // 创建并上传日志
            String url = importProgressService.verifyResultToExcelUploadTo(deviceImports, SensorImportDTO.class, username);
            importDataRecordService.addImportProgress(RedisKeyPrefix.SENSOR_IMPORT_PROGRESS, "成功" + successCount + "条，" + "失败" + failCount + "条。", 1.0, true, url);
            //保存日志
            importDataRecordService.save(ImportDataRecordEntity.builder()
                    .importFileName(fileName)
                    .importType(ImportTypeEnum.SENSOR_IMPORT.getType())
                    .importTypeName(ImportTypeEnum.SENSOR_IMPORT.getTypeName())
                    .createBy(username)
                    .createTime(new Date())
                    .failNumber(failCount)
                    .successNumber(successCount)
                    .importTime(new Date())
                    .logUrl(url)
                    .operator(username).build());
        } catch (Exception e) {
            log.error("设备导入错误", e);
        } finally {
            redisTemplate.delete(RedisKeyPrefix.SENSOR_IMPORT_LOCK);
        }
    }

    private void dealDeviceImport(List<SensorImportDTO> sensorImports) {
        Date now = new Date();
        String username = userAuthenService.getUsername();
        for (SensorImportDTO dto : sensorImports) {
            SensorEntity sensor = SensorEntity.builder()
                    .eui(dto.getEui())
                    .name(dto.getName())
                    .sensorTypeName(dto.getSensorTypeName())
                    .place(dto.getPlace())
                    .remark(dto.getRemark())
                    .createTime(Objects.nonNull(dto.getCreateTime()) ? dto.getCreateTime() : new Date())
                    .createBy(username)
                    .updateTime(now)
                    .updateBy(username)
                    .build();
            StringBuilder reason = new StringBuilder();
            // 必填
            if (StringUtils.isEmpty(dto.getName())) {
                reason.append("采集设备名称不能为空;");
            }
            if (StringUtils.isEmpty(dto.getEui())) {
                reason.append("采集设备编码不能为空;");
            }
            if (StringUtils.isEmpty(dto.getSensorTypeName())) {
                reason.append("采集设备类型不能为空;");
            } else {
                Integer sensorTypeCode = SensorTypeCodeEnum.getCodeByNameInCommonEnum(dto.getSensorTypeName());
                if (Objects.isNull(sensorTypeCode)) {
                    reason.append("未找到该采集设备类型:").append(dto.getSensorTypeName()).append(";");
                } else {
                    sensor.setSensorType(sensorTypeCode);
                }
            }
            Long euiCount = this.lambdaQuery().eq(SensorEntity::getEui, dto.getEui()).count();
            if (euiCount > 0) {
                reason.append("采集设备编码重复;");
            }
            Long nameCount = this.lambdaQuery().eq(SensorEntity::getName, dto.getName()).count();
            if (nameCount > 0) {
                reason.append("采集设备名称重复;");
            }
            // 非必填
            if (StringUtils.isNotEmpty(dto.getMagNickname())) {
                List<SysUserEntity> users = sysUserService.getListByNickNames(Collections.singletonList(dto.getMagNickname()));
                Map<String, String> nickUserMap = users.stream().collect(Collectors.toMap(SysUserEntity::getNickname, SysUserEntity::getUsername, (v1, v2) -> v1));
                if (StringUtils.isNotEmpty(dto.getMagNickname())) {
                    if (!nickUserMap.containsKey(dto.getMagNickname())) {
                        reason.append("未找到该负责人员信息或已被禁用:").append(dto.getMagNickname()).append(";");
                    } else {
                        sensor.setMagName(nickUserMap.get(dto.getMagNickname()));
                        sensor.setMagNickname(dto.getMagNickname());
                    }
                }
            }
            // 最终保存
            if (StringUtils.isEmpty(reason)) {
                try {
                    addEntity(sensor);
                    dto.setImportResult("数据校验通过");
                } catch (Exception e) {
                    dto.setReason(e.getMessage());
                }
            } else {
                dto.setImportResult(reason.toString());
                dto.setReason(reason.toString());
            }
        }

    }

    private SensorRecordDocument getSensorRecordBySensorEntity(SensorEntity sensorEntity) {
        return SensorRecordDocument
                .builder()
                .eui(sensorEntity.getEui())
                .createTime(sensorEntity.getEventTime() != null ? sensorEntity.getEventTime() : new Date())
                .sensorValue(sensorEntity.getSensorValue())
                .des(sensorEntity.getDes())
                .initSensorValue(sensorEntity.getInitSensorValue())
                .build();
    }

    private void updateSensorTable(SensorEntity sensorEntity) {
        //该表不需要频繁更新，10分钟更新一次该表
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.UPDATE_SENSOR_LOCK + sensorEntity.getEui(), new Date(), 10, TimeUnit.MINUTES);
        if (lockStatus == null || !lockStatus) {
            return;
        }
        combineOldTarget(sensorEntity);
        updateByEui(sensorEntity);
        redisTemplate.opsForValue().set(RedisKeyPrefix.getSensorEntityKey(sensorEntity.getEui()), JSON.toJSONString(sensorEntity));
    }

    /**
     * 合并老的sensorValue
     *
     * @param sensorNew 最新的采集器值
     */
    private void combineOldTarget(SensorEntity sensorNew) {
        SensorEntity sensorOld = getByEui(sensorNew.getEui());
        List<SensorValueTemp> ValueOld;
        List<SensorValueTemp> ValueNew;
        try {
            ValueOld = JacksonUtil.parseObject(sensorOld.getSensorValue(), new TypeReference<List<SensorValueTemp>>() {
            });
            ValueNew = JacksonUtil.parseObject(sensorNew.getSensorValue(), new TypeReference<List<SensorValueTemp>>() {
            });
        } catch (Exception e) {
            log.error("采集器[eui:{}, name:{}]sensorValue转换异常. msg:{}", sensorNew.getEui(), sensorNew.getName(), e.getMessage());
            return;
        }
        if (ValueOld == null) {
            log.warn("采集器[eui:{}, name:{}] sensorValueOld为 null", sensorNew.getEui(), sensorNew.getName());
            ValueOld = Collections.emptyList();
        }
        if (ValueNew == null) {
            log.warn("采集器[eui:{}, name:{}] sensorValueNew为 null", sensorNew.getEui(), sensorNew.getName());
            ValueNew = Collections.emptyList();
        }
        Set<String> newEnameSet = ValueNew.stream().map(SensorValueTemp::getEname).collect(Collectors.toSet());
        List<SensorValueTemp> differentOld = ValueOld.stream().filter(e -> !newEnameSet.contains(e.getEname())).collect(Collectors.toList());
        // 最终值
        List<SensorValueTemp> sensorValueLast = Stream.concat(
                ValueNew.stream(),
                differentOld.stream()
        ).collect(Collectors.toList());
        sensorNew.setSensorValue(JacksonUtil.toJSONString(sensorValueLast));

    }

    @Override
    public void saveOrUpdateByEui(SensorEntity sensor) {
        UpdateWrapper<SensorEntity> updateWrapper = new UpdateWrapper<>();
        LambdaUpdateWrapper<SensorEntity> lambda = updateWrapper.lambda();
        lambda.eq(SensorEntity::getEui, sensor.getEui());
        SensorEntity one = getOne(lambda);
        if (one == null) {
            save(sensor);
        } else {
            sensor.setId(one.getId());
            updateById(sensor);
        }
    }

    @Override
    public SensorEntity getByFid(Integer fid) {
        QueryWrapper<SensorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SensorEntity::getFid, fid);
        return this.getOne(queryWrapper);
    }

    @Override
    public boolean sensorExist(String eui) {
        return countByEui(eui) > 0;
    }


    /**
     * 获取接近的取最高位整形数字的出现次数
     *
     * @param list
     * @return
     */
    private Map<String, Integer> nearDateTimes(List<Date> list) {
        //获取相邻数据的差值
        Iterator<Date> iterator = list.iterator();
        List<Long> intervalTime = new ArrayList<>();
        //当前数字
        Date currentTime = null;
        //相邻的下一个数字
        Date nextTime;
        while (iterator.hasNext()) {
            nextTime = iterator.next();
            if (currentTime != null) {
                intervalTime.add(currentTime.getTime() - nextTime.getTime());
            }
            //计算一次当前值则被相邻的下一个值替换进行下一轮计算
            currentTime = nextTime;
        }
        Iterator<Long> iterator1 = intervalTime.iterator();
        //存储相近的数值出现次数
        Map<String, Integer> map = new HashMap<>();
        //存储当前值
        Long currentTime1;
        //当前值的长度
        int length;
        //当前值前两位
        double hightTwoInt;
        //接近的最高位整数值的字符串类型比如1231231000为1000000000，1500934000为2000000000
        String key;
        while (iterator1.hasNext()) {
            currentTime1 = iterator1.next();
            length = String.valueOf(currentTime1).length();
            hightTwoInt = currentTime1 / Math.pow(10, (length - 2));
            key = String.valueOf(Double.valueOf(Math.rint(hightTwoInt / 10)).intValue() * Double.valueOf(Math.pow(10, length - 1)).longValue());
            if (map.get(key) != null) {
                map.replace(key, map.get(key) + 1);
            } else {
                map.put(key, 1);
            }
        }
        return map;
    }

    private long countByEui(String eui) {
        QueryWrapper<SensorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SensorEntity::getEui, eui);
        return count(queryWrapper);
    }

    private void updateByEui(SensorEntity sensorEntity) {
        QueryWrapper<SensorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SensorEntity::getEui, sensorEntity.getEui());
        this.update(sensorEntity, queryWrapper);
    }


    @Override
    public SensorEntity getByEui(String eui) {
        QueryWrapper<SensorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SensorEntity::getEui, eui);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<SensorEntity> getListByEuis(List<String> euis) {
        if (CollectionUtils.isEmpty(euis)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<SensorEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(SensorEntity::getEui, euis);
        return this.list(wrapper);
    }

    @Override
    public List<SensorEntity> listAll(String eui, String name, String sensorType) {
        StringBuilder sb = new StringBuilder();

        if (StringUtils.isNotBlank(sensorType)) {
            String[] split = sensorType.split(Constant.SEP);
            for (String str : split) {
                if (StringUtils.isNotBlank(str)) {
                    sb.append(str).append(Constant.SEP);
                }
            }
            sb.deleteCharAt(sb.length() - 1);
        }

        // 调用mapper的全量查询方法
        List<SensorEntity> list = sensorMapper.sensorListAll(eui, name, sb.toString());
        showName(list);
        return list;
    }

}
