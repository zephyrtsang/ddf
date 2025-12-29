package com.yelink.dfs.service.impl.event;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.CodeFactory;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.AppendixTypeEnum;
import com.yelink.dfs.constant.alarm.ExceptionManagerEnum;
import com.yelink.dfs.constant.event.DefaultEventDefinitionEnum;
import com.yelink.dfs.constant.event.EventClassifyDescEnum;
import com.yelink.dfs.entity.alarm.dto.ExceptionManagerDetailVO;
import com.yelink.dfs.entity.alarm.dto.ExceptionManagerListDTO;
import com.yelink.dfs.entity.event.EventDefinitionEntity;
import com.yelink.dfs.entity.event.EventRecordEntity;
import com.yelink.dfs.entity.event.dto.DebugMachineDTO;
import com.yelink.dfs.entity.event.dto.EventDetailDTO;
import com.yelink.dfs.entity.event.dto.EventDetailTempDTO;
import com.yelink.dfs.entity.event.dto.EventInsertDTO;
import com.yelink.dfs.entity.event.dto.EventPageDTO;
import com.yelink.dfs.entity.event.dto.EventUpdateDTO;
import com.yelink.dfs.entity.event.dto.PadTempDTO;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.ModelSnapshot;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.ShowExtraNameDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderWrapperDTO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.event.EventRecordMapper;
import com.yelink.dfs.service.common.AppendixService;
import com.yelink.dfs.service.event.EventClassifyService;
import com.yelink.dfs.service.event.EventDefinitionService;
import com.yelink.dfs.service.event.EventRecordService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.api.packaging.PackagingInterface;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.entity.AppendixInsertDTO;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2022-01-07 11:52
 */
@Slf4j
@AllArgsConstructor
@Service
public class EventRecordServiceImpl extends ServiceImpl<EventRecordMapper, EventRecordEntity> implements EventRecordService {

    private WorkOrderService workOrderService;
    private SysUserService userService;
    private EventClassifyService eventClassifyService;
    private EventDefinitionService eventDefinitionService;
    private CodeFactory codeFactory;
    private WorkPropertise workPropertise;
    private PackagingInterface packagingInterface;
    private ProductionLineService productionLineService;
    private ModelService modelService;
    private UserAuthenService userAuthenService;
    private AppendixService appendixService;


    @Override
    public Page<EventRecordEntity> listEvent(EventPageDTO dto) {
        List<String> workOrderNumbers = null;
        if (!StringUtils.isEmpty(dto.getWorkCenterIds()) || !StringUtils.isEmpty(dto.getProcedureIds())
                || !StringUtils.isEmpty(dto.getTeamIds()) || !StringUtils.isEmpty(dto.getLineIds())
                || !StringUtils.isEmpty(dto.getDeviceIds()) || !StringUtils.isEmpty(dto.getProductOrderNumber())
        ) {
            LambdaQueryWrapper<WorkOrderEntity> workOrderWrapper = new LambdaQueryWrapper<>();
            workOrderService.buildWrapper(workOrderWrapper, WorkOrderWrapperDTO.builder()
                    .workCenterIds(dto.getWorkCenterIds())
                    .procedureIds(dto.getProcedureIds())
                    .teamIds(dto.getTeamIds())
                    .lineIds(dto.getLineIds())
                    .deviceIds(dto.getDeviceIds())
                    .productOrderNumber(dto.getProductOrderNumber())
                    .build()
            );
            List<WorkOrderEntity> workOrderEntities = workOrderService.list(workOrderWrapper);
            if (CollectionUtils.isEmpty(workOrderEntities)) {
                return new Page<>();
            }
            workOrderNumbers = workOrderEntities.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        }

        LambdaQueryWrapper<EventRecordEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.like(wrapper, EventRecordEntity::getEventDefinitionName, dto.getEventDefinitionName());
        WrapperUtil.eq(wrapper, EventRecordEntity::getEventDefinitionCode, dto.getEventDefinitionCode());
        WrapperUtil.eq(wrapper, EventRecordEntity::getEventClassifyId, dto.getEventClassifyId());
        WrapperUtil.like(wrapper, EventRecordEntity::getWorkOrderNumber, dto.getWorkOrderNumber());
        WrapperUtil.eq(wrapper, EventRecordEntity::getEventReportPersonnel, dto.getEventReportPerson());
        wrapper.in(!CollectionUtils.isEmpty(workOrderNumbers), EventRecordEntity::getWorkOrderNumber, workOrderNumbers);
        if (StringUtils.isNotBlank(dto.getStartTime()) && StringUtils.isNotBlank(dto.getEndTime())) {
            wrapper.between(EventRecordEntity::getTime, dto.getStartTime(), dto.getEndTime());
        }
        wrapper.orderByDesc(EventRecordEntity::getId);
        Page<EventRecordEntity> page;

        if (dto.getCurrentPage() == null || dto.getPageSize() == null) {
            List<EventRecordEntity> list = this.list(wrapper);
            page = new Page<>(1, list.size(), list.size());
            page.setRecords(list);
        } else {
            page = this.page(new Page<>(dto.getCurrentPage(), dto.getPageSize()), wrapper);
        }
        // 获取json里的备注信息
        setRemark(page.getRecords());
        setEventDescription(page.getRecords());
        setUserName(page.getRecords());
        setWorkOrderInfo(page.getRecords());
        return page;
    }

    private void setWorkOrderInfo(List<EventRecordEntity> records) {
        Set<String> workOrderNumbers = records.stream().map(EventRecordEntity::getWorkOrderNumber).collect(Collectors.toSet());
        if (CollectionUtils.isEmpty(workOrderNumbers)) {
            return;
        }
        List<WorkOrderEntity> workOrders = workOrderService.lambdaQuery().in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers).list();
        workOrderService.showWorkOrdersExtraName(workOrders, ShowExtraNameDTO.builder().line(true).device(true).team(true).procedure(true).build());
        // 按工单分
        Map<String, WorkOrderEntity> workOrderNumberMap = workOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, Function.identity()));
        for (EventRecordEntity record : records) {
            WorkOrderEntity workOrder = workOrderNumberMap.get(record.getWorkOrderNumber());
            if (workOrder == null) {
                continue;
            }
            record.setProductOrderNumber(workOrder.getProductOrderNumber());
            // id + 名称的
            record.setWorkCenterId(workOrder.getWorkCenterId());
            record.setWorkCenterName(workOrder.getWorkCenterName());
            record.setLineId(workOrder.getLineId());
            record.setLineName(workOrder.getLineName());
            record.setTeamId(workOrder.getTeamsIdStr());
            record.setTeamName(workOrder.getTeamsNameStr());
            record.setDeviceId(workOrder.getDevicesIdStr());
            record.setDeviceName(workOrder.getDevicesNameStr());
            record.setProcedureName(workOrder.getProcedureName());
        }
    }

    /**
     * 获取json里的备注信息
     */
    private void setRemark(List<EventRecordEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        for (EventRecordEntity entity : list) {
            String detail = entity.getEventDetail();
            if (StringUtils.isBlank(detail)) {
                continue;
            }
            List<EventDetailDTO> detailDtos = JSONArray.parseArray(detail, EventDetailDTO.class);
            Map<String, String> map = detailDtos.stream().filter(o -> StringUtils.isNotBlank(o.getValue()))
                    .collect(Collectors.toMap(EventDetailDTO::getEname, EventDetailDTO::getValue, (o1, o2) -> o1));
            if (map.containsKey(EventClassifyDescEnum.REMARK.getEname())) {
                entity.setRemark(map.get(EventClassifyDescEnum.REMARK.getEname()));
            }
        }
    }

    private void setUserName(List<EventRecordEntity> list) {
        String[] userNames = list.stream().map(EventRecordEntity::getEventReportPersonnel).distinct().toArray(String[]::new);
        if (userNames.length < 1) {
            return;
        }
        List<SysUserEntity> entities = userService.selectByUsernames(userNames);
        Map<String, String> map = entities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        list.forEach(o -> o.setEventReportPersonnelName(map.get(o.getEventReportPersonnel())));
    }

    /**
     * 王祥需求:
     * 6.事件描述：取录入的所有详细信息关键字段合并起来的信息，用“/”隔开
     *
     * @param list
     */
    private void setEventDescription(List<EventRecordEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        for (EventRecordEntity entity : list) {
            String detail = entity.getEventDetail();
            if (StringUtils.isBlank(detail)) {
                continue;
            }
            List<EventDetailDTO> detailDtos = JSONArray.parseArray(detail, EventDetailDTO.class);
            String eventDescription = detailDtos.stream().map(o -> StringUtils.isBlank(o.getValue()) ? "--" : o.getValue())
                    .collect(Collectors.joining("/"));
            entity.setEventDescription(eventDescription);
        }
    }

    /**
     * 获取事件详情
     *
     * @param id
     * @return
     */
    @Override
    public EventRecordEntity showEventDetail(Integer id) {
        EventRecordEntity entity = this.getById(id);
        if (entity != null) {
            //  相关详情
            showName(Collections.singletonList(entity));
            //  附件
            entity.setAppendixEntities(
                    appendixService.listByRelateId(String.valueOf(entity.getId()), AppendixTypeEnum.EVENT_APPENDIX.getCode())
            );
        }
        return entity;
    }

    private void showName(List<EventRecordEntity> entities) {
        // 工单的
        Set<String> workOrderNumbers = entities.stream().map(EventRecordEntity::getWorkOrderNumber).filter(Objects::nonNull).collect(Collectors.toSet());
        List<WorkOrderEntity> workOrderEntities = CollectionUtils.isEmpty(workOrderNumbers) ?
                Collections.emptyList() : workOrderService.lambdaQuery().in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers).list();
        Map<String, WorkOrderEntity> workOrderNumberMap = workOrderEntities.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, Function.identity()));
        // 用户的
        List<SysUserEntity> sysUserEntities = userService.selectList();
        Map<String, String> nickNames = sysUserEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        for (EventRecordEntity entity : entities) {
            if (StringUtils.isNotBlank(entity.getEventDetail())) {
                List<EventDetailDTO> eventDetails = JSONArray.parseArray(entity.getEventDetail(), EventDetailDTO.class);
                Map<String, String> map = eventDetails.stream().collect(HashMap::new, (m, v) -> m.put(v.getName(), v.getValue()), HashMap::putAll);
                entity.setEventRecordDetailMap(map);
                // 设置告警上报人
                entity.setEventReportPersonnelName(nickNames.get(entity.getEventReportPersonnel()));
            }
            entity.setProductOrderNumber(Optional.ofNullable(workOrderNumberMap.get(entity.getWorkOrderNumber())).map(WorkOrderEntity::getProductOrderNumber).orElse(null));
        }

    }


    /**
     * 点击调机结束，选中调机事件
     *
     * @param dto
     * @param userName
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void endDebug(DebugMachineDTO dto, String userName) {
        Date date = new Date();
        if (StringUtils.isNotBlank(dto.getEventDefinitionIds())) {
            //添加事件记录
            WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(dto.getWorkOrderNumber());
            if (workOrderEntity == null) {
                throw new ResponseException(RespCodeEnum.WORK_ORDER_SELECT_FAIL.fmtDes(dto.getWorkOrderNumber()));
            }
            ProductionLineEntity productionLineEntity = productionLineService.getById(dto.getLineId());
            if (productionLineEntity == null) {
                throw new ResponseException(RespCodeEnum.LINE_NOT_FOUND);
            }
            String[] ids = dto.getEventDefinitionIds().split(Constants.SEP);
            for (String eventDefinitionId : ids) {
                ModelSnapshot modelSnapshot = ModelSnapshot.builder()
                        .workOrderId(workOrderEntity.getWorkOrderId())
                        .workOrderName(workOrderEntity.getWorkOrderName())
                        .workOrderNumber(workOrderEntity.getWorkOrderNumber())
                        .productionLineId(productionLineEntity.getProductionLineId())
                        .productionLineCode(productionLineEntity.getProductionLineCode())
                        .productionLineName(productionLineEntity.getName())
                        .remark(dto.getRemark())
                        .build();
                this.addEvent(Integer.valueOf(eventDefinitionId), modelSnapshot, userName, date);
            }
        }
        //记录调机结束时间
        String dateString = DateUtil.format(date, DateUtil.DATETIME_FORMAT);
        packagingInterface.endDebug(dto.getWorkOrderNumber(), dateString);
    }

    /**
     * 通过工单获取事件列表
     *
     * @param workOrderNumber
     * @return
     */
    @Override
    public List<EventRecordEntity> getEventsByWorkOrder(String workOrderNumber) {
        if (StringUtils.isBlank(workOrderNumber)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<EventRecordEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(EventRecordEntity::getEventDetail);
        wrapper.last("and JSON_CONTAINS(event_detail,JSON_OBJECT('ename', '" + EventClassifyDescEnum.WORK_ORDER_NUMBER.getEname()
                + "', 'value', '" + workOrderNumber + "'))");
        return this.list(wrapper);
    }

    /**
     * 添加事件
     *
     * @param eventDefinitionId
     * @param modelSnapshot
     * @param userName
     */
    private void addEvent(Integer eventDefinitionId, ModelSnapshot modelSnapshot, String userName, Date time) {

        EventDefinitionEntity eventDefinitionEntity = eventDefinitionService.getById(eventDefinitionId);
        if (eventDefinitionEntity == null) {
            throw new ResponseException(RespCodeEnum.EVENT_DEFINITION_NOT_FOUND);
        }

        String detail = eventClassifyService.getEventClassifyDetail(eventDefinitionEntity.getEventClassifyId(), modelSnapshot);
        // 自动生成告警编码
        String eventCodeId = codeFactory.getOrderNumber(workPropertise.getEventHeader());
        EventRecordEntity eventRecordEntity = EventRecordEntity.builder()
                .eventCodeId(eventCodeId)
                .eventClassifyId(eventDefinitionEntity.getEventClassifyId())
                .eventClassifyName(eventDefinitionEntity.getEventClassifyName())
                .eventDefinitionCode(eventDefinitionEntity.getEventDefinitionCode())
                .eventDefinitionName(eventDefinitionEntity.getEventDefinitionName())
                .eventDetail(detail)
                .time(time)
                .eventReportPersonnel(userName)
                .build();
        this.save(eventRecordEntity);
    }

    /**
     * 获取取【事件记录】里有记录该工单的最新的”备注”信息
     *
     * @param workOrders
     * @return
     */
    @Override
    public Map<String, String> getRemarksByWorkOrders(List<String> workOrders) {
        HashMap<String, String> map = new HashMap<>(workOrders.size());
        if (CollectionUtils.isEmpty(workOrders)) {
            return map;
        }
        for (String workOrderNumber : workOrders) {
            // 根据工单号筛选
            List<EventRecordEntity> events = getEventsByWorkOrder(workOrderNumber);
            if (CollectionUtils.isEmpty(events)) {
                map.put(workOrderNumber, null);
                continue;
            }
            events.sort(Comparator.comparing(EventRecordEntity::getTime).reversed());
            EventRecordEntity entity = events.get(0);
            String eventDetail = entity.getEventDetail();
            List<EventDetailDTO> dtos = JSONArray.parseArray(eventDetail, EventDetailDTO.class);
            Map<String, EventDetailDTO> dtoMap = dtos.stream().collect(Collectors.toMap(EventDetailDTO::getEname, o -> o));
            EventDetailDTO dto = dtoMap.get(EventClassifyDescEnum.REMARK.getEname());
            map.put(workOrderNumber, dto == null ? null : dto.getValue());
        }
        return map;
    }

    @Override
    public void addEventRecordAtPad(PadTempDTO dto) {
        List<EventDetailTempDTO> temps = dto.getTemps();
        //这个集合可能是空的
//        if (CollectionUtils.isEmpty(temps)) {
//            throw new ResponseException(RespCodeEnum.EVENT_DEFINITION_NOT_FOUND);
//        }
        Integer eventDefinitionId = dto.getEventDefinitionId();
        EventDefinitionEntity eventDefinitionEntity = eventDefinitionService.getById(eventDefinitionId);
        if (eventDefinitionEntity == null) {
            throw new ResponseException(RespCodeEnum.EVENT_DEFINITION_NOT_FOUND);
        }
        // 自动生成告警编码
        String eventCodeId = codeFactory.getOrderNumber(workPropertise.getEventHeader());
        List<EventDetailDTO> dtos = temps.stream().map(o -> EventDetailDTO.builder()
                .model(o.getModel())
                .ename(o.getEname())
                .name(o.getName())
                .value(o.getValue())
                .build()).collect(Collectors.toList());
        String json = JSONObject.toJSONString(dtos);
        EventRecordEntity eventRecordEntity = EventRecordEntity.builder()
                .eventCodeId(eventCodeId)
                .eventClassifyId(eventDefinitionEntity.getEventClassifyId())
                .eventClassifyName(eventDefinitionEntity.getEventClassifyName())
                .eventDefinitionCode(eventDefinitionEntity.getEventDefinitionCode())
                .eventDefinitionName(eventDefinitionEntity.getEventDefinitionName())
                .eventDetail(json)
                .time(new Date())
                .eventReportPersonnel(dto.getUserName())
                .build();
        this.save(eventRecordEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addByExceptionManager(EventInsertDTO dto) {
        initExceptionManagerDTO(dto);
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(dto.getWorkOrderNumber());
        if (workOrderEntity == null) {
            throw new ResponseException("工单号：" + dto.getWorkOrderNumber() + "不存在");
        }
        EventDefinitionEntity eventDefinitionEntity = checkDefined(dto);
        //模型相关信息
        ModelSnapshot fobSnapshot = modelService.getModel(ModelSnapshot.builder().workOrderNumber(dto.getWorkOrderNumber()).build());
        fobSnapshot.setInfluenceWorkHour(dto.getInfluenceWorkHour());
        String detail = eventClassifyService.getEventClassifyDetail(eventDefinitionEntity.getEventClassifyId(), fobSnapshot);
        // 自动生成流水码
        String eventCodeId = codeFactory.getOrderNumber(workPropertise.getEventHeader());
        Date now = new Date();
        String username = userAuthenService.getUsername();
        EventRecordEntity eventRecordEntity = EventRecordEntity.builder()
                .eventCodeId(eventCodeId)
                .eventClassifyId(eventDefinitionEntity.getEventClassifyId())
                .eventClassifyName(eventDefinitionEntity.getEventClassifyName())
                .eventDefinitionCode(eventDefinitionEntity.getEventDefinitionCode())
                .eventDefinitionName(eventDefinitionEntity.getEventDefinitionName())
                .eventDetail(detail)
                .time(now)
                .createTime(now)
                .eventReportPersonnel(username)
                .createBy(username)
                // 用户输入
                .eventExplain(dto.getExplain())
                .influenceWorkHour(dto.getInfluenceWorkHour())
                .isStopLine(dto.getIsStopLine())
                .workOrderNumber(dto.getWorkOrderNumber())
                .build();
        this.save(eventRecordEntity);
        saveAppendix(eventRecordEntity, false, dto.getAppendixList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateByExceptionManager(EventUpdateDTO dto) {
        initExceptionManagerDTO(dto);
        EventDefinitionEntity eventDefinitionEntity = checkDefined(dto);
        EventRecordEntity event = getById(dto.getId());
        if (event == null) {
            throw new ResponseException("id：" + dto.getId() + "的事件记录未找到");
        }
        ModelSnapshot fobSnapshot = modelService.getModel(ModelSnapshot.builder().workOrderNumber(event.getWorkOrderNumber()).build());
        fobSnapshot.setInfluenceWorkHour(dto.getInfluenceWorkHour());
        String detail = eventClassifyService.getEventClassifyDetail(eventDefinitionEntity.getEventClassifyId(), fobSnapshot);
        event.setEventClassifyId(eventDefinitionEntity.getEventClassifyId());
        event.setEventClassifyName(eventDefinitionEntity.getEventClassifyName());
        event.setEventDefinitionCode(eventDefinitionEntity.getEventDefinitionCode());
        event.setEventDefinitionName(eventDefinitionEntity.getEventDefinitionName());
        event.setEventDetail(detail);
        event.setUpdateBy(userAuthenService.getUsername());
        event.setUpdateTime(new Date());
        // 用户输入
        event.setEventExplain(dto.getExplain());
        event.setInfluenceWorkHour(dto.getInfluenceWorkHour());
        event.setIsStopLine(dto.getIsStopLine());
        this.updateById(event);
        saveAppendix(event, true, dto.getAppendixList());
    }

    private static void initExceptionManagerDTO(EventInsertDTO dto) {
        if (dto.getIsStopLine() == null) {
            dto.setIsStopLine(false);
        }
        if (dto.getInfluenceWorkHour() == null || dto.getInfluenceWorkHour() < 0) {
            dto.setInfluenceWorkHour(0d);
        }
    }

    private void saveAppendix(EventRecordEntity entity, boolean deleteOld, List<AppendixInsertDTO> appendixList) {
        String relateId = String.valueOf(entity.getId());
        String appendixType = AppendixTypeEnum.EVENT_APPENDIX.getCode();
        if (deleteOld) {
            appendixService.removeByRelateId(relateId, appendixType);
        }
        if (!CollectionUtils.isEmpty(appendixList)) {
            List<AppendixEntity> appendixEntities = appendixList.stream().map(appendixDTO -> AppendixEntity.builder()
                    .fileName(appendixDTO.getFileName())
                    .filePath(appendixDTO.getFilePath())
                    .fileSize(appendixDTO.getFileSize())
                    .build()
            ).collect(Collectors.toList());
            String username = userAuthenService.getUsername();
            appendixService.addAppendix(appendixEntities, AppendixTypeEnum.EVENT_APPENDIX, relateId, null, username);
        }
    }

    private EventDefinitionEntity checkDefined(EventInsertDTO dto) {
        EventDefinitionEntity definition = null;
        if (StringUtils.isEmpty(dto.getDefinitionCode())) {
            definition = eventDefinitionService.getDefaultDefinition(DefaultEventDefinitionEnum.UNKNOWN);
        } else {
            definition = eventDefinitionService.lambdaQuery()
                    .eq(EventDefinitionEntity::getEventDefinitionCode, dto.getDefinitionCode())
                    .last("limit 1")
                    .one();
            if (definition == null) {
                throw new ResponseException(RespCodeEnum.EVENT_DEFINITION_NOT_FOUND);
            }
        }
        return definition;
    }

    @Override
    public ExceptionManagerDetailVO exceptionDetail(Integer id) {
        EventRecordEntity event = showEventDetail(id);
        if (event == null) {
            throw new ResponseException("未找到事件");
        }
        return buildExceptionManagerDetailVO(event);
    }

    private ExceptionManagerDetailVO buildExceptionManagerDetailVO(EventRecordEntity event) {
        return ExceptionManagerDetailVO.builder()
                .id(event.getId())
                .definitionCode(event.getEventDefinitionCode())
                .definitionName(event.getEventDefinitionName())
                .classifyName(event.getEventClassifyName())
                .classifyId(event.getEventClassifyId())
                .influenceWorkHour(event.getInfluenceWorkHour())
                .explain(event.getEventExplain())
                .isStopLine(event.getIsStopLine())
                .workOrderNumber(event.getWorkOrderNumber())
                .appendixList(event.getAppendixEntities())
                .reportTime(event.getTime())
                .type(ExceptionManagerEnum.EVENT.getName())
                .alarmReportPersonnel(event.getEventReportPersonnel())
                .alarmReportPersonnelNickName(event.getEventReportPersonnelName())
                .productOrderNumber(event.getProductOrderNumber())
                .build();
    }

    @Override
    public List<ExceptionManagerDetailVO> listByExceptionManager(ExceptionManagerListDTO dto) {
        List<EventRecordEntity> list = lambdaQuery()
                .eq(!StringUtils.isEmpty(dto.getWorkOrderNumber()), EventRecordEntity::getWorkOrderNumber, dto.getWorkOrderNumber())
                .in(!CollectionUtils.isEmpty(dto.getWorkOrderNumberList()), EventRecordEntity::getWorkOrderNumber, dto.getWorkOrderNumberList())
                .orderByDesc(EventRecordEntity::getCreateTime)
                .list();
        showName(list);
        return list.stream()
                .map(this::buildExceptionManagerDetailVO)
                .collect(Collectors.toList());
    }
}
