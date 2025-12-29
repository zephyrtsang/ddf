package com.yelink.dfs.service.impl.target;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.device.DevicesStateEnum;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.constant.target.JingzhiVectorEnum;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.constant.target.TargetConst;
import com.yelink.dfs.constant.target.TargetDataTypeEnum;
import com.yelink.dfs.constant.target.TargetMethodEnum;
import com.yelink.dfs.constant.target.TargetModelDataSourceTypeEnum;
import com.yelink.dfs.constant.target.TargetTypeEnum;
import com.yelink.dfs.entity.common.ExtRequestReq;
import com.yelink.dfs.entity.common.TableEntity;
import com.yelink.dfs.entity.common.TableIndexEntity;
import com.yelink.dfs.entity.common.TargetGroupModelBatchUpdateDTO;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.sys.dto.DataPageDTO;
import com.yelink.dfs.entity.sys.dto.ReturnSqlDTO;
import com.yelink.dfs.entity.sys.dto.SelectSqlDTO;
import com.yelink.dfs.entity.sys.dto.TableCreateOrUpdateDTO;
import com.yelink.dfs.entity.sys.dto.TableDeleteDTO;
import com.yelink.dfs.entity.sys.dto.TableFieldDTO;
import com.yelink.dfs.entity.sys.dto.TableIndexDTO;
import com.yelink.dfs.entity.sys.vo.DataPageVO;
import com.yelink.dfs.entity.target.CombineTargetEntity;
import com.yelink.dfs.entity.target.CounterTargetConfigEntity;
import com.yelink.dfs.entity.target.DeviceEnergyConfigEntity;
import com.yelink.dfs.entity.target.TargetDictEntity;
import com.yelink.dfs.entity.target.TargetMethodEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.TargetModelTableRelatedEntity;
import com.yelink.dfs.entity.target.TargetModelTagEntity;
import com.yelink.dfs.entity.target.TargetStatusFormulaEntity;
import com.yelink.dfs.entity.target.TargetTagEntity;
import com.yelink.dfs.entity.target.TargetThresholdEntity;
import com.yelink.dfs.entity.target.dto.BatchUpdateTargetModelDTO;
import com.yelink.dfs.entity.target.dto.JingzhiTableStatusDTO;
import com.yelink.dfs.entity.target.dto.TargetGroupDeleteDTO;
import com.yelink.dfs.entity.target.dto.TargetGroupInsertDTO;
import com.yelink.dfs.entity.target.dto.TargetGroupUpdateDTO;
import com.yelink.dfs.entity.target.dto.TargetImportDTO;
import com.yelink.dfs.entity.target.dto.TargetImportReqDTO;
import com.yelink.dfs.entity.target.dto.TargetImportResDTO;
import com.yelink.dfs.entity.target.record.RecordDevicePauseEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceRunEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceStateEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceUtilizationEntity;
import com.yelink.dfs.entity.target.record.RecordLineEfficiencyEntity;
import com.yelink.dfs.entity.target.record.RecordLineOeeEntity;
import com.yelink.dfs.entity.target.record.RecordLinePerformanceEntity;
import com.yelink.dfs.entity.target.record.RecordLineTimeEfficiencyEntity;
import com.yelink.dfs.entity.target.record.RecordLineYieldEntity;
import com.yelink.dfs.entity.target.vo.TableColumnDefineVO;
import com.yelink.dfs.mapper.model.ModelMapper;
import com.yelink.dfs.mapper.sys.TableMapper;
import com.yelink.dfs.mapper.target.TargetModelMapper;
import com.yelink.dfs.mapper.target.TargetThresholdMapper;
import com.yelink.dfs.open.v1.aksk.dto.OpenApiDTO;
import com.yelink.dfs.open.v1.device.dto.IotDeviceFunctionDTO;
import com.yelink.dfs.open.v1.metrics.dto.TargetGroupCreateDTO;
import com.yelink.dfs.open.v1.metrics.dto.TargetGroupViewInsertDTO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.device.DeviceSensorService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.device.IndicatorService;
import com.yelink.dfs.service.energy.manage.DeviceEnergyConsumptionService;
import com.yelink.dfs.service.energy.manage.DeviceGasConsumptionService;
import com.yelink.dfs.service.model.FacCalEuiService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.mongodb.MongodbService;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfs.service.order.RecordDeviceDayCountService;
import com.yelink.dfs.service.sys.TableIndexService;
import com.yelink.dfs.service.sys.TableService;
import com.yelink.dfs.service.target.ApiTransformService;
import com.yelink.dfs.service.target.CombineTargetService;
import com.yelink.dfs.service.target.CounterTargetConfigService;
import com.yelink.dfs.service.target.DeviceEnergyConfigService;
import com.yelink.dfs.service.target.TargetAlarmService;
import com.yelink.dfs.service.target.TargetDictService;
import com.yelink.dfs.service.target.TargetMethodService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.service.target.TargetModelTableRelatedService;
import com.yelink.dfs.service.target.TargetModelTagService;
import com.yelink.dfs.service.target.TargetStatusFormulaService;
import com.yelink.dfs.service.target.record.RecordDevicePauseService;
import com.yelink.dfs.service.target.record.RecordDeviceRunService;
import com.yelink.dfs.service.target.record.RecordDeviceStateService;
import com.yelink.dfs.service.target.record.RecordDeviceUtilizationService;
import com.yelink.dfs.service.target.record.RecordLineEfficiencyService;
import com.yelink.dfs.service.target.record.RecordLineOeeService;
import com.yelink.dfs.service.target.record.RecordLinePerformanceService;
import com.yelink.dfs.service.target.record.RecordLineTimeEfficiencyService;
import com.yelink.dfs.service.target.record.RecordLineYieldService;
import com.yelink.dfs.utils.ExtApiUtil;
import com.yelink.dfs.utils.FileUtil;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.constant.OpenApiEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.vo.ScreenTargetModelVo;
import com.yelink.inner.constant.iot.IotConstant;
import com.yelink.metrics.api.dto.MetricsUpsertDTO;
import com.yelink.metrics.api.dto.TargetDTO;
import com.yelink.metrics.api.dto.TriggerCallbackDTO;
import com.yelink.metrics.core.constant.enums.DateSourceType;
import com.yelink.metrics.core.constant.enums.FrequencyUnit;
import com.yelink.oplog.constant.OperationType;
import com.yelink.oplog.manual.OpLogManualRecorder;
import com.yelink.oplog.manual.OpLogRecordRequest;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-06 16:13
 */
@Service
@Slf4j
public class TargetModelServiceImpl extends ServiceImpl<TargetModelMapper, TargetModelEntity> implements TargetModelService, CommandLineRunner {

    private static final String M = "m";
    private static final String MIN = "分钟";
    private static final String S = "s";
    private static final String SECOND = "秒";
    private static final String H = "h";
    private static final String HOUR = "小时";
    private static final String DEVICE = "device";
    private static final String METHOD_CNAME = "自动采集";
    private static final Integer ZERO = 0;
    private static final String SHEET_NAME = "自动采集指标历史记录";
    private static final String IOT = "iot", AUTO = "自动", MANUAL = "手动";
    private static final String TARGET_NAME_PATTERN = "^[a-zA-Z0-9_]*$";
    private static CopyOnWriteArrayList<TargetModelEntity> targetModelEntities = new CopyOnWriteArrayList<>();
    private static ConcurrentHashMap<String, TargetModelEntity> targetNameMap = new ConcurrentHashMap<>();
    private static ConcurrentHashMap<String, TargetModelEntity> targetModelMap = new ConcurrentHashMap<>();

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private TargetThresholdMapper targetThresholdMapper;
    @Autowired
    private TargetDictService targetDictService;
    @Autowired
    private DictService dictService;
    @Autowired
    private TargetMethodService targetMethodService;
    @Autowired
    private RecordLineOeeService recordLineOeeService;
    @Autowired
    private RecordLineEfficiencyService recordLineEfficiencyService;
    @Autowired
    private RecordLineTimeEfficiencyService recordLineTimeEfficiencyService;
    @Autowired
    private RecordLinePerformanceService recordLinePerformanceService;
    @Autowired
    private RecordLineYieldService recordLineYieldService;
    // 设备相关指标
    @Autowired
    private RecordDeviceStateService recordDeviceStateService;
    @Autowired
    private RecordDeviceRunService recordDeviceRunService;
    @Autowired
    private RecordDevicePauseService recordDevicePauseService;
    @Autowired
    private RecordDeviceUtilizationService recordDeviceUtilizationService;
    @Autowired
    private IndicatorService indicatorService;
    @Autowired
    private CombineTargetService combineTargetService;
    @Autowired
    private DeviceEnergyConsumptionService deviceEnergyConsumptionService;
    @Autowired
    private DeviceGasConsumptionService deviceGasConsumptionService;
    @Autowired
    private TargetStatusFormulaService targetStatusFormulaService;
    @Autowired
    private ModelMapper modelMapper;
    @Resource
    private OpLogManualRecorder opLogManualRecorder;
    @Autowired
    private ModelService modelService;
    @Resource
    @Lazy
    private CommonService commonService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private DeviceEnergyConfigService deviceEnergyConfigService;
    @Resource
    private RedissonClient redissonClient;
    @Resource
    private TargetModelTagService targetModelTagService;
    @Resource
    private MongodbService mongodbService;
    @Resource
    private TableService tableService;
    @Resource
    private TargetModelTableRelatedService targetModelTableRelatedService;
    @Resource
    private TableIndexService tableIndexService;
    @Autowired
    DataSourceTransactionManager dataSourceTransactionManager;
    @Autowired
    TransactionDefinition transactionDefinition;
    @Resource
    private ApiTransformService apiTransformService;
    @Resource
    private DeviceSensorService deviceSensorService;
    @Resource
    private TargetAlarmService targetAlarmService;
    @Resource
    private TableMapper tableMapper;
    @Resource
    private CounterTargetConfigService counterTargetConfigService;
    @Resource
    private JdbcTemplate jdbcTemplate; // 用于执行动态SQL（可选）
    @Resource
    private OpenApiConfigService openApiConfigService;

    @Override
    public JSONObject getHistory(String targetName, Integer instanceId, Integer current, Integer size) {
        // 创建Json对象
        JSONObject object = new JSONObject();
        LinkedHashMap<String, String> map = new LinkedHashMap<>();
        // 产线的指标
        if (targetName.equals(TargetMethodEnum.LINE_OEE.getTargetName())) {
            LambdaQueryWrapper<RecordLineOeeEntity> lineOeeWrapper = new LambdaQueryWrapper<>();
            lineOeeWrapper.eq(RecordLineOeeEntity::getLineId, instanceId)
                    .orderByDesc(RecordLineOeeEntity::getTime)
                    .orderByDesc(RecordLineOeeEntity::getId);
            Page<RecordLineOeeEntity> page = recordLineOeeService.page(new Page<>(current, size), lineOeeWrapper);
            map.put("oee", ColumnUtil.getField(RecordLineOeeEntity::getOee));
            map.put("时间", ColumnUtil.getField(RecordLineOeeEntity::getTime));
            object.put("list", page);
            object.put("title", map);
            return object;
        } else if (targetName.equals(TargetMethodEnum.LINE_EFFICIENCY.getTargetName())) {
            LambdaQueryWrapper<RecordLineEfficiencyEntity> lineEfficiencyWrapper = new LambdaQueryWrapper<>();
            lineEfficiencyWrapper.eq(RecordLineEfficiencyEntity::getLineId, instanceId)
                    .orderByDesc(RecordLineEfficiencyEntity::getTime)
                    .orderByDesc(RecordLineEfficiencyEntity::getId);
            Page<RecordLineEfficiencyEntity> page = recordLineEfficiencyService.page(new Page<>(current, size), lineEfficiencyWrapper);
            map.put("工作效率(个数/时长)", ColumnUtil.getField(RecordLineEfficiencyEntity::getEfficiency));
            map.put("时间", ColumnUtil.getField(RecordLineEfficiencyEntity::getTime));
            object.put("list", page);
            object.put("title", map);
            return object;
        } else if (targetName.equals(TargetMethodEnum.LINE_TIME_EFFICIENCY.getTargetName())) {
            LambdaQueryWrapper<RecordLineTimeEfficiencyEntity> lineTimeEfficiencyWrapper = new LambdaQueryWrapper<>();
            lineTimeEfficiencyWrapper.eq(RecordLineTimeEfficiencyEntity::getLineId, instanceId)
                    .orderByDesc(RecordLineTimeEfficiencyEntity::getTime)
                    .orderByDesc(RecordLineTimeEfficiencyEntity::getId);
            Page<RecordLineTimeEfficiencyEntity> page = recordLineTimeEfficiencyService.page(new Page<>(current, size), lineTimeEfficiencyWrapper);
            map.put("时间利用率(产线运行时长/理论每天产线工作时长)", ColumnUtil.getField(RecordLineTimeEfficiencyEntity::getEfficiency));
            map.put("时间", ColumnUtil.getField(RecordLineTimeEfficiencyEntity::getTime));
            object.put("list", page);
            object.put("title", map);
            return object;
        } else if (targetName.equals(TargetMethodEnum.LINE_PERFORMANCE.getTargetName())) {
            LambdaQueryWrapper<RecordLinePerformanceEntity> linePerformanceWrapper = new LambdaQueryWrapper<>();
            linePerformanceWrapper.eq(RecordLinePerformanceEntity::getLineId, instanceId)
                    .orderByDesc(RecordLinePerformanceEntity::getTime)
                    .orderByDesc(RecordLinePerformanceEntity::getId);
            Page<RecordLinePerformanceEntity> page = recordLinePerformanceService.page(new Page<>(current, size), linePerformanceWrapper);
            map.put("性能利用率", ColumnUtil.getField(RecordLinePerformanceEntity::getPerformance));
            map.put("时间", ColumnUtil.getField(RecordLinePerformanceEntity::getTime));
            object.put("list", page);
            object.put("title", map);
            return object;
        } else if (targetName.equals(TargetMethodEnum.LINE_YIELD.getTargetName())) {
            LambdaQueryWrapper<RecordLineYieldEntity> lineYieldWrapper = new LambdaQueryWrapper<>();
            lineYieldWrapper.eq(RecordLineYieldEntity::getLineId, instanceId)
                    .orderByDesc(RecordLineYieldEntity::getTime)
                    .orderByDesc(RecordLineYieldEntity::getId);
            Page<RecordLineYieldEntity> page = recordLineYieldService.page(new Page<>(current, size), lineYieldWrapper);
            map.put("成品率", ColumnUtil.getField(RecordLineYieldEntity::getYield));
            map.put("时间", ColumnUtil.getField(RecordLineYieldEntity::getTime));
            object.put("list", page);
            object.put("title", map);
            return object;
        }/* else if (targetName.equals(TargetMethodEnum.LINE_INPUT.getTargetName())) {
            LambdaQueryWrapper<RecordLineInputOutputOrderEntity> lineInputOutputWrapper = new LambdaQueryWrapper<>();
            lineInputOutputWrapper.eq(RecordLineInputOutputOrderEntity::getLineId, instanceId)
                    .orderByDesc(RecordLineInputOutputOrderEntity::getTime);
            Page<RecordLineInputOutputOrderEntity> page = recordLineInputOutputOrderService.page(new Page<>(current, size), lineInputOutputWrapper);
            map.put("产线投入量", ColumnUtil.getField(RecordLineInputOutputOrderEntity::getInput));
            map.put("时间", ColumnUtil.getField(RecordLineInputOutputOrderEntity::getTime));
            object.put("list", page);
            object.put("title", map);
            return object;
        }*/
        // 设备的指标
        else if (targetName.equals(TargetMethodEnum.DEVICE_STATE_BY_SELECTED.getTargetName())) {
            LambdaQueryWrapper<RecordDeviceStateEntity> deviceStateWrapper = new LambdaQueryWrapper<>();
            deviceStateWrapper.eq(RecordDeviceStateEntity::getDeviceId, instanceId)
                    .orderByDesc(RecordDeviceStateEntity::getTime)
                    .orderByDesc(RecordDeviceStateEntity::getId);
            Page<RecordDeviceStateEntity> page = recordDeviceStateService.page(new Page<>(current, size), deviceStateWrapper);
            for (RecordDeviceStateEntity recordDeviceStateEntity : page.getRecords()) {
                String nameByCode = DevicesStateEnum.getNameByCode(recordDeviceStateEntity.getState());
                recordDeviceStateEntity.setStateName(nameByCode);
            }
            map.put("状态", ColumnUtil.getField(RecordDeviceStateEntity::getStateName));
            map.put("时间", ColumnUtil.getField(RecordDeviceStateEntity::getTime));
            object.put("list", page);
            object.put("title", map);
            return object;
        } else if (targetName.equals(TargetMethodEnum.DEVICE_RUNNING_DURATION_BY_STATE.getTargetName())) {
            LambdaQueryWrapper<RecordDeviceRunEntity> deviceRunWrapper = new LambdaQueryWrapper<>();
            deviceRunWrapper.eq(RecordDeviceRunEntity::getDeviceId, instanceId)
                    .orderByDesc(RecordDeviceRunEntity::getTime)
                    .orderByDesc(RecordDeviceRunEntity::getId);
            Page<RecordDeviceRunEntity> page = recordDeviceRunService.page(new Page<>(current, size), deviceRunWrapper);
            map.put("工位运行时长（分钟）", ColumnUtil.getField(RecordDeviceRunEntity::getRunning));
            map.put("时间", ColumnUtil.getField(RecordDeviceRunEntity::getTime));
            object.put("list", page);
            object.put("title", map);
            return object;
        } else if (targetName.equals(TargetMethodEnum.DEVICE_PAUSE_DURATION_BY_STATE.getTargetName())) {
            LambdaQueryWrapper<RecordDevicePauseEntity> devicePauseWrapper = new LambdaQueryWrapper<>();
            devicePauseWrapper.eq(RecordDevicePauseEntity::getDeviceId, instanceId)
                    .orderByDesc(RecordDevicePauseEntity::getTime)
                    .orderByDesc(RecordDevicePauseEntity::getId);
            Page<RecordDevicePauseEntity> page = recordDevicePauseService.page(new Page<>(current, size), devicePauseWrapper);
            map.put("工位暂停时长（分钟）", ColumnUtil.getField(RecordDevicePauseEntity::getPause));
            map.put("时间", ColumnUtil.getField(RecordDevicePauseEntity::getTime));
            object.put("list", page);
            object.put("title", map);
            return object;
        } else if (targetName.equals(TargetMethodEnum.DEVICE_OEE_BY_STATE.getTargetName())) {
            LambdaQueryWrapper<RecordDeviceUtilizationEntity> deviceOeeWrapper = new LambdaQueryWrapper<>();
            deviceOeeWrapper.eq(RecordDeviceUtilizationEntity::getDeviceId, instanceId)
                    .orderByDesc(RecordDeviceUtilizationEntity::getTime)
                    .orderByDesc(RecordDeviceUtilizationEntity::getId);
            Page<RecordDeviceUtilizationEntity> page = recordDeviceUtilizationService.page(new Page<>(current, size), deviceOeeWrapper);
            map.put("设备稼动率", ColumnUtil.getField(RecordDeviceUtilizationEntity::getUtilization));
            map.put("时间", ColumnUtil.getField(RecordDeviceUtilizationEntity::getTime));
            object.put("list", page);
            object.put("title", map);
            return object;
        }
        return null;
    }

    private void checkFrequency(Integer frequency, String frequencyUnit) {
        if (frequency != null && frequency < 5 && Constant.SECOND.equals(frequencyUnit)) {
            throw new ResponseException("计算周期不能小于5s");
        }
    }

    @Override
    public void updateEntityById(TargetModelEntity entity) {
        this.verifyData(entity.getTargetName());
        this.checkFrequency(entity.getFrequency(), entity.getFrequencyUnit());
        TargetModelEntity old = getById(entity.getId());
        //设备计数指标更新逻辑
        updateSpecialDeviceTarget(entity);

        LambdaUpdateWrapper<TargetModelEntity> updateWrapper = new LambdaUpdateWrapper<>();
        //判断指标名称是否为设备工作状态，若为设备工作状态，修改配置公式，否则不做修改
        if (entity.getTargetName().equals(TargetConst.DEVICE_STATE) && entity.getMethodName().equals(MethodConst.DEVICE_STATE_BY_DEFINITION)) {
            updateWrapper.eq(TargetModelEntity::getId, entity.getId())
                    .set(TargetModelEntity::getRunTargetStatusFormula, entity.getRunTargetStatusFormula())
                    .set(TargetModelEntity::getNotRunTargetStatusFormula, entity.getNotRunTargetStatusFormula())
                    .set(TargetModelEntity::getStopTargetStatusFormula, entity.getStopTargetStatusFormula());
            //根据modelId、targetId和状态，删除指标模型与配置状态公式的关联表
            targetStatusFormulaService.removeByTargetId(entity.getModelId());
            //获取状态公式的map、添加指标模型与状态公式的关联表数据
            getStatusMapAndSaveFormulaEntity(entity);
        }
        updateWrapper.eq(TargetModelEntity::getId, entity.getId())
                .set(TargetModelEntity::getModelId, entity.getModelId())
                .set(TargetModelEntity::getFrequency, entity.getFrequency())
                .set(TargetModelEntity::getMethodName, entity.getMethodName())
                .set(TargetModelEntity::getTargetCnname, entity.getTargetCnname())
                .set(TargetModelEntity::getCreateTime, entity.getCreateTime())
                .set(TargetModelEntity::getMethodCname, entity.getMethodCname())
                .set(TargetModelEntity::getMultipleChoice, entity.getMultipleChoice())
                .set(TargetModelEntity::getUnit, entity.getUnit())
                .set(TargetModelEntity::getFrequencyUnit, entity.getFrequencyUnit())
//                .set(TargetModelEntity::getIsCountTarget, entity.getIsCountTarget())
                .set(TargetModelEntity::getUpdateTime, entity.getUpdateTime())
                .set(TargetModelEntity::getDataType, entity.getDataType())
                .set(TargetModelEntity::getDataDecimalPoint, entity.getDataDecimalPoint())
                .set(TargetModelEntity::getRemark, entity.getRemark())
        ;
        update(updateWrapper);
        // 更新标签
        targetModelTagService.removeByTargetModelId(entity.getId());
        saveTargetModelTag(entity);

//        targetDictService.update(
//                TargetDictEntity.builder().targetType(entity.getTargetType()).build(),
//                new QueryWrapper<TargetDictEntity>().lambda().eq(TargetDictEntity::getTargetName, entity.getTargetName())
//        );

        //如果更新的是设备类型
        ModelEntity model = modelMapper.selectById(entity.getModelId());
        if (model.getType().equals(ModelEnum.DEVICE.getType())) {
            FacCalEuiService facCalEuiService = SpringUtil.getBean(FacCalEuiService.class);
            facCalEuiService.refreshByDeviceModelId(entity.getModelId());
        }
        //删除该模型该指标存在的标志
        redisTemplate.delete(RedisKeyPrefix.getTargetModelExistKey(old.getMethodName()));
    }

    private void saveTargetModelTag(TargetModelEntity entity) {
        List<TargetTagEntity> targetTags = entity.getTargetTags();
        if (!CollectionUtils.isEmpty(targetTags)) {
            List<TargetModelTagEntity> targetModelTags = targetTags.stream()
                    .map(e -> TargetModelTagEntity.builder().targetTagCode(e.getCode()).targetModelId(entity.getId()).build())
                    .collect(Collectors.toList());
            targetModelTagService.saveBatch(targetModelTags);
        }
    }

    /**
     * 添加内置的需要作特殊处理的指标
     * 设备产量，需要选择计算产量指标
     * 设备能耗，需要选择计算能耗的指标
     *
     * @param entity
     */
    private void updateSpecialDeviceTarget(TargetModelEntity entity) {
        String targetName = entity.getTargetName();

        if (targetName.equals(TargetConst.DEVICE_DAY_COUNT)) {
            //如果设置计数指标，则先把其他计数指标清除，一个模型只有一个计数指标
            counterTargetConfigService.lambdaUpdate()
                    .eq(CounterTargetConfigEntity::getModelId, entity.getModelId())
                    .eq(CounterTargetConfigEntity::getCountObject, Constant.REPORT_LINE)
                    .remove();

            if (entity.getCountTargetModelId() != null) {
                TargetModelEntity countTargetModel = this.getById(entity.getCountTargetModelId());
                counterTargetConfigService.save(
                        CounterTargetConfigEntity.builder()
                                .relateTargetName(countTargetModel.getTargetName())
                                .modelId(entity.getModelId())
                                .targetModelId(countTargetModel.getId())
                                .countObject(Constant.REPORT_LINE)
                                .build()
                );
            }
            //刷新计数指标缓存
            resetCountTargetCache();
        } else if (targetName.equals(TargetConst.DEVICE_DAY_UNQUALIFIED)) {
            //如果设置计数指标，则先把其他计数指标清除，一个模型只有一个计数指标
            counterTargetConfigService.lambdaUpdate()
                    .eq(CounterTargetConfigEntity::getModelId, entity.getModelId())
                    .eq(CounterTargetConfigEntity::getCountObject, Constant.UNQUALIFIED_LINE)
                    .remove();

            if (entity.getCountTargetModelId() != null) {
                TargetModelEntity countTargetModel = this.getById(entity.getCountTargetModelId());
                counterTargetConfigService.save(
                        CounterTargetConfigEntity.builder()
                                .relateTargetName(countTargetModel.getTargetName())
                                .modelId(entity.getModelId())
                                .targetModelId(countTargetModel.getId())
                                .countObject(Constant.UNQUALIFIED_LINE)
                                .build()
                );
            }
            //刷新计数指标缓存
            resetCountTargetCache();
        } else if (targetName.equals(TargetConst.DAILY_ENERGY_CONSUMPTION)) {
            if (entity.getEnergyTargetModelId() == null) {
                return;
            }
            TargetModelEntity modelEntity = this.getById(entity.getEnergyTargetModelId());

            DeviceEnergyConfigEntity one = deviceEnergyConfigService.lambdaQuery()
                    .eq(DeviceEnergyConfigEntity::getModelId, entity.getModelId())
                    .eq(DeviceEnergyConfigEntity::getType, DeviceEnergyConfigServiceImpl.TYPE_ENERGY).one();
            if (one == null) {
                one = DeviceEnergyConfigEntity.builder()
                        .modelId(entity.getModelId())
                        .targetName(modelEntity.getTargetName())
                        .type(DeviceEnergyConfigServiceImpl.TYPE_ENERGY)
                        .createTime(new Date())
                        .build();
                deviceEnergyConfigService.save(one);
            } else {
                one.setTargetName(modelEntity.getTargetName());
                deviceEnergyConfigService.updateById(one);
            }

            redisTemplate.delete(RedisKeyPrefix.getDeviceEnergyConfigKey(entity.getModelId()));
        }
    }

    @Override
    public List<String> getCountTargetByEui(String eui) {
        String countSensorKey = RedisKeyPrefix.COUNT_SENSOR + eui;
        List<String> targetNames = (List) redisTemplate.opsForValue().get(countSensorKey);
        if (!CollectionUtils.isEmpty(targetNames)) {
            return targetNames;
        }
        List<Integer> deviceIds = deviceSensorService.getDeviceIdsBySensor(eui);
        if (!CollectionUtils.isEmpty(deviceIds)) {
            DeviceEntity deviceEntity = deviceService.lambdaQuery().select(DeviceEntity::getModelId).eq(DeviceEntity::getDeviceId, deviceIds.get(0)).one();
            targetNames = counterTargetConfigService.lambdaQuery()
                    .select(CounterTargetConfigEntity::getRelateTargetName)
                    .eq(CounterTargetConfigEntity::getModelId, deviceEntity.getModelId())
                    .list().stream().map(CounterTargetConfigEntity::getRelateTargetName).collect(Collectors.toList());
        }
        if (CollectionUtils.isEmpty(targetNames)) {
            targetNames = new ArrayList<>();
            return targetNames;
        }
        redisTemplate.opsForValue().set(countSensorKey, targetNames);
        return targetNames;
    }

    @Override
    public void resetCountTargetCache() {
        redisTemplate.delete(redisTemplate.keys(RedisKeyPrefix.COUNT_SENSOR + "*"));
    }

    /**
     * 获取状态公式的map和添加指标模型与状态公式的关联表数据
     *
     * @param entity
     */
    private void getStatusMapAndSaveFormulaEntity(TargetModelEntity entity) {
        //2.查询运行状态与对应的状态公式的map集合
        getTargetRunStatusFormulaByRunMap(entity);
        targetStatusFormulaService.saveBatch(entity.getTargetRunStatusFormulaList());
        //3.查询待机状态与对应的状态公式的map集合
        getTargetNotRunStatusFormulaByNotRunMap(entity);
        targetStatusFormulaService.saveBatch(entity.getTargetNotRunStatusFormulaList());
        //4.查询停机状态与对应的状态公式的map集合
        getTargetStopStatusFormulaByStopMap(entity);
        targetStatusFormulaService.saveBatch(entity.getTargetStopStatusFormulaList());
    }

    @Override
    public void updateManualEntityById(DictEntity entity, String username) {
        if (entity != null) {
            this.verifyData(entity.getCode());
            LambdaUpdateWrapper<DictEntity> updateWrapper = new LambdaUpdateWrapper<>();
            Date date = new Date();
            updateWrapper.eq(DictEntity::getId, entity.getId())
                    .set(DictEntity::getName, entity.getName())
                    .set(DictEntity::getCode, entity.getCode())
                    .set(DictEntity::getUnit, entity.getUnit())
                    .set(DictEntity::getDes, entity.getDes())
                    .set(DictEntity::getUpdateTime, date)
                    .set(DictEntity::getType, entity.getType())
                    .set(DictEntity::getUpdateBy, username);
            dictService.update(updateWrapper);
        }

    }


    @Override
    public Page<TargetModelEntity> getList(Integer modelId, Integer deviceId, Integer current, Integer size) {
        QueryWrapper<TargetModelEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(TargetModelEntity::getModelId, modelId);
        if (current != null && size != null) {
            Page<TargetModelEntity> page = page(new Page<>(current, size), wrapper);
            List<TargetModelEntity> list = page.getRecords();
            setTargetType(list);
            setFrequencyUnit(list);
            setAlarmCondition(list, deviceId, modelId);
            return page;
        }
        List<TargetModelEntity> list = list(wrapper);
        setFrequencyUnit(list);
        setTargetType(list);
        setAlarmCondition(list, deviceId, modelId);
        Page<TargetModelEntity> page = new Page<>(1, list.size(), list.size());
        page.setRecords(list);
        return page;
    }

    /**
     * 设置采集单位
     *
     * @param list
     */
    private void setFrequencyUnit(List<TargetModelEntity> list) {
        list.forEach(o -> {
            String frequencyUnit = o.getFrequencyUnit();
            if (M.equals(frequencyUnit)) {
                o.setFrequencyUnitName(MIN);
            } else if (S.equals(frequencyUnit)) {
                o.setFrequencyUnitName(SECOND);
            } else if (H.equals(frequencyUnit)) {
                o.setFrequencyUnitName(HOUR);
            }
        });

    }

    /**
     * 给前端set指标类型、单位
     *
     * @param list
     */
    private void setTargetType(List<TargetModelEntity> list) {
        list.forEach(targetModelEntity -> {
            QueryWrapper<TargetDictEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(TargetDictEntity::getTargetName, targetModelEntity.getTargetName());
            List<TargetDictEntity> targetDictEntities = targetDictService.list(queryWrapper);
            targetDictEntities.forEach(targetDictEntity -> {
                targetModelEntity.setTargetType(targetDictEntity.getTargetType());
                targetModelEntity.setUnit(targetDictEntity.getUnit());
            });
        });
    }

    private void setAlarmCondition(List<TargetModelEntity> list, Integer deviceId, Integer modelId) {
        if (deviceId != null) {
            //获取上限  下限
            list.forEach(targetModelEntity -> {
                QueryWrapper<TargetThresholdEntity> wrapper = new QueryWrapper<>();
                wrapper.lambda().eq(TargetThresholdEntity::getTargetName, targetModelEntity.getTargetName())
                        .eq(TargetThresholdEntity::getInstanceId, deviceId)
                        .eq(TargetThresholdEntity::getModelId, modelId);
                TargetThresholdEntity targetThresholdEntity = targetThresholdMapper.selectOne(wrapper);
                if (targetThresholdEntity != null) {
                    Double upperLimit = targetThresholdEntity.getUpperLimit();
                    Double lowerLimit = targetThresholdEntity.getLowerLimit();
                    if (upperLimit == null) {
                        targetModelEntity.setAlarmCondition("未设置上限。下限：" + lowerLimit);
                    } else if (lowerLimit == null) {
                        targetModelEntity.setAlarmCondition("未设置下限。上限：" + upperLimit);
                    } else {
                        targetModelEntity.setAlarmCondition("上限：" + upperLimit + "  " + "下限：" + lowerLimit);
                    }
                }

            });

        }
    }

    @Override
    public Page<IndicatorEntityDTO> getHistoryList(Integer deviceId, String targetName, Integer current,
                                                   Integer size, String startDateStr, String endDateStr, String workOrderNumber, String materialName) {
        if (size == null) {
            size = 50000;
        }
        if (current == null) {
            current = 1;
        }
        Date now = new Date();
        if (StringUtils.isNotBlank(endDateStr)) {
            Date parse = DateUtil.parseDateTime(endDateStr);
            if (parse.after(now)) {
                endDateStr = DateUtil.formatDateTime(now);
            }
        } else {
            endDateStr = DateUtil.formatDateTime(now);
        }
        Date startDate = DateUtil.parseDateTime(startDateStr);
        Date endDate = DateUtil.parseDateTime(endDateStr);

        Page<IndicatorEntityDTO> page;
        switch (targetName) {
            case Constant.DEVICE_STATE:
                page = indicatorService.getStateDateList(new Page<>(current, size), deviceId, startDate, endDate);
                break;
            case TargetConst.DEVICE_OEE:
                page = indicatorService.getDeviceOeeList(new Page<>(current, size), deviceId, startDate, endDate);
                break;
            case TargetConst.DAILY_ENERGY_CONSUMPTION:
                page = deviceEnergyConsumptionService.getHistoryList(deviceId, startDate, endDate, current, size);
                break;
            case TargetConst.DAILY_GAS_CONSUMPTION:
                page = deviceGasConsumptionService.getHistoryList(deviceId, startDate, endDate, current, size);
                break;
            case TargetConst.DEVICE_DAY_COUNT:
                RecordDeviceDayCountService recordDeviceDayCountService = SpringUtil.getBean(RecordDeviceDayCountService.class);
                page = recordDeviceDayCountService.getHistoryList(deviceId, startDate, endDate, current, size, true);
                break;
            case TargetConst.DEVICE_DAY_UNQUALIFIED:
                recordDeviceDayCountService = SpringUtil.getBean(RecordDeviceDayCountService.class);
                page = recordDeviceDayCountService.getHistoryList(deviceId, startDate, endDate, current, size, false);
                break;
            default:
                /*IndicatorEntityDTO dto = indicatorService.getFieldNameAndTableName(targetName);
                String fieldName = dto.getFieldName();
                String tableName = dto.getTableName();
                page = indicatorService.getDateList(new Page<>(current, size), tableName, fieldName, deviceId, startDate, endDate, workOrderNumber, materialName);*/
                String tableName = indicatorService.getTableName(deviceService.getDeviceByRedis(deviceId).getDeviceCode());
                page = indicatorService.getListByDeviceTable(new Page<>(current, size), tableName, targetName, startDateStr, endDateStr, workOrderNumber, materialName);
                break;
        }
        return page;
    }


    @Override
    public List<TargetDictEntity> getTargetIds(Integer modelId, Integer targetType) {
        List<TargetModelEntity> list = this.lambdaQuery()
                .eq(TargetModelEntity::getModelId, modelId)
                .list();
        List<TargetDictEntity> targetDictEntities = new ArrayList<>();
        if (!CollectionUtils.isEmpty(list)) {
            //APP不分生产数据指标以及设备管理指标
            if (targetType == null) {
                list.forEach(targetModelEntity -> {
                    QueryWrapper<TargetDictEntity> queryWrapper = new QueryWrapper<>();
                    queryWrapper.lambda().eq(TargetDictEntity::getTargetName, targetModelEntity.getTargetName());
                    TargetDictEntity targetDictEntity = targetDictService.getOne(queryWrapper);
                    if (targetDictEntity != null) {
                        targetDictEntity.setTargetMethod(targetModelEntity.getMethodCname());
                        targetDictEntities.add(targetDictEntity);
                    }
                });
                return targetDictEntities;
            }
            //web端分生产数据指标以及设备管理指标
            //如果是生产设备指标tag页面
            if (targetType.equals(TargetTypeEnum.PRODUCTION.getCode())) {
                list.forEach(targetModelEntity -> {
                    ArrayList<Integer> productionTypes = new ArrayList<>();
                    productionTypes.add(TargetTypeEnum.PRODUCTION.getCode());
                    productionTypes.add(TargetTypeEnum.MERGE.getCode());
                    QueryWrapper<TargetDictEntity> queryWrapper = new QueryWrapper<>();
                    queryWrapper.lambda().eq(TargetDictEntity::getTargetName, targetModelEntity.getTargetName())
                            .in(TargetDictEntity::getTargetType, productionTypes);
                    TargetDictEntity targetDictEntity = targetDictService.getOne(queryWrapper);
                    if (targetDictEntity != null) {
                        targetDictEntity.setTargetMethod(targetModelEntity.getMethodCname());
                        targetDictEntities.add(targetDictEntity);
                    }

                });
                return targetDictEntities;
            } else if (targetType.equals(TargetTypeEnum.ADMINISTRATION.getCode())) {
                //如果是生产设备指标tag页面
                ArrayList<Integer> adminsitrationTypes = new ArrayList<>();
                adminsitrationTypes.add(TargetTypeEnum.ADMINISTRATION.getCode());
                adminsitrationTypes.add(TargetTypeEnum.MERGE.getCode());
                list.forEach(targetModelEntity -> {
                    QueryWrapper<TargetDictEntity> queryWrapper = new QueryWrapper<>();
                    queryWrapper.lambda().eq(TargetDictEntity::getTargetName, targetModelEntity.getTargetName())
                            .in(TargetDictEntity::getTargetType, adminsitrationTypes);
                    TargetDictEntity targetDictEntity = targetDictService.getOne(queryWrapper);
                    if (targetDictEntity != null) {
                        targetDictEntity.setTargetMethod(targetModelEntity.getMethodCname());
                        targetDictEntities.add(targetDictEntity);
                    }
                });
                return targetDictEntities;
            }
        }
        return null;
    }

    @Override
    public List<IndicatorEntityDTO> getLatestValue(Integer deviceId, Integer modelId) {
        //获取设备的所有自动采集指标名
        List<TargetDictEntity> targetDictEntities = this.getTargetIds(modelId, null);
        if (!CollectionUtils.isEmpty(targetDictEntities)) {
            List<IndicatorEntityDTO> dtos = new ArrayList<>();
            targetDictEntities.forEach(targetDictEntity -> {
                IndicatorEntityDTO dto = indicatorService.getFieldNameAndTableName(targetDictEntity.getTargetName());
                String fieldName = dto.getFieldName();
                String tableName = dto.getTableName();
                IndicatorEntityDTO indicatorEntityDTO = indicatorService.getNewVal(tableName, fieldName, deviceId);
                if (indicatorEntityDTO != null) {
                    indicatorEntityDTO.setTargetName(targetDictEntity.getTargetCnname());
                    indicatorEntityDTO.setUnit(targetDictEntity.getUnit());
                    dtos.add(indicatorEntityDTO);
                }
            });
            return dtos;
        }
        return null;
    }

    @Override
    public TargetModelEntity getEntityById(Integer targetModelId) {
        TargetModelEntity entity = this.getById(targetModelId);
        TargetDictEntity targetDictEntity = targetDictService.getByTargetName(entity.getTargetName());
        if (targetDictEntity != null) {
            entity.setTargetType(targetDictEntity.getTargetType());
        }
        entity.setIsInnerTarget(TargetModelDataSourceTypeEnum.INNER.getCode().equals(entity.getDataSourceType()));
        //判断指标名称是否为设备工作状态
        if (entity.getTargetName().equals(TargetConst.DEVICE_STATE) && entity.getMethodName().equals(MethodConst.DEVICE_STATE_BY_DEFINITION)) {
            //根据模型id查询关联表list
            List<TargetStatusFormulaEntity> targetStatusFormulaEntityList = targetStatusFormulaService.getTargetStatusFormulaList(entity.getModelId());
            //获取运行状态的关联表list
            List<TargetStatusFormulaEntity> targetRunStatusFormulaEntityList = targetStatusFormulaService.getStatusFormulaEntityList(targetStatusFormulaEntityList, DevicesStateEnum.RUNNING.getCode());
            entity.setTargetRunStatusFormulaList(targetRunStatusFormulaEntityList);
            //获取待机状态的关联表list
            List<TargetStatusFormulaEntity> targetNotRunStatusFormulaEntityList = targetStatusFormulaService.getStatusFormulaEntityList(targetStatusFormulaEntityList, DevicesStateEnum.SUSPEND.getCode());
            entity.setTargetNotRunStatusFormulaList(targetNotRunStatusFormulaEntityList);
            //获取停机状态的关联表list
            List<TargetStatusFormulaEntity> targetStopStatusFormulaEntityList = targetStatusFormulaService.getStatusFormulaEntityList(targetStatusFormulaEntityList, DevicesStateEnum.STOP.getCode());
            entity.setTargetStopStatusFormulaList(targetStopStatusFormulaEntityList);
            //2.查询运行状态与对应的状态公式的map集合
            getTargetRunStatusFormulaByRunMap(entity);
            //3.查询待机状态与对应的状态公式的map集合
            getTargetNotRunStatusFormulaByNotRunMap(entity);
            //4.查询停机状态与对应的状态公式的map集合
            getTargetStopStatusFormulaByStopMap(entity);
            //设置指标失效时间、单位
            setExpireTime(entity);
        }
        if (entity.getTargetName().equals(TargetConst.DEVICE_DAY_COUNT) && entity.getMethodName().equals(MethodConst.DAY_COUNT_CAL_BY_TARGET)) {
            //查出计数指标
            CounterTargetConfigEntity one = counterTargetConfigService.lambdaQuery()
                    .eq(CounterTargetConfigEntity::getModelId, entity.getModelId())
                    .eq(CounterTargetConfigEntity::getCountObject, Constant.REPORT_LINE).one();
            entity.setCountTargetModelId(one == null ? null : one.getTargetModelId());
        } else if (entity.getTargetName().equals(TargetConst.DEVICE_DAY_UNQUALIFIED)) {
            //查出计数指标
            CounterTargetConfigEntity one = counterTargetConfigService.lambdaQuery()
                    .eq(CounterTargetConfigEntity::getModelId, entity.getModelId())
                    .eq(CounterTargetConfigEntity::getCountObject, Constant.UNQUALIFIED_LINE).one();
            entity.setCountTargetModelId(one == null ? null : one.getTargetModelId());
        } else if (entity.getTargetName().equals(TargetConst.DAILY_ENERGY_CONSUMPTION)) {
            //查出计算能耗的指标
            DeviceEnergyConfigEntity one = deviceEnergyConfigService.lambdaQuery()
                    .eq(DeviceEnergyConfigEntity::getModelId, entity.getModelId())
                    .eq(DeviceEnergyConfigEntity::getType, DeviceEnergyConfigServiceImpl.TYPE_ENERGY)
                    .one();
            if (one != null) {
                TargetModelEntity targetModelEntity = this.lambdaQuery().select(TargetModelEntity::getId)
                        .eq(TargetModelEntity::getModelId, entity.getModelId())
                        .eq(TargetModelEntity::getTargetName, one.getTargetName())
                        .one();
                entity.setEnergyTargetModelId(targetModelEntity == null ? null : targetModelEntity.getId());
            }
        }
        targetModelTagService.setTargetTags(Collections.singletonList(entity));
        // 获取指标组关联的表结构
        getTableDTO(entity);
        entity.setApiTransform(apiTransformService.detail(entity.getApiTransformId()));
        return entity;
    }

    private void setExpireTime(TargetModelEntity entity) {
        //设置指标失效配置
        DictEntity one = dictService.lambdaQuery()
                .eq(DictEntity::getType, Constant.TARGET_EXPIRE_TIME)
                .eq(DictEntity::getCode, entity.getId()).one();
        entity.setExpireTimeUnit(one == null ? null : one.getUnit());
        entity.setExpireTime(one == null ? null : one.getValue());
    }

    /**
     * 获取指标组关联的表结构
     */
    private void getTableDTO(TargetModelEntity entity) {
        // 获取表结构
        TargetModelTableRelatedEntity modelTableRelatedEntity = targetModelTableRelatedService.lambdaQuery()
                .eq(TargetModelTableRelatedEntity::getTargetName, entity.getTargetName())
                .eq(TargetModelTableRelatedEntity::getModelId, entity.getModelId())
                .one();
        if (Objects.isNull(modelTableRelatedEntity)) {
            return;
        }
        List<TableEntity> tableEntities = tableService.lambdaQuery()
                .eq(TableEntity::getTableSchema, modelTableRelatedEntity.getTableSchema())
                .eq(TableEntity::getTableName, modelTableRelatedEntity.getTableName())
                .orderByAsc(TableEntity::getId)
                .list();
        List<TableFieldDTO> fieldDTOS = new ArrayList<>();
        String tableRemark = "";
        for (TableEntity tableEntity : tableEntities) {
            tableRemark = tableEntity.getTableRemark();
            fieldDTOS.add(TableFieldDTO.builder()
                    .id(tableEntity.getId())
                    .fieldCode(tableEntity.getFieldCode())
                    .fieldName(tableEntity.getFieldName())
                    .fieldType(tableEntity.getFieldType())
                    .fieldLength(tableEntity.getFieldLength())
                    .fieldPoint(tableEntity.getFieldPoint())
                    .fieldDefaultValue(tableEntity.getFieldDefaultValue())
                    .fieldRemark(tableEntity.getFieldRemark())
                    .fieldMapping(tableEntity.getFieldMapping())
                    .fieldDefine(tableEntity.getFieldDefine())
                    .build());
        }
        // 获取表索引
        List<TableIndexDTO> indexDTOS = tableIndexService.lambdaQuery()
                .eq(TableIndexEntity::getTableSchema, modelTableRelatedEntity.getTableSchema())
                .eq(TableIndexEntity::getTableName, modelTableRelatedEntity.getTableName())
                .list()
                .stream()
                .map(indexEntity -> TableIndexDTO.builder()
                        .indexName(indexEntity.getIndexName())
                        .indexFields(Arrays.asList(indexEntity.getIndexField().split(Constant.SEP)))
                        .indexType(indexEntity.getIndexType())
                        .build())
                .collect(Collectors.toList());
        // 保存数据
        TableCreateOrUpdateDTO tableDTO = TableCreateOrUpdateDTO.builder()
                .tableSchema(modelTableRelatedEntity.getTableSchema())
                .tableName(modelTableRelatedEntity.getTableName())
                .tableRemark(tableRemark)
                .fields(fieldDTOS)
                .indexDTOs(indexDTOS)
                .build();
        entity.setTableDTO(tableDTO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(TargetModelEntity entity, String username) {
        // 校验字符格式
        this.verifyData(entity.getTargetName());
        this.checkFrequency(entity.getFrequency(), entity.getFrequencyUnit());
        String isAddTarget = entity.getIsAddTarget();
        //添加手动指标
        if (isAddTarget.equals(Constant.ADD_MANULLY_TARGET)) {
            this.verifyData(entity.getDictCode());
            entity.setSource(MANUAL);
            addManualTarget(entity, username, false);
        } else if (isAddTarget.equals(Constant.ADD_AUTOMATICALLY_TARGET)) {
            // 添加不存在的自动指标
            entity.setSource(AUTO);
            addAutoTarget(entity);
        } else if (isAddTarget.equals(Constant.ADD_COMBINE_TARGET)) {
            // 添加组合指标
            addCombineTarget(entity, username);
        } else {
            // 添加已存在的自动指标
            entity.setSource(AUTO);
            this.saveExistTarget(entity);
        }
    }

    /**
     * 批量添加指标
     *
     * @param entity
     * @param list
     */
    private void batchAndTargets(TargetModelEntity entity, List<TargetImportDTO> list, String username) {
        ModelEntity modelEntity = modelMapper.selectById(entity.getModelId());
        String modelType = DEVICE;
        if (modelEntity != null) {
            modelType = modelEntity.getType();
        }
        LambdaQueryWrapper<TargetDictEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TargetDictEntity::getModelType, modelType);
        Set<String> existTargetNames = targetDictService.list(wrapper)
                .stream().map(TargetDictEntity::getTargetName).collect(Collectors.toSet());

        String finalModelType = modelType;
        list.forEach(dto -> {
            String targetName = dto.getTargetName();
            String targetCnname = dto.getTargetCnname();
            TargetModelEntity targetModelEntity = JacksonUtil.convertObject(entity, TargetModelEntity.class);
            if (targetModelEntity == null) {
                return;
            }
            targetModelEntity.setSource(dto.getTypeName());
            if (MANUAL.equals(dto.getTypeName())) {
                // 手动指标
                targetModelEntity.setDictCode(targetName);
                targetModelEntity.setDictName(targetCnname);
                addManualTarget(targetModelEntity, username, true);
            } else {
                // 自动指标
                targetModelEntity.setId(null);
                targetModelEntity.setTargetName(targetName);
                targetModelEntity.setTargetCnname(targetCnname);
                if (targetModelEntity.getFrequency() == null) {
                    targetModelEntity.setFrequency(1);
                }
                if (existTargetNames.contains(targetName)) {
                    // 添加已存在的自动指标
                    TargetMethodEntity methodEntity = targetMethodService.lambdaQuery()
                            .eq(TargetMethodEntity::getModelType, finalModelType)
                            .eq(TargetMethodEntity::getTargetName, targetName)
                            .last("limit 1").one();
                    targetModelEntity.setMethodName(methodEntity.getMethodName());
                    targetModelEntity.setMethodCname(methodEntity.getMethodCname());
                    if (!methodEntity.getHasFrequency()) {
                        targetModelEntity.setFrequency(null);
                        targetModelEntity.setFrequencyUnit(null);
                    }
                    this.saveExistTarget(targetModelEntity);
                } else {
                    // 添加不存在的自动指标
                    addAutoTarget(targetModelEntity);
                }
            }
        });
    }

    /**
     * 添加组合指标
     *
     * @param entity
     */
    private void addCombineTarget(TargetModelEntity entity, String username) {
        //判断该组合指标是否存在
        LambdaQueryWrapper<CombineTargetEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CombineTargetEntity::getKeyTarget, entity.getTargetName())
                .eq(CombineTargetEntity::getModelId, entity.getModelId())
                .eq(CombineTargetEntity::getRelatedTarget, entity.getRelatedTarget());
        if (combineTargetService.count(queryWrapper) != ZERO) {
            throw new ResponseException(RespCodeEnum.COMBINATION_INDICATOR_ALREADY_EXISTS);
        }
        //组合指标名、中文名校验，不能重复
        LambdaQueryWrapper<CombineTargetEntity> combineTargetQW = new LambdaQueryWrapper<>();
        combineTargetQW.eq(CombineTargetEntity::getModelId, entity.getModelId())
                .and(o -> o.eq(CombineTargetEntity::getCombineTarget, entity.getCombineTarget())
                        .or().eq(CombineTargetEntity::getCombineTargetName, entity.getCombineTargetName()));
        if (combineTargetService.count(combineTargetQW) > ZERO) {
            throw new ResponseException(RespCodeEnum.DUPLICATE_COMBINATION_NAME);
        }
        // 主指标是否存在校验
        LambdaUpdateWrapper<TargetModelEntity> keyTargetModelUW = new LambdaUpdateWrapper<>();
        keyTargetModelUW.eq(TargetModelEntity::getTargetName, entity.getTargetName())
                .eq(TargetModelEntity::getModelId, entity.getModelId());
        if (this.count(keyTargetModelUW) == ZERO) {
            throw new ResponseException(RespCodeEnum.KEY_INDICATOR_DOES_NOT_EXIST);
        }
        // 关联指标是否存在校验
        LambdaUpdateWrapper<TargetModelEntity> relatedTargetModelUW = new LambdaUpdateWrapper<>();
        relatedTargetModelUW.eq(TargetModelEntity::getTargetName, entity.getRelatedTarget());
        // 参与组合指标运算的指标采集设置为频率0
        keyTargetModelUW.set(TargetModelEntity::getFrequency, ZERO);
        this.update(keyTargetModelUW);
        relatedTargetModelUW.set(TargetModelEntity::getFrequency, ZERO);
        this.update(relatedTargetModelUW);
//        redisTemplate.delete(RedisKeyPrefix.TARGET_METHOD_LIST);
        redisTemplate.expire(RedisKeyPrefix.TARGET_METHOD_LIST, 1, TimeUnit.SECONDS);
        CombineTargetEntity build = CombineTargetEntity.builder()
                .combineTarget(entity.getCombineTarget())
                .combineTargetName(entity.getCombineTargetName())
                .keyTarget(entity.getTargetName())
                .keyTargetName(entity.getTargetCnname())
                .relatedTarget(entity.getRelatedTarget())
                .relatedTargetName(entity.getRelatedTargetName())
                .first(entity.getFirst())
                .unit(Constant.SECOND)
                .start(entity.getStart())
                .end(entity.getEnd())
                .modelId(entity.getModelId())
                .strategy(entity.getStrategy())
                .repeatDataDealMethod(entity.getRepeatDataDealMethod())
                .createBy(username)
                .createTime(new Date())
                .build();
        combineTargetService.save(build);
    }

    /**
     * 添加已存在的自动指标
     *
     * @param entity
     */
    private void saveExistTarget(TargetModelEntity entity) {
        this.save(entity);
        //判断指标名称是否为设备工作状态，若为设备工作状态，修改配置公式，否则不做修改
        if (entity.getTargetName().equals(TargetConst.DEVICE_STATE) && entity.getMethodName().equals(MethodConst.DEVICE_STATE_BY_DEFINITION)) {
            //根据modelId、targetId和状态，删除指标模型与配置状态公式的关联表
            targetStatusFormulaService.removeByTargetId(entity.getModelId());
            //获取状态公式的map、添加指标模型与状态公式的关联表数据
            getStatusMapAndSaveFormulaEntity(entity);
            //更新指标失效的配置
            updateExpireTargetConfig(entity);
        }
        //设备计数指标更新逻辑
        updateSpecialDeviceTarget(entity);
        //如果添加的是设备类型
        ModelEntity model = modelMapper.selectById(entity.getModelId());
        if (model.getType().equals(ModelEnum.DEVICE.getType())) {
            FacCalEuiService facCalEuiService = SpringUtil.getBean(FacCalEuiService.class);
            facCalEuiService.refreshByDeviceModelId(entity.getModelId());
        }

        if (entity.getMethodName().equals(MethodConst.FAC_NEW_COUNT)) {
            FacCalEuiService facCalEuiService = SpringUtil.getBean(FacCalEuiService.class);
            facCalEuiService.refreshFacInputByModelId(entity.getModelId());
        }
        saveTargetModelTag(entity);
    }

    private void updateExpireTargetConfig(TargetModelEntity entity) {
        DictEntity one = dictService.lambdaQuery()
                .eq(DictEntity::getType, Constant.TARGET_EXPIRE_TIME)
                .eq(DictEntity::getCode, entity.getId()).one();
        if (one == null) {
            DictEntity build = DictEntity.builder()
                    .type(Constant.TARGET_EXPIRE_TIME)
                    .code(String.valueOf(entity.getId()))
                    .value(entity.getExpireTime())
                    .unit(entity.getExpireTimeUnit())
                    .build();
            dictService.save(build);
            return;
        }

        one.setValue(entity.getExpireTime());
        one.setUnit(entity.getExpireTimeUnit());
        dictService.updateById(one);
    }

    /**
     * 添加不存在的自动指标
     */
    @Override
    public void addAutoTarget(TargetModelEntity entity) {
        // 获取模型
        ModelEntity modelEntity = modelMapper.selectById(entity.getModelId());
        //自动添加指标
        String targetName = entity.getTargetName();
        String targetCname = entity.getTargetCnname();
        String type = entity.getTargetType();
        String unit = entity.getUnit();
        String modelType = modelEntity.getType();
        String targetMethod = StringUtils.isNotBlank(entity.getMethodName()) ? entity.getMethodName() : MethodConst.COMMON_COLLECTOR;
        Date now = new Date();
        //判断指标名是否重复
        long targetModelCount = this.lambdaQuery()
                .eq(TargetModelEntity::getTargetName, targetName)
                .eq(TargetModelEntity::getModelId, entity.getModelId())
                .count();
        List<TargetDictEntity> dictList = targetDictService.lambdaQuery()
                .eq(TargetDictEntity::getTargetName, targetName)
                .eq(TargetDictEntity::getModelType, modelType)
                .list();

        List<TargetDictEntity> innerTargets = dictList.stream().filter(TargetDictEntity::getIsInnerTarget).collect(Collectors.toList());
        if (targetModelCount > 0 || !CollectionUtils.isEmpty(innerTargets)) {
            throw new ResponseException(RespCodeEnum.EXIST_AUTO_TARGET);
        }
        if (CollectionUtils.isEmpty(dictList)) {
            //新增target_dict表数据
            targetDictService.save(TargetDictEntity.builder()
                    .targetName(targetName)
                    .targetCnname(targetCname)
                    .targetType(type)
                    .modelType(modelType)
                    .modelCode(modelEntity.getCode())
                    .unit(unit)
                    .isInnerTarget(Constants.FALSE)
                    .createTime(now)
                    .defaultFrequency(1)
                    .defaultFrequencyUnit("m")
                    .build());
        }
        entity.setMethodName(targetMethod);
        entity.setMethodCname(METHOD_CNAME);
        entity.setEnable(true);
        //新增target_model表数据
        this.save(entity);
        //新增target_method表数据
        LambdaUpdateWrapper<TargetMethodEntity> updateWrapper = new LambdaUpdateWrapper<>();
        //方法名称，前端传递枚举code，后台接收
        updateWrapper.eq(TargetMethodEntity::getMethodName, entity.getMethodName());
        updateWrapper.eq(TargetMethodEntity::getTargetName, targetName);
        TargetMethodEntity one = targetMethodService.getOne(updateWrapper);
        if (one == null) {
            targetMethodService.save(
                    TargetMethodEntity.builder()
                            .targetName(targetName)
                            .modelType(modelType)
                            .methodCname(METHOD_CNAME)
                            .methodName(targetMethod)
                            .hasFrequency(true)
                            .build());
        } else {
            one.setTargetName(targetName);
            one.setModelType(modelType);
            one.setMethodCname(METHOD_CNAME);
            one.setMethodName(targetMethod);
            one.setHasFrequency(true);
            targetMethodService.updateById(one);
        }
        //查询mongodb中指标表是否存在（不存在则直接新建相对应的指标表），5.2按设备入库，新增指标不再新建指标表
//        IndicatorEntityDTO dto = indicatorService.getFieldNameAndTableName(targetName);
//        String tableNameRaw = dto.getTableName();
//        mongodbService.createTimeSeriesDataBase(ColumnUtil.getField(MetricsDocument::getTime),
//                ColumnUtil.getField(MetricsDocument::getDeviceId),
//                tableNameRaw);
    }

    @Override
    public void deleteTargetGroupView(TargetGroupDeleteDTO deleteDTO) {
        TableCreateOrUpdateDTO tableDTO = deleteDTO.getTableDTO();
        // 删除表结构定义表
        tableService.lambdaUpdate().eq(TableEntity::getTableSchema, tableDTO.getTableSchema())
                .eq(TableEntity::getTableName, tableDTO.getTableName()).remove();
        // 删除视图
        tableService.deleteTableView(Constant.DFS_METRICS, tableDTO.getTableName());
        // 删除指标组定义
        String targetName = deleteDTO.getTargetName();
        this.lambdaUpdate().eq(TargetModelEntity::getTargetName, targetName)
                .eq(TargetModelEntity::getModelId, deleteDTO.getModelId())
                .remove();
        targetDictService.lambdaUpdate().eq(TargetDictEntity::getTargetName, targetName).remove();
        targetMethodService.lambdaUpdate().eq(TargetMethodEntity::getTargetName, targetName).remove();
        // 删除表关联表
        targetModelTableRelatedService.lambdaUpdate().eq(TargetModelTableRelatedEntity::getTargetName, targetName)
                .eq(TargetModelTableRelatedEntity::getModelId, deleteDTO.getModelId())
                .remove();
    }

    @Override
    public void batchUpdateTargetGroup(List<TargetGroupModelBatchUpdateDTO> dtos) {
        if (CollectionUtils.isEmpty(dtos)) {
            return;
        }
        List<TargetModelEntity> targetModelEntities = dtos.stream().map(dto -> TargetModelEntity.builder()
                        .id(Integer.valueOf(dto.getCode()))
                        .frequency(dto.getFrequency())
                        .frequencyUnit(dto.getFrequencyUnit())
                        .enable(dto.getEnable())
                        .build())
                .collect(Collectors.toList());
        for (TargetModelEntity targetModel : targetModelEntities) {
            this.checkFrequency(targetModel.getFrequency(), targetModel.getUnit());
        }
        this.updateBatchById(targetModelEntities);
        // 指标模型id
        List<Integer> targetModelIds = targetModelEntities.stream().map(TargetModelEntity::getId).distinct().collect(Collectors.toList());
        List<TargetModelEntity> targetModels = this.listByIds(targetModelIds);
        noticeJingzhi(targetModels);
    }

    private void noticeJingzhi(List<TargetModelEntity> targetModels) {
        if (CollectionUtils.isEmpty(targetModels)) {
            return;
        }
        Map<String, TargetModelEntity> targetModelNameMap = targetModels.stream().collect(Collectors.toMap(TargetModelEntity::getTargetName, Function.identity(), (v1, v2) -> v1));
        List<String> targetNames = targetModels.stream().map(TargetModelEntity::getTargetName).collect(Collectors.toList());
        List<TargetModelTableRelatedEntity> targetModelTableRelates = targetModelTableRelatedService.lambdaQuery().in(TargetModelTableRelatedEntity::getTargetName, targetNames).list();
        List<JingzhiTableStatusDTO> tableStatusDTO = targetModelTableRelates.stream().map(e -> {
            TargetModelEntity targetModel = targetModelNameMap.get(e.getTargetName());
            if (targetModel == null) {
                return null;
            }
            JingzhiTableStatusDTO r = new JingzhiTableStatusDTO();
            r.setIsEnabled(Boolean.TRUE.equals(targetModel.getEnable()) ? 1 : 0);
            r.setTableName(e.getTableName());
            return r;
        }).filter(Objects::nonNull).collect(Collectors.toList());
        noticeJingzhiTableStatus(tableStatusDTO);
    }

    @Override
    public void batchAddTargetGroupView(List<TargetGroupViewInsertDTO> insertDTOS) {
        List<TargetGroupInsertDTO> dtos = JacksonUtil.convertArray(insertDTOS, TargetGroupInsertDTO.class);
        for (TargetGroupInsertDTO insertDTO : dtos) {
            insertDTO.setDataSourceType(TargetModelDataSourceTypeEnum.VIEW.getCode());
            addTargetGroupView(insertDTO);
        }
    }

    @Override
    public void batchAddTargetGroupSql(List<TargetGroupCreateDTO> insertDTOS) {
        List<TargetGroupInsertDTO> dtos = JacksonUtil.convertArray(insertDTOS, TargetGroupInsertDTO.class);
        for (TargetGroupInsertDTO insertDTO : dtos) {
            insertDTO.setDataSourceType(TargetModelDataSourceTypeEnum.SQL.getCode());
            addTargetGroup(insertDTO);
        }
    }

    /**
     * 停机状态与对应的状态公式的map集合
     *
     * @param entity
     */
    private void getTargetStopStatusFormulaByStopMap(TargetModelEntity entity) {
        entity.setStatusName(DevicesStateEnum.STOP.getName());
        //停机状态的map：key为状态，value为状态公式
        Map<String, String> targetStopStatusFormulaMap = new HashMap<>();
        targetStopStatusFormulaMap.put(entity.getStatusName(), entity.getStopTargetStatusFormula());
        entity.setTargetStopStatusFormulaMap(targetStopStatusFormulaMap);
    }

    /**
     * 待机状态与对应的状态公式的map集合
     *
     * @param entity
     * @return
     */
    private void getTargetNotRunStatusFormulaByNotRunMap(TargetModelEntity entity) {
        entity.setStatusName(DevicesStateEnum.SUSPEND.getName());
        //待机状态的map：key为状态，value为状态公式
        Map<String, String> targetNotRunStatusFormulaMap = new HashMap<>();
        targetNotRunStatusFormulaMap.put(entity.getStatusName(), entity.getNotRunTargetStatusFormula());
        entity.setTargetNotRunStatusFormulaMap(targetNotRunStatusFormulaMap);
    }

    /**
     * 运行状态与对应的状态公式的map集合
     *
     * @param entity
     * @return
     */
    private void getTargetRunStatusFormulaByRunMap(TargetModelEntity entity) {
        entity.setStatusName(DevicesStateEnum.RUNNING.getName());
        //运行状态的map：key为状态，value为状态公式
        Map<String, String> targetRunStatusFormulaMap = new HashMap<>();
        targetRunStatusFormulaMap.put(entity.getStatusName(), entity.getRunTargetStatusFormula());
        entity.setTargetRunStatusFormulaMap(targetRunStatusFormulaMap);
    }


    /**
     * 添加手动指标
     */
    private void addManualTarget(TargetModelEntity entity, String username, Boolean isImport) {
        // 导入已有指标不校验
        if (!isImport) {
            QueryWrapper<DictEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(DictEntity::getCode, entity.getDictCode());
            DictEntity dictEntity = dictService.getOne(queryWrapper);
            if (dictEntity != null) {
                throw new ResponseException(RespCodeEnum.EXIST_MANUAL_TARGET);
            }
        }
        Date now = new Date();
        DictEntity dictOne = DictEntity.builder()
                .name(entity.getDictName())
                .code(entity.getDictCode())
                .type(Constant.TARGET_NAME)
                .des(String.valueOf(entity.getModelId()))
                .createBy(username)
                .unit(entity.getUnit())
                .updateBy(username)
                .createTime(now)
                .updateTime(now)
                .build();
        dictService.save(dictOne);
    }

    /**
     * 导出指标数据
     *
     * @param
     * @return
     */
    @Override
    public void export(HttpServletResponse response, List<IndicatorEntityDTO> list) throws IOException {
        ServletOutputStream out = response.getOutputStream();
        String fileName = URLEncoder.encode(SHEET_NAME + ExcelUtil.XLSX, StandardCharsets.UTF_8.name());
        response.setHeader("Content-disposition", "attachment;filename=\"" + fileName + "\"; filename*=utf-8'zh_cn'" + fileName);
        response.setContentType("application/octet-stream;charset=UTF-8");

        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet();
        XSSFRow row = sheet.createRow(0);
        row.createCell(0).setCellValue("时间");
        row.createCell(1).setCellValue("指标名");
        row.createCell(2).setCellValue("指标值");
        row.createCell(3).setCellValue("生产工单号");
        row.createCell(4).setCellValue("物料名称");
        row.createCell(5).setCellValue("物料编码");
        for (int i = 1; i <= list.size(); i++) {
            IndicatorEntityDTO indicatorEntityDTO = list.get(i - 1);
            setCellValue(sheet, i, 0, indicatorEntityDTO.getTime());
            setCellValue(sheet, i, 1, indicatorEntityDTO.getTargetCname());
            setCellValue(sheet, i, 2, indicatorEntityDTO.getDataVal());
            setCellValue(sheet, i, 3, indicatorEntityDTO.getBatch());
            setCellValue(sheet, i, 4, indicatorEntityDTO.getMaterialName());
            setCellValue(sheet, i, 5, indicatorEntityDTO.getMaterialCode());
        }
        try {
            workbook.write(out);
            out.flush();
            out.close();
        } catch (Exception e) {
            log.error("excel导出异常", e);
        }
    }

    @Override
    public DictEntity getManualEntityById(Integer dictId) {
        QueryWrapper<DictEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(DictEntity::getId, dictId);
        DictEntity dictEntity = dictService.getOne(queryWrapper);
        return dictEntity;
    }

    @Override
    public void removeEntityById(Integer id) {
        TargetModelEntity targetModelEntity = getById(id);
        // 删除工厂指标数据
        this.removeById(id);
        if (targetModelEntity.getTargetName().equals(TargetConst.DEVICE_STATE) && targetModelEntity.getMethodName().equals(MethodConst.DEVICE_STATE_BY_DEFINITION)) {
            //删除关联表数据
            targetStatusFormulaService.removeByTargetId(targetModelEntity.getModelId());
        }
        // 删除对应的阈值设置数据
        LambdaQueryWrapper<TargetThresholdEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TargetThresholdEntity::getTargetModelId, id);
        targetThresholdMapper.delete(wrapper);
        //更新该类型工位的关键设备绑定情况
        if (targetModelEntity.getMethodName().equals(MethodConst.FAC_NEW_COUNT)) {
            FacCalEuiService facCalEuiService = SpringUtil.getBean(FacCalEuiService.class);
            facCalEuiService.deleteByModelId(targetModelEntity.getModelId());
        }
        //删除该模型该指标存在的标志
        redisTemplate.delete(RedisKeyPrefix.getTargetModelExistKey(targetModelEntity.getMethodName()));
        redisTemplate.delete(RedisKeyPrefix.getTargetModelEntity(targetModelEntity.getTargetName()));
        // 删除标签
        targetModelTagService.removeByTargetModelId(id);
    }

    @Override
    public List<TargetModelEntity> getRunningTargetByModelId(Integer modelId) {
        LambdaQueryWrapper<TargetModelEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TargetModelEntity::getModelId, modelId)
                .eq(TargetModelEntity::getTargetName, TargetConst.DEVICE_RUNNING_DURATION);
        return this.list(wrapper);
    }

    //传sheet是因为同一行只能有一个row对象
    private void setCellValue(XSSFSheet sheet, int rowIndex, int colIndex, String value) {
        XSSFRow row;
        if (sheet.getRow(rowIndex) == null) {
            row = sheet.createRow(rowIndex);
        } else {
            row = sheet.getRow(rowIndex);
        }
        XSSFCell cell = row.createCell(colIndex);
        cell.setCellValue(value);
    }


    /**
     * 1代表存在
     * 0代表不存在
     *
     * @param methodName
     * @return
     */
    @Override
    public boolean existMethodName(String methodName) {
        Integer exist = (Integer) redisTemplate.opsForValue().get(RedisKeyPrefix.getTargetModelExistKey(methodName));
        if (exist == null) {
            LambdaQueryWrapper<TargetModelEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(TargetModelEntity::getMethodName, methodName);
            exist = list(wrapper).size() > 0 ? 1 : 0;
            redisTemplate.opsForValue().set(RedisKeyPrefix.getTargetModelExistKey(methodName), exist);
        }
        return exist == 1;
    }

    @Override
    public TargetModelEntity getByTargetName(String key) {
        String targetModelEntityKey = RedisKeyPrefix.getTargetModelEntity(key);
        TargetModelEntity entity = JSON.parseObject((String) redisTemplate.opsForValue().get(targetModelEntityKey), TargetModelEntity.class);
        if (entity != null) {
            return entity;
        }

        LambdaQueryWrapper<TargetModelEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TargetModelEntity::getTargetName, key)
                .last("limit 1");
        TargetModelEntity one = getOne(wrapper);
        redisTemplate.opsForValue().set(targetModelEntityKey, JSON.toJSONString(one), 60, TimeUnit.SECONDS);
        return one;
    }

    @Override
    public List<ScreenTargetModelVo> getTargetModelList(DeviceEntity deviceEntity) {
        List<ScreenTargetModelVo> modelVoList = new ArrayList<>();
        if (deviceEntity == null) {
            return modelVoList;
        }
        List<TargetModelEntity> targetModelServiceList = this.lambdaQuery().eq(TargetModelEntity::getModelId, deviceEntity.getModelId()).list();
        return getTargetVoList(deviceEntity.getDeviceId(), targetModelServiceList);
    }

    /**
     * 获取所有的指标和对应的最新值
     *
     * @param deviceEntity
     * @param targetNames
     * @return
     */
    @Override
    public List<ScreenTargetModelVo> getTargetModelListBySelect(DeviceEntity deviceEntity, String targetNames) {
        if (deviceEntity == null) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<TargetModelEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TargetModelEntity::getModelId, deviceEntity.getModelId());
        if (StringUtils.isNotBlank(targetNames)) {
            wrapper.in(TargetModelEntity::getTargetName, Arrays.asList(targetNames.split(Constant.SEP)));
        }
        List<TargetModelEntity> targetModelServiceList = this.list(wrapper);
        return getTargetVoList(deviceEntity.getDeviceId(), targetModelServiceList);
    }

    private List<ScreenTargetModelVo> getTargetVoList(Integer deviceId, List<TargetModelEntity> targetModelServiceList) {
        List<ScreenTargetModelVo> modelVoList = new ArrayList<>();
        for (TargetModelEntity targetModelEntity : targetModelServiceList) {
            String targetName = targetModelEntity.getTargetName();
            if (TargetConst.DEVICE_OEE.equals(targetName) || TargetConst.DEVICE_STATE.equals(targetName)) {
                continue;
            }
            IndicatorEntityDTO dto = commonService.getLatestTargetValue(deviceId, targetName);
            String dataVal = dto == null ? null : dto.getDataVal();
            if (StringUtils.isNotBlank(dataVal)) {
                String dtoTime = dto.getTime();
                Date parse = null;
                if (StringUtils.isNotBlank(dtoTime)) {
                    parse = dtoTime.length() == DateUtil.DATETIME_FORMAT.length() ?
                            DateUtil.parse(dtoTime, DateUtil.DATETIME_FORMAT) :
                            DateUtil.parse(dtoTime, DateUtil.DATE_FORMAT);
                }
                ScreenTargetModelVo vo = ScreenTargetModelVo.builder()
                        .targetCnname(targetModelEntity.getTargetCnname())
                        .targetValue(dataVal)
                        .unit(targetModelEntity.getUnit())
                        .targetModelId(targetModelEntity.getId())
                        .createTime(parse)
                        .targetName(targetModelEntity.getTargetName())
                        .dataType(targetModelEntity.getDataType())
                        .dataDecimalPoint(targetModelEntity.getDataDecimalPoint())
                        .build();
                modelVoList.add(vo);
            }
        }
        return modelVoList;
    }

    @Override
    public List<IotDeviceFunctionDTO> getIotTargets(Integer modelId) {
        Integer functionType = IotConstant.FUNCTION_TYPE_ATTRIBUTES;
        List<IotDeviceFunctionDTO> functionDTOList = JacksonUtil.getResponseArray(
                deviceService.getIotProductList(functionType, null, modelId), IotDeviceFunctionDTO.class);
        // A相电压，A相电流等指标名特殊处理，全部转小写
        Set<String> targetSet = new HashSet<>();
        targetSet.add(SensorParamEnum.WRISTBAND_UA.getEname());
        targetSet.add(SensorParamEnum.WRISTBAND_UB.getEname());
        targetSet.add(SensorParamEnum.WRISTBAND_UC.getEname());
        targetSet.add(SensorParamEnum.WRISTBAND_IA.getEname());
        targetSet.add(SensorParamEnum.WRISTBAND_IB.getEname());
        targetSet.add(SensorParamEnum.WRISTBAND_IC.getEname());
        targetSet.add(SensorParamEnum.WRISTBAND_PT.getEname());
        targetSet.add(SensorParamEnum.WRISTBAND_QT.getEname());
        targetSet.add(SensorParamEnum.WRISTBAND_EPT.getEname());
        for (IotDeviceFunctionDTO functionDTO : functionDTOList) {
            String targetName = functionDTO.getIdentifier();
            if (targetSet.contains(targetName)) {
                functionDTO.setIdentifier(targetName.toLowerCase(Locale.ROOT));
            }
        }
        return functionDTOList;
    }

    @Override
    public List<TargetModelEntity> getThirdPartTargetGroup() {
        List<TargetModelTableRelatedEntity> modelTableRelatedEntities = targetModelTableRelatedService.list();
        List<String> targetGroupTargetNames = modelTableRelatedEntities.stream().map(TargetModelTableRelatedEntity::getTargetName).collect(Collectors.toList());
        List<TargetDictEntity> thirdPartTargetNames = targetDictService.lambdaQuery().in(TargetDictEntity::getTargetName, targetGroupTargetNames)
                .list().stream()
                .filter(o -> !o.getIsInnerTarget())
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(thirdPartTargetNames)) {
            return new ArrayList<>();
        }
        List<String> targetNames = thirdPartTargetNames.stream().map(TargetDictEntity::getTargetName).collect(Collectors.toList());
        return this.lambdaQuery().in(TargetModelEntity::getTargetName, targetNames).list();
    }

    @Override
    public TargetImportResDTO getAllImportTargets(Integer modelId) {
        if (modelId == null) {
            throw new ResponseException(RespCodeEnum.TARGET_FAIL2CHOOSE);
        }
        ModelEntity modelEntity = modelMapper.selectById(modelId);
        String type = modelEntity.getType();
        // 1、处理所有可以导入的指标
        List<TargetImportDTO> allTargets = new ArrayList<>();

        // 1.1、IOT指标
        List<IotDeviceFunctionDTO> functionDTOList = this.getIotTargets(modelId);
        Set<String> iotTargetNames = functionDTOList.stream().map(IotDeviceFunctionDTO::getIdentifier).collect(Collectors.toSet());
        for (IotDeviceFunctionDTO dto : functionDTOList) {
            allTargets.add(TargetImportDTO.builder().targetName(dto.getIdentifier()).targetCnname(dto.getName()).build());
        }
        // 1.2、内置指标
        LambdaQueryWrapper<TargetDictEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TargetDictEntity::getModelType, type).eq(TargetDictEntity::getIsInnerTarget, Constants.TRUE);
        List<TargetDictEntity> innerTargets = targetDictService.list(wrapper);
        for (TargetDictEntity entity : innerTargets) {
            allTargets.add(TargetImportDTO.builder().targetName(entity.getTargetName()).targetCnname(entity.getTargetCnname()).build());
        }
        // 1.3、自身已有自动指标
        LambdaQueryWrapper<TargetModelEntity> tmQW = new LambdaQueryWrapper<>();
        tmQW.eq(TargetModelEntity::getModelId, modelId);
        List<TargetModelEntity> ownExistAutoTargets = this.list(tmQW);
        for (TargetModelEntity entity : ownExistAutoTargets) {
            allTargets.add(TargetImportDTO.builder().targetName(entity.getTargetName()).targetCnname(entity.getTargetCnname()).build());
        }
        // 去重，并设置指标类型名称
        allTargets = allTargets.stream().collect(Collectors.collectingAndThen(
                Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(TargetImportDTO::getTargetName))), ArrayList::new));
        for (TargetImportDTO entity : allTargets) {
            if (iotTargetNames.contains(entity.getTargetName())) {
                entity.setTypeName(IOT);
            } else {
                entity.setTypeName(AUTO);
            }
        }
        // 1.4、自身已有手动指标
        List<DictEntity> ownExistManualTargets = dictService.lambdaQuery().eq(DictEntity::getType, Constant.TARGET_NAME).eq(DictEntity::getDes, modelId.toString()).list();
        for (DictEntity entity : ownExistManualTargets) {
            allTargets.add(TargetImportDTO.builder().targetName(entity.getCode()).targetCnname(entity.getName()).typeName(MANUAL).build());
        }

        // 2、处理自身已添加的指标
        List<TargetImportDTO> ownTargets = new ArrayList<>();
        // 2.1、自身已有自动指标
        for (TargetModelEntity entity : ownExistAutoTargets) {
            TargetImportDTO build = TargetImportDTO.builder().targetName(entity.getTargetName()).targetCnname(entity.getTargetCnname()).typeName(AUTO).build();
            if (iotTargetNames.contains(entity.getTargetName())) {
                build.setTypeName(IOT);
            }
            ownTargets.add(build);
        }
        // 2.2 自身已有手动指标
        for (DictEntity entity : ownExistManualTargets) {
            ownTargets.add(TargetImportDTO.builder().targetName(entity.getCode()).targetCnname(entity.getName()).typeName(MANUAL).build());
        }
        return TargetImportResDTO.builder().allTargets(allTargets).ownTargets(ownTargets).build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importTarget(TargetImportReqDTO dto, String username) {
        RLock lock = redissonClient.getLock("IMPORT_TARGET_" + dto.getModelId());
        try {
            int waitTime = 1;
            int leaseTime = 15;
            if (lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS)) {
                doImportTarget(dto, username);
            } else {
                throw new ResponseException("操作频繁，请稍后再试");
            }
        } catch (InterruptedException e) {
            log.error("导入指标加锁遇到问题: {}", e.getMessage());
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private void doImportTarget(TargetImportReqDTO dto, String username) {
        List<TargetImportDTO> addTargets = dto.getAddTargets();
        Integer modelId = dto.getModelId();

        // 新增指标
        if (!CollectionUtils.isEmpty(addTargets)) {
            // 校验字符格式
            addTargets.stream().map(TargetImportDTO::getTargetName).forEach(this::verifyData);
            TargetModelEntity entity = TargetModelEntity.builder().modelId(modelId).build();
            this.batchAndTargets(entity, addTargets, username);
        }
        // 删除指标
        List<TargetImportDTO> deleteTargets = dto.getDeleteTargets();
        if (!CollectionUtils.isEmpty(deleteTargets)) {
            // 删除手动指标
            List<TargetImportDTO> manualDeleteTargets = deleteTargets.stream().filter(o -> MANUAL.equals(o.getTypeName())).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(manualDeleteTargets)) {
                List<String> deleteTargetNames = manualDeleteTargets.stream().map(TargetImportDTO::getTargetName).collect(Collectors.toList());
                LambdaUpdateWrapper<DictEntity> wrapper = new LambdaUpdateWrapper<>();
                wrapper.in(DictEntity::getCode, deleteTargetNames).eq(DictEntity::getDes, modelId.toString());
                dictService.remove(wrapper);
            }
            // 删除自动指标
            List<TargetImportDTO> autoDeleteTargets = deleteTargets.stream().filter(o -> !MANUAL.equals(o.getTypeName())).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(autoDeleteTargets)) {
                List<String> deleteTargetNames = autoDeleteTargets.stream().map(TargetImportDTO::getTargetName).collect(Collectors.toList());
                List<TargetModelEntity> deleteList = this.lambdaQuery().in(TargetModelEntity::getTargetName, deleteTargetNames)
                        .eq(TargetModelEntity::getModelId, modelId).list();
                deleteList.forEach(o -> this.removeEntityById(o.getId()));
            }
        }
    }

    @Override
    public void batchUpdate(BatchUpdateTargetModelDTO dto, String username, com.yelink.oplog.context.RequestContextHelper.RequestContext context) {
        List<TargetModelEntity> targetModels = dto.getTargetModels();
        if (CollectionUtils.isEmpty(targetModels)) {
            return;
        }
        if (StringUtils.isNotEmpty(dto.getDataType())) {
            String dateType = TargetDataTypeEnum.getNameByCode(dto.getDataType());
            if (dateType == null) {
                throw new ResponseException("数据类型有误");
            }
        }
        for (TargetModelEntity e : targetModels) {
            if (StringUtils.isNotEmpty(dto.getUnit())) {
                e.setUnit(dto.getUnit());
            }
            if (StringUtils.isNotEmpty(dto.getDataType())) {
                e.setDataType(dto.getDataType());
            }
            if (dto.getDataDecimalPoint() != null) {
                e.setDataDecimalPoint(dto.getDataDecimalPoint());
            }
            e.setTargetTags(dto.getTargetTags());
            this.updateEntityById(e);
        }
        // 🔥 手动记录操作日志（批量操作，使用传入的上下文）
        String batchId = opLogManualRecorder.startBatch();
        for (int i = 0; i < targetModels.size(); i++) {
            TargetModelEntity oldEntity = targetModels.get(i);
            TargetModelEntity newEntity = targetModels.get(i);

            // 使用 recordWithContext() 方法，传入上下文信息
            opLogManualRecorder.recordWithContext(
                    OpLogRecordRequest.inBatchWithChange(
                            batchId,
                            "工厂指标",
                            OperationType.UPDATE,
                            "指标",
                            newEntity.getTargetCnname(),
                            "修改了名称为#{targetCnname}的指标",
                            username,
                            oldEntity,
                            newEntity
                    ),
                    context  // 传入从主线程获取的上下文
            );
        }

    }

    @Override
    public void addTargetGroup(TargetGroupInsertDTO insertDTO) {
        this.checkFrequency(insertDTO.getFrequency(), insertDTO.getFrequencyUnit());
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);
        Date date = new Date();
        insertDTO.setCreateTime(date);
        insertDTO.setUpdateTime(date);
        TargetModelDataSourceTypeEnum dataSourceType = TargetModelDataSourceTypeEnum.getByCode(insertDTO.getDataSourceType());
        if (dataSourceType == null) {
            throw new ResponseException("数据来源类型错误");
        }
        TableCreateOrUpdateDTO tableDTO = insertDTO.getTableDTO();
        // 不同数据来源的处理
        switch (dataSourceType) {
            case SQL:
                // 如果存在sql脚本，需要校验查询的字段列数和 表定义的字段列数是否一致
                checkSqlColumnSize(insertDTO.getScript(), insertDTO.getTableDTO());
                insertDTO.setMethodName(MethodConst.COMMON_TARGET_GROUP_COLLECTOR);
                break;
            case API:
                if (apiTransformService.detail(insertDTO.getApiTransformId()) == null) {
                    throw new ResponseException("api transform name no exist");
                }
                tableDTO.setSmartCal(true);
                insertDTO.setMethodName(MethodConst.API_TARGET_GROUP_COLLECTOR);
                break;
            default:
                throw new ResponseException("dataSourceType is not supported in this interface!");
        }
        // 指标组编码未填则由系统自动生成
        insertDTO.setTargetName(StringUtils.isNotBlank(insertDTO.getTargetName()) ? insertDTO.getTargetName() : UUID.randomUUID().toString());
        try {
            // 建表
            tableDTO.setUsername(insertDTO.getUsername());
            tableDTO.setTableSchema(Constant.DFS_METRICS);
            tableService.createTableStructure(tableDTO);
            // 添加表结构定义
            tableService.saveTableConf(tableDTO);
            // 添加不存在的自动指标
            TargetModelEntity targetModelEntity = JacksonUtil.convertObject(insertDTO, TargetModelEntity.class);
            addAutoTarget(targetModelEntity);
            // 创建指标模型和表的关联表
            targetModelTableRelatedService.save(
                    TargetModelTableRelatedEntity.builder()
                            .targetName(targetModelEntity.getTargetName())
                            .modelId(targetModelEntity.getModelId())
                            .tableSchema(tableDTO.getTableSchema())
                            .tableName(tableDTO.getTableName())
                            .build()
            );
            // 删除并创建表索引
            tableService.dropAndCreateTableIndex(tableDTO);
            insertDTO.setTargetModelId(String.valueOf(targetModelEntity.getId()));
            // 提交事务
            dataSourceTransactionManager.commit(transactionStatus);
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus); //最好是放在catch 里面,防止程序异常而事务一直卡在哪里未提交
            // 需要判断一下是否是表已存在异常，防止误删已存在的表
            if (!e.getMessage().equals(RespCodeEnum.TABLE_EXIST.getMsgDes())) {
                // 事务中存在DDL无法回滚，需手动删除表
                tableService.dropTable(tableDTO.getTableSchema(), tableDTO.getTableName());
            }
            throw e;
        } finally {
            // 删除缓存
//            redisTemplate.delete(RedisKeyPrefix.TARGET_METHOD_LIST);
            redisTemplate.expire(RedisKeyPrefix.TARGET_METHOD_LIST, 1, TimeUnit.SECONDS);
        }
    }

    /**
     * 如果存在sql脚本，需要校验查询的字段列数和 表定义的字段列数是否一致
     */
    private void checkSqlColumnSize(String script, TableCreateOrUpdateDTO tableDTO) {
        if (StringUtils.isBlank(script)) {
            return;
        }
        ReturnSqlDTO returnSqlDTO = tableService.sqlIsValid(SelectSqlDTO.builder()
                .sql(script)
                .dataSourceType(TargetModelDataSourceTypeEnum.SQL.getCode())
                .tableName(tableDTO.getTableName())
                .tableSchema(tableDTO.getTableSchema())
                .build());
        if (Boolean.FALSE.equals(returnSqlDTO.getIsValid())) {
            throw new ResponseException("脚本校验失败：" + returnSqlDTO.getErrMsg());
        }
        // 脚本查询的字段列数(除去id字段)
        int scriptFieldSize = returnSqlDTO.getFields().size();
        // 表定义的字段列数(除去id字段)
        long fieldsSize = tableDTO.getFields().stream().filter(field -> !field.getFieldCode().equals("id")).count();
        if (scriptFieldSize != fieldsSize) {
            throw new ResponseException(RespCodeEnum.SELECT_SQL_FIELD_NUM_NOT_EQUAL_TABLE_FIELD_NUM);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTargetGroup(TargetGroupUpdateDTO updateDTO) {
        this.checkFrequency(updateDTO.getFrequency(), updateDTO.getFrequencyUnit());
        Date date = new Date();
        updateDTO.setUpdateTime(date);
        // 更新表结构,内置表不允许修改表结构，只允许修改频率
        TargetModelEntity entity = getEntityById(updateDTO.getTargetModelId());
        if (entity.getIsInnerTarget()) {
            this.lambdaUpdate()
                    .eq(TargetModelEntity::getId, updateDTO.getTargetModelId())
                    .set(TargetModelEntity::getFrequency, updateDTO.getFrequency())
                    .set(TargetModelEntity::getFrequencyUnit, updateDTO.getFrequencyUnit())
                    .set(TargetModelEntity::getUnit, updateDTO.getUnit())
                    .set(TargetModelEntity::getUpdateTime, date)
                    .update();
            return;
        }
        TargetModelDataSourceTypeEnum dataSourceType = TargetModelDataSourceTypeEnum.getByCode(entity.getDataSourceType());
        if (dataSourceType == null) {
            throw new ResponseException("数据来源类型错误");
        }
        // 不同数据来源的处理
        switch (dataSourceType) {
            case SQL:
                // 如果存在sql脚本，需要校验查询的字段列数和 表定义的字段列数是否一致
                checkSqlColumnSize(updateDTO.getScript(), updateDTO.getTableDTO());
                break;
            case API:
                if (apiTransformService.detail(updateDTO.getApiTransformId()) == null) {
                    throw new ResponseException("api transform name no exist");
                }
                break;
            default:
                throw new ResponseException("dataSourceType is not supported in this interface!");
        }
        // 更新指标组
        this.lambdaUpdate()
                .eq(TargetModelEntity::getId, updateDTO.getTargetModelId())
                .set(TargetModelEntity::getTargetCnname, updateDTO.getTargetCnname())
                .set(TargetModelEntity::getScript, updateDTO.getScript())
                .set(TargetModelEntity::getFrequency, updateDTO.getFrequency())
                .set(TargetModelEntity::getFrequencyUnit, updateDTO.getFrequencyUnit())
                .set(TargetModelEntity::getUnit, updateDTO.getUnit())
                .set(TargetModelEntity::getApiTransformId, updateDTO.getApiTransformId())
                .set(TargetModelEntity::getUpdateTime, date)
                .update();
        // 更新target_dict的指标中文名
        targetDictService.lambdaUpdate().eq(TargetDictEntity::getTargetName, updateDTO.getTargetName())
                .set(TargetDictEntity::getTargetCnname, updateDTO.getTargetCnname())
                .update();
        TableCreateOrUpdateDTO tableDTO = updateDTO.getTableDTO();
        tableDTO.setUsername(updateDTO.getUsername());
        tableDTO.setTableSchema(Constant.DFS_METRICS);
        tableService.updateTableStructure(tableDTO);
        // 删除并创建表索引
        tableService.dropAndCreateTableIndex(tableDTO);
        // 删除缓存
//        redisTemplate.delete(RedisKeyPrefix.TARGET_METHOD_LIST);
        redisTemplate.expire(RedisKeyPrefix.TARGET_METHOD_LIST, 1, TimeUnit.SECONDS);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTargetGroup(TargetGroupDeleteDTO deleteDTO) {
        // 删除指标组定义
        String targetName = deleteDTO.getTargetName();
        TargetModelEntity targetModel = lambdaQuery().eq(TargetModelEntity::getTargetName, targetName)
                .eq(TargetModelEntity::getModelId, deleteDTO.getModelId()).one();
        if (targetModel == null) {
            return;
        }
        if (targetModel.getDataSourceType() == null || TargetModelDataSourceTypeEnum.INNER.getCode().equals(targetModel.getDataSourceType())) {
            throw new ResponseException("内置指标组不能删除");
        }
        ModelEntity model = modelMapper.selectById(targetModel.getModelId());
        if (model != null) {
            targetDictService.lambdaUpdate().eq(TargetDictEntity::getTargetName, targetName).eq(TargetDictEntity::getModelType, model.getType()).remove();
            targetMethodService.lambdaUpdate().eq(TargetMethodEntity::getTargetName, targetName).eq(TargetMethodEntity::getModelType, model.getType()).remove();
        }
        this.removeEntityById(targetModel.getId());
        // 删除指标组报警
        targetAlarmService.deleteByTargetName(targetName);
        // 删除表关联表
        targetModelTableRelatedService.lambdaUpdate().eq(TargetModelTableRelatedEntity::getTargetName, targetName)
                .eq(TargetModelTableRelatedEntity::getModelId, deleteDTO.getModelId())
                .remove();

        // 删除表索引定义表
        TableCreateOrUpdateDTO tableDTO = deleteDTO.getTableDTO();
        tableIndexService.lambdaUpdate().eq(TableIndexEntity::getTableSchema, tableDTO.getTableSchema())
                .eq(TableIndexEntity::getTableName, tableDTO.getTableName())
                .remove();
        // 删除指标表结构
        TableDeleteDTO tableDeleteDTO = TableDeleteDTO.builder()
                .tableSchema(tableDTO.getTableSchema())
                .tableName(tableDTO.getTableName())
                .build();
        tableService.deleteTableStructure(tableDeleteDTO);
        // 删除指标缓存
//        redisTemplate.delete(RedisKeyPrefix.TARGET_METHOD_LIST);
        redisTemplate.expire(RedisKeyPrefix.TARGET_METHOD_LIST, 1, TimeUnit.SECONDS);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTargetGroup(Integer targetModelId) {
        TargetModelEntity targetModel = getById(targetModelId);
        deleteTargetGroupInner(targetModel);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTargetGroup2(Integer modelId, String targetName) {
        TargetModelEntity targetModel = this.lambdaQuery()
                .eq(TargetModelEntity::getTargetName, targetName)
                .eq(TargetModelEntity::getModelId, modelId).one();
        deleteTargetGroupInner(targetModel);
    }

    private void deleteTargetGroupInner(TargetModelEntity targetModel) {
        if (targetModel == null) {
            return;
        }
        if (targetModel.getDataSourceType() == null || TargetModelDataSourceTypeEnum.INNER.getCode().equals(targetModel.getDataSourceType())) {
            throw new ResponseException("内置指标组不能删除");
        }
        String targetName = targetModel.getTargetName();
        ModelEntity model = modelMapper.selectById(targetModel.getModelId());
        if (model != null) {
            targetDictService.lambdaUpdate().eq(TargetDictEntity::getTargetName, targetName).eq(TargetDictEntity::getModelType, model.getType()).remove();
            targetMethodService.lambdaUpdate().eq(TargetMethodEntity::getTargetName, targetName).eq(TargetMethodEntity::getModelType, model.getType()).remove();
        }
        // 删除自己
        removeEntityById(targetModel.getId());
        // 删除指标组报警
        targetAlarmService.deleteByTargetName(targetName);
        // 删缓存
        redisTemplate.expire(RedisKeyPrefix.TARGET_METHOD_LIST, 1, TimeUnit.SECONDS);
        // 删除表
        TargetModelTableRelatedEntity targetModelTableRelated = targetModelTableRelatedService.lambdaQuery()
                .eq(TargetModelTableRelatedEntity::getTargetName, targetName)
                .eq(TargetModelTableRelatedEntity::getModelId, targetModel.getModelId())
                .one();
        if (targetModelTableRelated != null) {
            targetModelTableRelatedService.removeById(targetModelTableRelated.getId());
            if (TargetModelDataSourceTypeEnum.SQL.getCode().equals(targetModel.getDataSourceType())) {
                tableIndexService.lambdaUpdate()
                        .eq(TableIndexEntity::getTableSchema, targetModelTableRelated.getTableSchema())
                        .eq(TableIndexEntity::getTableName, targetModelTableRelated.getTableName())
                        .remove();
                tableService.deleteTableStructure(TableDeleteDTO.builder()
                        .tableSchema(targetModelTableRelated.getTableSchema())
                        .tableName(targetModelTableRelated.getTableName())
                        .build()
                );
            } else if (TargetModelDataSourceTypeEnum.VIEW.getCode().equals(targetModel.getDataSourceType())) {
                tableService.lambdaUpdate()
                        .eq(TableEntity::getTableSchema, targetModelTableRelated.getTableSchema())
                        .eq(TableEntity::getTableName, targetModelTableRelated.getTableName())
                        .remove();
                // 删除视图
                tableService.deleteTableView(targetModelTableRelated.getTableSchema(), targetModelTableRelated.getTableName());
            }
        }
    }

    @Override
    public TargetImportResDTO getTargetGroupImportTargets(Integer modelId) {
        if (modelId == null) {
            throw new ResponseException(RespCodeEnum.TARGET_FAIL2CHOOSE);
        }
        ModelEntity modelEntity = modelMapper.selectById(modelId);
        // 1、处理所有可以导入的指标
        List<TargetImportDTO> allTargets = new ArrayList<>();
        // 1.2、内置指标
        List<TargetDictEntity> targetDictEntities = targetDictService.lambdaQuery()
                .eq(TargetDictEntity::getModelType, modelEntity.getType())
                .eq(TargetDictEntity::getModelCode, modelEntity.getCode())
                .list();
        List<TargetDictEntity> innerTargets = targetDictEntities.stream().filter(TargetDictEntity::getIsInnerTarget).collect(Collectors.toList());
        for (TargetDictEntity entity : innerTargets) {
            allTargets.add(TargetImportDTO.builder().targetName(entity.getTargetName()).targetCnname(entity.getTargetCnname()).build());
        }
        // 1.3、第三方添加的指标组
        Map<String, String> map = targetDictEntities.stream().collect(Collectors.toMap(TargetDictEntity::getTargetName, TargetDictEntity::getTargetCnname));
        List<String> thirdPartTargetNames = targetDictEntities.stream()
                .filter(o -> !o.getIsInnerTarget()).map(TargetDictEntity::getTargetName)
                .collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(thirdPartTargetNames)) {
            List<TargetModelTableRelatedEntity> modelTableRelatedEntities = targetModelTableRelatedService.lambdaQuery().in(TargetModelTableRelatedEntity::getTargetName, thirdPartTargetNames).list();
            for (TargetModelTableRelatedEntity entity : modelTableRelatedEntities) {
                allTargets.add(TargetImportDTO.builder().targetName(entity.getTargetName()).targetCnname(map.get(entity.getTargetName())).build());
            }
        }
        List<TargetModelEntity> ownExistAutoTargets = this.lambdaQuery().eq(TargetModelEntity::getModelId, modelId).list();
        for (TargetModelEntity entity : ownExistAutoTargets) {
            allTargets.add(TargetImportDTO.builder().targetName(entity.getTargetName()).targetCnname(entity.getTargetCnname()).build());
        }
        // 去重，并设置指标类型名称
        allTargets = allTargets.stream().collect(Collectors.collectingAndThen(
                Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(TargetImportDTO::getTargetName))), ArrayList::new));
        for (TargetImportDTO entity : allTargets) {
            entity.setTypeName(AUTO);
        }

        // 2、处理自身已添加的指标
        List<TargetImportDTO> ownTargets = new ArrayList<>();
        // 2.1、自身已有自动指标
        for (TargetModelEntity entity : ownExistAutoTargets) {
            TargetImportDTO build = TargetImportDTO.builder().targetName(entity.getTargetName()).targetCnname(entity.getTargetCnname()).typeName(AUTO).build();
            ownTargets.add(build);
        }
        return TargetImportResDTO.builder().allTargets(allTargets).ownTargets(ownTargets).build();
    }

    @Override
    public void addTargetGroupView(TargetGroupInsertDTO insertDTO) {
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);
        Date date = new Date();
        insertDTO.setCreateTime(date);
        insertDTO.setUpdateTime(date);
        // 指标组编码未填则由系统自动生成
        insertDTO.setTargetName(StringUtils.isNotBlank(insertDTO.getTargetName()) ? insertDTO.getTargetName() : UUID.randomUUID().toString());
        TableCreateOrUpdateDTO tableDTO = insertDTO.getTableDTO();
        try {
            if (StringUtils.isBlank(insertDTO.getScript())) {
                throw new ResponseException(RespCodeEnum.CREATE_TARGET_GROUP_VIEW_NEED_SCRIPT);
            }
            // 如果存在sql脚本，需要校验查询的字段列数和 表定义的字段列数是否一致
            checkSqlColumnSize(insertDTO.getScript(), insertDTO.getTableDTO());
            tableDTO.setTableSchema(Constant.DFS_METRICS);
            // 创建视图
            tableService.createTableView(tableDTO.getTableSchema(), tableDTO.getTableName(), insertDTO.getScript());
            // 添加表结构定义
            tableService.saveTableConf(tableDTO);
            // 创建视图不需要计算频率
            insertDTO.setFrequency(null);
            insertDTO.setFrequencyUnit(null);
            // 添加不存在的自动指标
            TargetModelEntity targetModelEntity = JacksonUtil.convertObject(insertDTO, TargetModelEntity.class);
            addAutoTarget(targetModelEntity);
            // 创建指标模型和表的关联表
            targetModelTableRelatedService.save(
                    TargetModelTableRelatedEntity.builder()
                            .targetName(targetModelEntity.getTargetName())
                            .modelId(targetModelEntity.getModelId())
                            .tableSchema(tableDTO.getTableSchema())
                            .tableName(tableDTO.getTableName())
                            .build()
            );
            insertDTO.setTargetModelId(String.valueOf(targetModelEntity.getId()));
            // 提交事务
            dataSourceTransactionManager.commit(transactionStatus);
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus); //最好是放在catch 里面,防止程序异常而事务一直卡在哪里未提交
            throw e;
        }
    }

    @Override
    public void updateTargetGroupView(TargetGroupUpdateDTO updateDTO) {
        Date date = new Date();
        updateDTO.setUpdateTime(date);
        TableCreateOrUpdateDTO tableDTO = updateDTO.getTableDTO();
        // 如果存在sql脚本，需要校验查询的字段列数和 表定义的字段列数是否一致
        checkSqlColumnSize(updateDTO.getScript(), tableDTO);
        // 更新指标组
        this.lambdaUpdate()
                .eq(TargetModelEntity::getId, updateDTO.getTargetModelId())
                .set(TargetModelEntity::getTargetCnname, updateDTO.getTargetCnname())
                .set(TargetModelEntity::getScript, updateDTO.getScript())
                .set(TargetModelEntity::getUpdateTime, date)
                .update();
        // 更新target_dict的指标中文名
        targetDictService.lambdaUpdate().eq(TargetDictEntity::getTargetName, updateDTO.getTargetName())
                .set(TargetDictEntity::getTargetCnname, updateDTO.getTargetCnname())
                .update();
        // 刷新表结构定义表
        tableService.lambdaUpdate().eq(TableEntity::getTableSchema, tableDTO.getTableSchema())
                .eq(TableEntity::getTableName, tableDTO.getTableName()).remove();
        tableService.saveTableConf(tableDTO);
        // 修改视图
        tableService.deleteTableView(Constant.DFS_METRICS, tableDTO.getTableName());
        tableService.createTableView(Constant.DFS_METRICS, tableDTO.getTableName(), updateDTO.getScript());
    }

    /**
     * 校验字符格式，只能包含字母、数字和下划线
     *
     * @param s
     */
    private void verifyData(String s) {
        /*if (!s.matches(TARGET_NAME_PATTERN)) {
            throw new ResponseException(RespCodeEnum.TARGET_NAME_FORMAT_ERROR);
        }*/
    }

    @Override
    public List<TargetModelEntity> getTargetModelEntities() {
        if (CollectionUtils.isEmpty(targetModelEntities)) {
            refresh();
        }
        return targetModelEntities;
    }

    @Override
    public TargetModelEntity getByTargetNameMap(String targetName) {
        return targetNameMap.get(targetName);
    }

    @Override
    public TargetModelEntity getByTargetModelMap(String targetName, Integer modelId) {
        return targetModelMap.get(targetName + Constant.UNDERLINE + modelId);
    }

    @Override
    public void refresh() {
        targetModelEntities.clear();
        List<TargetModelEntity> list = this.lambdaQuery()
//                .isNotNull(TargetModelEntity::getFrequency)
//                .gt(TargetModelEntity::getFrequency, 0)
                .eq(TargetModelEntity::getEnable, true)
                .list();
        List<TargetModelEntity> collect = list.stream().filter(o -> o.getFrequency() != null && o.getFrequency() > 0).collect(Collectors.toList());
        targetModelEntities.addAll(collect);

        redisTemplate.opsForValue().set(RedisKeyPrefix.TARGET_METHOD_LIST, null, 1, TimeUnit.HOURS);
        //按指标名分组
        targetNameMap.clear();
        targetNameMap.putAll(
                list.stream().collect(Collectors.groupingBy(TargetModelEntity::getTargetName,
                        Collectors.collectingAndThen(Collectors.toList(), value -> value.get(0))))
        );
        //按指标名和modelId分组
        targetModelMap.clear();
        targetModelMap.putAll(
                list.stream().collect(Collectors.groupingBy(o -> o.getTargetName() + Constant.UNDERLINE + o.getModelId(),
                        Collectors.collectingAndThen(Collectors.toList(), value -> value.get(0))))
        );
    }


    @Override
    public DataPageVO dataPage(DataPageDTO dto) {
        TargetModelEntity targetModel = this.getById(dto.getTargetModelId());
        if (targetModel == null) {
            throw new ResponseException(String.format("找不到targetModelId为[%s]的实例", dto.getTargetModelId()));
        }
        TargetModelTableRelatedEntity tableRelated = targetModelTableRelatedService.lambdaQuery()
                .eq(TargetModelTableRelatedEntity::getTargetName, targetModel.getTargetName())
                .eq(TargetModelTableRelatedEntity::getModelId, targetModel.getModelId())
                .one();
        if (tableRelated == null) {
            throw new ResponseException(String.format("指标[%s]未关联表", targetModel.getTargetCnname()));
        }
        // 中文映射表
        List<TableEntity> tableConfigs = tableService.lambdaQuery()
                .eq(TableEntity::getTableSchema, tableRelated.getTableSchema())
                .eq(TableEntity::getTableName, tableRelated.getTableName())
                .orderByAsc(TableEntity::getId)
                .list();
        // 这几个字段排在最前面
        LinkedHashMap<String, String> linkMap = new LinkedHashMap<>();
        List<String> firstColumns = List.of("记录日期", "记录时间", "最新统计时间");
        for (TableEntity tableConfig : tableConfigs) {
            if(firstColumns.contains(tableConfig.getFieldName())) {
                linkMap.put(tableConfig.getFieldCode(), tableConfig.getFieldName());
            }
        }
        Map<String, String> columnCodeNameMap = tableConfigs.stream().collect(() -> linkMap, (n, v) -> n.putIfAbsent(v.getFieldCode(), v.getFieldName()), HashMap::putAll);

        // 分页参数
        String tableName = "`" + tableRelated.getTableSchema() + "`.`" + tableRelated.getTableName() + "`";
        int current = dto.getCurrent() == null ? 1 : dto.getCurrent();
        int size = dto.getSize() == null ? Integer.MAX_VALUE : dto.getSize();
        int offset = (current - 1) * size;
        long total = tableMapper.dataCount(tableName);
        Page<LinkedHashMap<String, Object>> page = new Page<>(current, size, total);
        if (total > 0) {
            List<TableColumnDefineVO> columnDefines = tableMapper.getTableColumns(tableRelated.getTableSchema(), tableRelated.getTableName());
            List<LinkedHashMap<String, Object>> records = dataPageWithCast(columnDefines, tableName, offset, size);
            tableService.formatterQueryR(records);
            page.setRecords(records);
        }
        return DataPageVO.builder()
                .columnCodeNameMap(columnCodeNameMap)
                .page(page)
                .targetCnName(targetModel.getTargetCnname())
                .build();
    }

    public List<LinkedHashMap<String, Object>> dataPageWithCast(
            List<TableColumnDefineVO> columnDefines,
            String tableName,
            int offset,
            int pageSize
    ) {


        // 1. 动态生成 SELECT 部分（对 TINYINT(1) 列添加 CAST）
        String selectClause = columnDefines.stream()
                .map(col -> {
                    String colName = col.getColumnName();
                    String dataType = col.getDataType();
                    // 如果是 TINYINT(1)，则用 CAST 转整数
                    return "TINYINT".equalsIgnoreCase(dataType)
                            ? "CAST(" + colName + " AS SIGNED) AS " + colName
                            : colName;
                })
                .collect(Collectors.joining(", "));

        // 2. 判断是否存在主键, 有则添加倒排语句
        String orderBYSql = columnDefines.stream().filter(e -> "PRI".equalsIgnoreCase(e.getColumnKey()))
                .findAny().map(e -> "order by %s desc".formatted(e.getColumnName())).orElse("");
        String sql = String.format(
                "SELECT %s FROM %s %s LIMIT %d, %d",
                selectClause, tableName, orderBYSql, offset, pageSize
        );
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            LinkedHashMap<String, Object> row = new LinkedHashMap<>();
            for (TableColumnDefineVO col : columnDefines) {
                String colName = col.getColumnName();
                row.put(colName, rs.getObject(colName));
            }
            return row;
        });
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refreshMetrics(MetricsUpsertDTO dto) {
        log.info("【metrics初始化】模块{} 正在触发刷新任务, 参数:{}", dto.getModule(), JacksonUtil.toJSONString(dto));
        Date now = new Date();
        // 刷指标
        List<TargetDTO> targets = dto.getTargets();
        if (!CollectionUtils.isEmpty(targets)) {
            // 1. 模型
            List<ModelEntity> existModels = modelService.lambdaQuery().eq(ModelEntity::getType, Constant.BASE_TARGET_GROUP).list();
            //      当前排序
            AtomicInteger curSeq = new AtomicInteger(existModels.stream().filter(e -> !Constant.CUSTOM_TARGET.equals(e.getCode())).map(ModelEntity::getSeq).filter(Objects::nonNull).max(Integer::compareTo).orElse(0));
            Set<String> existModelCodeSet = existModels.stream().map(ModelEntity::getCode).collect(Collectors.toSet());
            //      需要保存的模型
            Map<String, List<TargetDTO>> targetModelCodeGroup = targets.stream()
                    .filter(e -> !existModelCodeSet.contains(e.getModelCode()))
                    .collect(Collectors.groupingBy(TargetDTO::getModelCode));
            List<ModelEntity> saveModels = targetModelCodeGroup.values().stream()
                    .map(innerTargets -> {
                        TargetDTO innerDTO = innerTargets.get(0);
                        return ModelEntity.builder()
                                .type(Constant.BASE_TARGET_GROUP)
                                .code(innerDTO.getModelCode())
                                .name(innerDTO.getModelName())
                                .seq(curSeq.incrementAndGet())
                                .pid(-1)
                                .build();
                    })
                    .collect(Collectors.toList());
            modelService.saveBatch(saveModels);
            //      总的
            List<ModelEntity> allModels = modelService.lambdaQuery().eq(ModelEntity::getType, Constant.BASE_TARGET_GROUP).list();
            Map<String, Integer> modelIdCodeMap = allModels.stream().collect(Collectors.toMap(ModelEntity::getCode, ModelEntity::getId));
            targets.forEach(e -> e.setModelId(modelIdCodeMap.get(e.getModelCode())));

            // 2. 指标
            List<String> targetNames = targets.stream().map(TargetDTO::getTargetName).collect(Collectors.toList());
            List<TargetModelEntity> existTargetModels = this.lambdaQuery().in(TargetModelEntity::getTargetName, targetNames).list();
            Map<String, TargetModelEntity> existTargetNameMap = existTargetModels.stream().collect(Collectors.toMap(TargetModelEntity::buildTargetUniCode, Function.identity()));
            List<TargetModelEntity> saveTargetModels = targets.stream()
                    .map(e -> {
                        TargetModelEntity existTargetModel = existTargetNameMap.get(e.buildTargetUniCode());
                        if (existTargetModel != null) {
                            existTargetModel.setTargetCnname(e.getTargetCname());
                            existTargetModel.setMethodName(e.getMethodName());
                            existTargetModel.setMethodCname(e.getMethodCname());
                            existTargetModel.setDataSourceType(e.getDataSourceType());
                            existTargetModel.setUpdateTime(now);
                            existTargetModel.setSdkModule(dto.getModule());
                            existTargetModel.setScript(e.getSql());
                            existTargetModel.setHidden(e.getHidden());
                            existTargetModel.setFrequency(e.getFrequency());
                            existTargetModel.setFrequencyUnit(Optional.ofNullable(e.getFrequencyUnit()).map(FrequencyUnit::getUnit).orElse(Constant.MINUTE));
                            return existTargetModel;
                        }
                        return TargetModelEntity.builder()
                                .modelId(e.getModelId())
                                .targetName(e.getTargetName())
                                .targetCnname(e.getTargetCname())
                                .methodName(e.getMethodName())
                                .methodCname(e.getMethodCname())
                                .dataSourceType(e.getDataSourceType())
                                .sdkModule(dto.getModule())
                                .frequency(e.getFrequency())
                                .frequencyUnit(Optional.ofNullable(e.getFrequencyUnit()).map(FrequencyUnit::getUnit).orElse(Constant.MINUTE))
                                .script(e.getSql())
                                .source(AUTO)
                                .enable(true)
                                .hidden(e.getHidden())
                                .build();
                    })
                    .collect(Collectors.toList());
            this.saveOrUpdateBatch(saveTargetModels);
            // 3. 指标关联表
            List<TargetModelTableRelatedEntity> existRelations = targetModelTableRelatedService.lambdaQuery().in(TargetModelTableRelatedEntity::getTargetName, targetNames).list();
            Map<String, TargetModelTableRelatedEntity> existRelationMap = existRelations.stream().collect(Collectors.toMap(TargetModelTableRelatedEntity::buildTargetUniCode, Function.identity()));
            List<TargetModelTableRelatedEntity> saveRelations = targets.stream()
                    .map(e -> {
                        TargetModelTableRelatedEntity existRelation = existRelationMap.get(e.buildTargetUniCode());
                        if (existRelation != null) {
                            existRelation.setTableSchema(e.getTableSchema());
                            existRelation.setTableName(e.getTableName());
                            return existRelation;
                        }
                        return TargetModelTableRelatedEntity.builder()
                                .targetName(e.getTargetName())
                                .modelId(e.getModelId())
                                .tableSchema(e.getTableSchema())
                                .tableName(e.getTableName())
                                .build();
                    })
                    .collect(Collectors.toList());
            targetModelTableRelatedService.saveOrUpdateBatch(saveRelations);
        }
        // 刷表
        tableService.refreshTable(dto.getTableColumns());
        // 刷视图
        for (TargetDTO target : targets) {
            if (DateSourceType.VIEW.code.equals(target.getDataSourceType())) {
                tableService.createTableView(target.getTableSchema(), target.getTableName(), target.getSql());
            }
        }
        // 删除锁
        for (TargetDTO target : targets) {
            redisTemplate.delete(RedisKeyPrefix.getMetricsLock(target.getTargetName()));
        }
        this.refresh();
    }

    @Override
    public void triggerCallback(TriggerCallbackDTO dto) {
        TargetModelEntity targetModel = this.getById(dto.getTargetModelId());
        if(targetModel == null) {
            log.info("【metrics-回调】触发器在执行时，未找到targetModelId: {}", dto.getTargetModelId());
            return;
        }
        targetAlarmService.triggerAlarmInner(targetModel, dto.getOriginTargetDataList());
        // 刷新时间
        this.lambdaUpdate()
                .eq(TargetModelEntity::getId, dto.getTargetModelId())
                .set(TargetModelEntity::getLastTime, new Date())
                .update();
        if (StringUtils.isNotBlank(dto.getErr())) {
            log.warn("【metrics-回调】触发器在执行时遇到错误，msg:{}", dto.getErr());
        }
        // 删除锁
        redisTemplate.delete(RedisKeyPrefix.getMetricsLock(targetModel.getTargetName()));
    }

    /**
     * 通知精制表的状态
     */
    public void noticeJingzhiTableStatus(List<JingzhiTableStatusDTO> dto) {
        OpenApiDTO openApiDTO = OpenApiDTO.builder()
                .sendReqObject(dto)
                .modelCode(OpenApiEnum.AI_UPDATE_TABLE_STATUS.getModelCode())
                .interfaceCode(OpenApiEnum.AI_UPDATE_TABLE_STATUS.getInterfaceCode())
                .build();
        // 发送精制
        try {
            openApiConfigService.callOpenUrl(openApiDTO);
            log.info("【通知精制-变更表状态】接口调用成功");
        } catch (Exception e) {
            log.error("【通知精制-变更表状态】时遇到错误", e);
        }
    }

    @Override
    public void run(String... args) {
        refresh();
        resetCountTargetCache();
        noticeJingzhi(this.list());
    }

    @Override
    public void aiVector(JingzhiVectorEnum vectorEnum) {
        if (vectorEnum == null) {
            return;
        }

        log.info("【AI向量化信息】 - {} 接口调用开始", vectorEnum.name);
        // 1. 从classpath读取Excel文件
        ClassPathResource resource = new ClassPathResource(vectorEnum.getPath());

        // 2. 创建MultipartFile对象
        MultipartFile multipartFile = null;
        try {
            multipartFile = createMultipartFileFromResource(resource, vectorEnum.getFilename());
        } catch (Exception e) {
            log.error("【AI向量化信息】 - {} 构造传输文件失败", vectorEnum.name, e);
        }

        // 3. 创建原有的请求对象
        OpenApiDTO openApiDTO = OpenApiDTO.builder()
                .modelCode(OpenApiEnum.AI_VECTOR.getModelCode())
                .interfaceCode(OpenApiEnum.AI_VECTOR.getInterfaceCode())
                .build();
        ExtRequestReq req = openApiConfigService.getRequestReq(openApiDTO);

        // 4. 组装formData参数
        Map<String, Object> formDataParams = new HashMap<>();
        formDataParams.put("file", multipartFile);
        formDataParams.put("type", vectorEnum.code);

        // 5. 调用接口，设置超时时间
        JSONObject result = ExtApiUtil.callWithFormData(req, formDataParams, 1000 * 60 * 25);
        if (result == null) {
            throw new ResponseException("返回为空");
        }
        if (Integer.valueOf(9999).equals(result.get("code"))) {
            throw new ResponseException("向量化进程资源当前已被占用，请稍后再试");
        }
        log.info("【AI向量化信息】 - {} 接口调用成功: {}", vectorEnum.name, result);
    }

    /**
     * 将ClassPathResource转换为MultipartFile
     */
    private MultipartFile createMultipartFileFromResource(ClassPathResource resource, String originalFilename) throws Exception {
        try (InputStream inputStream = resource.getInputStream(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int bytesRead;

            // 读取文件内容到字节数组
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            byte[] fileBytes = outputStream.toByteArray();

            // 根据文件扩展名确定Content-Type
            String contentType = FileUtil.getContentType(originalFilename);

            return new MockMultipartFile(
                    "file",
                    originalFilename,
                    contentType,
                    fileBytes
            );
        }
    }
}
