package com.yelink.dfs.service.impl.model;

import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.DictTypeEnum;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.model.FacilitiesTypeEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.constant.target.TargetModelDataSourceTypeEnum;
import com.yelink.dfs.entity.alarm.dto.AlarmDefinitionVo;
import com.yelink.dfs.entity.common.ModelTypeDTO;
import com.yelink.dfs.entity.common.QueryDTO;
import com.yelink.dfs.entity.common.TableEntity;
import com.yelink.dfs.entity.common.TargetGroupModelDTO;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.DeviceSensorEntity;
import com.yelink.dfs.entity.device.ProcessAssemblyEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.AreaEntity;
import com.yelink.dfs.entity.model.CompanyEntity;
import com.yelink.dfs.entity.model.FacSensorEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.model.ManageInstanceDTO;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.model.ModelSnapshot;
import com.yelink.dfs.entity.model.WorkCenterDeviceEntity;
import com.yelink.dfs.entity.model.WorkCenterTeamEntity;
import com.yelink.dfs.entity.model.dto.ExcelModelDTO;
import com.yelink.dfs.entity.model.dto.InstanceDTO;
import com.yelink.dfs.entity.model.dto.ModelPageDTO;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.AlarmModelEntity;
import com.yelink.dfs.entity.target.TargetAlarmEntity;
import com.yelink.dfs.entity.target.TargetDictEntity;
import com.yelink.dfs.entity.target.TargetMethodEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.TargetModelTableRelatedEntity;
import com.yelink.dfs.entity.target.TargetThresholdEntity;
import com.yelink.dfs.entity.target.dto.TargetInstanceDTO;
import com.yelink.dfs.mapper.device.DeviceMapper;
import com.yelink.dfs.mapper.manufacture.ProductionLineMapper;
import com.yelink.dfs.mapper.model.FacSensorMapper;
import com.yelink.dfs.mapper.model.FacUserMapper;
import com.yelink.dfs.mapper.model.FacilitiesMapper;
import com.yelink.dfs.mapper.model.GridMapper;
import com.yelink.dfs.mapper.model.ModelMapper;
import com.yelink.dfs.mapper.model.WorkCenterMapper;
import com.yelink.dfs.mapper.order.WorkOrderMapper;
import com.yelink.dfs.mapper.target.TargetThresholdMapper;
import com.yelink.dfs.open.v2.model.dto.*;
import com.yelink.dfs.open.v2.model.vo.ModelBatchDeleteResultVO;
import com.yelink.dfs.open.v2.model.vo.ModelDetailVO;
import com.yelink.dfs.open.v2.model.vo.ModelListVO;
import com.yelink.dfs.open.v2.model.vo.ModelSyncResultVO;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.alarm.AlarmDefinitionService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.device.DeviceSensorService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.device.ProcessAssemblyService;
import com.yelink.dfs.service.model.AreaService;
import com.yelink.dfs.service.model.CompanyService;
import com.yelink.dfs.service.model.FacSensorService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.model.WorkCenterDeviceService;
import com.yelink.dfs.service.model.WorkCenterTeamService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.ProcedureService;
import com.yelink.dfs.service.sensor.SensorService;
import com.yelink.dfs.service.sys.TableService;
import com.yelink.dfs.service.target.AlarmModelService;
import com.yelink.dfs.service.target.TargetAlarmService;
import com.yelink.dfs.service.target.TargetDictService;
import com.yelink.dfs.service.target.TargetMethodService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.service.target.TargetModelTableRelatedService;
import com.yelink.dfs.service.user.SysTeamService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.DeviceModelEnum;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.SensorTypeEnum;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.dfscommon.exception.BatchOperationException;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.yelink.dfs.constant.Constant.PID_LINE;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:14
 */
@Slf4j
@Service
public class ModelServiceImpl extends ServiceImpl<ModelMapper, ModelEntity> implements ModelService, CommandLineRunner {
    private static final String MODEL_SHEET_NAME = "产线模型";

    @Autowired
    private CompanyService companyService;
    @Autowired
    private AreaService areaService;
    @Autowired
    private GridMapper gridMapper;
    @Autowired
    private ProductionLineMapper productionLineMapper;
    @Autowired
    private DictService dictService;
    @Autowired
    private FacilitiesMapper facilitiesMapper;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private TargetModelService targetModelService;
    @Autowired
    private TargetModelTableRelatedService targetModelTableRelatedService;
    @Autowired
    private TableService tableConfigService;
    @Autowired
    private FacUserMapper facUserMapper;
    @Autowired
    private FacSensorMapper facSensorMapper;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private TargetThresholdMapper targetThresholdMapper;
    @Autowired
    @Lazy
    private AlarmDefinitionService alarmDefinitionService;
    @Autowired
    private AlarmModelService alarmModelService;
    @Autowired
    private WorkOrderMapper workOrderMapper;
    @Lazy
    @Autowired
    private MaterialService materialService;
    @Autowired
    private UploadService uploadService;
    @Autowired
    private DeviceMapper deviceMapper;
    @Autowired
    private DeviceSensorService deviceSensorService;
    @Autowired
    private FacilitiesService facilitiesService;
    @Autowired
    private SensorService sensorService;
    @Autowired
    private FacSensorService facSensorService;
    @Autowired
    private ProcedureService procedureService;
    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private MessagePushToKafkaService messagePushToKafkaService;
    @Autowired
    private WorkCenterMapper workCenterMapper;
    @Autowired
    private ProcessAssemblyService processAssemblyService;
    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private SysTeamService sysTeamService;
    @Autowired
    private WorkCenterDeviceService workCenterDeviceService;
    @Autowired
    private WorkCenterTeamService workCenterTeamService;
    @Resource
    @Lazy
    private TargetDictService targetDictService;
    @Resource
    @Lazy
    private TargetMethodService targetMethodService;
    @Resource
    @Lazy
    private GridService gridService;
    @Resource
    private TargetAlarmService targetAlarmService;

    private static CopyOnWriteArrayList<ModelEntity> modelEntities = new CopyOnWriteArrayList<>();
    private static ConcurrentHashMap<Integer, ModelEntity> modelIdMap = new ConcurrentHashMap<>();

    @Override
    public ModelSnapshot getModel(ModelSnapshot entity) {
        if (entity.getMaterialId() != null) {
            return getInstanceByMaterialId(entity);
        }
        if (entity.getWorkOrderId() != null || entity.getWorkOrderNumber() != null) {
            return getInstanceByWorkOrder(entity);
        }
        if (entity.getDeviceId() != null) {
            return getInstanceByDeviceId(entity);
        }
        if (entity.getFid() != null) {
            return getInstanceByFid(entity);
        }
        if (entity.getProductionLineId() != null) {
            return getInstanceByProductionLineId(entity);
        }
        if (entity.getGid() != null) {
            return getInstanceByGid(entity);
        }
        if (entity.getAid() != null) {
            return getInstanceByAid(entity);
        }
        if (entity.getCid() != null) {
            return getInstanceByCid(entity);
        }
        return null;
    }

    private ModelSnapshot getInstanceByMaterialId(ModelSnapshot entity) {
        MaterialEntity materialEntity = materialService.getById(entity.getMaterialId());
        if (materialEntity != null) {
            entity.setMaterialId(materialEntity.getId());
            entity.setMaterialName(materialEntity.getName());
            entity.setMaterialCode(materialEntity.getCode());
            entity.setMaterialStandard(materialEntity.getStandard());
        }

        return getInstanceByWorkOrder(entity);

    }


    private ModelSnapshot getInstanceByWorkOrder(ModelSnapshot entity) {
        WorkOrderEntity workOrderEntity = null;
        if (entity.getWorkOrderId() != null) {
            workOrderEntity = workOrderMapper.selectById(entity.getWorkOrderId());
            if (Objects.isNull(workOrderEntity)) {
                throw new ResponseException(RespCodeEnum.WORK_ORDER_ID_SELECT_FAIL.fmtDes(entity.getWorkOrderId()));
            }
        } else if (StringUtils.isNotBlank(entity.getWorkOrderNumber())) {
            workOrderEntity = workOrderMapper.getByWorkOrderNumber(entity.getWorkOrderNumber());
            if (Objects.isNull(workOrderEntity)) {
                throw new ResponseException(RespCodeEnum.WORK_ORDER_SELECT_FAIL.fmtDes(entity.getWorkOrderNumber()));
            }
        }
        if (workOrderEntity == null) {
            return getInstanceByDeviceId(entity);
        }
        entity.setWorkOrderId(workOrderEntity.getWorkOrderId());
        entity.setWorkOrderName(workOrderEntity.getWorkOrderName());
        entity.setWorkOrderNumber(workOrderEntity.getWorkOrderNumber());
        entity.setSaleOrderNumber(workOrderEntity.getSaleOrderNumber());
        entity.setProductOrderNumber(workOrderEntity.getProductOrderNumber());
        // 物料信息
        MaterialEntity material = materialService.getSimpleMaterialByCode(workOrderEntity.getMaterialCode());
        if (material != null) {
            entity.setMaterialId(material.getId());
            entity.setMaterialName(material.getName());
            entity.setMaterialCode(material.getCode());
            entity.setMaterialStandard(material.getStandard());
        }
        if (workOrderEntity.getWorkCenterId() != null) {
            // 生产单元
            WorkCenterEntity workCenterEntity = workCenterMapper.selectById(workOrderEntity.getWorkCenterId());
            entity.setWorkCenterId(workCenterEntity.getId());
            entity.setWorkCenterCode(workCenterEntity.getCode());
            entity.setWorkCenterName(workCenterEntity.getName());
            entity.setAid(workCenterEntity.getAid());
            entity.setCid(workCenterEntity.getCid());
            entity.setProductionLineId(workOrderEntity.getLineId());
            WorkCenterTypeEnum workCenterEnum = WorkCenterTypeEnum.getByCode(workCenterEntity.getType());
            if (workCenterEnum == WorkCenterTypeEnum.LINE) {
                entity.setProductionLineId(workOrderEntity.getLineId());
                return getInstanceByProductionLineId(entity);
            }
            return entity;
        } else {
            // 兼容旧的
            return getInstanceByProductionLineId(entity);
        }
    }


    @Override
    public List<ModelEntity> getModelListByPid(Integer pid) {
        LambdaQueryWrapper<ModelEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ModelEntity::getPid, pid);
        return modelMapper.selectList(queryWrapper);
    }

    @Override
    public List<ModelEntity> getListByType(ModelEnum modelType) {
        LambdaQueryWrapper<ModelEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ModelEntity::getType, modelType.getType());
        return modelMapper.selectList(queryWrapper);
    }

    @Override
    public List<ModelTypeDTO> getTreeByPid(Integer pid) {
        List<ModelEntity> modelEntities = getModelListByPid(pid);
        if (!CollectionUtils.isEmpty(modelEntities) && modelEntities.get(0).getSeq() != null) {
            modelEntities.sort(Comparator.comparing(ModelEntity::getSeq, Comparator.nullsLast(Comparable::compareTo)));
        }
        List<ModelTypeDTO> options = new ArrayList<>();

        for (ModelEntity entity : modelEntities) {
            ModelTypeDTO build = ModelTypeDTO.builder()
                    .label(entity.getName())
                    .name(entity.getName())
                    .value(entity.getId().toString())
                    .code(entity.getCode())
                    .type(entity.getType())
                    .pid(entity.getPid())
                    .children(getTreeByPid(entity.getId()))
                    .build();
            options.add(build);
        }

        return CollectionUtils.isEmpty(options) ? null : options;
    }

    @Override
    public List<Integer> getListByFacilityId(Integer facilityId) {
        // 获取工位对象
        LambdaQueryWrapper<ModelEntity> facilityWrapper = new LambdaQueryWrapper<>();
        facilityWrapper.eq(ModelEntity::getId, facilityId);
        ModelEntity facilityEntity = modelMapper.selectOne(facilityWrapper);
        List<Integer> list = new ArrayList<>();
        list.add(facilityEntity.getId());
        getEntityId(facilityEntity, list);
        Collections.reverse(list);
        return list;
    }

    // 获取父级Id，组装成List对象
    private void getEntityId(ModelEntity entity, List<Integer> list) {
        LambdaQueryWrapper<ModelEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ModelEntity::getId, entity.getPid());
        ModelEntity fatherEntity = modelMapper.selectOne(queryWrapper);
        list.add(fatherEntity.getId());
        if (fatherEntity.getPid() != 0) {
            getEntityId(fatherEntity, list);
        }
    }

    @Override
    public ModelEntity getNextFacModel(Integer facModelId, Integer offset) {
        ModelEntity facModel = this.getById(facModelId);
        List<ModelEntity> modelEntities = getModelListByPid(facModel.getPid());
        modelEntities.sort(Comparator.comparing(ModelEntity::getSeq).thenComparing(ModelEntity::getId));
        int index = 0;
        for (int i = 0; i < modelEntities.size(); i++) {
            if (modelEntities.get(i).getId().equals(facModelId)) {
                index = i;
            }
        }
        int nextIndex = index + offset;
        //防止角标越界
        if (nextIndex < 0 || nextIndex > modelEntities.size() - 1) {
            return null;
        }
        return modelEntities.get(nextIndex);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ModelEntity removeEntity(Integer id, String type) {
        if (!type.equals(ModelEnum.DEVICE.getType())) {
            // 查询是否存在绑定模型的数据
            LambdaQueryWrapper<AreaEntity> areaWrapper = new LambdaQueryWrapper<>();
            areaWrapper.eq(AreaEntity::getModelId, id);
            if (areaService.count(areaWrapper) > 0) {
                throw new ResponseException(RespCodeEnum.MODEL_FAIL2DEL);
            }
        }

        // 查询模型的批次号
        ModelEntity modelEntity = modelMapper.selectOne(new LambdaQueryWrapper<ModelEntity>().eq(ModelEntity::getId, id));
        //删除对应的指标target_model
        List<ModelEntity> list = list(new LambdaQueryWrapper<ModelEntity>().eq(ModelEntity::getBatchNumber, modelEntity.getBatchNumber()));
        for (ModelEntity entity : list) {
            targetModelService.remove(new LambdaQueryWrapper<TargetModelEntity>().eq(TargetModelEntity::getModelId, entity.getId()));
        }

        modelMapper.delete(new LambdaQueryWrapper<ModelEntity>().eq(ModelEntity::getBatchNumber, modelEntity.getBatchNumber()));
        //推送消息
        messagePushToKafkaService.pushNewMessage(modelEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.MODEL_DELETE_MESSAGE);
        return modelEntity;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteModel(Integer id) {
        ModelEntity modelEntity = this.getById(id);
        LambdaQueryWrapper<ModelEntity> queryWrapper = new LambdaQueryWrapper<>();
        modelMapper.delete(queryWrapper.eq(ModelEntity::getId, id));
        // 推送消息
        messagePushToKafkaService.pushNewMessage(modelEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.MODEL_DELETE_MESSAGE);
    }

    private ModelSnapshot getInstanceByTeamId(ModelSnapshot entity) {
        SysTeamEntity teamEntity = sysTeamService.getById(entity.getTeamId());
        if (teamEntity != null) {
            entity.setTeamName(teamEntity.getTeamName());
            entity.setTeamCode(teamEntity.getTeamCode());
        }
        return getInstanceByAid(entity);
    }

    private ModelSnapshot getInstanceByFid(ModelSnapshot entity) {
        FacilitiesEntity fac = facilitiesMapper.selectById(entity.getFid());
        if (fac != null) {
            entity.setCid(fac.getCid());
            entity.setAid(fac.getAid());
            entity.setGid(fac.getGid());
            entity.setProductionLineId(fac.getProductionLineId());
            entity.setFid(fac.getFid());
            entity.setFcode(fac.getFcode());
            entity.setFname(fac.getFname());
            entity.setFplace(fac.getPlace());
            entity.setFimgUrl(fac.getImg());
            entity.setFmagNickname(fac.getMagNickname());
            entity.setFmagName(fac.getMagName());
            entity.setFmagPhone(fac.getMagPhone());
            entity.setTypeOneCode(fac.getTypeOneCode());
            entity.setTypeOneName(fac.getTypeOneName());
        }

        return getInstanceByProductionLineId(entity);
    }

    private ModelSnapshot getInstanceByDeviceId(ModelSnapshot entity) {
        DeviceEntity deviceEntity = deviceService.getById(entity.getDeviceId());
        if (deviceEntity != null) {
            entity.setCid(deviceEntity.getCid());
            entity.setAid(deviceEntity.getAid());
            entity.setGid(deviceEntity.getGid());
            entity.setProductionLineId(deviceEntity.getProductionLineId());
            entity.setFid(deviceEntity.getFid());
            entity.setDeviceCode(deviceEntity.getDeviceCode());
            entity.setDeviceMagName(deviceEntity.getMagName());
            entity.setDeviceMagNickName(deviceEntity.getMagNickname());
            entity.setDeviceMagPhone(deviceEntity.getMagPhone());
            entity.setDeviceName(deviceEntity.getDeviceName());
            entity.setDevicePlace(deviceEntity.getPlace());
        }

        return getInstanceByFid(entity);
    }


    private ModelSnapshot getInstanceByProductionLineId(ModelSnapshot entity) {
        ProductionLineEntity lineEntity = productionLineMapper.selectById(entity.getProductionLineId());
        if (lineEntity != null) {
            entity.setProductionLineId(lineEntity.getProductionLineId());
            entity.setProductionLineCode(lineEntity.getProductionLineCode());
            entity.setProductionLineName(lineEntity.getName());
            entity.setProductionLinePlace(lineEntity.getPlace());
            entity.setProductionLineMagNickName(lineEntity.getMagNickname());
            entity.setProductionLineMagName(lineEntity.getMagName());
            entity.setProductionLineMagPhone(lineEntity.getMagPhone());
            entity.setGid(lineEntity.getGid());
        }

        return getInstanceByGid(entity);
    }

    private ModelSnapshot getInstanceByGid(ModelSnapshot entity) {
        GridEntity grid = gridMapper.selectById(entity.getGid());
        if (grid != null) {
            entity.setCid(grid.getCid());
            entity.setAid(grid.getAid());
            entity.setGid(grid.getGid());
            entity.setGcode(grid.getGcode());
            entity.setGname(grid.getGname());
            entity.setGplace(grid.getAddr());
            entity.setGmagNickname(grid.getMagNickname());
            entity.setGmagName(grid.getMagName());
            entity.setGmagPhone(grid.getMagPhone());
        }

        return getInstanceByAid(entity);
    }

    private ModelSnapshot getInstanceByAid(ModelSnapshot entity) {
        AreaEntity area = areaService.getById(entity.getAid());
        if (area != null) {
            entity.setCid(area.getCid());
            entity.setAid(area.getAid());
            entity.setAcode(area.getAcode());
            entity.setAname(area.getAname());
            entity.setAplace(area.getAddr());
            entity.setAmagNickname(area.getMagNickname());
            entity.setAmagName(area.getMagName());
            entity.setAmagPhone(area.getMagPhone());
        }

        return getInstanceByCid(entity);
    }

    private ModelSnapshot getInstanceByCid(ModelSnapshot entity) {
        CompanyEntity company = companyService.getById(entity.getCid());
        if (company != null) {
            entity.setCid(company.getCid());
            entity.setCname(company.getCname());
            entity.setCplace(company.getCaddr());
            entity.setCmagNickname(company.getMagNickname());
            entity.setCmagName(company.getMagName());
            entity.setCmagPhone(company.getMagPhone());
        }

        return entity;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importExcel(MultipartFile file, String username) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new ResponseException("文件不能为空");
        }
        Workbook workbook = ExcelUtil.getWorkbook(file.getInputStream());
        Sheet modelSheet = workbook.getSheetAt(0);
        Integer lineId = null;
        FormulaEvaluator formulaEvaluator = workbook.getCreationHelper().createFormulaEvaluator();
        String batNumber = UUID.randomUUID().toString();
        Double theoryEfficiency = null;
        Integer workingHours = null;
        for (int i = 2; i <= modelSheet.getLastRowNum(); i++) {
            Row row = modelSheet.getRow(i);
            //产线类型编号
            String columnValue0 = ExcelUtil.getStringCellValue(row.getCell(0));
            //产线类型描述
            String columnValue1 = ExcelUtil.getStringCellValue(row.getCell(1));
            //理论产线工作效率
            Double columnValue2 = ExcelUtil.getNumericCellValue1(row.getCell(2), formulaEvaluator);
            //理论每天产线工作时长
            Integer columnValue3 = ExcelUtil.getNumericCellValue(row.getCell(3), formulaEvaluator);
            //工位类型顺序编号
            Integer columnValue5 = ExcelUtil.getNumericCellValue(row.getCell(4), formulaEvaluator);
            //工位类型描述
            String columnValue6 = ExcelUtil.getStringCellValue(row.getCell(5));
            if (StringUtils.isNotBlank(columnValue0)) {
                ModelEntity oldModelEntity = this.lambdaQuery()
                        .eq(ModelEntity::getType, ModelEnum.LINE.name().toLowerCase())
                        .eq(ModelEntity::getCode, columnValue0).one();

                ModelEntity line = ModelEntity.builder()
                        .type(ModelEnum.LINE.name().toLowerCase())
                        .code(columnValue0)
                        .pid(PID_LINE)
                        .name(columnValue1)
                        .theoryEfficiency(columnValue2)
                        .workingHours(columnValue3)
                        .batchNumber(batNumber)
                        .updateBy(username)
                        .createBy(username)
                        .createTime(new Date())
                        .updateTime(new Date())
                        .build();
                //判断产线模型数据更新或新增
                if (oldModelEntity != null) {
                    line.setId(oldModelEntity.getId());
                    updateById(line);
                } else {
                    save(line);
                }
                lineId = line.getId();
                theoryEfficiency = columnValue2;
                workingHours = columnValue3;
            }
            if (columnValue5 != null && lineId != null) {
                ModelEntity facilityModel = ModelEntity.builder()
                        .type(ModelEnum.FACILITY.getType().toLowerCase())
                        .pid(lineId)
                        .batchNumber(batNumber)
                        .code(String.valueOf(columnValue5))
                        .name(columnValue6)
                        .theoryEfficiency(theoryEfficiency)
                        .workingHours(workingHours)
                        .seq(columnValue5)
                        .updateBy(username)
                        .createBy(username)
                        .createTime(new Date())
                        .updateTime(new Date())
                        .build();
                //判断工位模型数据更新或新增
                ModelEntity oldSubModelEntity = this.lambdaQuery()
                        .eq(ModelEntity::getType, ModelEnum.FACILITY.getType().toLowerCase())
                        .eq(ModelEntity::getPid, lineId)
                        .eq(ModelEntity::getCode, columnValue5).one();
                if (oldSubModelEntity != null) {
                    facilityModel.setId(oldSubModelEntity.getId());
                    updateById(facilityModel);
                } else {
                    save(facilityModel);
                }
            }
        }
    }


    @Override
    public List<ManageInstanceDTO> getManageInstance(String username) {
        List<ManageInstanceDTO> result = new ArrayList<>();

        QueryWrapper<GridEntity> gridWrapper = new QueryWrapper<>();
        gridWrapper.lambda().eq(GridEntity::getMagName, username);
        List<GridEntity> glist = gridMapper.selectList(gridWrapper);
        for (GridEntity grid : glist) {
            result.add(ManageInstanceDTO.builder().type(ModelEnum.GRID.getType()).id(grid.getGid()).name(grid.getGname()).build());
        }

        QueryWrapper<ProductionLineEntity> lineWrapper = new QueryWrapper<>();
        lineWrapper.lambda().eq(ProductionLineEntity::getMagName, username);
        List<ProductionLineEntity> plist = productionLineMapper.selectList(lineWrapper);
        for (ProductionLineEntity line : plist) {
            result.add(ManageInstanceDTO.builder().type(ModelEnum.LINE.getType()).id(line.getProductionLineId()).name(line.getName()).build());
        }
        //负责人为该用户的工位
        QueryWrapper<FacilitiesEntity> facWrapper = new QueryWrapper<>();
        facWrapper.lambda().eq(FacilitiesEntity::getMagName, username)
                .eq(FacilitiesEntity::getTypeOneCode, FacilitiesTypeEnum.CUBICLE.getCode());
        //员工为该用户的工位
        List<FacilitiesEntity> list = facilitiesMapper.selectList(facWrapper);
        List<FacilitiesEntity> facByUsername = facUserMapper.getFacByUsername(username, FacilitiesTypeEnum.CUBICLE.getCode());
        list.addAll(facByUsername);

        //负责人和用户均为该员工，则会重复，所以分组取第一个
        Map<Integer, FacilitiesEntity> collect = list.stream().collect(Collectors.groupingBy(FacilitiesEntity::getFid, Collectors.collectingAndThen(Collectors.toList(), value -> value.get(0))));
        for (FacilitiesEntity facEntity : collect.values()) {
            String boardEui = getBoardEui(facEntity.getFid());
            result.add(ManageInstanceDTO.builder().type(ModelEnum.FACILITY.getType()).id(facEntity.getFid()).name(facEntity.getFname()).boardEui(boardEui).build());
        }
        return result;
    }

    @Override
    public void export(HttpServletResponse response) throws Exception {
        ServletOutputStream out = response.getOutputStream();
        String fileName = URLEncoder.encode(MODEL_SHEET_NAME + ExcelUtil.XLSX, StandardCharsets.UTF_8.name());
        response.setHeader("Content-disposition", "attachment;filename=\"" + fileName + "\"; filename*=utf-8'zh_cn'" + fileName);
        response.setContentType("application/octet-stream;charset=UTF-8");
        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet(MODEL_SHEET_NAME);
        XSSFRow row = sheet.createRow(0);
        XSSFRow row1 = sheet.createRow(1);
        // 创建一个单元格样式
        XSSFCellStyle style = workbook.createCellStyle();
        // 填充色
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setFillForegroundColor(new XSSFColor(new java.awt.Color(226, 239, 218), new DefaultIndexedColorMap()));
        //表格
        ExcelUtil.setBoarder(style);
        style.setAlignment(HorizontalAlignment.CENTER);
        String[] titles = {"产线类型编号", "产线类型描述", "理论产线工作效率", "理论每天产线工作时长", "工位类型顺序编号", "工位类型描述"};
        String[] titles2 = {"数字和字母和特殊字符", "支持中英文", "件/h", "产线工作时长/h", "数字", "中英文"};
        ExcelUtil.setValue(row, titles, style);
        ExcelUtil.setValue(row1, titles2, style);
        //拿到产线模型数据
        List<ModelEntity> LineModel = getListByType(ModelEnum.LINE);
        //记录工位放置的位置
        int facilityNum = 2;
        for (int i = 0; i < LineModel.size(); i++) {
            //拿到产线数据
            Integer lineid = LineModel.get(i).getId();
            String lineName = LineModel.get(i).getName();
            String linecode = LineModel.get(i).getCode();
            double theoryEfficiency = LineModel.get(i).getTheoryEfficiency();
            Integer workingHours = LineModel.get(i).getWorkingHours();
            //设置产线的值
            XSSFRow LineRow = sheet.getRow(facilityNum);
            if (LineRow == null) {
                LineRow = sheet.createRow(facilityNum);
            }
            XSSFCell cell0 = LineRow.createCell(0);
            XSSFCell cell1 = LineRow.createCell(1);
            XSSFCell cell2 = LineRow.createCell(2);
            XSSFCell cell3 = LineRow.createCell(3);
            cell0.setCellValue(linecode);
            cell1.setCellValue(lineName);
            cell2.setCellValue(theoryEfficiency);
            cell3.setCellValue(workingHours);
            List<ModelEntity> facilityModel = getModelListByPid(lineid);
            for (ModelEntity modelEntity : facilityModel) {
                //拿到每条产线下的工位
                String facilityName = modelEntity.getName();
                Integer seq = modelEntity.getSeq();

                XSSFRow facilityRow = sheet.getRow(facilityNum);
                if (facilityRow == null) {
                    facilityRow = sheet.createRow(facilityNum);
                }
                XSSFCell cellF0 = facilityRow.createCell(4);
                XSSFCell cellF1 = facilityRow.createCell(5);
                //如果有顺序编号，则设置顺序编号,防止导出报错
                if (seq != null) {
                    cellF0.setCellValue(seq);
                }
                cellF1.setCellValue(facilityName);
                facilityNum++;
            }
        }
        //设置列宽
        sheet.setColumnWidth(0, 7 * 2 * 256);
        sheet.setColumnWidth(1, 7 * 2 * 256);
        //内容样式
        XSSFCellStyle contentStyle = workbook.createCellStyle();
        contentStyle.cloneStyleFrom(style);
        contentStyle.setFillForegroundColor(new XSSFColor(new java.awt.Color(255, 255, 255), new DefaultIndexedColorMap()));
        // 第七步，将文件输出到客户端浏览器
        try {
            workbook.write(out);
            out.flush();
            out.close();
        } catch (Exception e) {
            log.error("excel导出异常", e);
        }
    }

    @Override
    public List<ModelEntity> getDeviceList() {
        LambdaQueryWrapper<ModelEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ModelEntity::getType, ModelEnum.DEVICE.getType());
        return this.list(queryWrapper);
    }

    @Override
    public ModelEntity getDeviceModelByName(String name) {
        LambdaQueryWrapper<ModelEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ModelEntity::getType, ModelEnum.DEVICE.getType()).eq(ModelEntity::getName, name).last("limit 1");
        return this.getOne(queryWrapper);
    }

    private String getBoardEui(Integer fid) {
        List<FacSensorEntity> facSensorEntities = facSensorMapper.selectList(new LambdaQueryWrapper<FacSensorEntity>()
                .eq(FacSensorEntity::getFid, fid).eq(FacSensorEntity::getSensorType, SensorTypeCodeEnum.CUBICLE_BOARD.getCode()));
        if (CollectionUtils.isEmpty(facSensorEntities)) {
            return null;
        }
        return facSensorEntities.get(0).getEui();
    }

    @Override
    public List<TargetInstanceDTO> getTargetThresholdList(String modelType, Integer modelId, Integer targetModelId) {
        List<TargetInstanceDTO> list = new ArrayList<>();
        return getInstanceList(modelType, modelId, targetModelId, list);
    }

    @Override
    public List<TargetInstanceDTO> getInstanceList(String modelType, Integer modelId, Integer targetModelId, List<TargetInstanceDTO> list) {
        // 设备类型
        if (modelType.equals(ModelEnum.DEVICE.getType())) {
            LambdaQueryWrapper<DeviceEntity> deviceWrapper = new LambdaQueryWrapper<>();
            deviceWrapper.eq(DeviceEntity::getModelId, modelId);
            List<DeviceEntity> deviceList = deviceService.list(deviceWrapper);
            deviceList.forEach(deviceEntity -> {
                LambdaQueryWrapper<TargetThresholdEntity> deviceQW = new LambdaQueryWrapper<>();
                deviceQW.eq(TargetThresholdEntity::getInstanceId, deviceEntity.getDeviceId());
                deviceQW.eq(TargetThresholdEntity::getTargetModelId, targetModelId);
                TargetThresholdEntity targetThresholdEntity = targetThresholdMapper.selectOne(deviceQW);
                TargetInstanceDTO instanceDTO = TargetInstanceDTO.builder()
                        .instanceId(deviceEntity.getDeviceId())
                        .instanceName(deviceEntity.getDeviceName())
                        .build();
                if (targetThresholdEntity != null) {
                    setThresholdValue(targetThresholdEntity, instanceDTO);
                }
                list.add(instanceDTO);
            });
        }
        // 厂区
        else if (modelType.equals(ModelEnum.AREA.getType())) {
            LambdaQueryWrapper<AreaEntity> areaWrapper = new LambdaQueryWrapper<>();
            areaWrapper.eq(AreaEntity::getModelId, modelId);
            List<AreaEntity> areaList = areaService.list(areaWrapper);
            areaList.forEach(areaEntity -> {
                LambdaQueryWrapper<TargetThresholdEntity> areaQW = new LambdaQueryWrapper<>();
                areaQW.eq(TargetThresholdEntity::getInstanceId, areaEntity.getAid());
                areaQW.eq(TargetThresholdEntity::getTargetModelId, targetModelId);
                TargetThresholdEntity targetThresholdEntity = targetThresholdMapper.selectOne(areaQW);
                TargetInstanceDTO instanceDTO = TargetInstanceDTO.builder()
                        .instanceId(areaEntity.getAid())
                        .instanceName(areaEntity.getAname())
                        .build();
                if (targetThresholdEntity != null) {
                    setThresholdValue(targetThresholdEntity, instanceDTO);
                }
                list.add(instanceDTO);
            });
        }
        // 车间
        else if (modelType.equals(ModelEnum.GRID.getType())) {
            LambdaQueryWrapper<GridEntity> gridWrapper = new LambdaQueryWrapper<>();
            gridWrapper.eq(GridEntity::getModelId, modelId);
            List<GridEntity> gridList = gridMapper.selectList(gridWrapper);
            gridList.forEach(gridEntity -> {
                LambdaQueryWrapper<TargetThresholdEntity> gridQW = new LambdaQueryWrapper<>();
                gridQW.eq(TargetThresholdEntity::getInstanceId, gridEntity.getGid());
                gridQW.eq(TargetThresholdEntity::getTargetModelId, targetModelId);
                TargetThresholdEntity targetThresholdEntity = targetThresholdMapper.selectOne(gridQW);
                TargetInstanceDTO instanceDTO = TargetInstanceDTO.builder()
                        .instanceId(gridEntity.getGid())
                        .instanceName(gridEntity.getGname())
                        .build();
                if (targetThresholdEntity != null) {
                    setThresholdValue(targetThresholdEntity, instanceDTO);
                }
                list.add(instanceDTO);
            });
        }
        // 产线
        else if (modelType.equals(ModelEnum.LINE.getType())) {
            LambdaQueryWrapper<ProductionLineEntity> lineWrapper = new LambdaQueryWrapper<>();
            lineWrapper.eq(ProductionLineEntity::getModelId, modelId);
            List<ProductionLineEntity> gridList = productionLineMapper.selectList(lineWrapper);
            gridList.forEach(lineEntity -> {
                LambdaQueryWrapper<TargetThresholdEntity> lineQW = new LambdaQueryWrapper<>();
                lineQW.eq(TargetThresholdEntity::getInstanceId, lineEntity.getProductionLineId());
                lineQW.eq(TargetThresholdEntity::getTargetModelId, targetModelId);
                TargetThresholdEntity targetThresholdEntity = targetThresholdMapper.selectOne(lineQW);
                TargetInstanceDTO instanceDTO = TargetInstanceDTO.builder()
                        .instanceId(lineEntity.getProductionLineId())
                        .instanceName(lineEntity.getName())
                        .build();
                if (targetThresholdEntity != null) {
                    setThresholdValue(targetThresholdEntity, instanceDTO);
                }
                list.add(instanceDTO);
            });
        }
        // 工位
        else if (modelType.equals(ModelEnum.FACILITY.getType())) {
            LambdaQueryWrapper<FacilitiesEntity> facWrapper = new LambdaQueryWrapper<>();
            facWrapper.eq(FacilitiesEntity::getModelId, modelId);
            List<FacilitiesEntity> facList = facilitiesMapper.selectList(facWrapper);
            facList.forEach(facEntity -> {
                LambdaQueryWrapper<TargetThresholdEntity> facQW = new LambdaQueryWrapper<>();
                facQW.eq(TargetThresholdEntity::getInstanceId, facEntity.getFid());
                facQW.eq(TargetThresholdEntity::getTargetModelId, targetModelId);
                TargetThresholdEntity targetThresholdEntity = targetThresholdMapper.selectOne(facQW);
                TargetInstanceDTO instanceDTO = TargetInstanceDTO.builder()
                        .instanceId(facEntity.getFid())
                        .instanceName(facEntity.getFname())
                        .build();
                if (targetThresholdEntity != null) {
                    setThresholdValue(targetThresholdEntity, instanceDTO);
                }
                list.add(instanceDTO);
            });
        }
        // 抽象化的模型
        else if (modelType.equals(ModelEnum.SALE_ORDER_TARGET.getType())) {
            // 阈值
            LambdaQueryWrapper<TargetThresholdEntity> saleQW = new LambdaQueryWrapper<>();
            saleQW.eq(TargetThresholdEntity::getTargetModelId, targetModelId);
            TargetThresholdEntity targetThreshold = targetThresholdMapper.selectOne(saleQW);
            // 出参
            TargetInstanceDTO instanceDTO = new TargetInstanceDTO();
            if (targetThreshold != null) {
                instanceDTO.setAlarmDefinitionCode(targetThreshold.getAlarmDefinitionCode());
                setThresholdValue(targetThreshold, instanceDTO);
            }
            // 直接返回一个空的实例
            list.add(instanceDTO);
        }
        return list;
    }

    private void setThresholdValue(TargetThresholdEntity targetThresholdEntity, TargetInstanceDTO instanceDTO) {
        instanceDTO.setUpperLimit(targetThresholdEntity.getUpperLimit());
        instanceDTO.setLowerLimit(targetThresholdEntity.getLowerLimit());
        instanceDTO.setReferenceValue(targetThresholdEntity.getReferenceValue());
        instanceDTO.setIsInstanceSetting(targetThresholdEntity.getIsInstanceSetting());
        instanceDTO.setAlarmDefinitionCode(targetThresholdEntity.getAlarmDefinitionCode());
        instanceDTO.setTriggerType(targetThresholdEntity.getTriggerType());
        instanceDTO.setExtraInterfaceUrl(targetThresholdEntity.getExtraInterfaceUrl());
        instanceDTO.setRemark(targetThresholdEntity.getRemark());
    }

    @Override
    public List<ModelEntity> getFacList() {
        // 只获取绑定了产线的工位模型
        List<ModelEntity> facModelList = new ArrayList<>();
        List<ModelEntity> lineModelList = getModelListByPid(2);
        for (ModelEntity entity : lineModelList) {
            facModelList.addAll(getModelListByPid(entity.getId()));
        }
        return facModelList;
    }

    @Override
    public String getModelNameById(Integer modelId) {
        ModelEntity entity = this.getById(modelId);
        if (entity == null) {
            throw new ResponseException("未找到模型信息 id: " + modelId);
        }
        return entity.getName();
    }

    @Override
    public List<InstanceDTO> getInstanceTree(String modelType) {
        //缓存中获取
        List<InstanceDTO> instanceDTOS = JSONArray.parseArray((String) redisTemplate.opsForValue().get(RedisKeyPrefix.getInstanceTreeKey(modelType)), InstanceDTO.class);
        if (instanceDTOS != null) {
            return instanceDTOS;
        }
        if (ModelEnum.TEAM.getType().equals(modelType)) {
            instanceDTOS = this.getTeamInstanceTree();
        } else if (ModelEnum.DEVICE.getType().equals(modelType)) {
            instanceDTOS = this.getDeviceInstanceTree();
        } else {
            instanceDTOS = this.getLineInstanceTree();
        }
        redisTemplate.opsForValue().set(RedisKeyPrefix.getInstanceTreeKey(modelType), JSON.toJSONString(instanceDTOS), 5, TimeUnit.MINUTES);
        return instanceDTOS;
    }

    /**
     * 查询班组实例树
     *
     * @return
     */
    private List<InstanceDTO> getTeamInstanceTree() {
        List<SysTeamEntity> list = sysTeamService.list();
        return this.teamEntityToDTO(list);
    }

    /**
     * 班组转实例DTO
     *
     * @return
     */
    private List<InstanceDTO> teamEntityToDTO(List<SysTeamEntity> list) {
        List<InstanceDTO> instanceDTOS = new ArrayList<>();
        for (SysTeamEntity entity : list) {
            InstanceDTO build = InstanceDTO.builder()
                    .instanceId(entity.getId())
                    .instanceName(entity.getTeamName())
                    .instanceCode(entity.getTeamCode())
                    .modelType(ModelEnum.TEAM.getType())
                    .build();
            instanceDTOS.add(build);
        }
        return instanceDTOS;
    }

    /**
     * 查询设备实例树
     *
     * @return
     */
    private List<InstanceDTO> getDeviceInstanceTree() {
        List<InstanceDTO> instanceDTOS = new ArrayList<>();
        List<InstanceDTO> deviceDtos = new ArrayList<>();
        List<DeviceEntity> list = deviceService.list();
        for (DeviceEntity entity : list) {
            InstanceDTO build = InstanceDTO.builder()
                    .instanceId(entity.getDeviceId())
                    .instanceName(entity.getDeviceName())
                    .instanceCode(entity.getDeviceCode())
                    .modelType(ModelEnum.DEVICE.getType())
                    .pid(entity.getGid())
                    .build();
            if (build.getPid() == null) {
                instanceDTOS.add(build);
            } else {
                deviceDtos.add(build);
            }
        }
        if (CollectionUtils.isEmpty(deviceDtos)) {
            return instanceDTOS;
        }
        Map<Integer, List<InstanceDTO>> deviceMap = deviceDtos.stream().collect(Collectors.groupingBy(InstanceDTO::getPid));
        List<GridEntity> gridEntities = gridService.listByIds(deviceMap.keySet());
        // 车间转实例DTO
        List<InstanceDTO> gridDtos = this.gridEntityToDTO(deviceMap, gridEntities);
        Map<Integer, List<InstanceDTO>> gridMap = gridDtos.stream().collect(Collectors.groupingBy(InstanceDTO::getPid));
        List<AreaEntity> areaEntities = areaService.listByIds(gridMap.keySet());
        // 工厂转实例DTO
        List<InstanceDTO> areaDtos = this.areaEntityToDTO(gridMap, areaEntities);
        areaDtos.addAll(instanceDTOS);
        return areaDtos;
    }

    /**
     * 工厂转实例DTO
     *
     * @param gridMap
     * @param areaEntities
     * @return
     */
    private List<InstanceDTO> areaEntityToDTO(Map<Integer, List<InstanceDTO>> gridMap, List<AreaEntity> areaEntities) {
        List<InstanceDTO> areaDtos = new ArrayList<>();
        for (AreaEntity entity : areaEntities) {
            Integer aid = entity.getAid();
            InstanceDTO build = InstanceDTO.builder()
                    .instanceId(aid)
                    .instanceName(entity.getAname())
                    .instanceCode(entity.getAcode())
                    .modelType(ModelEnum.AREA.getType())
                    .children(gridMap.get(aid))
                    .build();
            areaDtos.add(build);
        }
        return areaDtos;
    }

    /**
     * 车间转实例DTO
     *
     * @param childrenMap
     * @param gridEntities
     * @return
     */
    private List<InstanceDTO> gridEntityToDTO(Map<Integer, List<InstanceDTO>> childrenMap, List<GridEntity> gridEntities) {
        List<InstanceDTO> gridDtos = new ArrayList<>();
        for (GridEntity entity : gridEntities) {
            Integer gid = entity.getGid();
            InstanceDTO build = InstanceDTO.builder()
                    .instanceId(gid)
                    .instanceName(entity.getGname())
                    .instanceCode(entity.getGcode())
                    .modelType(ModelEnum.GRID.getType())
                    .pid(entity.getAid())
                    .children(childrenMap.get(gid))
                    .build();
            gridDtos.add(build);
        }
        return gridDtos;
    }

    /**
     * 查询产线实例树
     *
     * @return
     */
    private List<InstanceDTO> getLineInstanceTree() {
        Map<Integer, List<InstanceDTO>> deviceMap = new HashMap<>();
        // 工位
        List<InstanceDTO> facDtos = new ArrayList<>();
        Map<Integer, List<InstanceDTO>> facMap = facDtos.stream().collect(Collectors.groupingBy(InstanceDTO::getPid));
        // 产线
        Map<Integer, List<InstanceDTO>> lineMap = getLineByGid(facMap);
        // 车间
        LambdaQueryWrapper<GridEntity> gridWrapper = new LambdaQueryWrapper<>();
        gridWrapper.select(GridEntity::getGid, GridEntity::getGname, GridEntity::getGcode, GridEntity::getAid)
                .isNotNull(GridEntity::getAid);
        List<GridEntity> gridList = gridMapper.selectList(gridWrapper);
        // 车间转实例DTO
        List<InstanceDTO> gridDtos = this.gridEntityToDTO(lineMap, gridList);
        Map<Integer, List<InstanceDTO>> gridMap = gridDtos.stream().collect(Collectors.groupingBy(InstanceDTO::getPid));
        // 厂区
        List<InstanceDTO> areaDtos = getAllArea(gridMap);
        return areaDtos;
    }


    /**
     * 根据实例id,实例类型查找所有父级
     *
     * @param tree
     * @param instanceId
     * @param modelType
     * @return
     */
    @Override
    public List<InstanceDTO> traceInstanceTree(List<InstanceDTO> tree, Integer instanceId, String modelType) {
        for (InstanceDTO instanceDTO : tree) {
            List<InstanceDTO> children = instanceDTO.getChildren();
            if (children != null) {
                List<InstanceDTO> dtoList = traceInstanceTree(children, instanceId, modelType);
                if (!CollectionUtils.isEmpty(dtoList)) {
                    instanceDTO.setChildren(null);
                    dtoList.add(instanceDTO);
                    return dtoList;
                }
            }
            if (instanceId.equals(instanceDTO.getInstanceId())
                    && modelType.equals(instanceDTO.getModelType())) {
                List<InstanceDTO> dtos = new ArrayList<>();
                instanceDTO.setChildren(null);
                dtos.add(instanceDTO);
                return dtos;
            }
        }
        return null;
    }


    @Override
    public Page<ModelEntity> listByPage(Integer currentPage, Integer pageSize, String code, String name, Integer pid, String type, String preciselyCode, String preciselyName) {
        currentPage = currentPage == null ? 1 : currentPage;
        pageSize = pageSize == null ? Integer.MAX_VALUE : pageSize;
        QueryWrapper<ModelEntity> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<ModelEntity> lambda = queryWrapper.lambda();
        WrapperUtil.like(lambda, ModelEntity::getCode, code);
        WrapperUtil.like(lambda, ModelEntity::getName, name);
        WrapperUtil.eq(lambda, ModelEntity::getPid, pid);
        WrapperUtil.eq(lambda, ModelEntity::getType, type);
        WrapperUtil.eq(lambda, ModelEntity::getCode, preciselyCode);
        WrapperUtil.eq(lambda, ModelEntity::getName, preciselyName);
        lambda.orderByDesc(ModelEntity::getId);
        Page<ModelEntity> page = modelMapper.selectPage(new Page<>(currentPage, pageSize), queryWrapper);
        List<ModelEntity> records = page.getRecords();
        showName(records);
        return page;
    }

    private void showName(List<ModelEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Map<String, String> nickNames = sysUserService.getUserNameNickMap(null);
        for (ModelEntity entity : list) {
            entity.setCreateByName(nickNames.get(entity.getCreateBy()));
            entity.setUpdateByName(nickNames.get(entity.getUpdateBy()));
        }
        List<Integer> modelIds = list.stream().map(ModelEntity::getId).collect(Collectors.toList());
        List<AlarmModelEntity> entities = alarmModelService.getListByModelIds(modelIds);
        if (CollectionUtils.isEmpty(entities)) {
            return;
        }
        List<AlarmDefinitionVo> allList = alarmDefinitionService.getAllList(null, null);
        Map<String, String> map = allList.stream().collect(Collectors.toMap(AlarmDefinitionVo::getCode, AlarmDefinitionVo::getName));
        Map<Integer, List<String>> listMap = entities.stream().collect(Collectors.groupingBy(AlarmModelEntity::getModelId,
                Collectors.mapping(o -> map.get(o.getAlarmDefinitionCode()), Collectors.toList())));
        for (ModelEntity entity : list) {
            Integer id = entity.getId();
            if (listMap.containsKey(id)) {
                entity.setAlarmDefinitionNames(listMap.get(id));
            }
        }
    }

    @Override
    public ModelEntity getEntityById(Integer id) {
        ModelEntity modelEntity = modelMapper.selectById(id);
        showName(Stream.of(modelEntity).collect(Collectors.toList()));
        return modelEntity;
    }

    @Override
    public void addSeq(Integer SeqId, Integer pid) {
        List<ModelEntity> modelListByPid = getModelListByPid(pid);
        for (ModelEntity modelEntity : modelListByPid) {
            Integer seq = modelEntity.getSeq();
            if (null != seq && seq >= SeqId) {
                modelEntity.setSeq(seq + 1);
                updateById(modelEntity);
            }
        }
    }

    private void deleteTreeById(Integer id) {
        ModelEntity entity = getById(id);
        removeById(id);
        //推送消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.MODEL_DELETE_MESSAGE);
        List<ModelTypeDTO> treeByPid = getTreeByPid(id);
        if (!CollectionUtils.isEmpty(treeByPid)) {
            treeByPid.forEach(model -> {
                //删除对应target_model下的指标
                targetModelService.remove(new LambdaQueryWrapper<TargetModelEntity>().eq(TargetModelEntity::getModelId, model.getValue()));
                removeById(model.getValue());
            });
        }
    }

    /**
     * 根据类型删除模型树
     *
     * @param id   模型id
     * @param type 模型类型
     * @return ModelEntity 模型对象
     **/
    @Override
    public ModelEntity deleteTreeByType(Integer id, String type) {
        long count = 0;
        // 根据类型查询是否存在绑定模型的数据
        if (type.equals(ModelEnum.GRID.getType())) {
            LambdaQueryWrapper<GridEntity> areaWrapper = new LambdaQueryWrapper<>();
            areaWrapper.eq(GridEntity::getModelId, id);
            count = gridMapper.selectCount(areaWrapper);
        } else if (type.equals(ModelEnum.LINE.getType())) {
            LambdaQueryWrapper<ProductionLineEntity> lineWrapper = new LambdaQueryWrapper<>();
            lineWrapper.eq(ProductionLineEntity::getModelId, id);
            count = productionLineMapper.selectCount(lineWrapper);
        } else if (type.equals(ModelEnum.FACILITY.getType())) {
            LambdaQueryWrapper<FacilitiesEntity> facilitiesWrapper = new LambdaQueryWrapper<>();
            facilitiesWrapper.eq(FacilitiesEntity::getModelId, id);
            count = facilitiesMapper.selectCount(facilitiesWrapper);
        }
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.MODEL_FAIL2DEL);
        } else {
            deleteTreeById(id);
        }
        return null;
    }

    @Override
    public ModelEntity addDeviceModel(ModelEntity modelEntity) {
        if (modelEntity.getType() == null) {
            modelEntity.setType("device");
            if (modelEntity.getType().equals(ModelEnum.DEVICE.getType())) {
                modelEntity.setPid(1);
            }
        }
        if (StringUtils.isBlank(modelEntity.getCode())) {
            modelEntity.setCode(RandomUtil.randomString(10));
        }
        Long codeCount = this.lambdaQuery().eq(ModelEntity::getType, modelEntity.getType())
                .eq(ModelEntity::getCode, modelEntity.getCode()).count();
        if (codeCount > 0) {
            throw new ResponseException(RespCodeEnum.EXIST_SAME_MODEL_CODE);
        }
        this.save(modelEntity);
        addAlarmModel(modelEntity);
        //标记上传文件
        uploadService.markUploadFile(modelEntity.getModelImg(), modelEntity);
        uploadService.markUploadFile(modelEntity.getSimulationImg(), modelEntity);
        messagePushToKafkaService.pushNewMessage(modelEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.MODEL_ADD_MESSAGE);
        return modelEntity;
    }

    @Override
    public void updateModel(ModelEntity modelEntity) {
        ModelEntity old = getById(modelEntity.getId());

        //标记上传文件
        uploadService.markUploadFile(old.getModelImg(), modelEntity.getModelImg(), modelEntity);
        uploadService.markUploadFile(old.getSimulationImg(), modelEntity.getSimulationImg(), modelEntity);
        Long codeCount = this.lambdaQuery()
                .eq(ModelEntity::getType, old.getType())
                .ne(ModelEntity::getId, modelEntity.getId())
                .eq(ModelEntity::getCode, modelEntity.getCode()).count();
        if (codeCount > 0) {
            throw new ResponseException(RespCodeEnum.EXIST_SAME_MODEL_CODE);
        }
        this.updateById(modelEntity);
        Integer modelId = modelEntity.getId();

        LambdaQueryWrapper<DeviceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceEntity::getModelId, modelEntity.getId());
        List<DeviceEntity> deviceEntityList = deviceService.list(wrapper);
        if (!CollectionUtils.isEmpty(deviceEntityList)) {
            for (DeviceEntity entity : deviceEntityList) {
                if (entity.getModelImg() == null) {
                    entity.setModelImg(modelEntity.getModelImg());
                }
                if (entity.getSimulationImg() == null) {
                    entity.setSimulationImg(modelEntity.getSimulationImg());
                }
                deviceService.updateEntity(entity);
            }
        }
        alarmModelService.removeByModelId(modelId);
        addAlarmModel(modelEntity);
        // 推送消息
        messagePushToKafkaService.pushNewMessage(modelEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.MODEL_UPDATE_MESSAGE);
    }

    private void addAlarmModel(ModelEntity modelEntity) {
        List<String> codes = modelEntity.getAlarmDefinitionCodes();
        if (!CollectionUtils.isEmpty(codes)) {
            List<AlarmModelEntity> list = new ArrayList<>();
            for (String code : codes) {
                list.add(AlarmModelEntity.builder()
                        .modelId(modelEntity.getId())
                        .alarmDefinitionCode(code)
                        .createTime(modelEntity.getCreateTime()).build());
            }
            alarmModelService.saveBatch(list);
        }
    }

    /**
     * 根据code拿到modelId
     *
     * @param code
     * @return
     */
    @Override
    public Integer getIdByCode(String code) {
        LambdaQueryWrapper<ModelEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ModelEntity::getCode, code);
        ModelEntity modelEntity = this.getOne(queryWrapper);
        return modelEntity == null ? null : modelEntity.getId();
    }

    @Override
    public List<ProductionLineEntity> getLineByModel(Integer modelId) {
        LambdaQueryWrapper<ProductionLineEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ProductionLineEntity::getModelId, modelId);
        return productionLineMapper.selectList(queryWrapper);
    }

    @Override
    public List<InstanceDTO> getFactoryModelInstance() {
        //设备下的采集器设备(1.工位下绑定采集设备2.设备下绑定采集设备)
        List<InstanceDTO> SensorDtos = new ArrayList<>();
        LambdaQueryWrapper<SensorEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        List<SensorEntity> sensorEntityList = sensorService.list(lambdaQueryWrapper);
        for (SensorEntity sensorEntity : sensorEntityList) {
            //设备采集器关联表
            List<DeviceSensorEntity> deviceSensorEntityList = deviceSensorService.getDeviceSensorEntity(sensorEntity.getEui());
            //工位采集器关联表
            List<FacSensorEntity> facSensorEntityList = facSensorService.getFacSensorListByEui(sensorEntity.getEui());
            //若设备采集器为空
            if (!CollectionUtils.isEmpty(deviceSensorEntityList)) {
                //设备采集器不为空
                for (DeviceSensorEntity deviceSensorEntity : deviceSensorEntityList) {
                    //设备下的传感器
                    InstanceDTO build = InstanceDTO.builder()
                            .instanceId(deviceSensorEntity.getId())
                            .instanceName(StringUtils.isBlank(sensorEntity.getName()) ? sensorEntity.getEui() : sensorEntity.getName())
                            .modelType(ModelEnum.SENSOR.getType())
                            .sensorType(SensorTypeEnum.DEVICE_SENSOR.getCode())
                            .pid(deviceSensorEntity.getDeviceId())
                            .build();
                    SensorDtos.add(build);
                }
            }
            //判断工位采集器
            if (CollectionUtils.isEmpty(facSensorEntityList)) {
                continue;
            }
            //不为空，添加工位采集器
            for (FacSensorEntity facSensorEntity : facSensorEntityList) {
                //工位下的传感器
                InstanceDTO build = InstanceDTO.builder()
                        .instanceId(facSensorEntity.getId())
                        .instanceName(StringUtils.isBlank(sensorEntity.getName()) ? sensorEntity.getEui() : sensorEntity.getName())
                        .modelType(ModelEnum.SENSOR.getType())
                        .sensorType(SensorTypeEnum.FAC_SENSOR.getCode())
                        .pid(facSensorEntity.getFid())
                        .build();
                SensorDtos.add(build);
            }
        }
        //按传感器类型(工位传感器和设备传感器)和pid进行分组
        Map<Integer, Map<String, List<InstanceDTO>>> deviceSensorMap = SensorDtos.stream()
                .collect(Collectors.groupingBy(InstanceDTO::getPid, Collectors.groupingBy(InstanceDTO::getSensorType)));
        //设备类型
        List<InstanceDTO> deviceDtos = new ArrayList<>();
        LambdaQueryWrapper<DeviceEntity> deviceWrapper = new LambdaQueryWrapper<>();
        List<DeviceEntity> deviceList = deviceMapper.selectList(deviceWrapper);
        for (DeviceEntity entity : deviceList) {
            Integer pid = null;
            if (DeviceModelEnum.FACILITY.getType().equals(entity.getRelateType())) {
                pid = entity.getFid();
            }
            InstanceDTO build = InstanceDTO.builder()
                    .instanceId(entity.getDeviceId())
                    .instanceName(entity.getDeviceName())
                    .instanceCode(entity.getDeviceCode())
                    .modelType(ModelEnum.DEVICE.getType())
                    .pid(pid)
                    .build();
            if (deviceSensorMap.containsKey(entity.getDeviceId())) {
                Map<String, List<InstanceDTO>> listMap = deviceSensorMap.get(entity.getDeviceId());
                for (Map.Entry<String, List<InstanceDTO>> entry : listMap.entrySet()) {
                    if (entry.getKey().equals(SensorTypeEnum.DEVICE_SENSOR.getCode())) {
                        build.setChildren(entry.getValue());
                    }
                }
            }
            deviceDtos.add(build);
        }
        Map<Integer, List<InstanceDTO>> deviceMap = deviceDtos.stream().filter(o -> o.getPid() != null).collect(Collectors.groupingBy(InstanceDTO::getPid));
        // 工位
        Map<Integer, List<InstanceDTO>> facMap = getFacilitiesByLineId(deviceMap, deviceSensorMap);
        // 产线
        Map<Integer, List<InstanceDTO>> lineMap = getLineByWorkCenterId(facMap);
        //工作中心
        Map<Integer, List<InstanceDTO>> gridMap = getWorkCenterByAid(deviceDtos, lineMap);
        // 厂区
        return getAllArea(gridMap);
    }

    @Override
    public List<ModelEntity> getModelListByIds(String ids) {
        LambdaQueryWrapper<ModelEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ModelEntity::getId, Arrays.stream(ids.split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList()));
        return this.list(wrapper);
    }

    @Override
    public Map<Integer, ModelEntity> getMapByIds(List<Integer> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return Maps.newHashMap();
        }
        List<ModelEntity> models = listByIds(ids);
        return models.stream().collect(Collectors.toMap(ModelEntity::getId, Function.identity()));
    }

    @Override
    public List<ModelTypeDTO> getLineFacModelTree() {
        List<ModelTypeDTO> list = new ArrayList<>();
        // 获取产线模型
        List<ModelEntity> lineModelList = getListByType(ModelEnum.LINE);
        if (CollectionUtils.isEmpty(lineModelList)) {
            return list;
        }
        for (ModelEntity lineModelEntity : lineModelList) {
            Integer lineModelId = lineModelEntity.getId();
            List<ModelEntity> facModelList = getModelListByPid(lineModelId);
            List<ModelTypeDTO> facList = facModelList.stream()
                    .map(facModelEntity -> ModelTypeDTO.builder()
                            .value(String.valueOf(facModelEntity.getId()))
                            .label(facModelEntity.getName())
                            .build()).collect(Collectors.toList());
            list.add(ModelTypeDTO.builder()
                    .value(String.valueOf(lineModelId))
                    .label(lineModelEntity.getName())
                    .children(facList)
                    .build());
        }
        return list;
    }

    @Override
    public List<ModelTypeDTO> getLineFacModelTreeByProcedureId(Integer procedureId) {
        List<ModelTypeDTO> list = new ArrayList<>();
        // 获取工序绑定的产线模型
        ProcedureEntity procedureEntity = procedureService.getById(procedureId);
        String lineModelIds = procedureEntity.getLineModelIds();
        if (StringUtils.isBlank(lineModelIds)) {
            return list;
        }
        List<Integer> lineModelList = Arrays.stream(lineModelIds.split(Constant.SEP)).map(Integer::parseInt).collect(Collectors.toList());
        for (Integer lineModelId : lineModelList) {
            ModelEntity lineModelEntity = modelMapper.selectById(lineModelId);
            if (lineModelEntity == null) {
                continue;
            }
            List<ModelEntity> allFacModelList = getModelListByPid(lineModelId);
            List<ModelEntity> bindFacModelList = procedureService.getFacModelList(procedureId);
            // 获取工序绑定的工位，如果工序绑定的工位不在该产线类型下，则不显示
            List<ModelTypeDTO> facList = allFacModelList.stream()
                    .filter(bindFacModelList::contains)
                    .map(facModelEntity -> ModelTypeDTO.builder()
                            .value(facModelEntity.getName())
                            .label(facModelEntity.getName())
                            .build())
                    .collect(Collectors.toList());
            list.add(ModelTypeDTO.builder()
                    .value(String.valueOf(lineModelId))
                    .label(lineModelEntity.getName())
                    .children(facList)
                    .build());
        }
        return list;
    }

    @Override
    public ModelEntity getByLineModelName(String lineModelName) {
        LambdaQueryWrapper<ModelEntity> modelWrapper = new LambdaQueryWrapper<>();
        modelWrapper.eq(ModelEntity::getName, lineModelName).eq(ModelEntity::getType, ModelEnum.LINE.getType());
        return getOne(modelWrapper);
    }

    /**
     * 添加工装类型
     * 20220916
     *
     * @param dictEntity
     * @return
     */
    @Override
    public void addProcessModel(DictEntity dictEntity) {
        LambdaQueryWrapper<DictEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DictEntity::getCode, dictEntity.getCode());
        queryWrapper.eq(DictEntity::getType, DictTypeEnum.PROCESS_ASSEMBLY.getType());
        if (dictService.count(queryWrapper) > 0) {
            throw new ResponseException(RespCodeEnum.PROCESS_ASSEMBLY_MODEL_ADD_REPEAT);
        }
        dictEntity.setType(DictTypeEnum.PROCESS_ASSEMBLY.getType());
        dictService.save(dictEntity);
    }

    /**
     * 获取工装类型
     *
     * @return
     */
    @Override
    public List<DictEntity> getProcessAssembly() {
        QueryWrapper<DictEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("id", "code", "name");
        queryWrapper.eq("type", DictTypeEnum.PROCESS_ASSEMBLY.getType());
        return dictService.list(queryWrapper);
    }

    @Override
    public Page<DictEntity> getProcessAssemblyPage(Integer current, Integer size, String code, String name) {
        LambdaQueryWrapper<DictEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(DictEntity::getId, DictEntity::getCode, DictEntity::getName);
        WrapperUtil.eq(wrapper, DictEntity::getType, DictTypeEnum.PROCESS_ASSEMBLY.getType());
        WrapperUtil.like(wrapper, DictEntity::getCode, code);
        WrapperUtil.like(wrapper, DictEntity::getName, name);
        Page<DictEntity> page = new Page<>(current, size);
        return dictService.page(page, wrapper);

    }

    /**
     * 更新工装类型时当已有工装引用时禁止修改
     *
     * @param dictEntity
     */
    @Override
    public void updateEntityById(DictEntity dictEntity) {
        LambdaQueryWrapper<ProcessAssemblyEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcessAssemblyEntity::getModelId, dictEntity.getId());
        if (processAssemblyService.count(wrapper) > 0) {
            throw new ResponseException(RespCodeEnum.PROCESS_ASSEMBLY_IS_USED);
        }
        dictService.updateById(dictEntity);
    }

    /**
     * 删除工装类型
     *
     * @param id
     */
    @Override
    public void deleteDict(Integer id) {
        LambdaQueryWrapper<ProcessAssemblyEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcessAssemblyEntity::getModelId, id);
        if (processAssemblyService.count(wrapper) > 0) {
            throw new ResponseException(RespCodeEnum.PROCESS_ASSEMBLY_IS_USED);
        }
        dictService.removeById(id);
    }

    @Override
    public ModelEntity getModelEntityByFid(Integer fid) {
        //根据工位id查询对应的工位类型名称
        FacilitiesEntity facilitiesEntity = facilitiesService.getById(fid);
        ModelEntity modelEntity = this.getById(facilitiesEntity.getModelId());
        if (Objects.isNull(modelEntity)) {
            throw new ResponseException("未找到模型信息");
        }
        return modelEntity;
    }

    /**
     * 获取所有厂区
     *
     * @param gridMap
     * @return
     */
    private List<InstanceDTO> getAllArea(Map<Integer, List<InstanceDTO>> gridMap) {
        LambdaQueryWrapper<AreaEntity> areaWrapper = new LambdaQueryWrapper<>();
        areaWrapper.select(AreaEntity::getAid, AreaEntity::getAname, AreaEntity::getAcode);
        List<AreaEntity> areaList = areaService.list(areaWrapper);
        // 工厂转实例DTO
        return this.areaEntityToDTO(gridMap, areaList);
    }

    /**
     * 获取厂区下的工作中心，封装成map
     *
     * @param deviceDtos
     * @param lineMap
     * @return
     */
    private Map<Integer, List<InstanceDTO>> getWorkCenterByAid(List<InstanceDTO> deviceDtos, Map<Integer, List<InstanceDTO>> lineMap) {
        List<InstanceDTO> workCenterDtos = new ArrayList<>();
        LambdaQueryWrapper<WorkCenterEntity> workCenterWrapper = new LambdaQueryWrapper<>();
        workCenterWrapper.isNotNull(WorkCenterEntity::getAid);
        List<WorkCenterEntity> workCenterEntityList = workCenterMapper.selectList(workCenterWrapper);
        Map<Integer, List<WorkCenterDeviceEntity>> workCenterDeviceMap = workCenterDeviceService.lambdaQuery().list().stream()
                .collect(Collectors.groupingBy(WorkCenterDeviceEntity::getWorkCenterId));
        Map<Integer, List<WorkCenterTeamEntity>> workCenterTeamMap = workCenterTeamService.lambdaQuery().list().stream()
                .collect(Collectors.groupingBy(WorkCenterTeamEntity::getWorkCenterId));
        List<SysTeamEntity> teamList = sysTeamService.lambdaQuery().list();
        // 班组转实例DTO
        List<InstanceDTO> teamDtos = this.teamEntityToDTO(teamList);
        for (WorkCenterEntity entity : workCenterEntityList) {
            Integer id = entity.getId();
            InstanceDTO build = InstanceDTO.builder()
                    .instanceId(id)
                    .instanceName(entity.getName())
                    .instanceCode(entity.getCode())
                    .modelType(ModelEnum.GRID.getType())
                    .pid(entity.getAid())
                    .build();
            if (WorkCenterTypeEnum.LINE.getCode().equals(entity.getType())) {
                build.setChildren(lineMap.get(id));
            } else if (WorkCenterTypeEnum.TEAM.getCode().equals(entity.getType())) {
                List<WorkCenterTeamEntity> teamEntities = workCenterTeamMap.get(id);
                if (!CollectionUtils.isEmpty(teamEntities)) {
                    Set<Integer> teamIds = teamEntities.stream().map(WorkCenterTeamEntity::getTeamId).collect(Collectors.toSet());
                    List<InstanceDTO> children = teamDtos.stream().filter(o -> teamIds.contains(o.getInstanceId())).collect(Collectors.toList());
                    children.forEach(o -> o.setPid(id));
                    build.setChildren(children);
                }
            } else {
                List<WorkCenterDeviceEntity> deviceEntities = workCenterDeviceMap.get(id);
                if (!CollectionUtils.isEmpty(deviceEntities)) {
                    Set<Integer> deviceIds = deviceEntities.stream().map(WorkCenterDeviceEntity::getDeviceId).collect(Collectors.toSet());
                    List<InstanceDTO> children = deviceDtos.stream().filter(o -> deviceIds.contains(o.getInstanceId())).collect(Collectors.toList());
                    children.forEach(o -> o.setPid(id));
                    build.setChildren(children);
                }
            }
            workCenterDtos.add(build);
        }
        return workCenterDtos.stream().collect(Collectors.groupingBy(InstanceDTO::getPid));
    }

    /**
     * 获取工作中心下的产线，封装成map
     *
     * @param facMap
     * @return
     */
    private Map<Integer, List<InstanceDTO>> getLineByWorkCenterId(Map<Integer, List<InstanceDTO>> facMap) {
        List<InstanceDTO> lineDtos = new ArrayList<>();
        LambdaQueryWrapper<ProductionLineEntity> lineWrapper = new LambdaQueryWrapper<>();
        lineWrapper.select(
                ProductionLineEntity::getProductionLineId,
                ProductionLineEntity::getProductionLineCode,
                ProductionLineEntity::getName,
                ProductionLineEntity::getWorkCenterId,
                ProductionLineEntity::getGid
        ).isNotNull(ProductionLineEntity::getWorkCenterId);
        List<ProductionLineEntity> lineList = productionLineMapper.selectList(lineWrapper);
        Map<Integer, String> gidNameMap = gridService.list().stream().collect(Collectors.toMap(GridEntity::getGid, GridEntity::getGname));
        lineList.forEach(res -> res.setGname(gidNameMap.get(res.getGid())));
        for (ProductionLineEntity entity : lineList) {
            if (entity.getWorkCenterId() == null) {
                continue;
            }
            Integer lineId = entity.getProductionLineId();
            InstanceDTO build = InstanceDTO.builder()
                    .instanceId(lineId)
                    .instanceName(entity.getName())
                    .instanceCode(entity.getProductionLineCode())
                    .modelType(ModelEnum.LINE.getType())
                    .pid(entity.getWorkCenterId())
                    .pname2(entity.getGname())
                    .children(facMap.get(lineId))
                    .build();
            lineDtos.add(build);
        }
        return lineDtos.stream().collect(Collectors.groupingBy(InstanceDTO::getPid));
    }

    /**
     * 获取车间下的产线，封装成map
     *
     * @param facMap
     */
    private Map<Integer, List<InstanceDTO>> getLineByGid(Map<Integer, List<InstanceDTO>> facMap) {
        List<InstanceDTO> lineDtos = new ArrayList<>();
        LambdaQueryWrapper<ProductionLineEntity> lineWrapper = new LambdaQueryWrapper<>();
        lineWrapper.select(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getName,
                        ProductionLineEntity::getProductionLineCode, ProductionLineEntity::getGid)
                .isNotNull(ProductionLineEntity::getGid);
        List<ProductionLineEntity> lineList = productionLineMapper.selectList(lineWrapper);
        for (ProductionLineEntity entity : lineList) {
            if (entity.getGid() == null) {
                continue;
            }
            Integer lineId = entity.getProductionLineId();
            InstanceDTO build = InstanceDTO.builder()
                    .instanceId(lineId)
                    .instanceName(entity.getName())
                    .instanceCode(entity.getProductionLineCode())
                    .modelType(ModelEnum.LINE.getType())
                    .pid(entity.getGid())
                    .children(facMap.get(lineId))
                    .build();
            lineDtos.add(build);
        }
        return lineDtos.stream().collect(Collectors.groupingBy(InstanceDTO::getPid));
    }

    /**
     * 获取产线下的工位，封装成map
     *
     * @param deviceMap
     * @return
     */
    private Map<Integer, List<InstanceDTO>> getFacilitiesByLineId(Map<Integer, List<InstanceDTO>> deviceMap, Map<Integer, Map<String, List<InstanceDTO>>> deviceSensorMap) {
        List<InstanceDTO> facDtos = new ArrayList<>();
        LambdaQueryWrapper<FacilitiesEntity> facWrapper = new LambdaQueryWrapper<>();
        facWrapper.select(FacilitiesEntity::getFid, FacilitiesEntity::getFname, FacilitiesEntity::getFcode)
                .eq(FacilitiesEntity::getTypeOneCode, FacilitiesTypeEnum.CUBICLE.getCode());
        List<FacilitiesEntity> facList = facilitiesMapper.selectList(facWrapper);
        for (FacilitiesEntity entity : facList) {
            Integer fid = entity.getFid();
            entity = facilitiesService.detail(fid);
            InstanceDTO build = InstanceDTO.builder()
                    .instanceId(entity.getFid())
                    .instanceName(entity.getFname())
                    .instanceCode(entity.getFcode())
                    .modelType(ModelEnum.FACILITY.getType())
                    .pid(entity.getProductionLineId())
                    .isDefective(entity.getIsDefective())
                    .isMaintain(entity.getIsMaintain())
                    .isCheck(entity.getIsCheck())
                    .isInput(entity.getIsInput())
                    .build();
            if (deviceMap.containsKey(fid) && deviceSensorMap.containsKey(fid)) {
                List<InstanceDTO> list = new ArrayList<>(deviceMap.get(fid));
                //根据pid和传感器类型获取工位下的传感器
                existSensorType(deviceSensorMap, fid, list);
                build.setChildren(list);
            } else if (deviceMap.containsKey(fid)) {
                build.setChildren(deviceMap.get(fid));
            } else if (deviceSensorMap.containsKey(fid)) {
                List<InstanceDTO> list = new ArrayList<>();
                //根据pid和传感器类型获取工位下的传感器
                existSensorType(deviceSensorMap, fid, list);
                build.setChildren(list);
            }
            facDtos.add(build);
        }
        return facDtos.stream().collect(Collectors.groupingBy(InstanceDTO::getPid));
    }

    /**
     * 根据pid和传感器类型获取工位下的传感器
     *
     * @param deviceSensorMap
     * @param fid
     * @param list
     */
    private void existSensorType(Map<Integer, Map<String, List<InstanceDTO>>> deviceSensorMap, Integer fid, List<InstanceDTO> list) {
        Map<String, List<InstanceDTO>> listMap = deviceSensorMap.get(fid);
        for (Map.Entry<String, List<InstanceDTO>> entry : listMap.entrySet()) {
            if (entry.getKey().equals(SensorTypeEnum.FAC_SENSOR.getCode())) {
                list.addAll(entry.getValue());
            }
        }
    }

    @Override
    public void sortByName(LambdaQueryWrapper lambda, String column) {
        lambda.last("ORDER BY CONVERT(" + column + " USING gbk) ");
    }

    @Override
    public <T extends ExcelModelDTO> ExcelLogVO importData(MultipartFile file, ModelEnum modelEnum, Class<T> clazz) {
        InputStream inputStream = null;
        try {
            inputStream = file.getInputStream();
//            List<T> excels = EasyExcelUtil.read(file.getInputStream(), clazz, 0, 1);
            List<T> excels = EasyExcelUtil.dynamicColumnRead(file.getInputStream(), clazz, 0, 1);
            ExcelLogVO vo = ExcelLogVO.init();
            vo.setImportData(excels);
            for (int i = 0; i < excels.size(); i++) {
                T dto = excels.get(i);
                try {
//                    if(StringUtils.isBlank(dto.getCode())) {
//                        throw new ResponseException(dto.modelDesc() + "类型编码为空");
//                    }
                    if (StringUtils.isBlank(dto.getName())) {
                        throw new ResponseException(dto.modelDesc() + "类型名称为空");
                    }
                    ModelEntity model = JacksonUtil.convertObject(dto, ModelEntity.class);
                    // 编码允许为空，为空则系统自动生产编码
                    if (StringUtils.isBlank(model.getCode())) {
                        model.setCode(RandomUtil.randomString(10));
                    }
                    model.setType(modelEnum.getType());
                    add(model);
                    vo.addSuccess();
                    dto.setImportResult("数据校验通过");
                } catch (Exception e) {
                    dto.setImportResult(e.getMessage());
                    vo.appendErr("第" + (i + 1) + "个记录异常, msg:" + e.getMessage() + ";\n");
                    vo.addFail();
                }
            }
            return vo;
        } catch (IOException e) {
            throw new ResponseException(String.format("excel导入数据错误: %s", e.getMessage()));
        } finally {
            IOUtils.closeQuietly(inputStream);
        }
    }

    @Override
    public List<TargetGroupModelDTO> getTargetGroupTreeByPid(Integer id, Boolean isFilterView) {
        Date date = new Date();
        // 获取最上层指标组对象
        List<ModelEntity> modelEntities = getModelListByPid(id);
        if (CollectionUtils.isEmpty(modelEntities)) {
            return new ArrayList<>();
        }
        modelEntities = modelEntities.stream().sorted(Comparator.comparing(ModelEntity::getSeq)).collect(Collectors.toList());
        List<TargetGroupModelDTO> options = new ArrayList<>();

        for (ModelEntity entity : modelEntities) {
            // 查询已导入的指标
            List<TargetModelEntity> targetModelEntities = targetModelService.lambdaQuery().eq(TargetModelEntity::getModelId, entity.getId())
                    // 批量设置指标组时展示的列表不需要展示视图信息
                    .ne(isFilterView, TargetModelEntity::getDataSourceType, TargetModelDataSourceTypeEnum.VIEW.getCode())
                    .ne(TargetModelEntity::getHidden, true)
                    .list();
            // 查询target_dict表中未导入的剩余指标(不包含视图)，插入到target_model表中
//            importSurplusNotAddTargetGroup(entity, targetModelEntities, date);
            // 指标关联表
            List<String> targetNames = targetModelEntities.stream().map(TargetModelEntity::getTargetName).collect(Collectors.toList());
            if(CollectionUtils.isEmpty(targetNames) ) {
                continue;
            }
            List<TargetModelTableRelatedEntity> tableRelates = CollectionUtils.isEmpty(targetNames) ?
                    Collections.emptyList() : targetModelTableRelatedService.lambdaQuery().in(TargetModelTableRelatedEntity::getTargetName, targetNames).list();
            // 表字段
            Map<String, String> tableTargetMap = tableRelates.stream().collect(Collectors.toMap(TargetModelTableRelatedEntity::getTableName, TargetModelTableRelatedEntity::getTargetName, (v1, v2) -> v1));
            List<TableEntity> tableConfigs = CollectionUtils.isEmpty(tableRelates) ?
                    Collections.emptyList() : tableConfigService.lambdaQuery().in(TableEntity::getTableName, tableTargetMap.keySet()).list();
            // 指标名： 表字段集合 Map
            Map<String, List<TableEntity>> targetNameConfigGroups = tableConfigs.stream().collect(Collectors.groupingBy(e -> tableTargetMap.get(e.getTableName())));
            // 指标告警
            List<TargetAlarmEntity> targetAlarms = CollectionUtils.isEmpty(targetNames) ? Collections.emptyList() :
                    targetAlarmService.lambdaQuery().in(TargetAlarmEntity::getTargetName, targetNames).select(TargetAlarmEntity::getTargetName).list();
            Set<String> targetNameAlarmSet = targetAlarms.stream().map(TargetAlarmEntity::getTargetName).collect(Collectors.toSet());

            // 组转树结构
            List<TargetGroupModelDTO> targetGroupModelDTOS = targetModelEntities.stream()
                    .map(o -> {
                        String targetName = o.getTargetName();
                        List<TableEntity> targetTableConfigs = targetNameConfigGroups.getOrDefault(targetName, Collections.emptyList());
                        return TargetGroupModelDTO.builder()
                                .modelId(o.getModelId())
                                .code(String.valueOf(o.getId()))
                                .name(o.getTargetCnname())
                                .frequency(o.getFrequency())
                                .frequencyUnit(o.getFrequencyUnit())
                                .dataSourceTypeName(TargetModelDataSourceTypeEnum.getNameByCode(o.getDataSourceType()))
                                .enable(o.getEnable())
                                .tableName(targetTableConfigs.stream().map(TableEntity::getTableName).filter(Objects::nonNull).findFirst().orElse(null))
                                .tableRemark(targetTableConfigs.stream().map(TableEntity::getTableRemark).filter(Objects::nonNull).findFirst().orElse(null))
                                .columnNames(targetTableConfigs.stream().map(TableEntity::getFieldName).filter(Objects::nonNull).distinct().collect(Collectors.toList()))
                                .columnRemarks(targetTableConfigs.stream().map(TableEntity::getFieldRemark).filter(Objects::nonNull).distinct().collect(Collectors.toList()))
                                .tableConfigs(targetTableConfigs)
                                .hasAlarmConfig(targetNameAlarmSet.contains(targetName))
                                .build();
                    }).collect(Collectors.toList());

            // 只要有一个子节点开启，则父节点为开启态
            long count = targetGroupModelDTOS.stream().filter(TargetGroupModelDTO::getEnable).count();
            TargetGroupModelDTO build = TargetGroupModelDTO.builder()
                    .modelId(entity.getId())
                    .code(entity.getCode())
                    .name(entity.getName())
                    .type(entity.getType())
                    .enable(count > 0)
                    .children(targetGroupModelDTOS)
                    .build();
            options.add(build);
        }
        return options;
    }

    @Override
    public List<TargetGroupModelDTO> targetGroupTree() {
        List<ModelEntity> models = lambdaQuery().eq(ModelEntity::getPid, -1).orderByAsc(ModelEntity::getSeq).list();
        if (CollectionUtils.isEmpty(models)) {
            return Collections.emptyList();
        }
        List<Integer> modelIds = models.stream().map(ModelEntity::getId).collect(Collectors.toList());
        List<TargetModelEntity> allTargetModels = targetModelService.lambdaQuery().in(TargetModelEntity::getModelId, modelIds).ne(TargetModelEntity::getHidden, true).list();
        // 按模型分组
        Map<Integer, List<TargetModelEntity>> modelIdGroups = allTargetModels.stream().collect(Collectors.groupingBy(TargetModelEntity::getModelId));
        return models.stream().filter(e -> modelIdGroups.containsKey(e.getId())).map(e -> {
            List<TargetModelEntity> targetModels = modelIdGroups.get(e.getId());
            // 指标关联表
            List<String> targetNames = targetModels.stream().map(TargetModelEntity::getTargetName).collect(Collectors.toList());
            List<TargetModelTableRelatedEntity> tableRelates = CollectionUtils.isEmpty(targetNames) ?
                    Collections.emptyList() : targetModelTableRelatedService.lambdaQuery().in(TargetModelTableRelatedEntity::getTargetName, targetNames).list();
            // 表字段
            Map<String, TargetModelTableRelatedEntity> targetRelateMap = tableRelates.stream().collect(Collectors.toMap(TargetModelTableRelatedEntity::getTargetName, Function.identity(), (v1, v2) -> v1));
            List<String> tableNames = tableRelates.stream().map(TargetModelTableRelatedEntity::getTableName).collect(Collectors.toList());
            List<TableEntity> tableConfigs = CollectionUtils.isEmpty(tableRelates) ?
                    Collections.emptyList() : tableConfigService.lambdaQuery().in(TableEntity::getTableName, tableNames).list();
            // 指标名： 表字段集合 Map
            Map<String, List<TableEntity>> tableNameConfigGroups = tableConfigs.stream().collect(Collectors.groupingBy(TableEntity::getTableName));
            // 组转树结构
            List<TargetGroupModelDTO> targetGroupModelDTOS = targetModels.stream()
                    .filter(o -> targetRelateMap.containsKey(o.getTargetName()))
                    .map(o -> {
                        String targetName = o.getTargetName();
                        TargetModelTableRelatedEntity tableRelated = targetRelateMap.get(targetName);
                        List<TableEntity> targetTableConfigs = tableNameConfigGroups.getOrDefault(tableRelated.getTableName(), Collections.emptyList());
                        return TargetGroupModelDTO.builder()
                                .modelId(o.getModelId())
                                .code(String.valueOf(o.getId()))
                                .name(o.getTargetCnname())
                                .selectSql("select * from `" + tableRelated.getTableSchema() + "`.`" + tableRelated.getTableName() + "`")
                                .frequency(o.getFrequency())
                                .frequencyUnit(o.getFrequencyUnit())
                                .dataSourceTypeName(TargetModelDataSourceTypeEnum.getNameByCode(o.getDataSourceType()))
                                .enable(o.getEnable())
                                .tableRemark(targetTableConfigs.stream().map(TableEntity::getTableRemark).filter(Objects::nonNull).findFirst().orElse(null))
                                .tableConfigs(targetTableConfigs)
                                .build();
                    }).collect(Collectors.toList());
            return TargetGroupModelDTO.builder()
                    .modelId(e.getId())
                    .code(e.getCode())
                    .name(e.getName())
                    .type(e.getType())
                    .enable(true)
                    .children(targetGroupModelDTOS)
                    .build();
        }).collect(Collectors.toList());

    }

    /**
     * DFS对外V2接口 获取model详情
     * @param dto
     * @return
     */
    @Override
    public ModelDetailVO getModelDetail(ModelDetailQueryDTO dto) {
        ModelEntity model = this.lambdaQuery()
                .eq(ModelEntity::getType, dto.getType())
                .eq(ModelEntity::getName, dto.getName()).one();
        if (model == null) {
            throw new ResponseException(RespCodeEnum.DFS_NOT_EXIST_MODEL_CODE);
        }

        return convertToDetailVO(model);
    }
    /**
     * DFS对外V2接口 批量删除模型
     * @param dto
     * @return
     */
    @Override
    @Transactional
    public ModelBatchDeleteResultVO batchDeleteModels(ModelBatchDeleteDTO dto) {
        List<String> codes = dto.getCodes();
        int totalCount = codes.size();
        List<String> successCodes = new ArrayList<>();
        List<ModelBatchDeleteResultVO.ModelBatchDeleteFailureVO> failedItems = new ArrayList<>();
        //批量删除
        for (String code : codes) {
            try{
                //验证模型是否存在
                ModelEntity model = this.lambdaQuery().eq(ModelEntity::getCode, code).one();
                if (model == null){
                    throw new ResponseException(RespCodeEnum.DFS_NOT_EXIST_MODEL_CODE);
                }
                //递归删除所有子节点
                deleteModelAndChildren(model.getId());
                // 删除成功
                successCodes.add(code);

            }catch (ResponseException e){
                // 处理业务异常
                ModelBatchDeleteResultVO.ModelBatchDeleteFailureVO failure = ModelBatchDeleteResultVO.ModelBatchDeleteFailureVO.builder()
                        .modelCode(code)
                        .failureReason(e.getMessage())
                        .errorCode(e.getCode())
                        .errorType("数据不存在")
                        .build();
                failedItems.add(failure);

            }catch (Exception e) {
                // 处理其他异常
                ModelBatchDeleteResultVO.ModelBatchDeleteFailureVO failure = ModelBatchDeleteResultVO.ModelBatchDeleteFailureVO.builder()
                        .modelCode(code)
                        .failureReason("系统异常: " + e.getMessage())
                        .errorCode("")
                        .errorType("系统错误")
                        .build();
                failedItems.add(failure);
            }
            // 如果有失败项，抛出异常
            if (!failedItems.isEmpty()) {
                throw new BatchOperationException(
                        "批量删除存在失败项",
                        new ModelBatchDeleteResultVO(successCodes, failedItems, totalCount, successCodes.size(), failedItems.size())
                );
            }



        }
        // 全部成功
        return new ModelBatchDeleteResultVO(successCodes, failedItems, totalCount, successCodes.size(), failedItems.size());

    }

    @Override
    @Transactional
    public ModelSyncResultVO syncModels(ModelSyncDTO dto) {
        List<ModelInsertOrUpdateDTO> models = dto.getModels();

        List<String> insertedCodes = new ArrayList<>();
        List<String> updatedCodes = new ArrayList<>();
        List<ModelSyncResultVO.ModelSyncFailureVO> failedItems = new ArrayList<>();

        // 批量查询已存在的模型，使用Map避免重复查询
        List<String> allModelCodes = models.stream()
                .map(ModelInsertOrUpdateDTO::getCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        Map<String, ModelEntity> existingModelsMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(allModelCodes)) {
            existingModelsMap = this.lambdaQuery()
                    .in(ModelEntity::getCode, allModelCodes)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(ModelEntity::getCode, Function.identity()));
        }

        // 批量查询父级模型信息，避免重复查询
        List<String> parentCodes = models.stream()
                .map(ModelInsertOrUpdateDTO::getPCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        Map<String, ModelEntity> parentModelMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(parentCodes)) {
            parentModelMap = this.lambdaQuery()
                    .in(ModelEntity::getCode, parentCodes)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(ModelEntity::getCode, Function.identity()));
        }
        // 新增：创建一个映射表，用于记录本次同步中已处理的模型编码和ID
        Map<String, Integer> currentBatchModels = new HashMap<>();
        // 先处理没有父级的模型
        List<ModelInsertOrUpdateDTO> noParentModels = models.stream()
                .filter(m -> StringUtils.isBlank(m.getPCode()))
                .collect(Collectors.toList());

        //再处理有父级的模型
        List<ModelInsertOrUpdateDTO> hasParentModels = models.stream()
                .filter(m -> StringUtils.isNotBlank(m.getPCode()))
                .collect(Collectors.toList());
        // 合并两个列表，确保没有父级的模型先处理
        List<ModelInsertOrUpdateDTO> sortedModels = new ArrayList<>();
        sortedModels.addAll(noParentModels);
        sortedModels.addAll(hasParentModels);


        for (ModelInsertOrUpdateDTO modelDTO : sortedModels) {
            String modelCode = modelDTO.getCode();
            try {
                // 基本校验
                if (StringUtils.isBlank(modelDTO.getType())) {
                    throw new ResponseException(RespCodeEnum.MODEL_TYPE_NOT_NULL);
                }
                //类型校验
                ModelEnum modelEnum = ModelEnum.getByType(modelDTO.getType());
                if (modelEnum == null ||
                        !("line".equals(modelDTO.getType()) || "device".equals(modelDTO.getType()))) {
                    throw new ResponseException(RespCodeEnum.MODEL_TYPE_NOT_EXIT);
                }
                if (StringUtils.isBlank(modelDTO.getName())) {
                    throw new ResponseException(RespCodeEnum.MODEL_NAME_NOT_NULL);
                }
                if (StringUtils.isBlank(modelDTO.getCode())) {
                    throw new ResponseException(RespCodeEnum.MODEL_CODE_NOT_NULL);
                }

                // 转换DTO为实体
                ModelEntity entity = convertDtoToEntity(modelDTO);

                // 处理父级ID
                if (StringUtils.isNotBlank(modelDTO.getPCode())) {
                    // 先检查本次同步中是否已经处理了父级模型
                    if (currentBatchModels.containsKey(modelDTO.getPCode())) {
                        entity.setPid(currentBatchModels.get(modelDTO.getPCode()));
                    }
                    // 再检查数据库中是否存在父级模型
                    else if (parentModelMap.containsKey(modelDTO.getPCode())) {
                        entity.setPid(parentModelMap.get(modelDTO.getPCode()).getId());
                    }
                    // 如果都不存在，则抛出异常
                    else {
                        throw new ResponseException(RespCodeEnum.DFS_NOT_EXIST_PARENT_MODEL_CODE);
                    }
                }


                // 检查模型是否已存在
                boolean isInsert = !existingModelsMap.containsKey(modelCode);

                if (isInsert) {
                    // 新增操作
                    //校验
                    boolean existsName = lambdaQuery().eq(ModelEntity::getName, entity.getName()).eq(ModelEntity::getType, entity.getType()).exists();
                    if (existsName) {
                        throw new ResponseException("类型:" + entity.getType() + ", 名称:" + entity.getName() + ", 已经存在");
                    }
                    boolean existsCode = lambdaQuery().eq(ModelEntity::getCode, entity.getCode()).eq(ModelEntity::getType, entity.getType()).exists();
                    if (existsCode) {
                        throw new ResponseException("类型:" + entity.getType() + ", 编码:" + entity.getCode() + ", 已经存在");
                    }
                    entity.setCreateTime(new Date());
                    entity.setUpdateTime(new Date());
                    save(entity);
                    insertedCodes.add(modelCode);
                    // 新增：记录本次同步中新增的模型
                    currentBatchModels.put(modelCode, entity.getId());
                } else {
                    // 更新操作
                    ModelEntity existingEntity = existingModelsMap.get(modelCode);
                    entity.setId(existingEntity.getId());
                    // 检查名称是否已更改，如果更改需要检查唯一性
                    if (!entity.getName().equals(existingEntity.getName())) {
                        boolean nameExists = lambdaQuery()
                                .eq(ModelEntity::getName, entity.getName())
                                .eq(ModelEntity::getType, entity.getType())
                                .ne(ModelEntity::getId, entity.getId())
                                .exists();
                        if (nameExists) {
                            throw new ResponseException("类型:" + entity.getType() + ", 名称:" + entity.getName() + ", 已经存在");
                        }
                    }
                    entity.setUpdateTime(new Date());
                    this.updateById(entity);
                    updatedCodes.add(modelCode);
                    // 新增：记录本次同步中更新的模型
                    currentBatchModels.put(modelCode, entity.getId());
                }

            } catch (ResponseException e) {
                // 处理业务异常
                ModelSyncResultVO.ModelSyncFailureVO failure = ModelSyncResultVO.ModelSyncFailureVO.builder()
                        .modelCode(modelCode)
                        .failureReason(e.getMessage())
                        .errorCode(e.getCode())
                        .errorType("")
                        .build();
                failedItems.add(failure);
                log.warn("同步模型失败: {}, 原因: {}", modelCode, e.getMessage());
            } catch (Exception e) {
                // 处理其他异常
                ModelSyncResultVO.ModelSyncFailureVO failure = ModelSyncResultVO.ModelSyncFailureVO.builder()
                        .modelCode(modelCode)
                        .failureReason("系统异常: " + e.getMessage())
                        .errorCode("")
                        .errorType("系统错误")
                        .build();
                failedItems.add(failure);
                log.error("同步模型时发生系统异常: {}, 原因: {}", modelCode, e.getMessage(), e);
            }
        }

        int totalCount = models.size();
        int successCount = insertedCodes.size() + updatedCodes.size();
        int failedCount = failedItems.size();

        // 如果有失败项，抛出异常
        if (!failedItems.isEmpty()) {
            throw new BatchOperationException(
                    "批量同步存在失败项",
                    new ModelSyncResultVO(insertedCodes, updatedCodes, failedItems, totalCount, successCount, failedCount)
            );
        }

        // 全部成功
        return new ModelSyncResultVO(insertedCodes, updatedCodes, failedItems, totalCount, successCount, failedCount);
    }
    /**
     * 将DTO转换为实体
     */
    private ModelEntity convertDtoToEntity(ModelInsertOrUpdateDTO dto   ) {
        ModelEntity entity = new ModelEntity();
        // 基本属性
        entity.setType(dto.getType());
        entity.setName(dto.getName());
        entity.setCode(dto.getCode());
        entity.setModelImg(dto.getModelImg());
        entity.setSimulationImg(dto.getSimulationImg());
        entity.setSeq(dto.getSeq());
        entity.setBatchNumber(dto.getBatchNumber());
        entity.setTheoryEfficiency(dto.getTheoryEfficiency());
        entity.setWorkingHours(dto.getWorkingHours());
        entity.setUpdateBy(dto.getUpdateBy());
        entity.setCreateBy(dto.getCreateBy());
        entity.setUpdateTime(dto.getUpdateTime());
        entity.setCreateTime(dto.getCreateTime());
        entity.setRemark(dto.getRemark());


        return entity;
    }

    /**
     * 根据模型类型设置pid
     */
    private void setParentIdBasedOnType(ModelEntity model) {
        if (ModelEnum.LINE.getType().equals(model.getType())) {
            // 产线类型，设置为固定的父级ID
            model.setPid(Constant.PID_LINE);
        } else if (ModelEnum.FACILITY.getType().equals(model.getType())) {
            // 工位类型，需要通过制造单元名称查找父级
            String pname = model.getPname();
            if (StringUtils.isEmpty(pname)) {
                throw new ResponseException("请输入制造单元类型");
            }
            ModelEntity lineModel = this.getByLineModelName(pname);
            if (lineModel == null) {
                throw new ResponseException("制造单元类型:" + pname + ", 未找到");
            }
            model.setPid(lineModel.getId());
        } else if (ModelEnum.DEVICE.getType().equals(model.getType())) {
            // 设备类型，设置为固定的父级ID
            model.setPid(1);
        } else {
            // 其他类型，可以根据需要设置默认父级ID或保持null
            model.setPid(0); // 或者设置为null，根据业务需求
        }
    }

    /**
     * 递归删除模型
     */
    private void deleteModelAndChildren(Integer modelId) {
        List<ModelEntity> children = this.lambdaQuery()
                .eq(ModelEntity::getPid, modelId)
                .list();
        //递归删除所有子节点
        for (ModelEntity child : children) {
            deleteModelAndChildren(child.getId());
        }

        // 然后删除当前节点
        this.removeById(modelId);

    }
    /**
     * 将实体转换为详情VO
     */
    private ModelDetailVO convertToDetailVO(ModelEntity entity) {
        ModelDetailVO vo = new ModelDetailVO();

        // 直接拷贝所有数据库字段
        vo.setId(entity.getId());
        vo.setType(entity.getType());
        vo.setName(entity.getName());
        vo.setCode(entity.getCode());
        vo.setModelImg(entity.getModelImg());
        vo.setSimulationImg(entity.getSimulationImg());
        vo.setSeq(entity.getSeq());
        vo.setPid(entity.getPid());
        vo.setBatchNumber(entity.getBatchNumber());
        vo.setTheoryEfficiency(entity.getTheoryEfficiency());
        vo.setWorkingHours(entity.getWorkingHours());
        vo.setCreateBy(entity.getCreateBy());
        vo.setUpdateBy(entity.getUpdateBy());
        vo.setUpdateTime(entity.getUpdateTime());
        vo.setCreateTime(entity.getCreateTime());
        vo.setRemark(entity.getRemark());

        return vo;
    }

    /**
     * DFS对外V2接口 获取模型列表
     * @param dto
     * @return
     */
    @Override
    public Page<ModelListVO> listModels(ModelListQueryDTO dto) {
        // 构建分页对象
        Page<ModelEntity> page = dto.getPage();

        // 构建查询条件
        LambdaQueryWrapper<ModelEntity> wrapper = buildQueryWrapper(dto);


        // 执行分页查询
        this.page(page, wrapper);
        List<ModelEntity> records = page.getRecords();

        // 处理是否显示子节点
        boolean showChildren = dto.getQueryAddition() != null &&
                dto.getQueryAddition().contains("showChildren");

        // 转换为VO列表
        List<ModelListVO> voList = convertToVOList(records, dto.getQueryAddition(), showChildren);

        // 构建返回的分页结果
        Page<ModelListVO> resultPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        resultPage.setRecords(voList);

        return resultPage;
    }



    /**
     * 构建查询条件
     */
    private LambdaQueryWrapper<ModelEntity> buildQueryWrapper(ModelListQueryDTO dto) {
        LambdaQueryWrapper<ModelEntity> wrapper = Wrappers.lambdaQuery(ModelEntity.class);

        // 处理过滤条件
        if (!CollectionUtils.isEmpty(dto.getFilter())) {
            for (ModelListQueryDTO.ModelQueryCriteriaDTO criteria : dto.getFilter()) {
                applyCriteria(wrapper, criteria);
            }
        }

        // 处理排序条件
        if (!CollectionUtils.isEmpty(dto.getSort())) {
            for (QueryDTO.SortCriteriaDTO sort : dto.getSort()) {
                applySort(wrapper, sort);
            }
        } else {
            // 默认排序
            wrapper.orderByAsc(ModelEntity::getSeq).orderByDesc(ModelEntity::getId);
        }
        // 如果没有有效的过滤条件，添加一个永远为假的条件防止返回所有数据
        if (CollectionUtils.isEmpty(dto.getFilter()) ||
                dto.getFilter().stream().allMatch(criteria ->
                        criteria.getField() == null || criteria.getOperator() == null)) {
            wrapper.apply("1 = 0");
        }

        return wrapper;
    }

    /**
     * 应用查询条件
     */
    private void applyCriteria(LambdaQueryWrapper<ModelEntity> wrapper,
                               ModelListQueryDTO.ModelQueryCriteriaDTO criteria) {
        if (StringUtils.isEmpty(criteria.getField()) || StringUtils.isEmpty(criteria.getOperator())) {
            return;
        }

        String field = criteria.getField();
        String operator = criteria.getOperator();
        Object value = criteria.getValue();

        switch (operator) {
            case QueryDTO.OPERATOR_EQUAL:
                wrapper.eq(getColumn(field), value);
                break;
            case QueryDTO.OPERATOR_NOT_EQUAL:
                wrapper.ne(getColumn(field), value);
                break;
            case QueryDTO.OPERATOR_LIKE:
                wrapper.like(getColumn(field), value);
                break;
            case QueryDTO.OPERATOR_IN:
                if (value instanceof Collection) {
                    wrapper.in(getColumn(field), (Collection<?>) value);
                }
                break;
            case QueryDTO.OPERATOR_IS_NULL:
                wrapper.isNull(getColumn(field));
                break;
            case QueryDTO.OPERATOR_IS_NOT_NULL:
                wrapper.isNotNull(getColumn(field));
                break;
            case QueryDTO.OPERATOR_GREATER_THAN:
                wrapper.gt(getColumn(field), value);
                break;
            case QueryDTO.OPERATOR_GREATER_OR_EQUAL:
                wrapper.ge(getColumn(field), value);
                break;
            case QueryDTO.OPERATOR_LESS_THAN:
                wrapper.lt(getColumn(field), value);
                break;
            case QueryDTO.OPERATOR_LESS_OR_EQUAL:
                wrapper.le(getColumn(field), value);
                break;
            default:
                // 忽略不支持的运算符
        }

        // 处理逻辑连接符
        if (QueryDTO.LOGIC_OR.equals(criteria.getLogic())) {
            wrapper.or();
        }
    }

    /**
     * 应用排序条件
     */
    private void applySort(LambdaQueryWrapper<ModelEntity> wrapper, QueryDTO.SortCriteriaDTO sort) {
        if (StringUtils.isEmpty(sort.getField()) || StringUtils.isEmpty(sort.getLogic())) {
            return;
        }

        boolean isAsc = QueryDTO.SORT_ASC.equalsIgnoreCase(sort.getLogic());
        wrapper.orderBy(true, isAsc, getColumn(sort.getField()));
    }

    /**
     * 获取数据库列名
     */
    private SFunction<ModelEntity, ?> getColumn(String field) {
        switch (field) {
            case "id": return ModelEntity::getId;
            case "type": return ModelEntity::getType;
            case "name": return ModelEntity::getName;
            case "code": return ModelEntity::getCode;
            case "seq": return ModelEntity::getSeq;
            case "pid": return ModelEntity::getPid;
            case "batchNumber": return ModelEntity::getBatchNumber;
            case "theoryEfficiency": return ModelEntity::getTheoryEfficiency;
            case "workingHours": return ModelEntity::getWorkingHours;
            case "createBy": return ModelEntity::getCreateBy;
            case "updateBy": return ModelEntity::getUpdateBy;
            case "updateTime": return ModelEntity::getUpdateTime;
            case "createTime": return ModelEntity::getCreateTime;
            case "remark": return ModelEntity::getRemark;
            default: return ModelEntity::getId;
        }
    }

    /**
     * 将实体列表转换为VO列表
     */
    private List<ModelListVO> convertToVOList(List<ModelEntity> entities,
                                              List<String> queryAddition,
                                              boolean showChildren) {
        if (CollectionUtils.isEmpty(entities)) {
            return Collections.emptyList();
        }

        // 获取所有需要查询的父ID和用户信息
        Set<Integer> parentIds = entities.stream()
                .map(ModelEntity::getPid)
                .collect(Collectors.toSet());

        Set<String> users = entities.stream()
                .map(ModelEntity::getCreateBy)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 查询父级模型名称映射
        Map<Integer, String> parentNameMap = getParentNameMap(parentIds);

        // 查询用户昵称映射
        Map<String, String> userNameNickMap = sysUserService.getUserNameNickMap(new ArrayList<>(users));

        // 获取所有子节点（如果需要显示子节点）
        Map<Integer, List<ModelEntity>> childrenMap = new HashMap<>();
        if (showChildren) {
            childrenMap = getAllChildrenMap(entities);
        }

        // 转换为VO
        List<ModelListVO> result = new ArrayList<>();
        for (ModelEntity entity : entities) {
            ModelListVO vo = convertToVO(entity, parentNameMap, userNameNickMap);

            // 检查是否有子节点
            boolean hasChildren = showChildren ?
                    !CollectionUtils.isEmpty(childrenMap.get(entity.getId())) :
                    checkHasChildren(entity.getId());
            vo.setHasChildren(hasChildren);

            result.add(vo);

            // 如果需要显示子节点，则添加子节点
            if (showChildren && hasChildren) {
                List<ModelEntity> children = childrenMap.get(entity.getId());
                for (ModelEntity child : children) {
                    ModelListVO childVo = convertToVO(child, parentNameMap, userNameNickMap);
                    childVo.setHasChildren(checkHasChildren(child.getId()));
                    result.add(childVo);
                }
            }
        }

        return result;
    }


    /**
     * 单个实体转换为VO
     */
    private ModelListVO convertToVO(ModelEntity entity,
                                    Map<Integer, String> parentNameMap,
                                    Map<String, String> userNameNickMap) {
        ModelListVO vo = new ModelListVO();
        vo.setId(entity.getId());
        vo.setName(entity.getName());
        vo.setType(entity.getType());
        vo.setCode(entity.getCode());
        vo.setPid(entity.getPid());
        vo.setSeq(entity.getSeq());
        vo.setUpdateTime(entity.getUpdateTime());

        // 设置父级名称
        if (parentNameMap != null) {
            vo.setPname(parentNameMap.get(entity.getPid()));
        }

        // 设置创建人名称
        if (userNameNickMap != null) {
            vo.setCreateByName(userNameNickMap.get(entity.getCreateBy()));
        }

        return vo;
    }
    /**
     * 获取父级模型名称映射
     */
    private Map<Integer, String> getParentNameMap(Set<Integer> parentIds) {
        if (CollectionUtils.isEmpty(parentIds)) {
            return Collections.emptyMap();
        }

        List<ModelEntity> parentModels = this.lambdaQuery()
                .in(ModelEntity::getId, parentIds)
                .list();

        return parentModels.stream()
                .collect(Collectors.toMap(ModelEntity::getId, ModelEntity::getName));
    }

    /**
     * 检查是否有子节点
     */
    private boolean checkHasChildren(Integer id) {
        Long count = this.lambdaQuery()
                .eq(ModelEntity::getPid, id)
                .count();
        return count > 0;
    }

    /**
     * 获取所有子节点映射
     */
    private Map<Integer, List<ModelEntity>> getAllChildrenMap(List<ModelEntity> entities) {
        Map<Integer, List<ModelEntity>> result = new HashMap<>();

        // 获取所有相关ID
        Set<Integer> ids = entities.stream()
                .map(ModelEntity::getId)
                .collect(Collectors.toSet());

        if (CollectionUtils.isEmpty(ids)) {
            return result;
        }

        // 查询所有子节点
        List<ModelEntity> allChildren = this.lambdaQuery()
                .in(ModelEntity::getPid, ids)
                .list();

        // 按父ID分组
        return allChildren.stream()
                .collect(Collectors.groupingBy(ModelEntity::getPid));
    }





    /**
     * 查询target_dict表中未导入的剩余指标(不包含视图)，插入到target_model表中
     */
    private void importSurplusNotAddTargetGroup(ModelEntity entity, List<TargetModelEntity> targetModelEntities, Date date) {
        List<String> bindNames = targetModelEntities.stream().map(TargetModelEntity::getTargetName).collect(Collectors.toList());
        List<String> viewTargetNames = targetModelService.lambdaQuery().eq(TargetModelEntity::getModelId, entity.getId()).eq(TargetModelEntity::getDataSourceType, TargetModelDataSourceTypeEnum.VIEW.getCode()).list().stream().map(TargetModelEntity::getTargetName).collect(Collectors.toList());
        bindNames.addAll(viewTargetNames);
        List<TargetDictEntity> targetDictEntities = targetDictService.lambdaQuery()
                .eq(TargetDictEntity::getModelType, entity.getType())
                .eq(TargetDictEntity::getModelCode, entity.getCode())
                .notIn(!CollectionUtils.isEmpty(bindNames), TargetDictEntity::getTargetName, bindNames)
                .list();
        if (CollectionUtils.isEmpty(targetDictEntities)) {
            return;
        }
        List<String> notBindTargetNames = targetDictEntities.stream().map(TargetDictEntity::getTargetName).collect(Collectors.toList());
        Map<String, TargetMethodEntity> targetMethodEntityMap = targetMethodService.lambdaQuery()
                .in(TargetMethodEntity::getTargetName, notBindTargetNames)
                .list().stream()
                .collect(Collectors.toMap(TargetMethodEntity::getTargetName, o -> o, (v1, v2) -> v1));
        List<TargetModelEntity> newTargetModelEntities = targetDictEntities.stream().map(o ->
                TargetModelEntity.builder()
                        .targetName(o.getTargetName())
                        .targetCnname(o.getTargetCnname())
                        .modelId(entity.getId())
                        .methodName(targetMethodEntityMap.get(o.getTargetName()).getMethodName())
                        .methodCname(targetMethodEntityMap.get(o.getTargetName()).getMethodCname())
                        // 获取默认频率
                        .frequency(o.getDefaultFrequency())
                        .frequencyUnit(o.getDefaultFrequencyUnit())
                        .source("自动")
                        .createTime(date)
                        .updateTime(date)
                        .dataSourceType(TargetModelDataSourceTypeEnum.INNER.getCode())
                        .enable(false)
                        .build()).collect(Collectors.toList());
        targetModelService.saveBatch(newTargetModelEntities);
        targetModelEntities.addAll(newTargetModelEntities);
    }

    @Override
    public void add(ModelEntity model) {
        //校验
        boolean existsName = lambdaQuery().eq(ModelEntity::getName, model.getName()).eq(ModelEntity::getType, model.getType()).exists();
        if (existsName) {
            throw new ResponseException("类型:" + model.getType() + ", 名称:" + model.getName() + ", 已经存在");
        }
        boolean existsCode = lambdaQuery().eq(ModelEntity::getCode, model.getCode()).eq(ModelEntity::getType, model.getType()).exists();
        if (existsCode) {
            throw new ResponseException("类型:" + model.getType() + ", 编码:" + model.getCode() + ", 已经存在");
        }
        // 产线
        if (ModelEnum.LINE.getType().equals(model.getType())) {
            model.setPid(Constant.PID_LINE);
            // 工位
        } else if (ModelEnum.FACILITY.getType().equals(model.getType())) {
            String pname = model.getPname();
            if (StringUtils.isEmpty(pname)) {
                throw new ResponseException("请输入制造单元类型");
            }
            ModelEntity lineModel = this.getByLineModelName(pname);
            if (lineModel == null) {
                throw new ResponseException("制造单元类型:" + pname + ", 未找到");
            }
            model.setPid(lineModel.getId());
        } else if (ModelEnum.DEVICE.getType().equals(model.getType())) {
            model.setPid(1);
        }
        save(model);
    }

    @Override
    public Map<String, ModelEntity> getCodeMapByCodes(List<String> codes, ModelEnum modelEnum) {
        if (CollectionUtils.isEmpty(codes)) {
            return Maps.newHashMap();
        }
        List<ModelEntity> list = lambdaQuery()
                .in(ModelEntity::getCode, codes)
                .eq(ModelEntity::getType, modelEnum.getType())
                .list();
        return list.stream().collect(Collectors.toMap(ModelEntity::getCode, Function.identity(), (v1, v2) -> v1));
    }

    @Override
    public ModelEntity getModelById(Integer modelId) {
        return modelIdMap.get(modelId);
    }

    @Override
    public Page<ModelEntity> modelPage(ModelPageDTO dto) {
        Page<ModelEntity> page = dto.buildPage();
        LambdaQueryWrapper<ModelEntity> wrapper = Wrappers.lambdaQuery(ModelEntity.class)
                .eq(ModelEntity::getType, dto.getType())
                .like(!StringUtils.isEmpty(dto.getName()), ModelEntity::getName, dto.getName())
                .like(!StringUtils.isEmpty(dto.getCode()), ModelEntity::getCode, dto.getCode())
                .orderByDesc(ModelEntity::getId);
        this.page(page, wrapper);
        showModelName(page.getRecords());
        return page;
    }
    private void showModelName(List<ModelEntity> models) {
        if(CollectionUtils.isEmpty(models)) {
            return;
        }
        Map<Integer, ModelEntity> modelIdMap = getModelIdMap(
                models.stream().map(ModelEntity::getPid).distinct().collect(Collectors.toList())
        );
        List<String> users = Stream.concat(
                models.stream().map(ModelEntity::getCreateBy),
                models.stream().map(ModelEntity::getUpdateBy)
        ).distinct().collect(Collectors.toList());
        Map<String, String> userNameNickMap = sysUserService.getUserNameNickMap(users);
        models.forEach(model -> {
            ModelEntity pmodel = modelIdMap.get(model.getPid());
            if(pmodel != null) {
                model.setPname(pmodel.getName());
            }
            model.setCreateByName(userNameNickMap.get(model.getCreateBy()));
            model.setUpdateByName(userNameNickMap.get(model.getUpdateBy()));
        });
    }

    @Override
    public Map<Integer, ModelEntity> getModelIdMap(List<Integer> ids) {
        List<ModelEntity> models = CollectionUtils.isEmpty(ids)? Collections.emptyList() : listByIds(ids);
        return models.stream().collect(Collectors.toMap(ModelEntity::getId, Function.identity()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAddModel(List<ModelBatchInsertDTO> dtos) {
        if (CollectionUtils.isEmpty(dtos)) {
            return;
        }
        //基本验证
        for (ModelBatchInsertDTO dto : dtos) {
            if (StringUtils.isBlank(dto.getType())) {
                throw new ResponseException(RespCodeEnum.MODEL_TYPE_NOT_NULL);
            }
            if (!ModelEnum.LINE.getType().equals(dto.getType()) && !ModelEnum.DEVICE.getType().equals(dto.getType())) {
                throw new ResponseException(RespCodeEnum.MODEL_TYPE_NOT_EXIT);
            }
            if (StringUtils.isBlank(dto.getName())) {
                throw new ResponseException(RespCodeEnum.MODEL_NAME_NOT_NULL);
            }
            if (StringUtils.isBlank(dto.getCode())) {
                throw new ResponseException(RespCodeEnum.MODEL_CODE_NOT_NULL);
            }
        }
        //检查名称是否重复
        // 按类型分组
        Map<String, List<String>> typeNameMap = dtos.stream()
                .collect(Collectors.groupingBy(
                        ModelBatchInsertDTO::getType,
                        Collectors.mapping(ModelBatchInsertDTO::getName, Collectors.toList())
                ));

        // 检查每组内的名称是否重复
        for (Map.Entry<String, List<String>> entry : typeNameMap.entrySet()) {
            String type = entry.getKey();
            List<String> names = entry.getValue();

            // 检查本次批量新增中是否有重复名称
            Set<String> uniqueNames = new HashSet<>();
            for (String name : names) {
                if (!uniqueNames.add(name)) {
                    throw new ResponseException(RespCodeEnum.MODEL_NAME_DUPLICATE);
                }
            }

            // 检查数据库中是否已存在相同名称
            boolean exists = this.lambdaQuery().eq(ModelEntity::getType, type).in(ModelEntity::getName, names).exists();
            if (exists) {
                throw new ResponseException(
                        ModelEnum.LINE.getType().equals(type) ? RespCodeEnum.DFS_EXIST_LINE_MODEL_SAME_NAME : RespCodeEnum.DFS_EXIST_DEVICE_MODEL_SAME_NAME
                );
            }
        }
        // 修复：检查编码唯一性（全局唯一，不区分类型）
        List<String> allCodes = dtos.stream().map(ModelBatchInsertDTO::getCode).collect(Collectors.toList());

        // 检查本次批量新增中是否有重复编码
        Set<String> uniqueCodes = new HashSet<>();
        for (String code : allCodes) {
            if (!uniqueCodes.add(code)) {
                throw new ResponseException(RespCodeEnum.DFS_MODEL_CODE_DUPLICATE);
            }
        }

        // 检查数据库中是否已存在相同编码（全局检查，不区分类型）
        boolean codeExists = this.lambdaQuery().in(ModelEntity::getCode, allCodes).exists();
        if (codeExists) {
            throw new ResponseException(RespCodeEnum.DFS_MODEL_CODE_EXISTS);
        }

        // 3. 处理父级编码并转换为父级ID
        // 收集所有父级编码
        Set<String> parentCodes = new HashSet<>();
        for (ModelBatchInsertDTO dto : dtos) {
            if (StringUtils.isNotBlank(dto.getPCode())) {
                parentCodes.add(dto.getPCode());
            }
        }

        // 查询父级模型
        Map<String, ModelEntity> parentModelMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(parentCodes)) {
            parentModelMap = this.lambdaQuery()
                    .in(ModelEntity::getCode, parentCodes)
                    .list().stream()
                    .collect(Collectors.toMap(ModelEntity::getCode, Function.identity()));
        }

        // 4. 创建一个映射表，用于记录本次新增的模型编码和ID
        Map<String, Integer> currentBatchModels = new HashMap<>();

        // 5. 先处理没有父级的模型或父级已在数据库中的模型
        List<ModelBatchInsertDTO> noParentOrParentExistsModels = new ArrayList<>();
        List<ModelBatchInsertDTO> hasParentInBatchModels = new ArrayList<>();

        for (ModelBatchInsertDTO dto : dtos) {
            if (StringUtils.isBlank(dto.getPCode()) || parentModelMap.containsKey(dto.getPCode())) {
                noParentOrParentExistsModels.add(dto);
            } else {
                // 验证父级编码是否在本次批量中
                boolean parentInBatch = dtos.stream()
                        .anyMatch(p -> p.getCode().equals(dto.getPCode()));

                if (!parentInBatch) {
                    throw new ResponseException(RespCodeEnum.DFS_NOT_EXIST_PARENT_MODEL_CODE);
                }
                hasParentInBatchModels.add(dto);
            }
        }


        // 6. 转换为实体并设置必要字段
        List<ModelEntity> entities = new ArrayList<>();
        Date now = new Date();

        // 先处理没有父级或父级已在数据库中的模型
        for (ModelBatchInsertDTO dto : noParentOrParentExistsModels) {
            ModelEntity entity = new ModelEntity();
            entity.setType(dto.getType());
            entity.setName(dto.getName());

            // 设置父级ID
            if (StringUtils.isNotBlank(dto.getPCode())) {
                entity.setPid(parentModelMap.get(dto.getPCode()).getId());
            }

            entity.setCode(dto.getCode());
            entity.setCreateTime(now);
            entity.setUpdateTime(now);
            entities.add(entity);
        }
        // 7. 批量保存第一波实体
        if (!entities.isEmpty()) {
            setPid(entities);
            this.saveBatch(entities);

            // 记录本次新增的模型编码和ID
            for (ModelEntity entity : entities) {
                currentBatchModels.put(entity.getCode(), entity.getId());
            }
        }
        // 8. 处理有父级模型在当前批次中的模型
        List<ModelEntity> secondBatchEntities = new ArrayList<>();
        for (ModelBatchInsertDTO dto : hasParentInBatchModels) {
            ModelEntity entity = new ModelEntity();
            entity.setType(dto.getType());
            entity.setName(dto.getName());

            // 设置父级ID（从本次批量中查找）
            if (StringUtils.isNotBlank(dto.getPCode())) {
                Integer parentId = currentBatchModels.get(dto.getPCode());
                if (parentId == null) {
                    throw new ResponseException(RespCodeEnum.DFS_NOT_EXIST_PARENT_MODEL_CODE);
                }
                entity.setPid(parentId);
            }

            entity.setCode(dto.getCode());
            entity.setCreateTime(now);
            entity.setUpdateTime(now);

            secondBatchEntities.add(entity);
        }

        // 9. 批量保存第二波实体
        if (!secondBatchEntities.isEmpty()) {
            setPid(secondBatchEntities);
            this.saveBatch(secondBatchEntities);

            // 记录本次新增的模型编码和ID
            for (ModelEntity entity : secondBatchEntities) {
                currentBatchModels.put(entity.getCode(), entity.getId());
            }

            // 将第二波实体添加到总实体列表中
            entities.addAll(secondBatchEntities);
        }

        messagePushToKafkaService.pushNewMessage(entities, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.MODEL_ADD_MESSAGE);
    }
    public void setPid(List<ModelEntity> models) {
        for (ModelEntity model : models) {
            if(ModelEnum.LINE.getType().equals(model.getType())) {
                model.setPid(2);
            }
            if(ModelEnum.DEVICE.getType().equals(model.getType())) {
                model.setPid(1);
            }
        }
    }

    /**
     * 基本验证
     * @param updateDTOS
     */

    @Override
    public void batchUpdateModel(List<ModelBatchUpdateDTO> updateDTOS) {
        if (CollectionUtils.isEmpty(updateDTOS)) {
            return;
        }
        // 验证类型是否合法
        for (ModelBatchUpdateDTO dto : updateDTOS) {
            if (!"line".equals(dto.getType()) && !"device".equals(dto.getType())) {
                throw new ResponseException(RespCodeEnum.MODEL_TYPE_NOT_EXIT);
            }
        }
        List<String> updateCodes = updateDTOS.stream().map(ModelBatchUpdateDTO::getCode).distinct().collect(Collectors.toList());
        List<ModelEntity> existingEntities = this.lambdaQuery()
                .in(ModelEntity::getCode, updateCodes)
                .list();
        if (existingEntities.size() != updateCodes.size()) {
            throw new ResponseException(RespCodeEnum.DFS_NOT_EXIST_MODEL_CODE);
        }
        Map<String, ModelEntity> map = existingEntities.stream().collect(Collectors.toMap(ModelEntity::getCode, v -> v));
        // 批量更新
        List<ModelEntity> updateEntities = updateDTOS.stream().map(dto -> ModelEntity.builder()
                .id(map.get(dto.getCode()).getId())
                .name(dto.getName())
                .type(dto.getType())
                .updateTime(new Date())
                .build()).collect(Collectors.toList());
        // 执行批量更新
        this.updateBatchById(updateEntities);
    }

    @Override
    public void refresh() {
        modelEntities.clear();
        modelEntities.addAll(this.lambdaQuery().list());
        redisTemplate.opsForValue().set(RedisKeyPrefix.MODEL_LIST, null, 1, TimeUnit.HOURS);
        //按指标名分组
        modelIdMap.clear();
        modelIdMap.putAll(
                modelEntities.stream().collect(Collectors.groupingBy(ModelEntity::getId,
                Collectors.collectingAndThen(Collectors.toList(), value -> value.get(0))))
        );
    }

    @Override
    public void run(String... args) {
        refresh();
    }



}
