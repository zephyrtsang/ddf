package com.yelink.dfs.service.impl.model;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.defect.DefectRelatedTypeEnum;
import com.yelink.dfs.constant.defect.DefectSchemeStatusEnum;
import com.yelink.dfs.constant.maintain.MaintainSchemeStatusEnum;
import com.yelink.dfs.constant.model.FacilitiesCountTypeEnum;
import com.yelink.dfs.constant.model.FacilitiesStateEnum;
import com.yelink.dfs.constant.model.FacilitiesTypeEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.common.ModelTypeDTO;
import com.yelink.dfs.entity.defect.DefectSchemeEntity;
import com.yelink.dfs.entity.defect.DefectSchemeFacilitiesEntity;
import com.yelink.dfs.entity.defect.DefectSchemeProductBasicUnitRelationEntity;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.maintain.MaintainRecordFacilitiesEntity;
import com.yelink.dfs.entity.maintain.MaintainSchemeEntity;
import com.yelink.dfs.entity.maintain.MaintainSchemeFacilitiesEntity;
import com.yelink.dfs.entity.maintain.MaintainSchemeFaultFacilitiesEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.AreaEntity;
import com.yelink.dfs.entity.model.FacSensorEntity;
import com.yelink.dfs.entity.model.FacUserEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.model.dto.ExcelFacDTO;
import com.yelink.dfs.entity.model.dto.FacilitiesImportDTO;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.model.vo.FacCountVo;
import com.yelink.dfs.entity.order.FacInputRecordEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.pack.PackageOrderFacEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.user.MyAuthenticationUserDetail;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.entity.work.calendar.WorkCalendarDownEntity;
import com.yelink.dfs.entity.work.calendar.WorkCalendarEntity;
import com.yelink.dfs.mapper.manufacture.ProductionLineMapper;
import com.yelink.dfs.mapper.model.FacSensorMapper;
import com.yelink.dfs.mapper.model.FacUserMapper;
import com.yelink.dfs.mapper.model.FacilitiesMapper;
import com.yelink.dfs.mapper.model.GridMapper;
import com.yelink.dfs.mapper.order.RecordWorkOrderUnqualifiedMapper;
import com.yelink.dfs.mapper.sensor.SensorMapper;
import com.yelink.dfs.mapper.target.TargetModelMapper;
import com.yelink.dfs.open.v2.common.constant.BatchOperationErrorType;
import com.yelink.dfs.open.v2.common.util.BatchOperationResultBuilder;
import com.yelink.dfs.open.v2.model.dto.FacilitiesBatchInsertDTO;
import com.yelink.dfs.open.v2.model.dto.FacilitiesBatchUpdateDTO;
import com.yelink.dfs.open.v2.model.dto.FacilitiesDeleteDTO;
import com.yelink.dfs.open.v2.model.dto.FacilitiesDetailQueryDTO;
import com.yelink.dfs.open.v2.model.dto.FacilitiesInsertOrUpdateDTO;
import com.yelink.dfs.open.v2.model.dto.FacilitiesQueryDTO;
import com.yelink.dfs.open.v2.model.dto.FacilitiesQuerySqlDTO;
import com.yelink.dfs.open.v2.model.vo.FacilitiesBatchDeleteResultVO;
import com.yelink.dfs.open.v2.model.vo.FacilitiesBatchInsertResultVO;
import com.yelink.dfs.open.v2.model.vo.FacilitiesBatchUpdateResultVO;
import com.yelink.dfs.open.v2.model.vo.FacilitiesSyncResultVO;
import com.yelink.dfs.open.v2.model.vo.FacilitiesVO;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.defect.DefectSchemeFacilitiesService;
import com.yelink.dfs.service.defect.DefectSchemeProductBasicUnitRelationService;
import com.yelink.dfs.service.defect.DefectSchemeService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.maintain.MaintainRecordFacilitiesService;
import com.yelink.dfs.service.maintain.MaintainSchemeFacilitiesService;
import com.yelink.dfs.service.maintain.MaintainSchemeFaultFacilitiesService;
import com.yelink.dfs.service.maintain.MaintainSchemeService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.AreaService;
import com.yelink.dfs.service.model.FacCalEuiService;
import com.yelink.dfs.service.model.FacSensorService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.order.FacInputRecordService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.pack.PackageOrderFacService;
import com.yelink.dfs.service.sensor.SensorService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.service.work.calendar.WorkCalendarDownService;
import com.yelink.dfs.service.work.calendar.WorkCalendarService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.constant.NetworkStatusEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.WhetherEnum;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.exception.BatchOperationException;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.inner.service.KafkaWebSocketPublisher;
import com.yelink.notice.constant.TopicEnum;
import com.yelink.notice.entity.MessageContent;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.toCollection;

/**
 * Service
 *
 * @author zhengfu
 * @Date 2020-12-03 11:05
 */
@Slf4j
@Service
public class FacilitiesServiceImpl extends ServiceImpl<FacilitiesMapper, FacilitiesEntity> implements FacilitiesService {

    private static final String DOC = "*";
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private GridMapper gridMapper;
    @Resource
    @Lazy
    private GridService gridService;
    @Resource
    @Lazy
    private ProductionLineService lineService;
    @Autowired
    private ProductionLineMapper productionLineMapper;
    @Autowired
    private FacilitiesMapper facilitiesMapper;
    @Autowired
    private SensorMapper sensorMapper;
    @Resource
    @Lazy
    private SensorService sensorService;
    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private FacSensorMapper facSensorMapper;
    @Autowired
    private FacSensorService facSensorService;
    @Autowired
    private FacUserMapper facUserMapper;
    @Resource
    @Lazy
    private ModelService modelService;
    @Autowired
    private FastDfsClientService fastDfsClientService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private RecordWorkOrderUnqualifiedMapper recordWorkOrderUnqualifiedMapper;
    @Autowired
    private DefectSchemeFacilitiesService defectSchemeFacilitiesService;
    @Resource
    private DefectSchemeProductBasicUnitRelationService productBasicUnitRelationService;
    @Autowired
    private MaintainSchemeFacilitiesService maintainSchemeFacilitiesService;
    @Autowired
    private MaintainRecordFacilitiesService maintainRecordFacilitiesService;
    @Autowired
    private MaintainSchemeFaultFacilitiesService maintainSchemeFaultFacilitiesService;
    @Autowired
    private UploadService uploadService;
    @Autowired
    private FacInputRecordService facInputRecordService;
    @Autowired
    private KafkaWebSocketPublisher kafkaWebSocketPublisher;
    @Autowired
    private TargetModelMapper targetModelMapper;
    @Autowired
    private RecordWorkOrderUnqualifiedMapper unqualifiedMapper;
    @Autowired
    private MessagePushToKafkaService messagePushToKafkaService;
    @Autowired
    private ImportDataRecordService importDataRecordService;
    @Autowired
    private AreaService areaService;
    @Autowired
    private WorkPropertise workPropertise;
    @Resource
    private UserAuthenService userAuthenService;
    @Resource
    @Lazy
    private DefectSchemeService defectSchemeService;
    @Resource
    @Lazy
    private MaintainSchemeService maintainSchemeService;
    @Resource
    @Lazy
    private ProductionLineService productionLineService;
    @Resource
    @Lazy
    private PackageOrderFacService packageOrderFacService;
    @Resource
    private WorkCalendarService workCalendarService;
    @Resource
    private WorkCalendarDownService workCalendarDownService;

    @Override
    public Page<FacilitiesEntity> getList(Integer current, Integer size, String name, String type, String fcode, String lineId,
                                          String orderBy, String modelName, String fullModelName) {
        Page<FacilitiesEntity> page;
        //名称、设施类型模糊查询
        QueryWrapper<FacilitiesEntity> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<FacilitiesEntity> lambda = queryWrapper.lambda();
        WrapperUtil.eq(lambda, FacilitiesEntity::getTypeOneCode, FacilitiesTypeEnum.CUBICLE.getCode());
        WrapperUtil.like(lambda, FacilitiesEntity::getFname, name);
        if (StringUtils.isNotBlank(modelName) || StringUtils.isNotBlank(fullModelName)) {
            LambdaQueryWrapper<ModelEntity> modelQW = new LambdaQueryWrapper<>();
            modelQW.eq(ModelEntity::getType, ModelEnum.FACILITY.getType())
                    .like(StringUtils.isNotBlank(modelName), ModelEntity::getName, modelName)
                    .eq(StringUtils.isNotBlank(fullModelName), ModelEntity::getName, fullModelName);
            List<ModelEntity> modelEntities = modelService.list(modelQW);
            List<Integer> modelIds = modelEntities.stream().map(ModelEntity::getId).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(modelIds)) {
                lambda.in(FacilitiesEntity::getModelId, modelIds);
            } else {
                return new Page<>();
            }
        }

        appendOrderBy(orderBy, lambda);
        if (StringUtils.isNotBlank(type)) {
            WrapperUtil.eq(lambda, FacilitiesEntity::getTypeOneCode, FacilitiesTypeEnum.getByInterfaceType(type).getCode());
        } else {
            lambda.notIn(FacilitiesEntity::getTypeOneCode, FacilitiesTypeEnum.PRODUCTION_LINE.getCode());
        }
        WrapperUtil.like(lambda, FacilitiesEntity::getFcode, fcode);
        if (StringUtils.isNotBlank(lineId)) {
            List<String> lineIds = Arrays.stream(lineId.split(Constant.SEP)).toList();
            lambda.in(FacilitiesEntity::getProductionLineId, lineIds);
        }

        if (current == null || size == null) {
            // 查询全部工位
            List<FacilitiesEntity> list = facilitiesMapper.selectList(queryWrapper);
            page = new Page<>(1, list.size(), list.size());
            page.setRecords(list);
        } else {
            page = facilitiesMapper.selectPage(new Page<>(current, size), queryWrapper);
        }

        //查询出自带传感器eui 以及产线名称
        showName(page.getRecords());
        return page;
    }

    @Override
    public void showName(List<FacilitiesEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        // 产线
        List<Integer> lineIds = records.stream().map(FacilitiesEntity::getProductionLineId).collect(Collectors.toList());
        List<ProductionLineEntity> lines = CollectionUtils.isEmpty(lineIds) ? Collections.emptyList() : productionLineMapper.selectBatchIds(lineIds);
        Map<Integer, ProductionLineEntity> lineIdMap = lines.stream().collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, Function.identity()));
        // 模型
        List<Integer> modelIds = records.stream().map(FacilitiesEntity::getModelId).collect(Collectors.toList());
        List<ModelEntity> models = CollectionUtils.isEmpty(modelIds) ? Collections.emptyList() : modelService.listByIds(modelIds);
        Map<Integer, ModelEntity> modelIdMap = models.stream().collect(Collectors.toMap(ModelEntity::getId, Function.identity()));
        // 用户
        List<String> usernames = records.stream().map(FacilitiesEntity::getMagName).collect(Collectors.toList());
        List<SysUserEntity> users = sysUserService.getListByUserNames(usernames);
        Map<String, SysUserEntity> usernameMap = users.stream().collect(Collectors.toMap(SysUserEntity::getUsername, Function.identity()));
        // 员工
        List<Integer> fids = records.stream().map(FacilitiesEntity::getFid).collect(Collectors.toList());
        LambdaQueryWrapper<FacUserEntity> facUserWrapper = new LambdaQueryWrapper<>();
        facUserWrapper.in(FacUserEntity::getFid, fids);
        List<FacUserEntity> facUsers = facUserMapper.selectList(facUserWrapper);
        List<String> facUsernames = facUsers.stream().map(FacUserEntity::getUserName).distinct().collect(Collectors.toList());
        Map<String, String> facUserNameNickMap = sysUserService.getUserNameNickMap(facUsernames);
        //
        Map<Integer, List<FacUserEntity>> fidGroup = facUsers.stream().collect(Collectors.groupingBy(FacUserEntity::getFid));

        for (FacilitiesEntity entity : records) {
            SysUserEntity user = usernameMap.get(entity.getMagName());
            if (user != null) {
                entity.setMagName(user.getUsername());
                entity.setMagPhone(user.getMobile());
                entity.setMagNickname(user.getNickname());
            }
            ProductionLineEntity line = lineIdMap.get(entity.getProductionLineId());
            if (line != null) {
                entity.setProductLineCode(line.getProductionLineCode());
                entity.setLinename(line.getName());
            }
            ModelEntity model = modelIdMap.get(entity.getModelId());
            if (model != null) {
                entity.setModelName(model.getName());
            }
            // 员工
            List<FacUserEntity> innerFacUsers = fidGroup.get(entity.getFid());
            if (!CollectionUtils.isEmpty(innerFacUsers)) {
                for (FacUserEntity innerFacUser : innerFacUsers) {
                    innerFacUser.setNickName(facUserNameNickMap.get(innerFacUser.getUserName()));
                }
                entity.setFacUser(innerFacUsers);
                entity.setEmployeeName(
                        innerFacUsers.stream().map(FacUserEntity::getUserName).collect(Collectors.toList())
                );
                entity.setEmployeeNickname(
                        innerFacUsers.stream().map(FacUserEntity::getNickName).collect(Collectors.toList())
                );
            }
            entity.setNetworkStatusName(NetworkStatusEnum.getNameByCode(entity.getNetworkStatus()));
        }
    }

    @Override
    public List<FacilitiesEntity> getFacilitiesByUser(String username) {
        if (StringUtils.isBlank(username) || username.equals(Constant.NULL)) {
            username = Constant.ADMIN;
        }
        List<FacilitiesEntity> list = facUserMapper.getFacByUsername(username, FacilitiesTypeEnum.CUBICLE.getCode());
        //找到管理人账号为userName的FacilitiesEntity
        LambdaQueryWrapper<FacilitiesEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FacilitiesEntity::getTypeOneCode, FacilitiesTypeEnum.CUBICLE.getCode());
        wrapper.eq(FacilitiesEntity::getMagName, username);
        List<FacilitiesEntity> listTwo = this.list(wrapper);
        list.addAll(listTwo);
        Collection<FacilitiesEntity> values = list.stream().collect(Collectors.groupingBy(FacilitiesEntity::getFid, Collectors.collectingAndThen(Collectors.toList(), o -> o.get(0)))).values();
        List<FacilitiesEntity> result = new ArrayList<>(values);
        //排序
        result.sort(Comparator.comparing(FacilitiesEntity::getCreateTime));
        return result;
    }

    @Override
    public List<FacilitiesEntity> getAllFac() {
        LambdaQueryWrapper<FacilitiesEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FacilitiesEntity::getTypeOneCode, FacilitiesTypeEnum.CUBICLE.getCode());
        return this.list(wrapper);
    }

    @Override
    public List<FacilitiesEntity> getFacListByFacIds(String facIds) {
        LambdaQueryWrapper<FacilitiesEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(FacilitiesEntity::getFid, Arrays.stream(facIds.split(Constant.SEP)).collect(Collectors.toList()));
        wrapper.isNotNull(FacilitiesEntity::getProductionLineId);
        return this.list(wrapper);
    }

    /**
     * 排序条件单独拆分方法，后续提供根据多个字段的排序
     *
     * @param orderBy
     * @param lambda
     */
    private void appendOrderBy(String orderBy, LambdaQueryWrapper<FacilitiesEntity> lambda) {
        if (StringUtils.isBlank(orderBy)) {
            //默认按名称排序
            modelService.sortByName(lambda, ColumnUtil.getField(FacilitiesEntity::getFname));
            return;
        }
        if (orderBy.equals(ColumnUtil.getField(FacilitiesEntity::getSeq))) {
            lambda.orderByAsc(FacilitiesEntity::getSeq).orderByAsc(FacilitiesEntity::getFid);
        }
    }

    private Map<String, SysUserEntity> getUserInfo(List<String> usernameList) {
        if (CollectionUtils.isEmpty(usernameList)) {
            return new HashMap<>(1);
        }
        String[] usernames = usernameList.toArray(new String[0]);
        List<SysUserEntity> sysUserEntities = sysUserService.selectByUsernames(usernames);
        return sysUserEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, entity -> entity));
    }

    private String getEui(Integer fid) {
        QueryWrapper<SensorEntity> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<SensorEntity> lambda = queryWrapper.lambda();
        lambda.select(SensorEntity::getEui);
        lambda.eq(SensorEntity::getFid, fid);
        SensorEntity sensorEntity = sensorMapper.selectOne(queryWrapper);
        return sensorEntity == null ? null : sensorEntity.getEui();
    }

    @Override
    public FacilitiesEntity detail(Integer fid) {
        FacilitiesEntity entity = this.getById(fid);
        entity.setNetworkStatusName(NetworkStatusEnum.getNameByCode(entity.getNetworkStatus()));
        List<String> facUserStr = getUserNames(fid);
        entity.setEmployeeName(facUserStr);
        //获取绑定员工中文名
        Map<String, SysUserEntity> userInfo = getUserInfo(facUserStr);
        Collection<SysUserEntity> values = userInfo.values();
        List<String> employeeNicknames = values.stream().map(SysUserEntity::getNickname).collect(Collectors.toList());
        entity.setEmployeeNickname(employeeNicknames);

        List<SensorEntity> list = sensorMapper.getSensorListByFid(fid);
        entity.setSensorEntities(list);
        //查询负责人信息
        SysUserEntity sysUserEntity = sysUserService.lambdaQuery().eq(SysUserEntity::getUsername, entity.getMagName()).one();
        if (sysUserEntity != null) {
            entity.setMagName(sysUserEntity.getUsername());
            entity.setMagPhone(sysUserEntity.getMobile());
            entity.setMagNickname(sysUserEntity.getNickname());
        }
        DefectSchemeFacilitiesEntity defectScheme = defectSchemeFacilitiesService.getSchemeByFid(fid);
        if (defectScheme != null) {
            entity.setDefectSchemeId(defectScheme.getSchemeId());
        }
        MaintainSchemeFacilitiesEntity maintainScheme = maintainSchemeFacilitiesService.getSchemeByFid(fid);
        entity.setIsMaintain(maintainScheme != null);
        if (maintainScheme != null) {
            entity.setMaintainSchemeId(maintainScheme.getSchemeId());
        }
        Integer lineId = entity.getProductionLineId();
        if (lineId != null) {
            ProductionLineEntity lineEntity = lineService.getById(lineId);
            String lineName = lineEntity.getName();
            entity.setProductLineCode(lineEntity.getProductionLineCode());
            entity.setLinename(lineName);
        }
        AreaEntity areaEntity = areaService.getById(entity.getAid());
        String aname = areaEntity == null ? null : areaEntity.getAname();

        GridEntity gridEntity = gridService.getById(entity.getGid());
        String gname = gridEntity == null ? null : gridEntity.getGname();

        entity.setAname(aname);
        entity.setGname(gname);
        entity.setModelName(modelService.getModelNameById(entity.getModelId()));
        return entity;
    }


    /**
     * 新版工位看板，直接查询
     */
    /*public CubicleBoardEntity cubicleBoardFromDB(Integer fid) {
        FacilitiesEntity entity = this.getById(fid);
        SysUserEntity user = getEmployee(fid);

        //新版通过查询产线日记录表获取性能利用率
        QueryWrapper<RecordFacilityDayUnionEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(RecordFacilityDayUnionEntity::getTime, DateUtil.getDayBegin(new Date()))
                .eq(RecordFacilityDayUnionEntity::getFid, fid);
        RecordFacilityDayUnionEntity recordFacilityDayUnionEntity = recordFacilityDayUnionMapper.selectOne(qw);
        Long duration = null;
        Long stop = null;
        Long pause = null;
        Double performance = null;
        Double count = 0.0;
        Double qualificationRate = null;
        Double timeEfficiency = null;
        Double oee = null;
        if (recordFacilityDayUnionEntity != null) {
            duration = recordFacilityDayUnionEntity.getRunningDuration() * 60 * 1000L;
            stop = recordFacilityDayUnionEntity.getStopDuration() * 60 * 1000L;
            pause = recordFacilityDayUnionEntity.getPauseDuration() * 60 * 1000L;
            count = recordFacilityDayUnionEntity.getCount();

            performance = MathUtil.round(recordFacilityDayUnionEntity.getPerformance() * 100, 2);
            //合格率
            Integer unqualified = recordFacilityDayUnionEntity.getUnqualified();
            qualificationRate = count == 0 ? 0 : (count - unqualified) / (double) count;
            qualificationRate = MathUtil.round(qualificationRate * 100, 2);

            //时间利用率
            timeEfficiency = MathUtil.round(recordFacilityDayUnionEntity.getTimeEfficiency() * 100, 2);
            //oee
            oee = MathUtil.round(recordFacilityDayUnionEntity.getOee() * 100, 2);
        }

        return CubicleBoardEntity.builder()
                .fid(fid)
                .name(entity.getFname())
                .state(FacilitiesStateEnum.getNameByCode(entity.getState()))
                .operator(user == null ? null : user.getNickname())
                .jobNumber(user == null ? null : user.getJobNumber())
                .duration(duration == null ? null : DateUtil.getDurationDesc(duration))
                .pause(pause == null ? null : DateUtil.getDurationDesc(pause))
                .stop(stop == null ? null : DateUtil.getDurationDesc(stop))
                .processingTime(duration == null ? null : DateUtil.getDurationDesc(duration))
                .averageProcessingTime(count == 0 ? null : DateUtil.getDurationDesc(duration / count.longValue()))
                .count(count)
                .timeEfficiency(timeEfficiency == null ? null : timeEfficiency.toString() + "%")
                .performanceEfficiency(performance == null ? null : performance.toString() + "%")
                .qualificationRate(qualificationRate == null ? null : qualificationRate.toString() + "%")
                .oee(oee == null ? null : oee.toString() + "%")
                .build();
    }*/
    @Override
    public void bind(Integer fid, String euis) {
        List<FacSensorEntity> list = JSON.parseArray(euis, FacSensorEntity.class);
        facSensorService.bind(fid, list);
        FacCalEuiService facCalEuiService = SpringUtil.getBean(FacCalEuiService.class);
        facCalEuiService.isKeyFac(facilitiesMapper.selectById(fid));
    }

    @Override
    public List<FacSensorEntity> bindDetail(Integer fid) {
        QueryWrapper<FacSensorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FacSensorEntity::getFid, fid);
        return facSensorMapper.selectList(queryWrapper);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public FacilitiesEntity deleteFac(Integer fid) {
        FacilitiesEntity entity = getById(fid);
        facilitiesMapper.deleteById(fid);
        // 包装工单
        boolean existsPackageOrder = packageOrderFacService.lambdaQuery().eq(PackageOrderFacEntity::getFid, fid).exists();
        if (existsPackageOrder) {
            throw new RuntimeException("该工位已存在包装工单，无法删除");
        }
        // 解除设备绑定
        deviceService.lambdaUpdate().eq(DeviceEntity::getFid, fid)
                .set(DeviceEntity::getFid, null)
                .set(DeviceEntity::getProductionLineId, null)
                .update();
        // 质检/维修方案
        defectSchemeFacilitiesService.lambdaUpdate().eq(DefectSchemeFacilitiesEntity::getFid, fid).remove();
        maintainSchemeFacilitiesService.lambdaUpdate().eq(MaintainSchemeFacilitiesEntity::getFid, fid).remove();
        maintainSchemeFaultFacilitiesService.lambdaUpdate().eq(MaintainSchemeFaultFacilitiesEntity::getFaultFid, fid).remove();
        // 工位人员
        facUserMapper.delete(Wrappers.lambdaQuery(FacUserEntity.class).eq(FacUserEntity::getFid, fid));
        // 工作日历
        workCalendarService.lambdaUpdate().eq(WorkCalendarEntity::getInstanceId, fid).eq(WorkCalendarEntity::getModelType, ModelEnum.FACILITY.getType()).remove();
        workCalendarDownService.lambdaUpdate().eq(WorkCalendarDownEntity::getInstanceId, fid).eq(WorkCalendarDownEntity::getModelType, ModelEnum.FACILITY.getType()).remove();
        //删除传感器的关联关系
        QueryWrapper<FacSensorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FacSensorEntity::getFid, fid);
        facSensorMapper.delete(queryWrapper);
        //删除维修记录与工位关联表
        LambdaQueryWrapper<MaintainRecordFacilitiesEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaintainRecordFacilitiesEntity::getFid, fid);
        maintainRecordFacilitiesService.remove(wrapper);
        //删除工位的关键设备关系
        FacCalEuiService facCalEuiService = SpringUtil.getBean(FacCalEuiService.class);
        facCalEuiService.deleteByFid(fid);
        redisTemplate.delete(redisTemplate.keys(com.yelink.dfs.constant.RedisKeyPrefix.INSTANCE_TREE + "*"));
        // 推送消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.FACILITIES_DELETE_MESSAGE);
        redisTemplate.delete(RedisKeyPrefix.SCANNER_FACILITIES + fid);
        redisTemplate.delete(RedisKeyPrefix.SCANNER_FACILITIES + entity.getFcode());
        return entity;
    }


    private SysUserEntity getEmployee(Integer fid) {
        QueryWrapper<FacUserEntity> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<FacUserEntity> lambda = queryWrapper.lambda();
        lambda.eq(FacUserEntity::getFid, fid);
        lambda.orderByDesc(FacUserEntity::getCreateDate);
        lambda.orderByDesc(FacUserEntity::getId);
        lambda.last("limit 1");
        FacUserEntity facUserEntity = facUserMapper.selectOne(queryWrapper);
        return facUserEntity == null ? null : sysUserService.lambdaQuery().eq(SysUserEntity::getUsername, facUserEntity.getUserName()).one();
    }


    @Override
    @Transactional(rollbackFor = {Exception.class})
    public void addFacilities(FacilitiesEntity facilitiesEntity, String type) {
        facilitiesEntity.setTypeOneCode(FacilitiesTypeEnum.CUBICLE.getCode());
        facilitiesEntity.setTypeOneName(FacilitiesTypeEnum.CUBICLE.getName());
        Integer typeOneCode = facilitiesEntity.getTypeOneCode();
        //检验是否重名
        if (getCountByFname(facilitiesEntity.getFname()) > 0) {
            throw new ResponseException(RespCodeEnum.FACI_NAME_REPEAT);
        }
        if (typeOneCode == FacilitiesTypeEnum.CUBICLE.getCode()) {
            addCubicle(facilitiesEntity);
        }
        //质检与维修
        setDefectAndMaintain(facilitiesEntity);
    }

    private long getCountByFname(String fname) {
        QueryWrapper<FacilitiesEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FacilitiesEntity::getFname, fname);
        return count(queryWrapper);
    }


    private void addCubicle(FacilitiesEntity facilitiesEntity) {
        //工位需要选择生产线
        if (facilitiesEntity.getProductionLineId() == null) {
            throw new ResponseException(RespCodeEnum.CUBICLE_WITHOUT_PRODUCTION_LINE);
        }
        //通过产线id获取车间id
        ModelEntity facModel = modelService.getById(facilitiesEntity.getModelId());
        if (Objects.isNull(facModel)) {
            throw new ResponseException(RespCodeEnum.DFS_FACILITIES_MODEL_NOT_EXIST);
        }
        ProductionLineEntity productionLineEntity = productionLineMapper.selectById(facilitiesEntity.getProductionLineId());
        facilitiesEntity.setGid(productionLineEntity.getGid());
        setModelParam(facilitiesEntity);
        facilitiesEntity.setState(FacilitiesStateEnum.STOP.getCode());
        facilitiesEntity.setSeq(facModel.getSeq());
        facilitiesEntity.setCreateTime(new Date());
        facilitiesEntity.setUpdateTime(facilitiesEntity.getCreateTime());
        String fname = facilitiesEntity.getFname();
        StringBuilder fcodeSb = new StringBuilder();
        //有几个并发则创建几个工位
        //变更说明：原有逻辑删除工位可能导致导致的重复编码，改为随机UUID，工位编码的生成不影响业务逻辑，唯一即可
        facilitiesEntity.setCount(Objects.isNull(facilitiesEntity.getCount()) ? 1 : facilitiesEntity.getCount());
        for (int i = 0; i < facilitiesEntity.getCount(); i++) {
            facilitiesEntity.setFcode(UUID.randomUUID().toString().replace("-", ""));
            Integer suffixCount = i + 1;
            String suffix = facilitiesEntity.getCount() == 1 ? "" : String.valueOf(suffixCount);
            facilitiesEntity.setFname(fname + suffix);
            try {
                facilitiesEntity.setFid(null);
                facilitiesMapper.insert(facilitiesEntity);
                // 绑定员工
                if (!CollectionUtils.isEmpty(facilitiesEntity.getEmployeeName())) {
                    facilitiesEntity.getEmployeeName().forEach(name -> {
                        FacUserEntity entity = FacUserEntity.builder()
                                .userName(name)
                                .fid(facilitiesEntity.getFid())
                                .createDate(new Date())
                                .build();
                        facUserMapper.insert(entity);
                    });
                }
                fcodeSb.append(facilitiesEntity.getFcode()).append(",");
            } catch (DuplicateKeyException e) {
                throw new ResponseException(RespCodeEnum.NAME_EXIST);
            }
        }
        String fcodes = fcodeSb.deleteCharAt(fcodeSb.length() - 1).toString();
        //设置创建的工位id集合，controller返回该实体类记录日志
        facilitiesEntity.setFcodes(fcodes);

        //标记上传文件
        uploadService.markUploadFile(facilitiesEntity.getImg(), facilitiesEntity);

        redisTemplate.delete(redisTemplate.keys(com.yelink.dfs.constant.RedisKeyPrefix.INSTANCE_TREE + "*"));
        redisTemplate.opsForValue().set(RedisKeyPrefix.FACILITIES_ENTITY + facilitiesEntity.getFid(), JacksonUtil.toJSONString(this.getById(facilitiesEntity.getFid())));

        // 推送消息
        messagePushToKafkaService.pushNewMessage(facilitiesEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.FACILITIES_ADD_MESSAGE);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFacilities(FacilitiesEntity facilitiesEntity) {
        Integer fid = facilitiesEntity.getFid();
        if (fid == null) {
            throw new ResponseException(RespCodeEnum.FID_IS_NULL);
        }
        Integer typeOneCode = facilitiesEntity.getTypeOneCode();
        if (typeOneCode == null) {
            throw new ResponseException(RespCodeEnum.TYPE_ONE_CODE_IS_NULL);
        }
        if (typeOneCode == FacilitiesTypeEnum.CUBICLE.getCode()) {
            updateFacility(facilitiesEntity);
        }
        //质检与维修
        setDefectAndMaintain(facilitiesEntity);
        redisTemplate.delete(RedisKeyPrefix.SCANNER_FACILITIES + fid);
        redisTemplate.delete(RedisKeyPrefix.SCANNER_FACILITIES + facilitiesEntity.getFcode());
        redisTemplate.opsForValue().set(RedisKeyPrefix.FACILITIES_ENTITY + fid, JacksonUtil.toJSONString(this.getById(facilitiesEntity.getFid())));
    }

    private void setDefectAndMaintain(FacilitiesEntity entity) {
        Integer fid = entity.getFid();
        if (entity.getDefectSchemeId() != null) {
            DefectSchemeFacilitiesEntity build = DefectSchemeFacilitiesEntity.builder()
                    .fid(fid).schemeId(entity.getDefectSchemeId()).build();
            LambdaUpdateWrapper<DefectSchemeFacilitiesEntity> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(DefectSchemeFacilitiesEntity::getFid, fid);
            DefectSchemeFacilitiesEntity one = defectSchemeFacilitiesService.getOne(wrapper);
            if (one == null) {
                defectSchemeFacilitiesService.save(build);
            } else {
                build.setId(one.getId());
                defectSchemeFacilitiesService.updateById(build);
            }
            // 更新质检方案关联生产基本单元的关联表
            productBasicUnitRelationService.lambdaUpdate().eq(DefectSchemeProductBasicUnitRelationEntity::getSchemeId, entity.getDefectSchemeId()).remove();
            DefectSchemeProductBasicUnitRelationEntity basicUnitRelation = DefectSchemeProductBasicUnitRelationEntity.builder()
                            .schemeId(entity.getDefectSchemeId())
                            .type(DefectRelatedTypeEnum.STATION.getCode())
                            .productBasicUnitId(entity.getFid())
                            .productBasicUnitCode(entity.getFcode())
                            .productBasicUnitName(entity.getFname())
                            .build();
            productBasicUnitRelationService.save(basicUnitRelation);
        }
        if (entity.getDefectSchemeId() == null) {
            LambdaQueryWrapper<DefectSchemeFacilitiesEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(DefectSchemeFacilitiesEntity::getFid, fid);
            defectSchemeFacilitiesService.remove(wrapper);
            productBasicUnitRelationService.lambdaUpdate().eq(DefectSchemeProductBasicUnitRelationEntity::getSchemeId, entity.getDefectSchemeId()).remove();
        }
        Boolean isMaintain = entity.getIsMaintain();
        if (isMaintain != null && isMaintain) {
            MaintainSchemeFacilitiesEntity build = MaintainSchemeFacilitiesEntity.builder()
                    .fid(fid).schemeId(entity.getMaintainSchemeId()).build();
            LambdaUpdateWrapper<MaintainSchemeFacilitiesEntity> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(MaintainSchemeFacilitiesEntity::getFid, fid);
            MaintainSchemeFacilitiesEntity one = maintainSchemeFacilitiesService.getOne(wrapper);
            if (one == null) {
                maintainSchemeFacilitiesService.save(build);
            } else {
                build.setId(one.getId());
                maintainSchemeFacilitiesService.updateById(build);
            }
        }
        if (isMaintain != null && !isMaintain) {
            LambdaQueryWrapper<MaintainSchemeFacilitiesEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MaintainSchemeFacilitiesEntity::getFid, fid);
            maintainSchemeFacilitiesService.remove(wrapper);
        }
    }

    private void updateFacility(FacilitiesEntity facilitiesEntity) {
        FacilitiesEntity old = getById(facilitiesEntity.getFid());

        //工位需要选择生产线
        if (facilitiesEntity.getProductionLineId() == null) {
            throw new ResponseException(RespCodeEnum.CUBICLE_WITHOUT_PRODUCTION_LINE);
        }
        //通过产线id获取车间id
        ProductionLineEntity productionLineEntity = productionLineMapper.selectById(facilitiesEntity.getProductionLineId());
        facilitiesEntity.setGid(productionLineEntity.getGid());
        setModelParam(facilitiesEntity);
        facilitiesEntity.setUpdateTime(new Date());
        // 更新绑定的员工信息
        // 先删除绑定员工信息
        LambdaQueryWrapper<FacUserEntity> facUserWrapper = new LambdaQueryWrapper<>();
        facUserWrapper.eq(FacUserEntity::getFid, facilitiesEntity.getFid());
        facUserMapper.delete(facUserWrapper);
        // 插入新绑定的员工信息
        if (!CollectionUtils.isEmpty(facilitiesEntity.getEmployeeName())) {
            facilitiesEntity.getEmployeeName().forEach(name -> {
                FacUserEntity entity = FacUserEntity.builder()
                        .userName(name)
                        .fid(facilitiesEntity.getFid())
                        .createDate(new Date())
                        .build();
                facUserMapper.insert(entity);
            });
        }
        if (!updateById(facilitiesEntity)) {
            throw new ResponseException(RespCodeEnum.OPERATION_FAILED);
        }
        //标记上传文件
        uploadService.markUploadFile(old.getImg(), facilitiesEntity.getImg(), facilitiesEntity);
        FacCalEuiService facCalEuiService = SpringUtil.getBean(FacCalEuiService.class);
        facCalEuiService.refreshByLine(facilitiesEntity.getProductionLineId());

        redisTemplate.delete(redisTemplate.keys(com.yelink.dfs.constant.RedisKeyPrefix.INSTANCE_TREE + "*"));
        // 推送消息
        messagePushToKafkaService.pushNewMessage(facilitiesEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.FACILITIES_UPDATE_MESSAGE);

        //将是否同时支持多个工单字段存入缓存
        String key = RedisKeyPrefix.getIsCalConcurrently(facilitiesEntity.getFid());
        redisTemplate.opsForValue().set(key, facilitiesEntity.getIsCalConcurrently());
    }

    /**
     * 删除关联关系表
     *
     * @param fid
     * @param eui
     */
    private void deleteFacSensorByEuiAndFid(Integer fid, String eui) {
        QueryWrapper<FacSensorEntity> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<FacSensorEntity> lambda = queryWrapper.lambda();
        lambda.eq(FacSensorEntity::getFid, fid).eq(FacSensorEntity::getEui, eui);
        facSensorMapper.delete(queryWrapper);
    }

    /**
     * 设置所属域（公司、工厂、车间）信息
     *
     * @param entity
     */
    private void setModelParam(FacilitiesEntity entity) {
        if (entity.getGid() == null) {
            return;
        }
        GridEntity gridEntity = gridMapper.selectById(entity.getGid());
        entity.setCid(gridEntity.getCid());
        entity.setAid(gridEntity.getAid());
        entity.setGid(gridEntity.getGid());
    }


    @Override
    public Page<SensorEntity> sensorlistByPage(int fid, int pageSize, int currentPage) {
        return sensorMapper.getSensorPageByFid(new Page(currentPage, pageSize), fid);
    }

    @Override
    public List<FacilitiesEntity> getByLineId(Integer lineId) {
        LambdaQueryWrapper<FacilitiesEntity> lambda = new LambdaQueryWrapper<>();
        lambda.eq(FacilitiesEntity::getProductionLineId, lineId).eq(FacilitiesEntity::getTypeOneCode, FacilitiesTypeEnum.CUBICLE.getCode()).orderByAsc(FacilitiesEntity::getSeq);
        return setDeviceList(lambda);
    }

    /**
     * 查询所有工位信息
     *
     * @return
     */
    @Override
    public List<FacilitiesEntity> getAll() {
        LambdaQueryWrapper<FacilitiesEntity> lambda = new LambdaQueryWrapper<>();
        lambda.eq(FacilitiesEntity::getTypeOneCode, FacilitiesTypeEnum.CUBICLE.getCode()).orderByAsc(FacilitiesEntity::getSeq);
        return setDeviceList(lambda);
    }

    private List<FacilitiesEntity> setDeviceList(LambdaQueryWrapper<FacilitiesEntity> lambda) {
        List<FacilitiesEntity> facilitiesEntities = this.list(lambda);
        List<Integer> fids = facilitiesEntities.stream().map(FacilitiesEntity::getFid).collect(Collectors.toList());
        List<DeviceEntity> deviceList = deviceService.getDevicesByFids(fids);
        Map<Integer, List<DeviceEntity>> deviceMap = deviceList.stream().collect(Collectors.groupingBy(DeviceEntity::getFid));
        for (FacilitiesEntity entity : facilitiesEntities) {
            Integer fid = entity.getFid();
            if (deviceMap.containsKey(fid)) {
                entity.setDeviceList(deviceMap.get(fid));
            }
        }
        return facilitiesEntities;
    }

    @Override
    public String getNameById(Integer fid) {
        FacilitiesEntity entity = this.getById(fid);
        return entity.getFname();
    }

    @Override
    public void exportExcel(HttpServletResponse response) {
        List<RecordWorkOrderUnqualifiedEntity> unqualifiedEntities = recordWorkOrderUnqualifiedMapper.selectList(null);
        String[] title = {"ID", "产品ID", "工单号", "不良类型", "工位", "时间"};
        List<String> titles = Arrays.stream(title).collect(Collectors.toList());
        List<List<String>> strings = new ArrayList<>();
        strings.add(titles);
        for (RecordWorkOrderUnqualifiedEntity workOrderUnqualifiedEntity : unqualifiedEntities) {
            // 获取工位ID
            FacilitiesEntity facilitiesEntity = this.getById(workOrderUnqualifiedEntity.getFid());

            ArrayList<String> list = new ArrayList<>();
            list.add(workOrderUnqualifiedEntity.getId() + "");
            list.add(workOrderUnqualifiedEntity.getSequenceId());
            list.add(workOrderUnqualifiedEntity.getWorkOrderNumber());
            list.add(workOrderUnqualifiedEntity.getAbnormalName());
            list.add(facilitiesEntity.getFname());
            list.add(DateUtil.format(workOrderUnqualifiedEntity.getCreateDate(), DateUtil.DATETIME_FORMAT));
            strings.add(list);
        }
        try {
            ExcelUtil.exportWithContent(strings, response);
        } catch (IOException e) {
            log.error("导出excel异常", e);
        }

    }

    /*@Override
    public List<ProductionLineEntity> getFacilities(String type, String id) {
        QueryWrapper<FacilitiesEntity> qw = new QueryWrapper<>();
        LambdaQueryWrapper<FacilitiesEntity> lambda = qw.lambda();
        lambda.eq(FacilitiesEntity::getTypeOneCode, FacilitiesTypeEnum.CUBICLE.getCode());
        if (ModelEnum.CENTER.getType().equals(type)) {
            lambda.eq(FacilitiesEntity::getGid, id);
        }
        if (ModelEnum.LINE.getType().equals(type)) {
            lambda.eq(FacilitiesEntity::getProductionLineId, id);
        }
        lambda.orderByAsc(Arrays.asList(FacilitiesEntity::getGid, FacilitiesEntity::getProductionLineId, FacilitiesEntity::getSeq));
        List<FacilitiesEntity> list = facilitiesMapper.selectList(qw);

        //获取今日的记录
        Date today = DateUtil.getDayBegin(new Date());
        QueryWrapper<RecordFacilityDayUnionEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(RecordFacilityDayUnionEntity::getTime, today);
        List<RecordFacilityDayUnionEntity> dayUnionList = recordFacilityDayUnionMapper.selectList(wrapper);

        //按工位分组取出工位运行时间、暂停时间
        Map<Integer, List<RecordFacilityDayUnionEntity>> collect = dayUnionList.stream().collect(Collectors.groupingBy(RecordFacilityDayUnionEntity::getFid));

        if (CollectionUtils.isEmpty(list)) {
            throw new ResponseException(RespCodeEnum.FAC_NOT_FOUND);
        }
        Set<Integer> aids = new HashSet<>();
        Set<Integer> gids = new HashSet<>();
        Set<Integer> lineIds = new HashSet<>();
        for (FacilitiesEntity entity : list) {
            aids.add(entity.getAid());
            gids.add(entity.getGid());
            lineIds.add(entity.getProductionLineId());
            List<RecordFacilityDayUnionEntity> unionList = collect.get(entity.getFid());
            if (CollectionUtils.isEmpty(unionList)) {
                continue;
            }
            entity.setRunningDuration(unionList.get(0).getRunningDuration() * 60 * 1000L);
            entity.setPauseDuration(unionList.get(0).getPauseDuration() * 60 * 1000L);
        }
        //查出对应的产线名称、车间名称、厂区名称
        QueryWrapper<AreaEntity> areaWrapper = new QueryWrapper<>();
        areaWrapper.lambda().in(AreaEntity::getAid, aids);
        List<AreaEntity> aidList = areaMapper.selectList(areaWrapper);
        Map<Integer, List<AreaEntity>> areaMap = aidList.stream().collect(Collectors.groupingBy(AreaEntity::getAid));

        QueryWrapper<GridEntity> gridWrapper = new QueryWrapper<>();
        gridWrapper.lambda().in(GridEntity::getGid, gids);
        List<GridEntity> gridList = gridMapper.selectList(gridWrapper);
        Map<Integer, List<GridEntity>> gridsMap = gridList.stream().collect(Collectors.groupingBy(GridEntity::getGid));

        QueryWrapper<ProductionLineEntity> lineWrapper = new QueryWrapper<>();
        lineWrapper.lambda().in(ProductionLineEntity::getProductionLineId, lineIds);
        List<ProductionLineEntity> lineList = productionLineMapper.selectList(lineWrapper);
        Map<Integer, List<ProductionLineEntity>> linesMap = lineList.stream().collect(Collectors.groupingBy(ProductionLineEntity::getProductionLineId));

        for (FacilitiesEntity entity : list) {
            ProductionLineEntity lineEntity = linesMap.get(entity.getProductionLineId()).get(0);
            entity.setAname(areaMap.get(entity.getAid()).get(0).getAname());
            entity.setGname(gridsMap.get(entity.getGid()).get(0).getGname());
            entity.setLinename(lineEntity.getName());
            lineEntity.getFacilities().add(entity);
        }

        return lineList;
    }*/


    @Override
    public void outputSource(String fids, Integer lineId) {
        //选中工位
        String[] split = fids.split(Constant.SEP);
        List<Integer> fidArray = new ArrayList<>();
        for (String fidStr : split) {
            if (StringUtils.isNotBlank(fidStr)) {
                fidArray.add(Integer.parseInt(fidStr));
            }
        }
        QueryWrapper<FacilitiesEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FacilitiesEntity::getProductionLineId, lineId);
        List<FacilitiesEntity> facilitiesEntities = list(queryWrapper);
        List<Integer> allFid = facilitiesEntities.stream().map(FacilitiesEntity::getFid).collect(Collectors.toList());
        //剩余工位
        allFid.removeAll(fidArray);

        if (!CollectionUtils.isEmpty(fidArray)) {
            UpdateWrapper<FacilitiesEntity> updateWrapper = new UpdateWrapper<>();
            updateWrapper.lambda()
                    .in(FacilitiesEntity::getFid, fidArray)
                    .set(FacilitiesEntity::getIsCheck, FacilitiesCountTypeEnum.COLLECTOR_MULTIPLIED_ONE.getCode());
            this.update(updateWrapper);
        }

        UpdateWrapper<FacilitiesEntity> wrapper = new UpdateWrapper<>();
        wrapper.lambda()
                .in(FacilitiesEntity::getFid, allFid)
                .set(FacilitiesEntity::getIsCheck, FacilitiesCountTypeEnum.NONE.getCode());
        this.update(wrapper);
    }

    @Override
    public List<String> getFacDirector(Integer fid) {
        LambdaQueryWrapper<FacUserEntity> facUserWrapper = new LambdaQueryWrapper<>();
        facUserWrapper.eq(FacUserEntity::getFid, fid);
        List<FacUserEntity> facUserEntities = facUserMapper.selectList(facUserWrapper);
        String[] userNames = facUserEntities.stream().map(FacUserEntity::getUserName).toArray(String[]::new);
        List<SysUserEntity> list = sysUserService.selectByUsernames(userNames);
        return list.stream().map(SysUserEntity::getNickname).collect(Collectors.toList());
    }

    @Override
    public FacCountVo getFacCountByWorkOrder(String workOrderNum, Integer fid) {
        // 获取工单计划总数
        WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(workOrderNum);

        // 获取工位投入数、损耗数
        LambdaQueryWrapper<FacInputRecordEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(FacInputRecordEntity::getWorkOrder, workOrderNum)
                .eq(FacInputRecordEntity::getFid, fid);
        FacInputRecordEntity facInputRecordEntity = facInputRecordService.getOne(qw);

        double inputQuantity = facInputRecordEntity == null ? 0.0 : facInputRecordEntity.getInputCount();
        double lossQuantity = facInputRecordEntity == null ? 0.0 : facInputRecordEntity.getLossCount();
        // 质检数直接在质检上报记录表查询
        double defectQuantity = Double.valueOf(unqualifiedMapper.getUnqualified(workOrderNum, fid));
        // 待投数 = 工单计划总数（此数量后续需要改变，和工序挂钩，不是单纯一比一的关系） + 损耗数 + 质检不合格数 - 投入数
        double readyInputQuantity = workOrderEntity.getPlanQuantity() + lossQuantity + defectQuantity - inputQuantity;

        // 发送websocket消息到前端
        String topic = TopicEnum.WORK_STATION_INPUT_TOPIC.getTopic().replace("+", String.valueOf(fid));
        kafkaWebSocketPublisher.sendMessage(topic, MessageContent.builder()
                .time(new Date())
                .message(JSON.toJSONString(FacCountVo.builder().inputQuantity(inputQuantity)
                        .lossQuantity(lossQuantity + defectQuantity)
                        .readyInputQuantity(readyInputQuantity)
                        .totalQuantity(workOrderEntity.getPlanQuantity())
                        .finishQuantity(workOrderEntity.getFinishCount())
                        .unqualified(workOrderEntity.getUnqualified())
                        .build()))
                .build());

        return FacCountVo.builder().inputQuantity(inputQuantity)
                .lossQuantity(lossQuantity + defectQuantity)
                .readyInputQuantity(readyInputQuantity)
                .totalQuantity(workOrderEntity.getPlanQuantity())
                .finishQuantity(workOrderEntity.getFinishCount())
                .unqualified(workOrderEntity.getUnqualified())
                .build();
    }

    @Override
    public List<FacilitiesEntity> getBindCounterFacList() {
        // 获取类型为计数器的采集设备
        LambdaQueryWrapper<SensorEntity> sensorWrapper = new LambdaQueryWrapper<>();
        sensorWrapper.eq(SensorEntity::getSensorType, SensorTypeCodeEnum.COUNTER_SENSOR.getCode());
        List<SensorEntity> sensorEntities = sensorService.list(sensorWrapper);
        List<String> euiList = sensorEntities.stream().map(SensorEntity::getEui).collect(Collectors.toList());
        // 获取工厂模型绑定了工位投入量指标的工位实例列表
        LambdaQueryWrapper<TargetModelEntity> targetModelWrapper = new LambdaQueryWrapper<>();
        targetModelWrapper.eq(TargetModelEntity::getMethodName, MethodConst.FAC_NEW_COUNT);
        List<TargetModelEntity> targetModelEntities = targetModelMapper.selectList(targetModelWrapper);
        List<Integer> modelIds = targetModelEntities.stream().map(TargetModelEntity::getModelId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(modelIds)) {
            return new ArrayList<>();
        }
        // 获取绑定计数器的工位
        LambdaQueryWrapper<FacSensorEntity> facSensorWrapper = new LambdaQueryWrapper<>();
        facSensorWrapper.in(FacSensorEntity::getEui, euiList);
        List<FacSensorEntity> facSensorEntities = facSensorService.list(facSensorWrapper);
        List<Integer> fidList = facSensorEntities.stream().map(FacSensorEntity::getFid).collect(Collectors.toList());

        LambdaQueryWrapper<FacilitiesEntity> facWrapper = new LambdaQueryWrapper<>();
        facWrapper.in(FacilitiesEntity::getFid, fidList)
                .in(FacilitiesEntity::getModelId, modelIds);
        return this.list(facWrapper);
    }

    @Override
    public Double reportFacLoss(String workOrderNum, Integer fid, Double newAddQuantity) {
        // 获取原损耗数
        double lossQuantity;
        double defectCount = 0.0;
        LambdaQueryWrapper<FacInputRecordEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(FacInputRecordEntity::getWorkOrder, workOrderNum)
                .eq(FacInputRecordEntity::getFid, fid);
        FacInputRecordEntity facInputRecordEntity = facInputRecordService.getOne(qw);
        if (facInputRecordEntity == null) {
            WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
            WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(workOrderNum);
            // 新增工位投入量记录
            facInputRecordService.save(FacInputRecordEntity.builder()
                    .fid(fid)
                    .workOrder(workOrderNum)
                    .lastRecordTime(workOrderEntity.getCreateDate())
                    .inputRecordTime(new Date())
                    .inputCount(0.0)
                    .lossCount(newAddQuantity)
                    .defectCount(0.0)
                    .build());
            lossQuantity = newAddQuantity;
        } else {
            defectCount = facInputRecordEntity.getDefectCount() == null ? 0.0 : facInputRecordEntity.getDefectCount();
            lossQuantity = facInputRecordEntity.getLossCount() + newAddQuantity;
            // 更新损耗数
            LambdaUpdateWrapper<FacInputRecordEntity> uw = new LambdaUpdateWrapper<>();
            uw.eq(FacInputRecordEntity::getWorkOrder, workOrderNum)
                    .eq(FacInputRecordEntity::getFid, fid)
                    .set(FacInputRecordEntity::getLossCount, lossQuantity);
            facInputRecordService.update(uw);
        }

        // 获取工位信息
        String fname = this.getNameById(fid);
        // 发送websocket消息到前端
        kafkaWebSocketPublisher.sendMessage(TopicEnum.WORK_STATION_TOPIC.getTopic(), MessageContent.builder()
                .time(new Date())
                .message(String.format("操作记录: 工单%s在%s工位损耗上报%s", workOrderNum, fname, newAddQuantity))
                .build());
        // 损耗累计数 = 原损耗数 + 新损耗数 + 质检数
        return lossQuantity + defectCount;
    }

    @Override
    public Double getFacLoss(String workOrderNum, Integer fid) {
        // 获取原损耗数
        LambdaQueryWrapper<FacInputRecordEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(FacInputRecordEntity::getWorkOrder, workOrderNum)
                .eq(FacInputRecordEntity::getFid, fid);
        FacInputRecordEntity facInputRecordEntity = facInputRecordService.getOne(qw);
        if (facInputRecordEntity == null) {
            return 0.0;
        }
        double lossCount = facInputRecordEntity.getLossCount() == null ? 0.0 : facInputRecordEntity.getLossCount();
        double defectCount = facInputRecordEntity.getDefectCount() == null ? 0.0 : facInputRecordEntity.getDefectCount();
        return lossCount + defectCount;
    }


    @Override
    public List<SysUserEntity> getFacPersonnel(Integer fid) {
        FacilitiesEntity entity = this.getById(fid);
        String magName = entity.getMagName();
        List<String> result = getUserNames(fid);
        result.add(magName);
        String[] userNames = result.toArray(new String[0]);
        List<SysUserEntity> list = sysUserService.selectByUsernames(userNames);
        return list.stream().collect(
                collectingAndThen(
                        toCollection(() -> new TreeSet<>(Comparator.comparing(SysUserEntity::getId))), ArrayList::new));
    }

    /**
     * 通过工位id获取绑定的员工列表
     *
     * @param fid
     * @return
     */
    private List<String> getUserNames(Integer fid) {
        LambdaQueryWrapper<FacUserEntity> facUserWrapper = new LambdaQueryWrapper<>();
        facUserWrapper.eq(FacUserEntity::getFid, fid);
        List<FacUserEntity> facUserEntities = facUserMapper.selectList(facUserWrapper);
        return facUserEntities.stream().map(FacUserEntity::getUserName).collect(Collectors.toList());
    }

    /**
     * 根据eui查找所有绑定工位
     *
     * @param eui
     * @return
     */
    @Override
    public FacilitiesEntity getFacByEui(String eui) {
        Integer fid = facSensorMapper.getOneFidByEui(eui);
        return this.getById(fid);
    }


    @Override
    public List<Integer> getFidsByLineId(Integer lineId) {
        return facilitiesMapper.getFidsByLineId(lineId);
    }

    @Override
    public List<Integer> getFidsByGid(Integer gid) {
        return facilitiesMapper.getFidsByGid(gid);
    }

    @Override
    public FacilitiesEntity getByCode(String instanceCode) {
        LambdaQueryWrapper<FacilitiesEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FacilitiesEntity::getFcode, instanceCode);
        return getOne(wrapper);
    }

    @Override
    public List<FacilitiesEntity> getListByLindIds(List<Integer> lineIds) {
        List<FacilitiesEntity> list = new ArrayList<>();
        if (CollectionUtils.isEmpty(lineIds)) {
            return list;
        }
        list = this.lambdaQuery()
                .in(FacilitiesEntity::getProductionLineId, lineIds)
                .eq(FacilitiesEntity::getTypeOneCode, FacilitiesTypeEnum.CUBICLE.getCode())
                .orderByAsc(FacilitiesEntity::getProductionLineId)
                .orderByAsc(FacilitiesEntity::getFid)
                .list();
        //查询产线
        List<ProductionLineEntity> lineList = productionLineMapper.selectBatchIds(lineIds);
        Map<Integer, ProductionLineEntity> lineMap = lineList.stream().collect(Collectors.groupingBy(ProductionLineEntity::getProductionLineId,
                Collectors.collectingAndThen(Collectors.toList(), value -> value.get(0))));
        //设置产线名称
        list.forEach(o -> {
            o.setProductLineCode(lineMap.get(o.getProductionLineId()).getProductionLineCode());
            o.setLinename(lineMap.get(o.getProductionLineId()).getName());
        });
        return list;
    }


    @Async
    @Override
    public void importFacilitiesData(InputStream inputStream, String importUserName, int compId) {
        String importUrl = null;
        try {
            //1、读取excel第二个sheet,从第3行开始读的数据
            List<FacilitiesImportDTO> facilitiesImportDTOS = EasyExcelUtil.dynamicColumnRead(inputStream, FacilitiesImportDTO.class, 1, 2);
            //2、校验数据
            List<FacilitiesEntity> facilitiesEntities = verifyFormat(facilitiesImportDTOS);
            //3、验证结果上传文件服务器
            importUrl = fastDfsClientService.listToExcelUploadTo(facilitiesImportDTOS, FacilitiesImportDTO.class, importUserName);
            //4、保存数据
            saveData(facilitiesEntities, importUserName, compId, facilitiesImportDTOS.size(), importUrl);
        } catch (Exception e) {
            log.error("excel导入数据错误", e);
            Object importObj = redisTemplate.opsForValue().get(com.yelink.dfscommon.constant.RedisKeyPrefix.FACILITY_IMPORT_PROGRESS);
            ImportProgressDTO build;
            if (importObj != null) {
                build = JSONObject.parseObject((String) importObj, ImportProgressDTO.class);
            } else {
                build = ImportProgressDTO.builder().progress(0.0).build();
            }
            build.setExecutionStatus(true);
            if (e instanceof ResponseException) {
                build.setExecutionDescription(e.getMessage());
            } else {
                build.setExecutionDescription("数据处理发生错误，请确认导入数据内容的正确性");
            }
            redisTemplate.opsForValue().set(com.yelink.dfscommon.constant.RedisKeyPrefix.FACILITY_IMPORT_PROGRESS, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
        } finally {
            // 释放锁
            redisTemplate.delete(com.yelink.dfscommon.constant.RedisKeyPrefix.FACILITY_IMPORT_LOCK);
            if (StringUtils.isBlank(importUrl)) {
                fastDfsClientService.deleteFile(importUrl);
            }
            IOUtils.closeQuietly(inputStream);
        }
    }

    /**
     * 保存数据
     *
     * @param facilitiesEntities
     * @param importUserName
     * @param compId
     * @param importDataSize
     * @param importUrl
     */
    private void saveData(List<FacilitiesEntity> facilitiesEntities, String importUserName, int compId, int importDataSize, String importUrl) {
        int rowTotal = facilitiesEntities.size();
        if (rowTotal > 0) {
            for (int i = 0; i < rowTotal; i++) {
                FacilitiesEntity facilitiesEntity = facilitiesEntities.get(i);
                if (facilitiesEntity.getFid() == null) {
                    facilitiesEntity.setCreateBy(importUserName);
                    facilitiesEntity.setCid(compId);
                    addFacilities(facilitiesEntity, FacilitiesTypeEnum.CUBICLE.getInterfaceType());
                } else {
                    facilitiesEntity.setUpdateBy(importUserName);
                    facilitiesEntity.setUpdateTime(new Date());
                    updateFacilities(facilitiesEntity);
                }

                //计算处理进度
                Double processPercent = MathUtil.divideDouble(i + 1, rowTotal, 2);
                ImportProgressDTO build = ImportProgressDTO.builder()
                        .progress(processPercent)
                        .executionDescription(processPercent.compareTo(1.0) == 0 ? String.format("导入完成：成功%s条；不可导入%s条", rowTotal, importDataSize - rowTotal) : String.format("正在保存中，已完成%s条；", i))
                        .executionStatus(processPercent.compareTo(1.0) == 0)
                        .importUrl(processPercent.compareTo(1.0) == 0 ? importUrl : null)
                        .build();
                redisTemplate.opsForValue().set(com.yelink.dfscommon.constant.RedisKeyPrefix.FACILITY_IMPORT_PROGRESS, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
            }
        } else {
            ImportProgressDTO build = ImportProgressDTO.builder()
                    .progress(1.0)
                    .executionDescription(String.format("导入完成：成功%s条；不可导入%s条", 0, importDataSize))
                    .executionStatus(true)
                    .importUrl(importUrl)
                    .build();
            redisTemplate.opsForValue().set(com.yelink.dfscommon.constant.RedisKeyPrefix.FACILITY_IMPORT_PROGRESS, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
        }
        importDataRecordService.save(ImportDataRecordEntity.builder()
                .importFileName(ImportTypeEnum.FACILITIES_IMPORT.getTypeName())
                .importType(ImportTypeEnum.FACILITIES_IMPORT.getType())
                .successNumber(rowTotal)
                .failNumber(importDataSize - rowTotal)
                .logUrl(importUrl)
                .importTime(new Date())
                .operator(importUserName)
                .createBy(importUserName)
                .createTime(new Date())
                .build());

    }

    /**
     * 校验并格式化需求
     *
     * @param facilitiesImportDTOS
     * @return
     */
    private List<FacilitiesEntity> verifyFormat(List<FacilitiesImportDTO> facilitiesImportDTOS) {
        //并发工位数量*
        //1、手动添加时候：必须是数字。当数字≥2时，导入时要按照并发工位逻辑自动复制多个并发工位信息
        //2、导入添加：默认为1，不在程序内进行复制
        List<FacilitiesEntity> list = new ArrayList<>();
        for (FacilitiesImportDTO facilitiesImportDTO : facilitiesImportDTOS) {
            boolean temp = true;
            StringBuilder verifyInfo = new StringBuilder();
            boolean isUpdate = false;
            if (StringUtils.isBlank(facilitiesImportDTO.getFname())) {
                verifyInfo.append("工位名称不能为空;");
                temp = false;
            } else if (!facilitiesImportDTO.getFname().matches(Constant.NAME_REX)) {
                verifyInfo.append("工位名称只能包含汉字、英文字母、空格、英文点号、中划线、下划线、左右括号、井号、星号和斜杠、长度最大为120，不分顺序；");
                temp = false;
            } else {
                //工位名称唯一
                if (!list.isEmpty() && list.stream().anyMatch(facilitiesEntity -> facilitiesEntity.getFname().equals(facilitiesImportDTO.getFname()))) {
                    verifyInfo.append("工位名称已存在导入列表，不可重复;");
                    temp = false;
                } else {
                    // 之前存在
                    FacilitiesEntity oldFac = lambdaQuery().eq(FacilitiesEntity::getFname, facilitiesImportDTO.getFname()).last("limit 1").one();
                    if (oldFac != null) {
                        // 没有更新时间, 则不能导入
                        if (facilitiesImportDTO.getUpdateTime() == null) {
                            verifyInfo.append("该工位名称已存;");
                            temp = false;
                        } else {
                            isUpdate = true;
                            Date oldCreateTime = oldFac.getCreateTime();
                            Date oldUpdateTime = oldFac.getUpdateTime();
                            Date lastTime = oldUpdateTime != null && oldUpdateTime.after(oldCreateTime) ? oldUpdateTime : oldCreateTime;
                            //(导入表中的更新时间 > 对应数据的创建/更新时间
                            if (lastTime != null && facilitiesImportDTO.getUpdateTime().before(lastTime)) {
                                temp = false;
                                verifyInfo.append("更新时间早于系统中更新时间;");
                            }
                        }
                        // 更新的必要参数- 模型似乎不需要
                        facilitiesImportDTO.setFid(oldFac.getFid());
                        facilitiesImportDTO.setProductionLineId(oldFac.getProductionLineId());
                    }
                }
            }
            ProductionLineEntity productionLineEntity = null;
            if (!isUpdate) {
                if (StringUtils.isBlank(facilitiesImportDTO.getProductName())) {
                    verifyInfo.append("制造单元名称(产线名称)不能为空;");
                    temp = false;
                } else {
                    QueryWrapper<ProductionLineEntity> queryWrapper = new QueryWrapper<>();
                    queryWrapper.lambda().eq(ProductionLineEntity::getName, facilitiesImportDTO.getProductName());
                    productionLineEntity = productionLineMapper.selectOne(queryWrapper);
                    if (productionLineEntity == null) {
                        verifyInfo.append("制造单元名称(产线名称)不存在;");
                        temp = false;
                    } else {
                        facilitiesImportDTO.setProductionLineId(productionLineEntity.getProductionLineId());
                    }
                }
                if (StringUtils.isNotBlank(facilitiesImportDTO.getModelName())) {
                    if (productionLineEntity != null) {
                        List<ModelTypeDTO> modelTypeDTOS = modelService.getTreeByPid(productionLineEntity.getModelId());
                        if (CollectionUtils.isEmpty(modelTypeDTOS) || modelTypeDTOS.stream().noneMatch(modelTypeDTO -> modelTypeDTO.getName().equals(facilitiesImportDTO.getModelName()))) {
                            verifyInfo.append("必须是这个制造单元对应的产线类型下的工位类型名称;");
                            temp = false;
                        } else {
                            ModelTypeDTO modelTypeDTO1 = modelTypeDTOS.stream().filter(modelTypeDTO -> modelTypeDTO.getName().equals(facilitiesImportDTO.getModelName())).findFirst().get();
                            facilitiesImportDTO.setModelCode(modelTypeDTO1.getCode());
                            facilitiesImportDTO.setModelId(modelTypeDTO1.getValue());

                        }
                    }
                } else {
                    verifyInfo.append("工位类型不能为空;");
                    temp = false;
                }
            } else {
                productionLineEntity = productionLineService.getById(facilitiesImportDTO.getProductionLineId());
            }

            if (StringUtils.isBlank(facilitiesImportDTO.getMagNickname())) {
                verifyInfo.append("负责人不能为空;");
                temp = false;
            } else {
                SysUserEntity sysUserEntity = sysUserService.lambdaQuery().eq(SysUserEntity::getNickname, facilitiesImportDTO.getMagNickname()).eq(SysUserEntity::getEnabled, Constant.ENABLE).one();
                if (sysUserEntity == null) {
                    verifyInfo.append("负责人不存在系统中;");
                    temp = false;
                } else {
                    facilitiesImportDTO.setMagPhone(sysUserEntity.getMobile());
                    facilitiesImportDTO.setMagName(sysUserEntity.getUsername());
                }
            }
            if (StringUtils.isNotBlank(facilitiesImportDTO.getEmployeeNames())) {
                if (productionLineEntity != null) {
                    String[] employeeNickNames = facilitiesImportDTO.getEmployeeNames().split(Constant.SEP);
                    // 员工需属于产线的
                    List<SysUserEntity> lineEmployees = productionLineService.getLineEmployees(productionLineEntity.getProductionLineCode());
                    Map<String, String> nickNameMap = lineEmployees.stream().filter(e -> e.getNickname() != null).collect(Collectors.toMap(SysUserEntity::getNickname, SysUserEntity::getUsername, (a, b) -> a));
                    for (String employeeNickName : employeeNickNames) {
                        String username = nickNameMap.get(employeeNickName);
                        if (username == null) {
                            temp = false;
                            verifyInfo.append(employeeNickName).append("员工不在产线人员列表;");
                        }
                        List<String> employeeNames = Arrays.stream(employeeNickNames).map(nickNameMap::get).collect(Collectors.toList());
                        facilitiesImportDTO.setEmployeeName(employeeNames);
                    }
                }
            }
            //控制校验级别
            if (StringUtils.isNotBlank(facilitiesImportDTO.getNetworkStatusName())) {
                Integer networkStatus = NetworkStatusEnum.getCodeByName(facilitiesImportDTO.getNetworkStatusName());
                if (Objects.isNull(networkStatus)) {
                    verifyInfo.append("控制校验级别只能是: '强'、'弱';");
                    temp = false;
                } else {
                    facilitiesImportDTO.setNetworkStatus(networkStatus);
                }
            }
            // 是否阻止不合格品过站
            if (StringUtils.isNotBlank(facilitiesImportDTO.getCodeStateCheckName())) {
                Boolean codeStateCheck = WhetherEnum.getCodeByName(facilitiesImportDTO.getCodeStateCheckName());
                if (codeStateCheck == null) {
                    verifyInfo.append("是否阻止不合格品过站只能是: '是'、'否';");
                    temp = false;
                } else {
                    facilitiesImportDTO.setCodeStateCheck(codeStateCheck);
                }
            }

            //是否采集产量
            if (StringUtils.isNotBlank(facilitiesImportDTO.getIsCheckName())) {
                FacilitiesCountTypeEnum countType = FacilitiesCountTypeEnum.getByName(facilitiesImportDTO.getIsCheckName());
                if (countType == null) {
                    verifyInfo.append("是否采集产量只能是: '否'、'采集器 * 1'、'采集器 * 包装系数';");
                    temp = false;
                } else {
                    facilitiesImportDTO.setIsCheck(countType.getCode());
                    // 只有选中非 none时，才需要校验是否为主计数工位
                    if (countType != FacilitiesCountTypeEnum.NONE && StringUtils.isNotBlank(facilitiesImportDTO.getIsMainName())) {
                        Boolean isMain = WhetherEnum.getCodeByName(facilitiesImportDTO.getIsMainName());
                        if (isMain == null) {
                            verifyInfo.append("是否为主计数工位只能是: '是'、'否';");
                            temp = false;
                        } else {
                            facilitiesImportDTO.setIsMain(isMain);
                        }
                    }
                }
            }
            // 是否支持同时采集多个工单
            if (StringUtils.isNotBlank(facilitiesImportDTO.getIsCalConcurrentlyName())) {
                Boolean isCalConcurrently = WhetherEnum.getCodeByName(facilitiesImportDTO.getIsCalConcurrentlyName());
                if (isCalConcurrently == null) {
                    verifyInfo.append("是否支持同时采集多个工单只能是: '是'、'否';");
                    temp = false;
                } else {
                    facilitiesImportDTO.setIsCalConcurrently(isCalConcurrently);
                }
            }
            // 是否计算产线投入量
            if (StringUtils.isNotBlank(facilitiesImportDTO.getIsInputName())) {
                Boolean isInput = WhetherEnum.getCodeByName(facilitiesImportDTO.getIsInputName());
                if (isInput == null) {
                    verifyInfo.append("是否计算产线投入量只能是: '是'、'否';");
                    temp = false;
                } else {
                    facilitiesImportDTO.setIsInput(isInput);
                }
            }
            // 质检方案名称
            if (StringUtils.isNotBlank(facilitiesImportDTO.getDefectSchemeName())) {
                DefectSchemeEntity defectScheme = defectSchemeService.lambdaQuery()
                        .eq(DefectSchemeEntity::getType, DefectRelatedTypeEnum.STATION.getCode())
                        .eq(DefectSchemeEntity::getSchemeName, facilitiesImportDTO.getDefectSchemeName())
                        .eq(DefectSchemeEntity::getStatus, DefectSchemeStatusEnum.RELEASED.getCode()).last("limit 1").one();
                if (defectScheme == null) {
                    verifyInfo.append("未找到关联类型为工位的质检方案: ").append(facilitiesImportDTO.getDefectSchemeName()).append(";");
                    temp = false;
                } else {
                    facilitiesImportDTO.setDefectSchemeId(defectScheme.getSchemeId());
                    facilitiesImportDTO.setIsDefective(true);
                }
            }
            // 维修方案名称
            if (StringUtils.isNotBlank(facilitiesImportDTO.getMaintainSchemeName())) {
                MaintainSchemeEntity maintainScheme = maintainSchemeService.lambdaQuery()
                        .eq(MaintainSchemeEntity::getSchemeName, facilitiesImportDTO.getMaintainSchemeName())
                        .eq(MaintainSchemeEntity::getStatus, MaintainSchemeStatusEnum.RELEASED.getCode()).last("limit 1").one();
                if (maintainScheme == null) {
                    verifyInfo.append("未找到维修方案: ").append(facilitiesImportDTO.getMaintainSchemeName()).append(";");
                    temp = false;
                } else {
                    facilitiesImportDTO.setMaintainSchemeId(maintainScheme.getSchemeId());
                    facilitiesImportDTO.setIsMaintain(true);
                }
            } else {
                facilitiesImportDTO.setIsMaintain(false);
            }
            // 位置
            if (StringUtils.isNotBlank(facilitiesImportDTO.getPlace()) && facilitiesImportDTO.getPlace().length() > 50) {
                verifyInfo.append("位置长度不能超过50;");
                temp = false;
            }
            // 备注
            if (StringUtils.isNotBlank(facilitiesImportDTO.getRemark()) && facilitiesImportDTO.getRemark().length() > 50) {
                verifyInfo.append("备注长度不能超过50;");
                temp = false;
            }
            if (temp) {
                list.add(importDTOTransFor(facilitiesImportDTO));
                facilitiesImportDTO.setImportResult("数据校验通过");
            } else {
                facilitiesImportDTO.setImportResult(verifyInfo.toString());
            }
            facilitiesImportDTO.setVerifyPass(temp);
        }
        return list;

    }


    /**
     * 导入对象与系统对象转换
     *
     * @param facilitiesImportDTO
     * @return
     */
    private FacilitiesEntity importDTOTransFor(FacilitiesImportDTO facilitiesImportDTO) {

        //根据添加的对象设置导入对象的额外信息
        //转换导入对象成系统对象
        //返回数据
        //通过默认添加接口进行数据保存
        return FacilitiesEntity.builder()
                .count(1)
                .productionLineId(facilitiesImportDTO.getProductionLineId())
                .fname(facilitiesImportDTO.getFname())
                .remark(Optional.ofNullable(facilitiesImportDTO.getRemark()).orElse(""))
                .modelCode(facilitiesImportDTO.getModelCode())
                .modelId(Optional.ofNullable(facilitiesImportDTO.getModelId()).map(Integer::parseInt).orElse(null))
                .magNickname(facilitiesImportDTO.getMagNickname())
                .magPhone(facilitiesImportDTO.getMagPhone())
                .magName(facilitiesImportDTO.getMagName())
                .employeeName(facilitiesImportDTO.getEmployeeName())
                .networkStatus(facilitiesImportDTO.getNetworkStatus())
                .codeStateCheck(facilitiesImportDTO.getCodeStateCheck())
                .isCheck(facilitiesImportDTO.getIsCheck())
                .isMain(facilitiesImportDTO.getIsMain())
                .isCalConcurrently(facilitiesImportDTO.getIsCalConcurrently())
                .isInput(facilitiesImportDTO.getIsInput())
                .defectSchemeId(facilitiesImportDTO.getDefectSchemeId())
                .isDefective(facilitiesImportDTO.getIsDefective())
                .maintainSchemeId(facilitiesImportDTO.getMaintainSchemeId())
                .isMaintain(facilitiesImportDTO.getIsMaintain())
                .place(Optional.ofNullable(facilitiesImportDTO.getPlace()).orElse(""))
                .fid(facilitiesImportDTO.getFid())
                .typeOneCode(FacilitiesTypeEnum.CUBICLE.getCode())
                .typeOneName(FacilitiesTypeEnum.CUBICLE.getName())
                .createTime(Objects.nonNull(facilitiesImportDTO.getCreateTime()) ? facilitiesImportDTO.getCreateTime() : new Date())
                .alarm(false)
                .build();
    }

    @Override
    public Boolean getIsCalConcurrently(Integer fid) {
        if (fid == null) {
            return false;
        }
        String key = RedisKeyPrefix.getIsCalConcurrently(fid);
        Boolean isCalConcurrently = (Boolean) redisTemplate.opsForValue().get(key);
        if (isCalConcurrently == null) {
            FacilitiesEntity one = this.lambdaQuery().select(FacilitiesEntity::getIsCalConcurrently).eq(FacilitiesEntity::getFid, fid).one();
            isCalConcurrently = one.getIsCalConcurrently();
            redisTemplate.opsForValue().set(key, isCalConcurrently);
        }

        return isCalConcurrently;
    }

    /**
     * 查询控制校验级别，默认稳定，工位-产线-厂区逐级查询
     */
    @Override
    public Integer getNetworkStatus(Integer id, String type) {
        if (ModelEnum.FACILITY.getType().equals(type)) {
            return this.getNetworkStatusByFid(id);
        } else if (ModelEnum.LINE.getType().equals(type)) {
            return this.getNetworkStatusByLineId(id);
        } else if (ModelEnum.AREA.getType().equals(type)) {
            return this.getNetworkStatusByAid(id);
        } else {
            return NetworkStatusEnum.STABILITY.getCode();
        }
    }

    private Integer getNetworkStatusByFid(Integer id) {
        FacilitiesEntity entity = this.getById(id);
        if (entity.getNetworkStatus() != null) {
            return entity.getNetworkStatus();
        }
        return getNetworkStatusByLineId(entity.getProductionLineId());
    }

    private Integer getNetworkStatusByLineId(Integer productionLineId) {
        ProductionLineEntity entity = productionLineMapper.selectById(productionLineId);
        if (entity.getNetworkStatus() != null) {
            return entity.getNetworkStatus();
        }
        return getNetworkStatusByAid(entity.getAid());
    }

    private Integer getNetworkStatusByAid(Integer aid) {
        AreaEntity entity = areaService.getById(aid);
        if (entity != null && entity.getNetworkStatus() != null) {
            return entity.getNetworkStatus();
        }
        return NetworkStatusEnum.STABILITY.getCode();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExcelLogVO importData(MultipartFile file) {
        InputStream inputStream = null;
        try {
            inputStream = file.getInputStream();
//            List<ExcelFacDTO> excels = EasyExcelUtil.read(file.getInputStream(), ExcelFacDTO.class, 0, 1);
            List<ExcelFacDTO> excels = EasyExcelUtil.dynamicColumnRead(file.getInputStream(), ExcelFacDTO.class, 0, 1);
            ExcelLogVO vo = ExcelLogVO.init();
            vo.setImportData(excels);
            // 转换成系统已有的
            List<FacilitiesImportDTO> totalImportRecords = JacksonUtil.convertArray(excels, FacilitiesImportDTO.class);
            // 数据校验
            verifyFormat(totalImportRecords);
            // 用户信息
            MyAuthenticationUserDetail userInfo = userAuthenService.getUserInfo();
            String username = userAuthenService.getUsername();

            for (int i = 0; i < totalImportRecords.size(); i++) {
                FacilitiesImportDTO dto = totalImportRecords.get(i);
                if (dto.getVerifyPass()) {
                    // 模仿已有的导入
                    FacilitiesEntity facilities = importDTOTransFor(dto);
                    facilities.setCreateTime(new Date());
                    if (userInfo != null) {
                        facilities.setCreateBy(username);
                        facilities.setCid(userInfo.getCompId());
                    }
                    try {
                        addFacilities(facilities, FacilitiesTypeEnum.CUBICLE.getInterfaceType());
                        vo.addSuccess();
                        excels.get(i).setImportResult("数据校验通过");
                    } catch (Exception e) {
                        excels.get(i).setImportResult(e.getMessage());
                        vo.appendErr("第" + (i + 1) + "个记录异常, msg:" + e.getMessage() + ";\n");
                        vo.addFail();
                    }
                } else {
                    excels.get(i).setImportResult(dto.getImportResult());
                    vo.appendErr("第" + (i + 1) + "个记录异常, msg:" + dto.getImportResult() + ";\n");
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
    public FacilitiesEntity getFacilitiesByCache(Integer fid) {
        if (fid == null) {
            return null;
        }
        FacilitiesEntity facilitiesEntity = JacksonUtil.parseObject((String) redisTemplate.opsForValue().get(RedisKeyPrefix.FACILITIES_ENTITY + fid), FacilitiesEntity.class);
        if (facilitiesEntity == null) {
            facilitiesEntity = this.getById(fid);
            redisTemplate.opsForValue().set(RedisKeyPrefix.FACILITIES_ENTITY + fid, JacksonUtil.toJSONString(facilitiesEntity));
        }
        return facilitiesEntity;
    }

    @Override
    public Page<FacilitiesVO> pageV2(FacilitiesQueryDTO dto) {
        Map<String, QueryDTO<FacilitiesQueryDTO.FacilitiesQueryCriteriaDTO>> dtos = SqlUtil.split(dto, "facilities");
        QueryDTO<FacilitiesQueryDTO.FacilitiesQueryCriteriaDTO> facilitiesDTO = dtos.get("facilities");
        QueryDTO<FacilitiesQueryDTO.FacilitiesQueryCriteriaDTO> modelDTO = dtos.get("model");
        QueryDTO<FacilitiesQueryDTO.FacilitiesQueryCriteriaDTO> facUserDTO = dtos.get("facUser");
        FacilitiesQuerySqlDTO sqlDTO = FacilitiesQuerySqlDTO.builder()
                .facilitiesSql(SqlUtil.getSelectSql(facilitiesDTO, false))
                .modelSql(SqlUtil.getSelectSql(modelDTO, false))
                .facUserSql(SqlUtil.getSelectSql(facUserDTO, false))
                .orderBySql(
                        Stream.of(
                                SqlUtil.getSortSql(facilitiesDTO, false),
                                SqlUtil.getSortSql(modelDTO, false)
                        ).filter(StringUtils::isNotBlank).collect(Collectors.joining( Constant.SEP))
                )
                .build();
        Page<FacilitiesEntity> page = this.baseMapper.getPageV2(sqlDTO, dto.getPage());
        showName(page.getRecords());
        showAddition(page.getRecords(), dto.getQueryAddition());
        return JacksonUtil.convertPage(page, FacilitiesVO.class);
    }

    private void showAddition(List<FacilitiesEntity> records, List<String> queryAddition) {
        if(CollectionUtils.isEmpty(records)) {
            return;
        }
        List<Integer> fids = records.stream().map(FacilitiesEntity::getFid).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(queryAddition) && queryAddition.contains("defectScheme")) {
            List<DefectSchemeFacilitiesEntity> defectSchemes = defectSchemeFacilitiesService.lambdaQuery()
                    .in(DefectSchemeFacilitiesEntity::getFid, fids)
                    .isNotNull(DefectSchemeFacilitiesEntity::getSchemeId)
                    .list();
            Map<Integer, Integer> idMap = defectSchemes.stream().collect(Collectors.toMap(DefectSchemeFacilitiesEntity::getFid, DefectSchemeFacilitiesEntity::getSchemeId));
            for (FacilitiesEntity record : records) {
                record.setDefectSchemeId(idMap.get(record.getFid()));
            }

        }
        if (!CollectionUtils.isEmpty(queryAddition) && queryAddition.contains("maintainScheme")) {
            List<MaintainSchemeFacilitiesEntity> defectSchemes = maintainSchemeFacilitiesService.lambdaQuery()
                    .in(MaintainSchemeFacilitiesEntity::getFid, fids)
                    .isNotNull(MaintainSchemeFacilitiesEntity::getSchemeId)
                    .list();
            Map<Integer, Integer> idMap = defectSchemes.stream().collect(Collectors.toMap(MaintainSchemeFacilitiesEntity::getFid, MaintainSchemeFacilitiesEntity::getSchemeId));
            for (FacilitiesEntity record : records) {
                record.setMaintainSchemeId(idMap.get(record.getFid()));
            }
        }
    }

    @Override
    public FacilitiesVO detailV2(FacilitiesDetailQueryDTO dto) {
        // 参数校验：编码和ID至少有一个不为空
        if (StringUtils.isBlank(dto.getFcode()) && dto.getFid() == null) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL.fmtDes("工位编码和ID至少需要提供一个"));
        }

        FacilitiesEntity facilities = null;

        // 优先使用编码查询
        if (StringUtils.isNotBlank(dto.getFcode())) {
            facilities = this.lambdaQuery()
                    .eq(FacilitiesEntity::getFcode, dto.getFcode())
                    .one();
        }
        // 编码为空时使用ID查询
        else if (dto.getFid() != null) {
            facilities = this.getById(dto.getFid());
        }

        if(facilities == null) {
            throw new ResponseException(RespCodeEnum.DFS_FACILITIES_NOT_FOUND);
        }
        List<FacilitiesEntity> facs = Collections.singletonList(facilities);
        showName(facs);

        // 如果没有指定queryAddition，则默认获取所有附加信息
        List<String> queryAddition = dto.getQueryAddition();
        if (CollectionUtils.isEmpty(queryAddition)) {
            queryAddition = Arrays.asList("defectScheme", "maintainScheme");
        }

        showAddition(facs, queryAddition);
        return JacksonUtil.convertObject(facilities, FacilitiesVO.class);
    }

    @Override
    public Map<Integer, FacilitiesEntity> facIdMap(Collection<Integer> ids) {
        if(CollectionUtils.isEmpty(ids)) {
            return Collections.emptyMap();
        }
        List<FacilitiesEntity> facilities = listByIds(ids);
        return facilities.stream().collect(Collectors.toMap(FacilitiesEntity::getFid, Function.identity()));
    }

    /**
     * 将DTO转换为实体并进行数据校验和关联
     *
     * @param dto 工位DTO
     */
    private FacilitiesEntity convertDtoToEntity(FacilitiesInsertOrUpdateDTO dto) {
        // 1. 校验制造单元名称并获取相关信息
        ProductionLineEntity productionLine = productionLineService.getEntityByLineName(dto.getProductionLineName());
        if (productionLine == null) {
            throw new ResponseException(RespCodeEnum.DFS_PRODUCTION_LINE_NOT_FOUND);
        }

        // 2. 校验管理员账号并获取用户信息
        SysUserEntity user = sysUserService.getOne(
                Wrappers.lambdaQuery(SysUserEntity.class).eq(SysUserEntity::getUsername, dto.getMagName())
        );
        if (user == null) {
            throw new ResponseException(RespCodeEnum.DFS_NOT_EXIST_USER.fmtDes(dto.getMagName()));
        }

        // 3. 校验工位类型
        ModelEntity model = modelService.getOne(
                Wrappers.lambdaQuery(ModelEntity.class)
                        .eq(ModelEntity::getName, dto.getModelName())
                        .eq(ModelEntity::getType, ModelEnum.FACILITY.getType())
        );
        if (model == null) {
            throw new ResponseException(RespCodeEnum.DFS_NOT_EXIST_MODEL_CODE);
        }

        // 4. 校验绑定的员工账号（如果提供了员工列表）
        if (!CollectionUtils.isEmpty(dto.getEmployeeName())) {
            List<String> existingEmployees = sysUserService.lambdaQuery()
                    .in(SysUserEntity::getUsername, dto.getEmployeeName())
                    .list()
                    .stream()
                    .map(SysUserEntity::getUsername)
                    .collect(Collectors.toList());

            List<String> notFoundEmployees = dto.getEmployeeName().stream()
                    .filter(empName -> !existingEmployees.contains(empName))
                    .collect(Collectors.toList());

            if (!notFoundEmployees.isEmpty()) {
                throw new ResponseException("员工账号不存在：" + String.join(", ", notFoundEmployees));
            }
        }

        // 7. 构建实体对象
        FacilitiesEntity entity = JacksonUtil.convertObject(dto, FacilitiesEntity.class);
        // 如果没有提供编码，使用UUID生成
        if (StringUtils.isBlank(dto.getFcode())) {
            entity.setFcode(UUID.randomUUID().toString().replace("-", ""));
        } else {
            entity.setFcode(dto.getFcode());
        }
        // 设置关联信息
        entity.setProductionLineId(productionLine.getProductionLineId());
        entity.setGid(productionLine.getGid());
        entity.setAid(productionLine.getAid());
        // cid由车间数据
        GridEntity gridEntity = gridService.getById(productionLine.getGid());
        entity.setCid(gridEntity.getCid());
        // 设置管理员信息
        entity.setMagNickname(user.getNickname());
        entity.setMagPhone(user.getMobile());
        // 设置员工信息
        entity.setEmployeeName(dto.getEmployeeName());
        // 设置默认值
        entity.setState(0); // 默认停机状态
        entity.setTypeOneCode(FacilitiesTypeEnum.CUBICLE.getCode());
        entity.setTypeOneName(FacilitiesTypeEnum.CUBICLE.getName());
        entity.setNetworkStatus(1); // 默认网络状态
        return entity;
    }

    /**
     * 将DTO转换为实体并进行数据校验和关联（使用批量查询的Map数据）
     * @param dto 工位DTO
     * @param productionLineMap 制造单元Map
     * @param modelMap 模型Map
     * @param userMap 用户Map
     * @param employeeMap 员工Map
     */
    private FacilitiesEntity convertDtoToEntityWithMaps(FacilitiesInsertOrUpdateDTO dto,
                                                       Map<String, ProductionLineEntity> productionLineMap,
                                                       Map<String, ModelEntity> modelMap,
                                                       Map<String, SysUserEntity> userMap,
                                                       Map<String, SysUserEntity> employeeMap) {
        // 1. 校验制造单元名称并获取相关信息
        ProductionLineEntity productionLine = productionLineMap.get(dto.getProductionLineName());
        if (productionLine == null) {
            throw new ResponseException(RespCodeEnum.DFS_PRODUCTION_LINE_NOT_FOUND);
        }

        // 2. 校验管理员账号并获取用户信息
        SysUserEntity user = userMap.get(dto.getMagName());
        if (user == null) {
            throw new ResponseException(RespCodeEnum.DFS_NOT_EXIST_USER.fmtDes(dto.getMagName()));
        }

        // 3. 校验工位类型
        ModelEntity model = modelMap.get(dto.getModelName());
        if (model == null) {
            throw new ResponseException(RespCodeEnum.DFS_NOT_EXIST_MODEL_CODE);
        }

        // 4. 校验绑定的员工账号（如果提供了员工列表）
        if (!CollectionUtils.isEmpty(dto.getEmployeeName())) {
            List<String> notFoundEmployees = dto.getEmployeeName().stream()
                    .filter(empName -> !employeeMap.containsKey(empName))
                    .collect(Collectors.toList());

            if (!notFoundEmployees.isEmpty()) {
                throw new ResponseException("员工账号不存在：" + String.join(", ", notFoundEmployees));
            }
        }

        // 5. 构建实体对象
        FacilitiesEntity entity = JacksonUtil.convertObject(dto, FacilitiesEntity.class);
        // 如果没有提供编码，使用UUID生成
        if (StringUtils.isBlank(dto.getFcode())) {
            entity.setFcode(UUID.randomUUID().toString().replace("-", ""));
        } else {
            entity.setFcode(dto.getFcode());
        }
        // 设置关联信息
        entity.setProductionLineId(productionLine.getProductionLineId());
        entity.setGid(productionLine.getGid());
        entity.setAid(productionLine.getAid());
        // cid由车间数据
        GridEntity gridEntity = gridService.getById(productionLine.getGid());
        entity.setCid(gridEntity.getCid());
        // 设置管理员信息
        entity.setMagNickname(user.getNickname());
        entity.setMagPhone(user.getMobile());
        // 设置员工信息
        entity.setEmployeeName(dto.getEmployeeName());
        // 设置默认值
        entity.setState(0); // 默认停机状态
        entity.setTypeOneCode(FacilitiesTypeEnum.CUBICLE.getCode());
        entity.setTypeOneName(FacilitiesTypeEnum.CUBICLE.getName());
        entity.setNetworkStatus(1); // 默认网络状态
        entity.setModelId(model.getId());
        return entity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void upsertFacilities(FacilitiesEntity entity) {
        Date now = new Date();
        entity.setUpdateTime(entity.getUpdateTime() == null ? now : entity.getUpdateTime());
        entity.setCreateTime(entity.getCreateTime() == null ? now : entity.getCreateTime());

        FacilitiesEntity existingEntity = this.lambdaQuery().eq(FacilitiesEntity::getFcode, entity.getFcode()).one();
        if (existingEntity == null) {
            // 新增工位
            addFacilities(entity, "facility");
        } else {
            // 更新工位
            entity.setFid(existingEntity.getFid());
            updateFacilities(entity);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FacilitiesSyncResultVO syncFacilities(List<FacilitiesInsertOrUpdateDTO> dtos) {
        // 使用工具类构建结果
        BatchOperationResultBuilder<FacilitiesSyncResultVO.FacilitiesSyncFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        List<String> insertedCodes = new ArrayList<>();
        List<String> updatedCodes = new ArrayList<>();

        // 批量查询已存在的工位，使用Map避免重复查询
        List<String> allFacilitiesCodes = dtos.stream()
                .map(FacilitiesInsertOrUpdateDTO::getFcode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        Map<String, FacilitiesEntity> existingFacilitiesMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(allFacilitiesCodes)) {
            existingFacilitiesMap = this.lambdaQuery()
                    .in(FacilitiesEntity::getFcode, allFacilitiesCodes)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(FacilitiesEntity::getFcode, entity -> entity));
        }

        // 批量查询制造单元信息，避免重复查询
        List<String> productionLineNames = dtos.stream()
                .map(FacilitiesInsertOrUpdateDTO::getProductionLineName)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, ProductionLineEntity> productionLineMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(productionLineNames)) {
            productionLineMap = productionLineService.lambdaQuery()
                    .in(ProductionLineEntity::getName, productionLineNames)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(ProductionLineEntity::getName, entity -> entity));
        }

        // 批量查询模型信息，避免重复查询
        List<String> modelNames = dtos.stream()
                .map(FacilitiesInsertOrUpdateDTO::getModelName)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, ModelEntity> modelMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(modelNames)) {
            modelMap = modelService.lambdaQuery()
                    .eq(ModelEntity::getType, ModelEnum.FACILITY.getType())
                    .in(ModelEntity::getName, modelNames)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(ModelEntity::getName, entity -> entity));
        }

        // 批量查询用户信息，避免重复查询
        List<String> userNames = dtos.stream()
                .map(FacilitiesInsertOrUpdateDTO::getMagName)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, SysUserEntity> userMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(userNames)) {
            userMap = sysUserService.lambdaQuery()
                    .in(SysUserEntity::getUsername, userNames)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(SysUserEntity::getUsername, entity -> entity));
        }

        // 批量查询员工信息，避免重复查询
        List<String> employeeNames = dtos.stream()
                .filter(dto -> !CollectionUtils.isEmpty(dto.getEmployeeName()))
                .flatMap(dto -> dto.getEmployeeName().stream())
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, SysUserEntity> employeeMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(employeeNames)) {
            employeeMap = sysUserService.lambdaQuery()
                    .in(SysUserEntity::getUsername, employeeNames)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(SysUserEntity::getUsername, entity -> entity));
        }

        for (FacilitiesInsertOrUpdateDTO dto : dtos) {
            String facilitiesCode = StringUtils.isNotBlank(dto.getFcode()) ? dto.getFcode() : "未知编码";
            try {
                // 转换DTO为实体（使用批量查询的Map数据）
                FacilitiesEntity entity = convertDtoToEntityWithMaps(dto, productionLineMap, modelMap, userMap, employeeMap);

                // 检查工位是否已存在（使用批量查询结果）
                boolean isInsert = !existingFacilitiesMap.containsKey(entity.getFcode());

                upsertFacilities(entity);

                // 记录成功的操作类型
                if (isInsert) {
                    insertedCodes.add(entity.getFcode());
                } else {
                    updatedCodes.add(entity.getFcode());
                }

                resultBuilder.addSuccess(entity.getFcode());
            } catch (Exception e) {
                log.error("同步工位失败，工位编码：{}, 错误：{}", facilitiesCode, e.getMessage(), e);
                resultBuilder.addFailure(FacilitiesSyncResultVO.FacilitiesSyncFailureVO.builder()
                        .facilitiesCode(facilitiesCode)
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                        .errorCode(e instanceof ResponseException ? ((ResponseException) e).getCode() : RespCodeEnum.DFS_FACILITIES_SYNC_ERROR.getMsgCode())
                        .build());
            }
        }
        // 构建结果
        FacilitiesSyncResultVO result = JacksonUtil.convertObject(resultBuilder, FacilitiesSyncResultVO.class);
        result.setInsertedCodes(insertedCodes);
        result.setUpdatedCodes(updatedCodes);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FacilitiesBatchInsertResultVO batchInsertFacilities(FacilitiesBatchInsertDTO dto) {
        List<FacilitiesInsertOrUpdateDTO> facilities = dto.getFacilities();
        // 使用工具类构建结果
        BatchOperationResultBuilder<FacilitiesBatchInsertResultVO.FacilitiesBatchInsertFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 批量查询已存在的工位，使用Map避免重复查询
        List<String> allFacilitiesCodes = facilities.stream()
                .map(FacilitiesInsertOrUpdateDTO::getFcode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());

        Map<String, FacilitiesEntity> existingFacilitiesMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(allFacilitiesCodes)) {
            existingFacilitiesMap = this.lambdaQuery()
                    .in(FacilitiesEntity::getFcode, allFacilitiesCodes)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(FacilitiesEntity::getFcode, entity -> entity));
        }

        // 批量查询制造单元信息，避免重复查询
        List<String> productionLineNames = facilities.stream()
                .map(FacilitiesInsertOrUpdateDTO::getProductionLineName)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, ProductionLineEntity> productionLineMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(productionLineNames)) {
            productionLineMap = productionLineService.lambdaQuery()
                    .in(ProductionLineEntity::getName, productionLineNames)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(ProductionLineEntity::getName, entity -> entity));
        }

        // 批量查询模型信息，避免重复查询
        List<String> modelNames = facilities.stream()
                .map(FacilitiesInsertOrUpdateDTO::getModelName)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, ModelEntity> modelMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(modelNames)) {
            modelMap = modelService.lambdaQuery()
                    .eq(ModelEntity::getType, ModelEnum.FACILITY.getType())
                    .in(ModelEntity::getName, modelNames)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(ModelEntity::getName, entity -> entity));
        }

        // 批量查询用户信息，避免重复查询
        List<String> userNames = facilities.stream()
                .map(FacilitiesInsertOrUpdateDTO::getMagName)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, SysUserEntity> userMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(userNames)) {
            userMap = sysUserService.lambdaQuery()
                    .in(SysUserEntity::getUsername, userNames)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(SysUserEntity::getUsername, entity -> entity));
        }

        // 批量查询员工信息，避免重复查询
        List<String> employeeNames = facilities.stream()
                .filter(facility -> !CollectionUtils.isEmpty(facility.getEmployeeName()))
                .flatMap(facility -> facility.getEmployeeName().stream())
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, SysUserEntity> employeeMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(employeeNames)) {
            employeeMap = sysUserService.lambdaQuery()
                    .in(SysUserEntity::getUsername, employeeNames)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(SysUserEntity::getUsername, entity -> entity));
        }

        // 第一阶段：验证所有数据并转换为实体
        List<FacilitiesEntity> validEntities = new ArrayList<>();
        for (FacilitiesInsertOrUpdateDTO facilitiesDto : facilities) {
            String facilitiesCode = StringUtils.isNotBlank(facilitiesDto.getFcode()) ? facilitiesDto.getFcode() : "未知编码";
            try {
                // 使用批量查询的Map数据进行转换
                FacilitiesEntity entity = convertDtoToEntityWithMaps(facilitiesDto, productionLineMap, modelMap, userMap, employeeMap);

                // 对于批量新增，需要额外检查是否已存在
                if (existingFacilitiesMap.containsKey(entity.getFcode())) {
                    resultBuilder.addFailure(FacilitiesBatchInsertResultVO.FacilitiesBatchInsertFailureVO.builder()
                            .facilitiesCode(entity.getFcode())
                            .failureReason(RespCodeEnum.DFS_FACILITIES_ALREADY_EXISTS.getMsgDes())
                            .errorType(BatchOperationErrorType.DATA_ALREADY_EXISTS)
                            .errorCode(RespCodeEnum.DFS_FACILITIES_ALREADY_EXISTS.getMsgCode())
                            .build());
                    continue;
                }

                validEntities.add(entity);
                resultBuilder.addSuccess(entity.getFcode());

            } catch (Exception e) {
                log.error("批量新增工位验证失败，工位编码：{}, 错误：{}", facilitiesCode, e.getMessage(), e);
                resultBuilder.addFailure(FacilitiesBatchInsertResultVO.FacilitiesBatchInsertFailureVO.builder()
                        .facilitiesCode(facilitiesCode)
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                        .errorCode(e instanceof ResponseException ? ((ResponseException) e).getCode() : RespCodeEnum.DFS_FACILITIES_VALIDATION_ERROR.getMsgCode())
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            FacilitiesBatchInsertResultVO result = JacksonUtil.convertObject(resultBuilder, FacilitiesBatchInsertResultVO.class);
            throw new BatchOperationException("批量新增工位操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 第二阶段：执行所有操作
        for (FacilitiesEntity entity : validEntities) {
            try {
                // 新增工位
                addFacilities(entity, "facility");
            } catch (Exception e) {
                log.error("批量新增工位执行失败，工位编码：{}, 错误：{}", entity.getFcode(), e.getMessage(), e);
                // 执行阶段出现异常，直接抛出触发回滚
                throw new BatchOperationException("批量新增工位执行失败，工位编码：" + entity.getFcode() + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建结果
        return JacksonUtil.convertObject(resultBuilder, FacilitiesBatchInsertResultVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FacilitiesBatchUpdateResultVO batchUpdateFacilities(FacilitiesBatchUpdateDTO dto) {
        List<FacilitiesInsertOrUpdateDTO> facilities = dto.getFacilities();
        // 使用工具类构建结果
        BatchOperationResultBuilder<FacilitiesBatchUpdateResultVO.FacilitiesBatchUpdateFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 第一阶段：验证所有数据并转换为实体
        List<FacilitiesEntity> validEntities = new ArrayList<>();
        for (FacilitiesInsertOrUpdateDTO facilitiesDto : facilities) {
            String facilitiesCode = StringUtils.isNotBlank(facilitiesDto.getFcode()) ? facilitiesDto.getFcode() : "未知编码";
            try {
                // 对于批量更新，工位编码必须提供
                if (StringUtils.isBlank(facilitiesDto.getFcode())) {
                    resultBuilder.addFailure(FacilitiesBatchUpdateResultVO.FacilitiesBatchUpdateFailureVO.builder()
                            .facilitiesCode(facilitiesCode)
                            .failureReason("批量更新时工位编码不能为空")
                            .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                            .errorCode(RespCodeEnum.DFS_FACILITIES_CODE_REQUIRED.getMsgCode())
                            .build());
                    continue;
                }

                // 检查工位是否存在
                FacilitiesEntity existingEntity = this.lambdaQuery()
                        .eq(FacilitiesEntity::getFcode, facilitiesDto.getFcode())
                        .one();
                if (existingEntity == null) {
                    resultBuilder.addFailure(FacilitiesBatchUpdateResultVO.FacilitiesBatchUpdateFailureVO.builder()
                            .facilitiesCode(facilitiesDto.getFcode())
                            .failureReason(RespCodeEnum.DFS_FACILITIES_NOT_FOUND.getMsgDes())
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .errorCode(RespCodeEnum.DFS_FACILITIES_NOT_FOUND.getMsgCode())
                            .build());
                    continue;
                }

                // 使用新的转换方法（跳过重复校验，因为是更新操作）
                FacilitiesEntity entity = convertDtoToEntity(facilitiesDto);
                entity.setFid(existingEntity.getFid()); // 设置主键
                entity.setCreateTime(existingEntity.getCreateTime()); // 保持创建时间
                entity.setCreateBy(existingEntity.getCreateBy()); // 保持创建人

                validEntities.add(entity);
                resultBuilder.addSuccess(facilitiesDto.getFcode());

            } catch (Exception e) {
                log.error("批量更新工位验证失败，工位编码：{}, 错误：{}", facilitiesCode, e.getMessage(), e);
                resultBuilder.addFailure(FacilitiesBatchUpdateResultVO.FacilitiesBatchUpdateFailureVO.builder()
                        .facilitiesCode(facilitiesCode)
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                        .errorCode(e instanceof ResponseException ? ((ResponseException) e).getCode() : RespCodeEnum.DFS_FACILITIES_VALIDATION_ERROR.getMsgCode())
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            FacilitiesBatchUpdateResultVO result = JacksonUtil.convertObject(resultBuilder, FacilitiesBatchUpdateResultVO.class);
            throw new BatchOperationException("批量更新工位操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 第二阶段：执行所有操作
        for (FacilitiesEntity entity : validEntities) {
            try {
                // 更新工位
                updateFacilities(entity);
            } catch (Exception e) {
                log.error("批量更新工位执行失败，工位编码：{}, 错误：{}", entity.getFcode(), e.getMessage(), e);
                // 执行阶段出现异常，直接抛出触发回滚
                throw new BatchOperationException("批量更新工位执行失败，工位编码：" + entity.getFcode() + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建结果
        return JacksonUtil.convertObject(resultBuilder, FacilitiesBatchUpdateResultVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FacilitiesBatchDeleteResultVO batchDeleteFacilities(FacilitiesDeleteDTO dto) {
        if (CollectionUtils.isEmpty(dto.getFacilitiesCodes())) {
            throw new ResponseException(RespCodeEnum.PARAM_EXCEPTION);
        }
        List<String> facilitiesCodes = dto.getFacilitiesCodes();
        // 使用工具类构建结果
        BatchOperationResultBuilder<FacilitiesBatchDeleteResultVO.FacilitiesBatchDeleteFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 批量查询已存在的工位
        Map<String, FacilitiesEntity> existingFacilitiesMap = this.lambdaQuery()
                .in(FacilitiesEntity::getFcode, facilitiesCodes)
                .list().stream()
                .collect(Collectors.toMap(FacilitiesEntity::getFcode, entity -> entity));

        // 验证阶段
        for (String facilitiesCode : facilitiesCodes) {
            try {
                FacilitiesEntity existingEntity = existingFacilitiesMap.get(facilitiesCode);
                if (existingEntity == null) {
                    resultBuilder.addFailure(FacilitiesBatchDeleteResultVO.FacilitiesBatchDeleteFailureVO.builder()
                            .facilitiesCode(facilitiesCode)
                            .failureReason(RespCodeEnum.DFS_FACILITIES_NOT_FOUND.getMsgDes())
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .errorCode(RespCodeEnum.DFS_FACILITIES_NOT_FOUND.getMsgCode())
                            .build());
                    continue;
                }

                // 验证工位状态是否允许删除（可以根据业务需求添加更多校验）
                if (existingEntity.getState() != null && existingEntity.getState() == 1) {
                    resultBuilder.addFailure(FacilitiesBatchDeleteResultVO.FacilitiesBatchDeleteFailureVO.builder()
                            .facilitiesCode(facilitiesCode)
                            .failureReason(RespCodeEnum.DFS_FACILITIES_STATE_INVALID.getMsgDes())
                            .errorType(BatchOperationErrorType.INVALID_STATE)
                            .errorCode(RespCodeEnum.DFS_FACILITIES_STATE_INVALID.getMsgCode())
                            .build());
                    continue;
                }

                resultBuilder.addSuccess(facilitiesCode);

            } catch (Exception e) {
                log.error("批量删除工位验证失败，工位编码：{}, 错误：{}", facilitiesCode, e.getMessage(), e);
                resultBuilder.addFailure(FacilitiesBatchDeleteResultVO.FacilitiesBatchDeleteFailureVO.builder()
                        .facilitiesCode(facilitiesCode)
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                        .errorCode(RespCodeEnum.DFS_FACILITIES_VALIDATION_ERROR.getMsgCode())
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            FacilitiesBatchDeleteResultVO result = JacksonUtil.convertObject(resultBuilder, FacilitiesBatchDeleteResultVO.class);
            throw new BatchOperationException("批量删除工位操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 执行删除操作
        for (String facilitiesCode : resultBuilder.getSuccessCodes()) {
            try {
                FacilitiesEntity existingEntity = existingFacilitiesMap.get(facilitiesCode);
                deleteFac(existingEntity.getFid());
            } catch (Exception e) {
                log.error("批量删除工位执行失败，工位编码：{}, 错误：{}", facilitiesCode, e.getMessage(), e);
                // 执行阶段出现异常，直接抛出触发回滚
                throw new BatchOperationException("批量删除工位执行失败，工位编码：" + facilitiesCode + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建结果
        return JacksonUtil.convertObject(resultBuilder, FacilitiesBatchDeleteResultVO.class);
    }
}
