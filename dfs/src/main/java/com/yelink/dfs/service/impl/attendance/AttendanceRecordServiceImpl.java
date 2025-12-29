package com.yelink.dfs.service.impl.attendance;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.attendance.AttendanceRecordEntity;
import com.yelink.dfs.entity.attendance.dto.AttendanceLineDTO;
import com.yelink.dfs.entity.attendance.dto.AttendanceRecordDTO;
import com.yelink.dfs.entity.attendance.dto.AttendanceRecordExportReq;
import com.yelink.dfs.entity.attendance.dto.AttendanceUserDTO;
import com.yelink.dfs.entity.attendance.vo.AttendanceExcelVO;
import com.yelink.dfs.entity.attendance.vo.AttendanceLineVO;
import com.yelink.dfs.entity.attendance.vo.AttendanceRecentDetailVO;
import com.yelink.dfs.entity.attendance.vo.AttendanceRecentVO;
import com.yelink.dfs.entity.attendance.vo.AttendanceRecordVO;
import com.yelink.dfs.entity.attendance.vo.AttendanceUserVO;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.LineEmployeeEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderBasicUnitQueryDTO;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.entity.work.calendar.dto.WorkDurationDTO;
import com.yelink.dfs.filter.search.impl.AttendanceRecordSearchHandler;
import com.yelink.dfs.mapper.attendance.AttendanceRecordMapper;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import com.yelink.dfs.open.v2.user.vo.AttendanceRecordV2VO;
import com.yelink.dfs.service.attendance.AttendanceRecordService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.config.BusinessConfigValueService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.LineEmployeeService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.user.SysTeamService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.service.work.calendar.WorkCalendarService;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.dto.MaterialCodeAndSkuIdSelectDTO;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.WebPageResult;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author idea
 */
@Service
public class AttendanceRecordServiceImpl extends ServiceImpl<AttendanceRecordMapper, AttendanceRecordEntity> implements AttendanceRecordService {

    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private MaterialService materialService;
    @Resource
    private SysUserService userService;
    @Resource
    private WorkOrderProcedureRelationService workOrderProcedureRelationService;
    @Resource
    private DeviceService deviceService;
    @Resource
    private SysTeamService teamService;
    @Resource
    private ProductionLineService lineService;
    @Resource
    private WorkCalendarService workCalendarService;
    @Resource
    private BusinessConfigValueService businessConfigValueService;
    @Resource
    private DictService dictService;
    @Resource
    private LineEmployeeService lineEmployeeService;
    @Resource
    private FacilitiesService facilitiesService;
    @Resource
    private WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService;
    @Lazy
    @Resource
    private AttendanceRecordSearchHandler attendanceRecordSearchHandler;

    @Override
    public List<AttendanceRecordVO> getNoDownRecord(Integer userId) {
        return this.baseMapper.getNoDownRecord(userId);
    }

    @Override
    public Page<AttendanceRecordVO> recordList(AttendanceRecordDTO dto) {
        // 查询条件
        queryCondition(dto);
        Page<AttendanceRecordVO> page = dto.limitPage(AttendanceRecordVO.class);
        this.baseMapper.recordList(dto, page);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return new Page<>();
        }
        // 获取打卡记录的拓展信息
        if(!Boolean.TRUE.equals(dto.getSimple())) {
            showExtendInfo(page.getRecords());
        }
        if(Boolean.TRUE.equals(dto.getSmartCal())) {
            smartCal(page.getRecords());
        }
        return page;
    }

    /**
     * 获取打卡记录的拓展信息
     */
    private void showExtendInfo(List<AttendanceRecordVO> result) {
        // 获取工单相关信息
        List<String> workOrderNumbers = result.stream().map(AttendanceRecordVO::getWorkOrderNumber).distinct().collect(Collectors.toList());
        List<WorkOrderEntity> workOrderEntities = workOrderService.lambdaQuery().in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers).list();
        Map<String, WorkOrderEntity> workOrderMap = workOrderEntities.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, e -> e));
        // 获取物料编码、物料名称
        List<MaterialCodeAndSkuIdSelectDTO> codeAndSkuIds = workOrderEntities.stream()
                .map(res -> MaterialCodeAndSkuIdSelectDTO.builder().materialCode(res.getMaterialCode()).skuId(res.getSkuId()).build())
                .collect(Collectors.toList());
        List<MaterialEntity> materials = materialService.listSimpleMaterialByCodesAndSkuIds(codeAndSkuIds);
        Map<String, MaterialEntity> materialMap = materials.stream().collect(Collectors.toMap(material -> ColumnUtil.getMaterialSku(material.getCode(), material.getSkuEntity()), v -> v));
        // 获取工单工序名称，相同工单工序名称进行合并展示
        List<WorkOrderProcedureRelationEntity> procedureRelationEntities = workOrderProcedureRelationService.lambdaQuery().in(WorkOrderProcedureRelationEntity::getWorkOrderNumber, workOrderNumbers).list();
        Map<String, String> craftProcedureMap = procedureRelationEntities.stream().collect(Collectors.toMap(WorkOrderProcedureRelationEntity::getWorkOrderNumber, WorkOrderProcedureRelationEntity::getCraftProcedureName, (e1, e2) -> e1 + Constant.SEP + e2));

        // 批量用户名
        List<String> submitters = result.stream().map(AttendanceRecordVO::getSubmitter).distinct().collect(Collectors.toList());
        Map<String, String> submitterNickMap = userService.getUserNameNickMap(submitters);
        // 批量工作中心
        Map<String, List<WorkOrderBasicUnitRelationEntity>> basicUnitGroup = workOrderBasicUnitRelationService.groupByWorkOrderNumbers(workOrderNumbers);

        for (AttendanceRecordVO recordVO : result) {
            // 有效时长
            if (recordVO.getDuration() != null) {
                recordVO.formatDurationH(recordVO.getDuration());
            }
            recordVO.setSubmitterName(submitterNickMap.get(recordVO.getSubmitter()));
            WorkOrderEntity workOrderEntity = workOrderMap.get(recordVO.getWorkOrderNumber());
            if (workOrderEntity == null) {
                continue;
            }
            recordVO.setProductOrderNumber(workOrderEntity.getProductOrderNumber());
            recordVO.setSaleOrderNumber(workOrderEntity.getSaleOrderNumber());
            recordVO.setMaterialCode(workOrderEntity.getMaterialCode());
            MaterialEntity materialEntity = materialMap.get(ColumnUtil.getMaterialSku(workOrderEntity.getMaterialCode(), workOrderEntity.getSkuId()));
            recordVO.setMaterialName(materialEntity != null ? materialEntity.getName() : null);
            recordVO.setCraftProcedureName(craftProcedureMap.get(recordVO.getWorkOrderNumber()));
            recordVO.setWorkCenterName(workOrderEntity.getWorkCenterName());
            List<WorkOrderBasicUnitRelationEntity> unitRelations = basicUnitGroup.get(workOrderEntity.getWorkOrderNumber());
            if(!CollectionUtils.isEmpty(unitRelations)) {
                recordVO.setProductionBasicUnitName(unitRelations.stream().map(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitName).collect(Collectors.joining(Constant.SEP)));
            }
            workOrderEntity.setMaterialFields(materialEntity);
            recordVO.setWorkOrderEntity(workOrderEntity);
        }
    }

    private void smartCal(List<AttendanceRecordVO> result) {
        if(CollectionUtils.isEmpty(result)) {
            return;
        }
        Date now = new Date();
        Date todayRecordDate = dictService.getRecordDate(now);
        Date todayStartTime = dictService.getBeginTimeByReportDate(todayRecordDate);
        Date todayEndTime = DateUtil.addDate(todayStartTime, 1);
        Set<String> workOrderNumberSet = result.stream().map(AttendanceRecordVO::getWorkOrderNumber).collect(Collectors.toSet());
        Map<String, WorkOrderEntity> workOrderNumberMap = workOrderService.lambdaQuery().in(WorkOrderEntity::getWorkOrderNumber, workOrderNumberSet).list()
                .stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, Function.identity()));
        // 需要计算的记录
        List<AttendanceRecordVO> needCalRecords = result.stream().peek(e-> {
                    // 1.如果记录时间是今天 && 2.当前时间是否 < 结束时间-1h
                    // 则未下班的工时需要记录为当前(以减小误差)
                    if (e.getEndRecordTime() == null && Objects.equals(todayRecordDate, e.getRecordDate()) && now.before(DateUtil.addHour(todayEndTime, -1))) {
                        e.setEndRecordTime(now);
                    }
                })
                .filter(e -> e.getStartRecordTime() != null && e.getEndRecordTime() != null)
                .collect(Collectors.toList());

        // 是否开启配置
        String enable = businessConfigValueService.getValue(ConfigConstant.ATTENDANCE_CHECKIN_CAL_CONFIG_WORK_CALENDAR_CORRECT);
        Map<Integer, Double> idCalMap = null;
        if (Constant.TRUES.equals(enable)) {
            // 按照 modelType + 实例id 分组
            Map<String, List<AttendanceRecordVO>> calGroup = needCalRecords.stream()
                    .filter(e -> workOrderNumberMap.containsKey(e.getWorkOrderNumber()))
                    .collect(Collectors.groupingBy(e -> {
                                WorkOrderEntity workOrder = workOrderNumberMap.get(e.getWorkOrderNumber());
                                return getInstanceUniKey(workOrder);
                    }));
            // 根据工作日历去计算
            idCalMap = calGroup.entrySet().stream()
                    .filter(e -> StringUtils.isNotEmpty(e.getKey()))
                    .map(entry -> {
                        String[] split = entry.getKey().split(Constant.UNDERLINE);
                        String modelType = split[0];
                        Integer instanceId = Integer.parseInt(split[1]);
                        List<WorkDurationDTO> workDurations = entry.getValue().stream().map(e -> WorkDurationDTO.builder()
                                .id(e.getId())
                                .start(e.getStartRecordTime())
                                .end(e.getEndRecordTime())
                                .build()
                        ).collect(Collectors.toList());
                        Map<Integer, Double> innerIdCalMap = workCalendarService.getWorkDurationUpInTimeRange(instanceId, modelType, workDurations);
                        return innerIdCalMap.entrySet();
                    })
                    .flatMap(Collection::stream)
                    // 多个Map合并
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (v1, v2) -> v1));
        }
        // 工时赋值
        for(AttendanceRecordVO record: needCalRecords) {
            long timeDelta = record.getEndRecordTime().getTime() - record.getStartRecordTime().getTime();
            record.formatOriginDurationH(timeDelta);
            // 没有开启配置或找不到日历 则按照原来的逻辑
            if(!CollectionUtils.isEmpty(idCalMap) && idCalMap.containsKey(record.getId())) {
                Double durationH = idCalMap.get(record.getId());
                record.setDurationH(BigDecimal.valueOf(durationH).setScale(2, RoundingMode.HALF_UP));
            }else {
                record.setDurationH(record.getOriginDurationH());
            }
        }
    }
    private String getInstanceUniKey(WorkOrderEntity workOrder) {
        if(workOrder.getLineId() != null) {
            return ModelEnum.LINE.getType() + Constant.UNDERLINE + workOrder.getLineId();
        }
        return null;
    }

    /**
     * 查询条件
     * 注意：如果查询结果为空，可以通过dto.setWorkOrderNumber(Constant.NULL)来返回空结果
     */
    private void queryCondition(AttendanceRecordDTO dto) {
        dto.setCurrent(dto.getCurrent() != null ? dto.getCurrent() : 1);
        dto.setSize(dto.getSize() != null ? dto.getSize() : Integer.MAX_VALUE);
        // 工单相关字段查询条件（工单号、生产订单号、销售订单号、物料编码、物料名称、工作中心、工序名称）
        if (StringUtils.isNotBlank(dto.getWorkOrderNumber()) || StringUtils.isNotBlank(dto.getProductOrderNumber()) ||
                StringUtils.isNotBlank(dto.getSaleOrderNumber()) || StringUtils.isNotBlank(dto.getMaterialCode()) ||
                StringUtils.isNotBlank(dto.getMaterialName()) || StringUtils.isNotBlank(dto.getWorkCenterId()) ||
                StringUtils.isNotEmpty(dto.getProcedureName()) || StringUtils.isNotBlank(dto.getProductionBasicUnitName()) ||
                StringUtils.isNotEmpty(dto.getCraftProcedureName())
        ) {
            LambdaQueryWrapper<WorkOrderEntity> qw = new LambdaQueryWrapper<>();
            qw.like(StringUtils.isNotBlank(dto.getWorkOrderNumber()), WorkOrderEntity::getWorkOrderNumber, dto.getWorkOrderNumber())
                    .like(StringUtils.isNotBlank(dto.getProductOrderNumber()), WorkOrderEntity::getProductOrderNumber, dto.getProductOrderNumber())
                    .like(StringUtils.isNotBlank(dto.getSaleOrderNumber()), WorkOrderEntity::getSaleOrderNumber, dto.getSaleOrderNumber())
                    .like(StringUtils.isNotBlank(dto.getMaterialCode()), WorkOrderEntity::getMaterialCode, dto.getMaterialCode());
            if (StringUtils.isNotBlank(dto.getMaterialName())) {
                MaterialEntitySelectDTO materialEntitySelect = new MaterialEntitySelectDTO();
                materialEntitySelect.setName(dto.getMaterialName());
                List<String> materialCodes = materialService.materialCodesByMaterialFields(materialEntitySelect);
                qw.in(WorkOrderEntity::getMaterialCode, materialCodes);
            }
            //支持多个工作中心id查询
            if (StringUtils.isNotBlank(dto.getWorkCenterId())) {
                List<Integer> workCenterIds = Arrays.stream(dto.getWorkCenterId().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
                qw.in(WorkOrderEntity::getWorkCenterId, workCenterIds);
            }
            // 工序名称
            if (StringUtils.isNotEmpty(dto.getProcedureName())) {
                List<WorkOrderProcedureRelationEntity> workOrderProcedureRelations = workOrderProcedureRelationService.lambdaQuery().like(WorkOrderProcedureRelationEntity::getProcedureName, dto.getProcedureName()).list();
                if (CollectionUtils.isEmpty(workOrderProcedureRelations)) {
                    dto.setWorkOrderNumber(Constant.NULL);
                } else {
                    List<String> workOrderNumbers = workOrderProcedureRelations.stream().map(WorkOrderProcedureRelationEntity::getWorkOrderNumber).collect(Collectors.toList());
                    qw.in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers);
                }
            }
            if (StringUtils.isNotEmpty(dto.getCraftProcedureName())) {
                List<WorkOrderProcedureRelationEntity> workOrderProcedureRelations = workOrderProcedureRelationService.lambdaQuery().like(WorkOrderProcedureRelationEntity::getCraftProcedureName, dto.getCraftProcedureName()).list();
                if (CollectionUtils.isEmpty(workOrderProcedureRelations)) {
                    dto.setWorkOrderNumber(Constant.NULL);
                } else {
                    List<String> workOrderNumbers = workOrderProcedureRelations.stream().map(WorkOrderProcedureRelationEntity::getWorkOrderNumber).collect(Collectors.toList());
                    qw.in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers);
                }
            }
            // 可能需要通过基本生产单元名称进行查询，由于需要查找不同的表，所以需要分表查询后，把结果返回
            if (StringUtils.isNotBlank(dto.getProductionBasicUnitName())) {
                List<Integer> lineIds = new ArrayList<>(), teamIds = new ArrayList<>(), deviceIds = new ArrayList<>();
                // 产线
                List<ProductionLineEntity> lineEntities = lineService.lambdaQuery().like(ProductionLineEntity::getName, dto.getProductionBasicUnitName()).list();
                if (!CollectionUtils.isEmpty(lineEntities)) {
                    lineIds = lineEntities.stream().map(ProductionLineEntity::getProductionLineId).collect(Collectors.toList());
                }
                // 班组
                List<SysTeamEntity> teamEntities = teamService.lambdaQuery().like(SysTeamEntity::getTeamName, dto.getProductionBasicUnitName()).list();
                if (!CollectionUtils.isEmpty(teamEntities)) {
                    teamIds = teamEntities.stream().map(SysTeamEntity::getId).collect(Collectors.toList());
                }
                // 设备
                List<DeviceEntity> deviceEntities = deviceService.lambdaQuery().like(DeviceEntity::getDeviceName, dto.getProductionBasicUnitName()).list();
                if (!CollectionUtils.isEmpty(deviceEntities)) {
                    deviceIds = deviceEntities.stream().map(DeviceEntity::getDeviceId).collect(Collectors.toList());
                }
                List<String> relateWorkOrders = workOrderBasicUnitRelationService.queryWorkOrderNumbers(WorkOrderBasicUnitQueryDTO.builder()
                        .lineUnit(WorkOrderBasicUnitQueryDTO.UnitInfo.builder()
                                .ids(lineIds)
                                .build()
                        )
                        .teamUnit(WorkOrderBasicUnitQueryDTO.UnitInfo.builder()
                                .ids(teamIds)
                                .build()
                        )
                        .deviceUnit(WorkOrderBasicUnitQueryDTO.UnitInfo.builder()
                                .ids(deviceIds)
                                .build()
                        )
                        .build()
                );
                if(CollUtil.isEmpty(relateWorkOrders)) {
                    dto.setWorkOrderNumber(Constant.NULL);
                }else {
                    qw.in(WorkOrderEntity::getWorkOrderNumber, relateWorkOrders);
                }
            }

            List<WorkOrderEntity> workOrderEntities = workOrderService.list(qw);
            if (CollectionUtils.isEmpty(workOrderEntities)) {
                dto.setWorkOrderNumber(Constant.NULL);
            }
            List<String> workOrderNumbers = workOrderEntities.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
            dto.setWorkOrderNumbers(workOrderNumbers);
        }
        // 用户相关字段查询条件
        if (StringUtils.isNotBlank(dto.getNickName()) || StringUtils.isNotBlank(dto.getUserName())) {
            List<SysUserEntity> userEntities = userService.list().stream().filter(e-> {
                if(StringUtils.isBlank(dto.getNickName())) {
                    return true;
                }
                return Optional.ofNullable(e.getNickname()).orElse("").contains(dto.getNickName());
            }).filter(e -> {
                if(StringUtils.isBlank(dto.getUserName())) {
                    return true;
                }
                return Optional.ofNullable(e.getUsername()).orElse("").contains(dto.getUserName());
            }).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(userEntities)) {
                dto.setWorkOrderNumber(Constant.NULL);
            }
            List<String> userNames = userEntities.stream().map(SysUserEntity::getUsername).collect(Collectors.toList());
            dto.setUserNames(userNames);
        }
        // 提交人相关字段查询
        if (StringUtils.isNotBlank(dto.getSubmitterName())) {
            List<SysUserEntity> userEntities = userService.list().stream()
                    .filter(e-> Optional.ofNullable(e.getNickname()).orElse("").contains(dto.getSubmitterName())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(userEntities)) {
                dto.setWorkOrderNumber(Constant.NULL);
            }
            List<String> userNames = userEntities.stream().map(SysUserEntity::getUsername).collect(Collectors.toList());
            dto.setSubmitterNames(userNames);
        }
    }

    @Override
    public AttendanceRecentVO recentCheckIn(Integer lineId) {
        ProductionLineEntity line = lineService.getById(lineId);
        if(line == null) {
            throw new ResponseException(String.format("未找到id=%s的产线", lineId));
        }
        List<WorkOrderEntity> workOrders = workOrderService.lambdaQuery()
                .eq(WorkOrderEntity::getLineId, lineId)
                .list();
        // 总工单
        List<String> workOrderNumbers = workOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        // 投产的工单
        List<String> investmentWorkOrderNumbers = workOrders.stream()
                .filter(e-> WorkOrderStateEnum.INVESTMENT.getCode().equals(e.getState()))
                .sorted(Comparator.comparing(WorkOrderEntity::getStateChangeTime, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(WorkOrderEntity::getWorkOrderNumber)
                .collect(Collectors.toList());
        // 最近一个月的打卡情况，一人一条最近的
        List<AttendanceRecordVO> originDetails = CollectionUtils.isEmpty(workOrders)? Collections.emptyList() : this.baseMapper.recentCheckIn(workOrderNumbers);
        smartCal(originDetails);
        List<AttendanceRecentDetailVO> details = BeanUtil.copyToList(originDetails, AttendanceRecentDetailVO.class);

        Date now = new Date();
        Date todayRecordDate = dictService.getRecordDate(now);
        Date yesterdayRecordDate = DateUtil.addDate(todayRecordDate, -1);
        // 计算人数
        long todayManCount = details.stream().filter(e -> todayRecordDate.equals(e.getRecordDate())).count();
        long yesterdayManCount = details.stream().filter(e -> yesterdayRecordDate.equals(e.getRecordDate())).count();
        // 格式化数据
        for(AttendanceRecentDetailVO detail: details) {
            // 是否显示蓝色 -> 时间：今日打卡的 + 工单：工单处于投产
            detail.setTimeBlue(todayRecordDate.equals(detail.getRecordDate()));
            detail.setWorkOrderBlue(investmentWorkOrderNumbers.contains(detail.getWorkOrderNumber()));
        }
        return AttendanceRecentVO.builder()
                .lineId(lineId)
                .lineName(line.getName())
                .workOrderNumbers(workOrderNumbers)
                .investmentWorkOrderNumbers(investmentWorkOrderNumbers)
                .details(details)
                .todayManCount(todayManCount)
                .yesterdayManCount(yesterdayManCount)
                .build();
    }

    @Override
    public List<AttendanceLineVO> lineTodayCheckIn(AttendanceLineDTO dto) {
        Integer lineId = dto.getLineId();
        // 时间
        Date recordDate = Optional.ofNullable(dto.getRecordDate()).orElse(dictService.getRecordDate(new Date()));
        Date startTime = dictService.getBeginTimeByReportDate(recordDate);
        Date endTime = DateUtil.addDate(startTime, 1);
        // 查产线下的工单
        List<WorkOrderEntity> workOrders = workOrderService.lambdaQuery().eq(WorkOrderEntity::getLineId, lineId).list();
        List<String> workOrderNumbers = workOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        List<AttendanceRecordVO> attendanceRecords = this.baseMapper.recordList(
                AttendanceRecordDTO.builder()
                        .recordDate(recordDate)
                        .workOrderNumbers(workOrderNumbers)
                        .build()
        );
        // 查小时
        smartCal(attendanceRecords);
        // 按照人员分组
        Map<String, List<AttendanceRecordVO>> usernameRecordsMap = attendanceRecords.stream()
                .filter(e -> e.getUserName() != null)
                .collect(Collectors.groupingBy(AttendanceRecordVO::getUserName));
        Set<String> recordUsernames = usernameRecordsMap.keySet();

        // 产线的人员
        List<LineEmployeeEntity> lineEmployees = lineEmployeeService.lambdaQuery().eq(LineEmployeeEntity::getLineId, lineId).list();
        List<String> lineUsernames = lineEmployees.stream().map(LineEmployeeEntity::getUserName).collect(Collectors.toList());

        // 所有的人员
        Set<String> usernames = CollUtil.unionDistinct(recordUsernames, lineUsernames);
        Map<String, String> userNameNickMap = userService.getUserNameNickMap(usernames);
        // 人员
        List<SysUserEntity> users = userService.getListByUserNames(usernames);
        Set<String> enableUsers = users.stream().filter(e -> Constant.ENABLE.equals(e.getEnabled())).map(SysUserEntity::getUsername).collect(Collectors.toSet());


        // 今日所需工时
        Double needWorkH = workCalendarService.getWorkDurationUpInTimeRange(lineId, ModelEnum.LINE.getType(), startTime, endTime);

        List<AttendanceLineVO> temp = enableUsers.stream().map(username -> {
            // 每个人员的记录
            List<AttendanceRecordVO> records = usernameRecordsMap.getOrDefault(username, Collections.emptyList());
            BigDecimal durationH = records.stream().map(AttendanceRecordVO::getDurationH).filter(Objects::nonNull).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
            Date recentTime = records.stream().map(AttendanceRecordVO::getStartRecordTime).max(Comparator.comparing(Function.identity())).orElse(null);
            Date firstTime = records.stream().map(AttendanceRecordVO::getStartRecordTime).min(Comparator.comparing(Function.identity())).orElse(null);
            BigDecimal durationPercentage = null;
            if (needWorkH != null && needWorkH != 0) {
                durationPercentage = durationH.divide(BigDecimal.valueOf(needWorkH), 4, RoundingMode.HALF_UP);
            }
            return AttendanceLineVO.builder()
                    .username(username)
                    .nickname(userNameNickMap.get(username))
                    .checkCount(records.size())
                    .durationH(durationH)
                    .durationPercentage(durationPercentage)
                    .recentTime(recentTime)
                    .firstTime(firstTime)
                    .build();
        }).filter(e -> {
            // 是否勾选已打卡
            if(dto.getCheck() == null) {
                return true;
            }
            return dto.getCheck() == (e.getCheckCount() != 0);
        }).collect(Collectors.toList());
        List<AttendanceLineVO> result;
        boolean desc = Boolean.TRUE.equals(dto.getDescSort());
        // 默认最近时间
        AttendanceLineDTO.Sort sortType = Optional.ofNullable(AttendanceLineDTO.Sort.getByCode(dto.getSort())).orElse(AttendanceLineDTO.Sort.RECENT);
        switch (sortType) {
            case COUNT:
                result = temp.stream().sorted(Comparator.comparing(AttendanceLineVO::getCheckCount, lineRecordCompare(desc))).collect(Collectors.toList());
                break;
            case DURATION:
                result = temp.stream().sorted(Comparator.comparing(AttendanceLineVO::getDurationH, lineRecordCompare(desc))).collect(Collectors.toList());
                break;
            case RECENT:
                result = temp.stream().sorted(Comparator.comparing(AttendanceLineVO::getRecentTime, lineRecordCompare(desc))).collect(Collectors.toList());
                break;
            default:
                result = temp;
        }
        return result;
    }
    public <K extends Comparable<K>> Comparator<K> lineRecordCompare(boolean desc) {
        return desc? Comparator.nullsLast(Comparator.reverseOrder()):Comparator.nullsLast(Comparator.naturalOrder());
    }

    @Override
    public List<AttendanceUserVO> userTodayCheckIn(AttendanceUserDTO dto) {
        // 时间
        Date recordDate = Optional.ofNullable(dto.getRecordDate()).orElse(dictService.getRecordDate(new Date()));
        List<AttendanceRecordVO> attendanceRecords = this.baseMapper.recordList(
                AttendanceRecordDTO.builder()
                        .recordDate(recordDate)
                        .userNames(Collections.singletonList(dto.getUsername()))
                        .build()
        );
        List<AttendanceRecordVO> lineAttendanceRecords = attendanceRecords.stream()
                .filter(e -> WorkCenterTypeEnum.LINE.getCode().equals(e.getWorkCenterType()))
                .collect(Collectors.toList());

        // 产线
        List<Integer> lineIds = lineAttendanceRecords.stream().map(AttendanceRecordVO::getRelateId).distinct().collect(Collectors.toList());
        List<ProductionLineEntity> lines = CollUtil.isEmpty(lineIds)? Collections.emptyList() : lineService.listByIds(lineIds);
        Map<Integer, String> lineIdNameMap = lines.stream().collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getName));
        // 工位
        List<Integer> fids = lineAttendanceRecords.stream().map(AttendanceRecordVO::getFid).filter(Objects::nonNull).collect(Collectors.toList());
        List<FacilitiesEntity> facilities = CollUtil.isEmpty(fids) ? Collections.emptyList() : facilitiesService.listByIds(fids);
        Map<Integer, String> facilityIdNameMap = facilities.stream().collect(Collectors.toMap(FacilitiesEntity::getFid, FacilitiesEntity::getFname));

        return lineAttendanceRecords.stream().map(e -> AttendanceUserVO.builder()
                .username(e.getUserName())
                .nickname(e.getNickName())
                .lineId(e.getRelateId())
                .lineName(lineIdNameMap.get(e.getRelateId()))
                .workOrderNumber(e.getWorkOrderNumber())
                .fid(e.getFid())
                .fname(facilityIdNameMap.get(e.getFid()))
                .startRecordTime(e.getStartRecordTime())
                .endRecordTime(e.getEndRecordTime())
                .build()
        ).sorted(Comparator.comparing(AttendanceUserVO::getStartRecordTime, Comparator.reverseOrder())).collect(Collectors.toList());
    }

    @Override
    public void setAdditionInfo(List<AttendanceRecordEntity> records, List<String> queryAddition, List<AttendanceRecordV2VO> result) {
        if (CollectionUtils.isEmpty(records) || CollectionUtils.isEmpty(queryAddition)) {
            return;
        }
        AttendanceRecordDTO dto = AttendanceRecordDTO.builder()
                .ids(records.stream().map(AttendanceRecordEntity::getId).collect(Collectors.toList()))
                .current(1)
                .size(records.size())
                .build();
        Page<AttendanceRecordVO> page = dto.limitPage(AttendanceRecordVO.class);
        this.baseMapper.recordList(dto, page);
        if (queryAddition.contains("workOrderEntity")) {
            showExtendInfo(page.getRecords());
        }
        smartCal(page.getRecords());
        Map<Integer, AttendanceRecordVO> voMap = page.getRecords().stream().collect(Collectors.toMap(AttendanceRecordVO::getId, e -> e));
        // 出参优化，将vo转为v2vo
        for (int i = 0; i < result.size(); i++) {
            AttendanceRecordVO vo = voMap.get(result.get(i).getId());
            AttendanceRecordV2VO v2vo = JacksonUtil.convertObject(vo, AttendanceRecordV2VO.class);
            AttendanceRecordV2VO.WorkOrderVO workOrderEntity = v2vo.getWorkOrderEntity();
            if (workOrderEntity != null) {
                workOrderEntity.setCraftProcedureName(vo.getCraftProcedureName());
                workOrderEntity.setProductionBasicUnitName(vo.getProductionBasicUnitName());
            }
            result.set(i, v2vo);
        }
    }

    @Override
    public List<AttendanceExcelVO> recordListV2(AttendanceRecordExportReq dto) {
        dto.setCurrent(1);
        dto.setSize(Integer.MAX_VALUE);
        List<AttendanceExcelVO> list = new ArrayList<>();
        WebPageResult<AttendanceRecordV2VO> page = attendanceRecordSearchHandler.webSearchRead(dto);
        for (AttendanceRecordV2VO record : page.getRecords()) {
            AttendanceExcelVO excelVO = JacksonUtil.convertObject(record, AttendanceExcelVO.class);
            list.add(excelVO);
            AttendanceRecordV2VO.WorkOrderVO workOrderEntity = record.getWorkOrderEntity();
            // 从workOrderEntity中获取数据并赋值给excelVO
            if (workOrderEntity == null) {
                continue;
            }

            excelVO.setMaterialCode(workOrderEntity.getMaterialCode());
            excelVO.setProductOrderNumber(workOrderEntity.getProductOrderNumber());
            excelVO.setSaleOrderNumber(workOrderEntity.getSaleOrderNumber());
            excelVO.setCraftProcedureName(workOrderEntity.getCraftProcedureName());
            excelVO.setWorkCenterName(workOrderEntity.getWorkCenterName());
            excelVO.setProductionBasicUnitName(workOrderEntity.getProductionBasicUnitName());

            // 从workOrderEntity.materialFields字段中取值
            if (workOrderEntity.getMaterialFields() != null) {
                MaterialFieldVO materialFields = workOrderEntity.getMaterialFields();
                excelVO.setMaterialName(materialFields.getName());
            }

        }
        return list;
    }
}
