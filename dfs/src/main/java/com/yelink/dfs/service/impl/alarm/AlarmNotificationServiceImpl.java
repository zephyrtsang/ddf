package com.yelink.dfs.service.impl.alarm;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.alarm.AlarmClassifyEnum;
import com.yelink.dfs.constant.alarm.NoticeEnum;
import com.yelink.dfs.constant.alarm.NoticeStateEnum;
import com.yelink.dfs.constant.target.TargetAlarmLevelEnum;
import com.yelink.dfs.entity.alarm.AlarmDefinitionEntity;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.alarm.AlarmNotificationContactEntity;
import com.yelink.dfs.entity.alarm.AlarmNotificationEntity;
import com.yelink.dfs.entity.alarm.dto.AlarmDetailDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmNotificationSelectDTO;
import com.yelink.dfs.entity.alarm.dto.UserVo;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.notice.InfoNoticeConfigEntity;
import com.yelink.dfs.entity.user.SysPermissionEntity;
import com.yelink.dfs.entity.user.SysRoleBindPermissionEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.entity.user.SysUserRoleEntity;
import com.yelink.dfs.mapper.alarm.AlarmDefinitionMapper;
import com.yelink.dfs.mapper.alarm.AlarmNotificationMapper;
import com.yelink.dfs.mapper.user.SysPermissionMapper;
import com.yelink.dfs.mapper.user.SysRolePermissionMapper;
import com.yelink.dfs.mapper.user.SysUserRoleMapper;
import com.yelink.dfs.open.v1.aksk.dto.OpenApiDTO;
import com.yelink.dfs.service.alarm.AlarmNotificationContactService;
import com.yelink.dfs.service.alarm.AlarmNotificationService;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.app.JingZhiService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.notice.InfoNoticeConfigService;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.OpenApiEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.notice.NoticeTypeEnum;
import com.yelink.dfscommon.dto.AppMessageDTO;
import com.yelink.dfscommon.dto.AppMessageDataV2DTO;
import com.yelink.dfscommon.dto.AppMessageV2DTO;
import com.yelink.dfscommon.dto.dfs.NoticeConfigBuilder;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.inner.common.PushProxyService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author
 * @Date 2020-12-03 11:00
 */
@Service
@Slf4j
public class AlarmNotificationServiceImpl extends ServiceImpl<AlarmNotificationMapper, AlarmNotificationEntity> implements AlarmNotificationService {

    @Resource
    private PushProxyService pushProxyService;
    @Resource
    private AlarmNotificationContactService notificationContactService;
    @Resource
    private SysUserService userService;
    @Resource
    private SysPermissionMapper sysPermissionMapper;
    @Resource
    private SysRolePermissionMapper sysRolePermissionMapper;
    @Resource
    private SysUserRoleMapper sysUserRoleMapper;
    @Resource
    private ModelService modelService;
    @Resource
    private DeviceService deviceService;
    @Resource
    private WorkPropertise workProperties;
    @Resource
    private AlarmDefinitionMapper alarmDefinitionMapper;
    @Resource
    private InfoNoticeConfigService infoNoticeConfigService;
    @Resource
    private OpenApiConfigService openApiConfigService;
    @Resource
    @Lazy
    private AlarmService alarmService;
    @Autowired
    private JingZhiService jingZhiService;


    @Override
    public Page<AlarmNotificationEntity> getList(AlarmNotificationSelectDTO dto) {
        Page<AlarmNotificationEntity> page = dto.buildPage();
        this.page(page, Wrappers.lambdaQuery(AlarmNotificationEntity.class)
                .eq(StringUtils.isNotBlank(dto.getAlarmClassifyCode()), AlarmNotificationEntity::getAlarmClassifyCode, dto.getAlarmClassifyCode())
        );
        setNameAndState(page.getRecords());
        return page;
    }

    /**
     * 处理名称、状态等
     *
     * @param list
     */
    private void setNameAndState(List<AlarmNotificationEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        //设备模型名称
        List<Integer> deviceModelIds = list.stream().map(AlarmNotificationEntity::getDeviceModelId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, String> deviceModelMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(deviceModelIds)) {
            List<ModelEntity> modelEntities = modelService.listByIds(deviceModelIds);
            deviceModelMap = modelEntities.stream().collect(Collectors.toMap(ModelEntity::getId, ModelEntity::getName));
        }
        //创建人
        List<String> userNames = list.stream().map(AlarmNotificationEntity::getCreateBy)
                .filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        List<SysUserEntity> userEntities = userService.getListByUserNames(userNames);
        Map<String, String> userMap = userEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        //通知人
        List<Integer> ids = list.stream().map(AlarmNotificationEntity::getId).collect(Collectors.toList());
        Map<Integer, String> contactMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(ids)) {
            List<AlarmNotificationContactEntity> entities = notificationContactService.lambdaQuery()
                    .in(AlarmNotificationContactEntity::getAlarmNoticeId, ids).list();
            contactMap = entities.stream().collect(Collectors.groupingBy(AlarmNotificationContactEntity::getAlarmNoticeId,
                    Collectors.mapping(AlarmNotificationContactEntity::getNickName, Collectors.joining(","))));
        }
        // 消息通知配置
        List<Integer> noticeConfigIds = list.stream().map(AlarmNotificationEntity::getCirculationNoticeConfigId).distinct().collect(Collectors.toList());
        List<InfoNoticeConfigEntity> noticeConfigs = CollectionUtils.isEmpty(noticeConfigIds) ? Collections.emptyList() : infoNoticeConfigService.listByIds(noticeConfigIds);
        Map<Integer, String> noticeConfigIdNameMap = noticeConfigs.stream().collect(Collectors.toMap(InfoNoticeConfigEntity::getId, InfoNoticeConfigEntity::getConfigName));
        for (AlarmNotificationEntity entity : list) {
            entity.setAlarmLevelName(TargetAlarmLevelEnum.getNameByCode(entity.getAlarmLevelCode()));
            entity.setDeviceModelName(deviceModelMap.get(entity.getDeviceModelId()));
            entity.setNoticeMethodName(NoticeEnum.getNameByCode(entity.getNoticeMethod()));
            entity.setContactNames(contactMap.get(entity.getId()));
            entity.setStateName(NoticeStateEnum.getNameByCode(entity.getState()));
            entity.setCreateByName(userMap.get(entity.getCreateBy()));
            entity.setCirculationNoticeConfigName(noticeConfigIdNameMap.get(entity.getCirculationNoticeConfigId()));
        }
    }


    /**
     * 获取告警通知设置详情
     *
     * @param id
     * @return
     */
    @Override
    public AlarmNotificationEntity getNotificationById(Integer id) {
        AlarmNotificationEntity entity = this.getById(id);
        setNameAndState(Collections.singletonList(entity));
        return entity;
    }

    /**
     * 添加告警通知设置
     *
     * @param entity
     */
    @Override
    public void addNotification(AlarmNotificationEntity entity) {
        checkUpsert(entity);
        AlarmNotificationEntity anotherOne = getAnotherOne(entity);
        if (anotherOne != null) {
            throw new ResponseException(RespCodeEnum.ALARM_NOTICE_RULE_IS_EXISTS);
        }
        entity.setState(NoticeStateEnum.CREATE.getCode());
        boolean save = this.save(entity);
//        if (save) {
//            List<AlarmNotificationContactEntity> contacts = entity.getContacts();
//            Map<Integer, AlarmNotificationContactEntity> entityMap = contacts.stream()
//                    .collect(Collectors.toMap(AlarmNotificationContactEntity::getUserId, o -> o, (o1, o2) -> o2));
//            entityMap.values().forEach(o -> o.setAlarmNoticeId(entity.getId()));
//            notificationContactService.saveBatch(contacts);
//        }
    }


    /**
     * 查询是否存在相同通知规则
     *
     * @param entity
     * @return
     */
    private AlarmNotificationEntity getAnotherOne(AlarmNotificationEntity entity) {
        //  相同设备、告警定义、告警级别只能存在一个通知设置
        String deviceId = entity.getDeviceId();
        String definitionCode = entity.getAlarmDefinitionCode();
        String alarmLevelCode = entity.getAlarmLevelCode();
        LambdaQueryWrapper<AlarmNotificationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AlarmNotificationEntity::getDeviceModelId, entity.getDeviceModelId())
                .ne(AlarmNotificationEntity::getState, NoticeStateEnum.DISCARD.getCode())
                .eq(deviceId != null, AlarmNotificationEntity::getDeviceId, deviceId)
                .eq(StringUtils.isNotBlank(definitionCode), AlarmNotificationEntity::getAlarmDefinitionCode, definitionCode)
                .eq(StringUtils.isNotBlank(alarmLevelCode), AlarmNotificationEntity::getAlarmLevelCode, alarmLevelCode)
                .last("limit 1");
        return this.getOne(wrapper);
    }

    /**
     * 修改告警通知设置
     *
     * @param entity
     */
    @Override
    public void updateNotification(AlarmNotificationEntity entity) {
        checkUpsert(entity);
        AlarmNotificationEntity anotherOne = getAnotherOne(entity);
        if (anotherOne != null && !anotherOne.getId().equals(entity.getId())) {
            throw new ResponseException(RespCodeEnum.ALARM_NOTICE_RULE_IS_EXISTS);
        }
        boolean update = this.updateById(entity);
//        if (update) {
//            LambdaQueryWrapper<AlarmNotificationContactEntity> wrapper = new LambdaQueryWrapper<>();
//            wrapper.eq(AlarmNotificationContactEntity::getAlarmNoticeId, entity.getId());
//            notificationContactService.remove(wrapper);
//            List<AlarmNotificationContactEntity> contacts = entity.getContacts();
//            Map<Integer, AlarmNotificationContactEntity> entityMap = contacts.stream()
//                    .collect(Collectors.toMap(AlarmNotificationContactEntity::getUserId, o -> o, (o1, o2) -> o2));
//            entityMap.values().forEach(o -> o.setAlarmNoticeId(entity.getId()));
//            notificationContactService.saveBatch(contacts);
//        }
    }

    private void checkUpsert(AlarmNotificationEntity entity) {
        if (AlarmClassifyEnum.EQUIPMENT_ALARM.getCode().equals(entity.getAlarmClassifyCode()) && entity.getDeviceModelId() == null) {
            throw new ResponseException("告警类型为设备告警时，设备分类不能为空");
        }
    }

    /**
     * 删除告警通知设置
     *
     * @param id
     */
    @Override
    public void removeNotificationById(Integer id) {
        boolean b = this.removeById(id);
        if (b) {
            LambdaQueryWrapper<AlarmNotificationContactEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AlarmNotificationContactEntity::getAlarmNoticeId, id);
            notificationContactService.remove(wrapper);
        }
    }

    /**
     * 异步推送告警通知
     *
     * @param alarm
     */
    @Async
    @Override
    public void pushNoticeAsync(AlarmEntity alarm) {
        pushNotice(alarm);
    }

    /**
     * 推送告警通知
     *
     * @param alarm
     */
    @Override
    public void pushNotice(AlarmEntity alarm) {
//        //.查找匹配的告警通知规则
//        List<AlarmNotificationEntity> alarmNotice = getDeviceAlarmNotice(alarmEntity);
//        //进行通知
//        for (AlarmNotificationEntity entity : alarmNotice) {
//            sendMessage(entity, alarmEntity);
//        }
        // 获取需要发送的用户
        List<SysRoleBindPermissionEntity> rolePermissions = sysRolePermissionMapper.selectList(Wrappers.lambdaQuery(SysRoleBindPermissionEntity.class).eq(SysRoleBindPermissionEntity::getPermissionId, 10701));
        if (CollectionUtils.isEmpty(rolePermissions)) {
            log.warn("告警作业没有角色拥有权限， 本次不发送告警消息");
            return;
        }
        List<Integer> roleIds = rolePermissions.stream().map(SysRoleBindPermissionEntity::getRoleId).collect(Collectors.toList());
        List<SysUserRoleEntity> userRoles = sysUserRoleMapper.selectList(Wrappers.lambdaQuery(SysUserRoleEntity.class).in(SysUserRoleEntity::getRoleId, roleIds));
        if (CollectionUtils.isEmpty(userRoles)) {
            log.warn("告警作业没有用户拥有权限， 本次不发送告警消息");
            return;
        }
        List<Integer> userIds = userRoles.stream().map(SysUserRoleEntity::getUserId).collect(Collectors.toList());
        List<SysUserEntity> users = userService.listByIds(userIds);
        List<String> usernames = users.stream().map(SysUserEntity::getUsername).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(userRoles)) {
            log.warn("没有需要接收消息的用户， 本次不发送告警消息");
            return;
        }

        AppMessageDataV2DTO businessPrincipal = alarm.getBusinessPrincipal();
        String serviceNumId = alarmService.getAlarmListAppId();
        // 跳转小程序的
        String defaultUrlData = String.format("?alarmId=%s&alarmCodeId=%s&alarmClassifyCode=%s", alarm.getAlarmId(), alarm.getAlarmCodeId(), alarm.getAlarmClassifyCode());
        AppMessageDataV2DTO defaultApp2 = AppMessageDataV2DTO.builder()
                .applicationId(AlarmService.ALARM_LIST_APPLICATION_ID)
                .remark("管理告警")
                .data(defaultUrlData)
                .build();
        // 传入的app
        List<AppMessageDataV2DTO> apps = alarm.getApps() == null ? new ArrayList<>() : alarm.getApps();
        // 是否隐藏默认app
        if (alarm.getHideDefaultApps() == null || !alarm.getHideDefaultApps()) {
            AppMessageDataV2DTO defaultApp1 = AppMessageDataV2DTO.builder()
                    .applicationId(AlarmService.ALARM_HANDLE_APPLICATION_ID)
                    .remark("告警处理")
                    .data("#/handleAlarm" + defaultUrlData)
                    .build();
            List<AppMessageDataV2DTO> defaultApps = Arrays.asList(defaultApp1, defaultApp2);
            apps.addAll(defaultApps);
        }
        // 用户没有传 业务主体
        if (businessPrincipal == null || StringUtils.isBlank(businessPrincipal.getApplicationId())) {
            businessPrincipal = defaultApp2;
        }
        Map<String, Object> descMap = alarmDetailMsg(alarm.getAlarmDetail());
        if (StringUtils.isNotBlank(alarm.getAlarmExplain())) {
            descMap.put("告警说明", alarm.getAlarmExplain());
        }
        infoNoticeConfigService.sendMessageV2(
                AppMessageV2DTO.builder()
                        .serviceNumId(serviceNumId)
                        .contentTitle(alarm.getAlarmLevelName())
                        .keyMessage(StringUtils.isBlank(alarm.getAlarmDes()) ? "新告警通知" : alarm.getAlarmDes())
                        .description(AppMessageV2DTO.buildDescription(descMap))
                        .userIds(usernames)
                        .businessPrincipal(businessPrincipal)
                        .apps(apps)
                        .build()
        );
    }

    @Override
    public List<AlarmNotificationEntity> testNoticeList(Integer alarmId) {
        AlarmEntity alarm = alarmService.getById(alarmId);
        return getDeviceAlarmNotice(alarm);
    }

    private Map<String, Object> alarmDetailMsg(String alarmDetail) {
        try {
            List<AlarmDetailDTO> details = JacksonUtil.parseArray(alarmDetail, AlarmDetailDTO.class);
            if (CollectionUtils.isEmpty(details)) {
                return new HashMap<>(2);
            }
            return details.stream().collect(Collectors.toMap(
                    AlarmDetailDTO::getName,
                    AlarmDetailDTO::getValue,
                    (v1, v2) -> v1,
                    LinkedHashMap::new
            ));
        } catch (Exception e) {
            log.error("告警详情解析失败", e);
            return new HashMap<>(2);
        }
    }

    /**
     * 获取匹配的设备告警通知规则
     *
     * @param alarmEntity 告警实例
     * @return 规则列表
     */
    private List<AlarmNotificationEntity> getDeviceAlarmNotice(AlarmEntity alarmEntity) {
        // 设备相关id
        Integer deviceId = alarmEntity.getDeviceId();
        DeviceEntity device = null;
        if (deviceId != null) {
            device = deviceService.getById(deviceId);
        }
        Integer deviceModelId = Optional.ofNullable(device).map(DeviceEntity::getModelId).orElse(null);

        //获取所有生效的告警通知规则
        List<AlarmNotificationEntity> notificationEntities = this.lambdaQuery().eq(AlarmNotificationEntity::getState, NoticeStateEnum.RELEASED.getCode()).list();
        if (CollectionUtils.isEmpty(notificationEntities)) {
            return notificationEntities;
        }
        //规则反向匹配告警, 按照 设备分类、设备实例、告警定义、告警级别
        String definitionCode = alarmEntity.getAlarmDefinitionCode();
        String alarmLevel = alarmEntity.getAlarmLevel();

        return notificationEntities.stream().filter(o -> {
            boolean flag = true;
            // 设备分类
            if (o.getDeviceModelId() != null) {
                flag = Objects.equals(o.getDeviceModelId(), deviceModelId);
            }
            // 设备实例
            if (StringUtils.isNotEmpty(o.getDeviceId())) {
                flag = o.getDeviceId().equals(String.valueOf(deviceId));
            }
            // 告警定义
            if (StringUtils.isNotEmpty(o.getAlarmDefinitionCode())) {
                flag = flag && o.getAlarmDefinitionCode().equals(definitionCode);
            }
            // 告警级别
            if (StringUtils.isNotEmpty(o.getAlarmLevelCode())) {
                flag = flag && o.getAlarmLevelCode().equals(alarmLevel);
            }
            return flag;
        }).collect(Collectors.toList());
    }

    /**
     * 发送消息
     *
     * @param notification 通知规则
     * @param alarm        告警
     */
    private void sendMessage(AlarmNotificationEntity notification, AlarmEntity alarm) {
        // 获取流转消息通知的人员
        Integer circulationNoticeConfigId = notification.getCirculationNoticeConfigId();
        if (circulationNoticeConfigId == null) {
            log.warn("告警规则id:{}，未配置流转消息通知", notification.getId());
            return;
        }
        // 根据告警类型区分
        String alarmClassifyCode = alarm.getAlarmClassifyCode();
        NoticeTypeEnum noticeTypeEnum;
        if (AlarmClassifyEnum.EQUIPMENT_ALARM.getCode().equals(alarmClassifyCode)) {
            noticeTypeEnum = NoticeTypeEnum.DEVICE_ALARM_NOTICE;
        } else if (AlarmClassifyEnum.PRODUCTION_ALARM.getCode().equals(alarmClassifyCode)) {
            noticeTypeEnum = NoticeTypeEnum.PRODUCT_ALARM_NOTICE;
        } else if (AlarmClassifyEnum.SECURITY_ALARM.getCode().equals(alarmClassifyCode)) {
            noticeTypeEnum = NoticeTypeEnum.SAFE_ALARM_NOTICE;
        } else {
            noticeTypeEnum = NoticeTypeEnum.OTHER_ALARM_NOTICE;
        }

        String dealUserNickname = userService.getNicknameByUsername(alarm.getDealName());
        NoticeConfigBuilder noticeConfigBuilder = NoticeConfigBuilder.builder()
                .deviceCode(alarm.getDeviceCode())
                .deviceName(alarm.getDeviceName())
                .deviceMagNickName(alarm.getDeviceMagNickName())
                .alarmDefinitionCode(alarm.getAlarmDefinitionCode())
                .alarmDefinitionName(alarm.getAlarmDes())
                .alarmLevelName(alarm.getAlarmLevelName())
                .alarmReportTime(DateUtil.formatDateTime(alarm.getAlarmReportTime()))
                .alarmRecoveryTime(DateUtil.formatDateTime(alarm.getAlarmRecoveryTime()))
                .alarmDealUserNickname(dealUserNickname)
                .alarmExplain(alarm.getAlarmExplain())
                .noticeType(noticeTypeEnum.getCode())
                .noticeConfigId(circulationNoticeConfigId)
                .build();
        infoNoticeConfigService.sendInfoNotice(noticeConfigBuilder);
    }

    @Override
    public void maintainSendMessage(AlarmEntity alarmEntity, String responsiblePerson) {
        //获取小程序信息
        SysPermissionEntity permissionEntity = sysPermissionMapper.getAppByAppId(workProperties.getNoticeAppId());
        // 创建dfs服务名，用于推送消息至精致平台
        String serviceId = pushProxyService.getServiceIdByDfsService();
        if (permissionEntity == null || StringUtils.isBlank(serviceId)) {
            return;
        }
        //获取用户
        SysUserEntity userEntity = userService.lambdaQuery().eq(SysUserEntity::getUsername, alarmEntity.getDealName()).one();
        if (userEntity == null) {
            return;
        }
        List<String> userIds = Collections.singletonList(String.valueOf(userEntity.getUsername()));
        if (StringUtils.isNotBlank(responsiblePerson)) {
            SysUserEntity sysUserEntity = userService.lambdaQuery().eq(SysUserEntity::getUsername, responsiblePerson).one();
            responsiblePerson = sysUserEntity == null ? responsiblePerson : sysUserEntity.getNickname();
        }
        //组装消息
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATETIME_FORMAT);
        Date reportTime = alarmEntity.getAlarmReportTime();
        Date recoveryTime = alarmEntity.getAlarmRecoveryTime();
        String reportTimeStr = reportTime == null ? "--" : format.format(reportTime);
        String recoveryTimeStr = recoveryTime == null ? "--" : format.format(recoveryTime);
        String levelName = TargetAlarmLevelEnum.getNameByCode(alarmEntity.getAlarmLevel());
        StringBuilder builder = new StringBuilder();
        builder.append("告警类型:").append(alarmEntity.getAlarmClassifyName()).append(";\n")
                .append("告警级别:").append(levelName).append(";\n")
                .append("设备ID:").append(alarmEntity.getDeviceCode()).append(";\n")
                .append("设备名称:").append(alarmEntity.getDeviceName()).append(";\n")
                .append("告警ID:").append(alarmEntity.getAlarmDefinitionCode()).append(";\n")
                .append("告警名称:").append(alarmEntity.getAlarmDes()).append(";\n")
                .append("告警上报时间:").append(reportTimeStr).append(";\n")
                .append("告警恢复时间:").append(recoveryTimeStr).append(";\n")
                .append("处理人:").append(userEntity.getNickname()).append(";\n")
                .append("维修工单负责人:").append(responsiblePerson).append(";\n");
        //appId,app路由,用户id(List),消息内容
        AppMessageDTO messageDTO = AppMessageDTO.builder()
                .serviceNumId(serviceId)
                .data("#" + permissionEntity.getPath())
                .userIds(userIds)
                .description(AppMessageDTO.getDescriptionByMsg(builder.toString()))
                .build();
        OpenApiDTO openApiDTO = OpenApiDTO.builder()
                .sendReqObject(messageDTO)
                .modelCode(OpenApiEnum.PUSH_MESSAGE_TO_JZ.getModelCode())
                .interfaceCode(OpenApiEnum.PUSH_MESSAGE_TO_JZ.getInterfaceCode())
                .build();
        openApiConfigService.callOpenUrl(openApiDTO);
//        appsInterface.pushMessage(appsService.getToken(), messageDTO);
    }

    /**
     * 恢复告警发送消息
     *
     * @param alarmEntity
     */
    @Override
    public void recoveryAlarmSendMessage(AlarmEntity alarmEntity) {
        //获取小程序信息
        SysPermissionEntity permissionEntity = sysPermissionMapper.getAppByAppId(workProperties.getNoticeAppId());
        // 创建dfs服务名，用于推送消息至精致平台
        String serviceId = pushProxyService.getServiceIdByDfsService();
        if (permissionEntity == null || StringUtils.isBlank(serviceId)) {
            return;
        }
        //获取用户
        SysUserEntity userEntity = userService.lambdaQuery().eq(SysUserEntity::getUsername, alarmEntity.getDealName()).one();
        if (userEntity == null) {
            return;
        }
        List<String> userIds = Collections.singletonList(String.valueOf(userEntity.getUsername()));
        //组装消息
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATETIME_FORMAT);
        Date reportTime = alarmEntity.getAlarmReportTime();
        Date recoveryTime = alarmEntity.getAlarmRecoveryTime();
        String reportTimeStr = reportTime == null ? "--" : format.format(reportTime);
        String recoveryTimeStr = recoveryTime == null ? "--" : format.format(recoveryTime);
        String levelName = TargetAlarmLevelEnum.getNameByCode(alarmEntity.getAlarmLevel());
        StringBuilder builder = new StringBuilder();
        builder.append("告警类型:").append(alarmEntity.getAlarmClassifyName()).append(";\n")
                .append("告警级别:").append(levelName).append(";\n")
                .append("设备ID:").append(alarmEntity.getDeviceCode()).append(";\n")
                .append("设备名称:").append(alarmEntity.getDeviceName()).append(";\n")
                .append("告警ID:").append(alarmEntity.getAlarmDefinitionCode()).append(";\n")
                .append("告警名称:").append(alarmEntity.getAlarmDes()).append(";\n")
                .append("告警上报时间:").append(reportTimeStr).append(";\n")
                .append("告警恢复时间:").append(recoveryTimeStr).append(";\n")
                .append("处理人:").append(userEntity.getNickname()).append(";\n");
        //appId,app路由,用户id(List),消息内容
        AppMessageDTO messageDTO = AppMessageDTO.builder()
                .serviceNumId(serviceId)
                .data("#" + permissionEntity.getPath())
                .userIds(userIds)
                .description(AppMessageDTO.getDescriptionByMsg(builder.toString()))
                .build();
        OpenApiDTO openApiDTO = OpenApiDTO.builder()
                .sendReqObject(messageDTO)
                .modelCode(OpenApiEnum.PUSH_MESSAGE_TO_JZ.getModelCode())
                .interfaceCode(OpenApiEnum.PUSH_MESSAGE_TO_JZ.getInterfaceCode())
                .build();
        openApiConfigService.callOpenUrl(openApiDTO);
//        appsInterface.pushMessage(appsService.getToken(), messageDTO);
    }

    /**
     * 通知获取设备列表
     *
     * @return
     */
    @Override
    public List<DeviceEntity> getDevices(Integer deviceModelId) {
        LambdaQueryWrapper<DeviceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(DeviceEntity::getDeviceId, DeviceEntity::getDeviceName, DeviceEntity::getModelId)
                .eq(DeviceEntity::getModelId, deviceModelId);
        return deviceService.list(wrapper);
    }

    /**
     * 通知获取告警定义列表
     *
     * @return
     */
    @Override
    public List<AlarmDefinitionEntity> geAlarmDefinitions() {
        LambdaQueryWrapper<AlarmDefinitionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(AlarmDefinitionEntity::getId, AlarmDefinitionEntity::getAlarmDefinitionCode, AlarmDefinitionEntity::getAlarmDefinitionName);
        return alarmDefinitionMapper.selectList(wrapper);
    }

    /**
     * 获取用户列表
     *
     * @return
     */
    @Override
    public List<UserVo> getUserList() {
        return userService.getListWithRole();
    }

    @Override
    @Async
    public void batchRecoveryAlarmSendMessage(List<AlarmEntity> list, String dealName) {
        //获取小程序信息
        SysPermissionEntity permissionEntity = sysPermissionMapper.getAppByAppId(workProperties.getNoticeAppId());
        // 创建dfs服务名，用于推送消息至精致平台
        String serviceId = pushProxyService.getServiceIdByDfsService();
        if (permissionEntity == null || StringUtils.isBlank(serviceId)) {
            return;
        }
        //获取用户
        SysUserEntity userEntity = userService.lambdaQuery().eq(SysUserEntity::getUsername, dealName).one();
        if (userEntity == null) {
            return;
        }
        List<String> userIds = Collections.singletonList(String.valueOf(userEntity.getUsername()));
        //组装消息
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATETIME_FORMAT);
        StringBuilder builder = new StringBuilder();
        for (AlarmEntity alarmEntity : list) {
            Date reportTime = alarmEntity.getAlarmReportTime();
            Date recoveryTime = alarmEntity.getAlarmRecoveryTime();
            String reportTimeStr = reportTime == null ? "--" : format.format(reportTime);
            String recoveryTimeStr = recoveryTime == null ? "--" : format.format(recoveryTime);
            String levelName = TargetAlarmLevelEnum.getNameByCode(alarmEntity.getAlarmLevel());
            builder.append("告警类型:").append(alarmEntity.getAlarmClassifyName()).append(";\n")
                    .append("告警级别:").append(levelName).append(";\n")
                    .append("设备ID:").append(alarmEntity.getDeviceCode()).append(";\n")
                    .append("设备名称:").append(alarmEntity.getDeviceName()).append(";\n")
                    .append("告警ID:").append(alarmEntity.getAlarmDefinitionCode()).append(";\n")
                    .append("告警名称:").append(alarmEntity.getAlarmDes()).append(";\n")
                    .append("告警上报时间:").append(reportTimeStr).append(";\n")
                    .append("告警恢复时间:").append(recoveryTimeStr).append(";\n")
                    .append("处理人:").append(userEntity.getNickname()).append(";\n");
        }
        //appId,app路由,用户id(List),消息内容
        AppMessageDTO messageDTO = AppMessageDTO.builder()
                .serviceNumId(serviceId)
                .data("#" + permissionEntity.getPath())
                .userIds(userIds)
                .description(AppMessageDTO.getDescriptionByMsg(builder.toString()))
                .build();
        OpenApiDTO openApiDTO = OpenApiDTO.builder()
                .sendReqObject(messageDTO)
                .modelCode(OpenApiEnum.PUSH_MESSAGE_TO_JZ.getModelCode())
                .interfaceCode(OpenApiEnum.PUSH_MESSAGE_TO_JZ.getInterfaceCode())
                .build();
        openApiConfigService.callOpenUrl(openApiDTO);
//        appsInterface.pushMessage(appsService.getToken(), messageDTO);
    }

}
