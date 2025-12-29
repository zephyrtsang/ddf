package com.yelink.dfs.service.impl.notice;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Tuple;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.notice.NoticeLimitScopeEnum;
import com.yelink.dfs.constant.notice.NoticeMessagePlaceholder;
import com.yelink.dfs.constant.notice.NoticeMethodEnum;
import com.yelink.dfs.constant.notice.NoticeStateEnum;
import com.yelink.dfs.constant.notice.NoticeTriggerModeEnum;
import com.yelink.dfs.entity.alarm.dto.UserVo;
import com.yelink.dfs.entity.notice.InfoNoticeConfigEntity;
import com.yelink.dfs.entity.notice.InfoNoticeContactEntity;
import com.yelink.dfs.entity.notice.InfoNoticeDefectEntity;
import com.yelink.dfs.entity.notice.InfoNoticeInspectProcessEntity;
import com.yelink.dfs.entity.notice.InfoNoticeInspectTypeEntity;
import com.yelink.dfs.entity.notice.InfoNoticeLineEntity;
import com.yelink.dfs.entity.notice.InfoNoticeProcedureEntity;
import com.yelink.dfs.entity.notice.NoticeFieldInfoEntity;
import com.yelink.dfs.entity.notice.NoticeLevelRelationConfigEntity;
import com.yelink.dfs.entity.notice.NoticeTypePlaceholderEntity;
import com.yelink.dfs.entity.notice.dto.NoticeConfigExportExcelDTO;
import com.yelink.dfs.entity.user.SysRoleEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.notice.InfoNoticeConfigMapper;
import com.yelink.dfs.open.v1.aksk.dto.OpenApiDTO;
import com.yelink.dfs.open.v1.notice.dto.InfoNoticeConfigInsertDTO;
import com.yelink.dfs.open.v1.notice.dto.RoleUserDTO;
import com.yelink.dfs.service.app.JingZhiService;
import com.yelink.dfs.service.notice.InfoNoticeConfigService;
import com.yelink.dfs.service.notice.InfoNoticeContactService;
import com.yelink.dfs.service.notice.InfoNoticeDefectService;
import com.yelink.dfs.service.notice.InfoNoticeInspectProcessService;
import com.yelink.dfs.service.notice.InfoNoticeInspectTypeService;
import com.yelink.dfs.service.notice.InfoNoticeLineService;
import com.yelink.dfs.service.notice.InfoNoticeProcedureService;
import com.yelink.dfs.service.notice.InfoNoticeRecordService;
import com.yelink.dfs.service.notice.NoticeFieldInfoService;
import com.yelink.dfs.service.notice.NoticeLevelRelationConfigService;
import com.yelink.dfs.service.notice.NoticeTypePlaceholderService;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfs.service.user.SysRoleService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.OpenApiEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.notice.NoticeTypeEnum;
import com.yelink.dfscommon.dto.AppMessageDTO;
import com.yelink.dfscommon.dto.AppMessageDataV2DTO;
import com.yelink.dfscommon.dto.AppMessageV2DTO;
import com.yelink.dfscommon.dto.SheetExportDataDTO;
import com.yelink.dfscommon.dto.dfs.NoticeConfigBuilder;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.inner.common.PushProxyService;
import com.yelink.inner.service.KafkaWebSocketPublisher;
import com.yelink.notice.constant.TopicEnum;
import com.yelink.notice.entity.MessageContent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.servlet.http.HttpServletResponse;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service
 *
 * @author xiong
 * @Date 2021-08-18 16:12
 */
@Slf4j
@Service
@AllArgsConstructor
public class InfoNoticeConfigServiceImpl extends ServiceImpl<InfoNoticeConfigMapper, InfoNoticeConfigEntity> implements InfoNoticeConfigService {

    private SysUserService userService;
    private InfoNoticeContactService infoNoticeContactService;
    private InfoNoticeLineService infoNoticeLineService;
    private InfoNoticeDefectService infoNoticeDefectService;
    private InfoNoticeProcedureService infoNoticeProcedureService;
    private InfoNoticeInspectTypeService infoNoticeInspectTypeService;
    private InfoNoticeInspectProcessService infoNoticeInspectProcessService;
    private PushProxyService pushProxyService;
    private RedisTemplate redisTemplate;
    private NoticeLevelRelationConfigService noticeLevelRelationConfigService;
    private InfoNoticeRecordService infoNoticeRecordService;
    private OpenApiConfigService openApiConfigService;
    private KafkaWebSocketPublisher kafkaWebSocketPublisher;
    private NoticeTypePlaceholderService typePlaceholderService;
    private NoticeFieldInfoService noticeFieldInfoService;
    private SysRoleService roleService;
    private JingZhiService jingZhiService;


    private static final Pattern PATTERN = Pattern.compile("\\{(.*?)\\}");


    /**
     * 获取配置列表
     *
     * @param current
     * @param size
     * @return
     */
    @Override
    public Page<InfoNoticeConfigEntity> getList(Integer current, Integer size, String noticeType, Integer state) {
        current = current == null ? 1 : current;
        size = size == null ? Integer.MAX_VALUE : size;
        LambdaQueryWrapper<InfoNoticeConfigEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.isNotBlank(noticeType), InfoNoticeConfigEntity::getNoticeType, noticeType)
                .eq(state != null, InfoNoticeConfigEntity::getState, state);
        Page<InfoNoticeConfigEntity> page = this.page(new Page<>(current, size), wrapper);
        List<InfoNoticeConfigEntity> list = page.getRecords();
        setNameAndState(list);
        return page;
    }

    @Override
    public List<InfoNoticeConfigEntity> getListByNoticeType(List<String> noticeTypeList) {
        LambdaQueryWrapper<InfoNoticeConfigEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(!CollectionUtil.isEmpty(noticeTypeList), InfoNoticeConfigEntity::getNoticeType, noticeTypeList);
        List<InfoNoticeConfigEntity> result = this.list(wrapper);
        setNameAndState(result);
        return result;
    }

    private void setNameAndState(List<InfoNoticeConfigEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        // 查询消息通知关联的数据
        List<Integer> configIds = list.stream().map(InfoNoticeConfigEntity::getId).collect(Collectors.toList());
        List<InfoNoticeLineEntity> lines = infoNoticeLineService.lambdaQuery()
                .in(InfoNoticeLineEntity::getConfigId, configIds).list();
        List<InfoNoticeDefectEntity> defects = infoNoticeDefectService.lambdaQuery()
                .in(InfoNoticeDefectEntity::getConfigId, configIds).list();
        List<InfoNoticeProcedureEntity> procedures = infoNoticeProcedureService.lambdaQuery()
                .in(InfoNoticeProcedureEntity::getConfigId, configIds).list();
        List<InfoNoticeInspectTypeEntity> inspectTypes = infoNoticeInspectTypeService.lambdaQuery()
                .in(InfoNoticeInspectTypeEntity::getConfigId, configIds).list();
        List<InfoNoticeInspectProcessEntity> inspectProcesses = infoNoticeInspectProcessService.lambdaQuery()
                .in(InfoNoticeInspectProcessEntity::getConfigId, configIds).list();
        // 查询消息发送人和接收人
        Map<Integer, List<InfoNoticeContactEntity>> receiveContactMap = infoNoticeContactService.getReceiveContacts(configIds)
                .stream().collect(Collectors.groupingBy(InfoNoticeContactEntity::getConfigId));
        Map<Integer, List<InfoNoticeContactEntity>> sendContactMap = infoNoticeContactService.getSendContacts(configIds)
                .stream().collect(Collectors.groupingBy(InfoNoticeContactEntity::getConfigId));
        Map<Integer, List<InfoNoticeLineEntity>> lineMap = lines.stream()
                .collect(Collectors.groupingBy(InfoNoticeLineEntity::getConfigId));
        Map<Integer, List<InfoNoticeDefectEntity>> defectMap = defects.stream()
                .collect(Collectors.groupingBy(InfoNoticeDefectEntity::getConfigId));
        Map<Integer, List<InfoNoticeProcedureEntity>> procedureMap = procedures.stream()
                .collect(Collectors.groupingBy(InfoNoticeProcedureEntity::getConfigId));
        Map<Integer, List<InfoNoticeInspectTypeEntity>> inspectTypeMap = inspectTypes.stream()
                .collect(Collectors.groupingBy(InfoNoticeInspectTypeEntity::getConfigId));
        Map<Integer, List<InfoNoticeInspectProcessEntity>> inspectProcessMap = inspectProcesses.stream()
                .collect(Collectors.groupingBy(InfoNoticeInspectProcessEntity::getConfigId));
        List<SysUserEntity> sysUserEntities = userService.selectList();
        Map<String, String> nickNames = sysUserEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        // 赋值
        for (InfoNoticeConfigEntity entity : list) {
            Integer id = entity.getId();
            entity.setContacts(receiveContactMap.get(id));
            entity.setSendContacts(sendContactMap.get(id));
            entity.setLines(lineMap.get(id));
            entity.setDefects(defectMap.get(id));
            entity.setProcedures(procedureMap.get(id));
            entity.setInspectTypes(inspectTypeMap.get(id));
            entity.setInspectProcesses(inspectProcessMap.get(id));
            entity.setStateName(NoticeStateEnum.getNameByCode(entity.getState()));
            entity.setNoticeMethodName(NoticeMethodEnum.getNameByCode(entity.getNoticeMethod()));
            entity.setLimitScopeName(NoticeLimitScopeEnum.getNameByCode(entity.getLimitScope()));
            entity.setTriggerModeName(NoticeTriggerModeEnum.getNameByCode(entity.getTriggerMode()));
            entity.setIsNoticeRepeatName(entity.getIsNoticeRepeat() ? Constant.TRUE : Constant.FALSE);
            entity.setCreateByNickName(nickNames.getOrDefault(entity.getCreateBy(), entity.getCreateBy()));
            entity.setUpdateByNickName(nickNames.getOrDefault(entity.getUpdateBy(), entity.getUpdateBy()));
        }
        setNoticeTypeName(list);
    }

    private void setNoticeTypeName(List<InfoNoticeConfigEntity> list) {
        List<String> noticeTypes = list.stream().map(InfoNoticeConfigEntity::getNoticeType).collect(Collectors.toList());
        List<NoticeLevelRelationConfigEntity> levels = CollectionUtils.isEmpty(noticeTypes)? Collections.emptyList() : noticeLevelRelationConfigService.lambdaQuery().in(NoticeLevelRelationConfigEntity::getCode, noticeTypes).list();
        Map<String, NoticeLevelRelationConfigEntity> levelMap = levels.stream().collect(Collectors.toMap(NoticeLevelRelationConfigEntity::getCode, Function.identity()));
        for (InfoNoticeConfigEntity config : list) {
            NoticeLevelRelationConfigEntity level = levelMap.get(config.getNoticeType());
            if(level!= null) {
                config.setNoticeTypeName(level.getName());
            }
        }
    }


    @Override
    public void addConfig(InfoNoticeConfigEntity entity) {
        checkConfig(entity);
        InfoNoticeConfigEntity config = getConfigByName(entity.getConfigName());
        if (config != null) {
            throw new ResponseException("配置名称已重复");
        }
        entity.formatNoticeDetail();
        this.save(entity);
        // 绑定关联表数据
        bindInfoNoticeRelatedData(entity);
    }

    private InfoNoticeConfigEntity getConfigByName(String configName) {
        if (StringUtils.isBlank(configName)) {
            return null;
        }
        return this.lambdaQuery().eq(InfoNoticeConfigEntity::getConfigName, configName)
                .one();
    }

    /**
     * 修改配置
     *
     * @param entity
     */
    @Override
    public void updateConfig(InfoNoticeConfigEntity entity) {
        checkConfig(entity);
        InfoNoticeConfigEntity config = getConfigByName(entity.getConfigName());
        if (config != null && !config.getId().equals(entity.getId())) {
            throw new ResponseException("配置名称已重复");
        }
        entity.formatNoticeDetail();
        this.updateById(entity);
        Integer configId = entity.getId();
        // 针对数据为空的，需要刷新到数据库
        this.lambdaUpdate().eq(InfoNoticeConfigEntity::getId, configId)
                .set(InfoNoticeConfigEntity::getFrequency, entity.getFrequency())
                .set(InfoNoticeConfigEntity::getMaxRepeatNotice, entity.getMaxRepeatNotice())
                .set(InfoNoticeConfigEntity::getRemark, entity.getRemark())
                .update();
        // 重新绑定关联表数据
        removeInfoNoticeRelatedData(configId);
        // 绑定关联表数据
        bindInfoNoticeRelatedData(entity);
    }

    /**
     * 绑定关联表数据
     */
    private void bindInfoNoticeRelatedData(InfoNoticeConfigEntity entity) {
        // 添加消息通知接收方
        infoNoticeContactService.addContacts(entity.getId(), entity.getContacts());
        // 添加消息通知发送方
        infoNoticeContactService.addSendContacts(entity.getId(), entity.getSendContacts());
        infoNoticeLineService.addLines(entity.getId(), entity.getLines());
        infoNoticeDefectService.addDefects(entity.getId(), entity.getDefects());
        infoNoticeProcedureService.addProcedures(entity.getId(), entity.getProcedures());
        infoNoticeInspectTypeService.addInspectTypes(entity.getId(), entity.getInspectTypes());
        infoNoticeInspectProcessService.addInspectProcesses(entity.getId(), entity.getInspectProcesses());
    }

    private void checkConfig(InfoNoticeConfigEntity entity) {
        String configName = entity.getConfigName();
        if (StringUtils.isBlank(configName)) {
            throw new ResponseException("配置名称不可以为空");
        }
        if (CollectionUtils.isEmpty(entity.getContacts()) && StringUtils.isBlank(entity.getContactRoles())) {
            throw new ResponseException("接收人员/组不可以为空");
        }
        Integer noticeMethod = entity.getNoticeMethod();
        if (noticeMethod == null) {
            throw new ResponseException("通知方式不可为空");
        }
        NoticeMethodEnum noticeMethodEnum = NoticeMethodEnum.getByCode(noticeMethod);
        if (noticeMethodEnum == null) {
            throw new ResponseException("通知方式格式不正确");
        }
        // 一般工位机
        if (noticeMethodEnum == NoticeMethodEnum.LOCATION_MACHINE) {
            String limitScope = entity.getLimitScope();
            if (StringUtils.isBlank(limitScope)) {
                throw new ResponseException("通知方式为：'工位机消息'时,限制范围不可以为空");
            }
            if (NoticeLimitScopeEnum.getByCode(limitScope) == null) {
                throw new ResponseException("限制范围格式不正确");
            }
        } else {
            entity.setLimitScope(null);
        }

        String noticeType = entity.getNoticeType();
        if (StringUtils.isBlank(noticeType)) {
            throw new ResponseException("消息类型不可为空");
        }

    }

    /**
     * 获取详情
     *
     * @param id
     * @return
     */
    @Override
    public InfoNoticeConfigEntity getDetail(Integer id) {
        InfoNoticeConfigEntity entity = this.getById(id);
        if (entity == null) {
            return null;
        }
        // 设置关联表数据
        List<InfoNoticeContactEntity> receiveContacts = infoNoticeContactService.getReceiveContacts(Stream.of(id).collect(Collectors.toList()));
        List<InfoNoticeContactEntity> sendContacts = infoNoticeContactService.getSendContacts(Stream.of(id).collect(Collectors.toList()));
        List<InfoNoticeLineEntity> lines = infoNoticeLineService.getByConfigId(id);
        List<InfoNoticeDefectEntity> defects = infoNoticeDefectService.getByConfigId(id);
        List<InfoNoticeProcedureEntity> procedures = infoNoticeProcedureService.getByConfigId(id);
        List<InfoNoticeInspectTypeEntity> inspectTypes = infoNoticeInspectTypeService.getByConfigId(id);
        List<InfoNoticeInspectProcessEntity> inspectProcesses = infoNoticeInspectProcessService.getByConfigId(id);
        entity.setContacts(receiveContacts);
        entity.setSendContacts(sendContacts);
        entity.setLines(lines);
        entity.setDefects(defects);
        entity.setProcedures(procedures);
        entity.setInspectTypes(inspectTypes);
        entity.setInspectProcesses(inspectProcesses);
        // 回显数据
        entity.setStateName(NoticeStateEnum.getNameByCode(entity.getState()));
        entity.setNoticeMethodName(NoticeMethodEnum.getNameByCode(entity.getNoticeMethod()));
        entity.setLimitScopeName(NoticeLimitScopeEnum.getNameByCode(entity.getLimitScope()));
        entity.setTriggerModeName(NoticeTriggerModeEnum.getNameByCode(entity.getTriggerMode()));
        entity.setIsNoticeRepeatName(entity.getIsNoticeRepeat() ? Constant.TRUE : Constant.FALSE);
        setNoticeTypeName(Collections.singletonList(entity));
        return entity;
    }

    /**
     * 删除config
     *
     * @param id
     */
    @Override
    public void removeConfigById(Integer id) {
        InfoNoticeConfigEntity entity = this.getById(id);
        Integer state = entity.getState();
        if (NoticeStateEnum.ENABLE.getCode().equals(state)) {
            throw new ResponseException("启用状态不可删除");
        }
        this.removeById(id);
        // 删除消息通知关联的数据
        removeInfoNoticeRelatedData(id);
    }

    /**
     * 删除消息通知关联的数据
     */
    private void removeInfoNoticeRelatedData(Integer configId) {
        infoNoticeContactService.removeByConfigId(configId);
        infoNoticeLineService.removeByConfigId(configId);
        infoNoticeDefectService.removeByConfigId(configId);
        infoNoticeProcedureService.removeByConfigId(configId);
        infoNoticeInspectTypeService.removeByConfigId(configId);
        infoNoticeInspectProcessService.removeByConfigId(configId);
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


    /**
     * 获取配置并发送消息
     *
     * @param builder
     */
    @Async
    @Override
    public void sendInfoNotice(NoticeConfigBuilder builder) {
        String noticeType = builder.getNoticeType();
        //无消息类型
        if (StringUtils.isBlank(noticeType)) {
            return;
        }

        //查询配置
        List<InfoNoticeConfigEntity> configEntities = this.lambdaQuery()
                .eq(InfoNoticeConfigEntity::getState, NoticeStateEnum.ENABLE.getCode())
                .eq(Objects.nonNull(builder.getNoticeConfigId()), InfoNoticeConfigEntity::getId, builder.getNoticeConfigId())
                .eq(StringUtils.isNotBlank(builder.getInfoNoticeName()), InfoNoticeConfigEntity::getConfigName, builder.getInfoNoticeName())
                .eq(InfoNoticeConfigEntity::getNoticeType, noticeType)
                .list();
        if (CollectionUtils.isEmpty(configEntities)) {
            return;
        }
        //获取消息接收和发送人
        List<Integer> configIds = configEntities.stream().map(InfoNoticeConfigEntity::getId).collect(Collectors.toList());
        Map<Integer, List<InfoNoticeContactEntity>> receiveContactMap = infoNoticeContactService.getReceiveContacts(configIds)
                .stream().collect(Collectors.groupingBy(InfoNoticeContactEntity::getConfigId));
        Map<Integer, List<InfoNoticeContactEntity>> sendContactMap = infoNoticeContactService.getSendContacts(configIds)
                .stream().collect(Collectors.groupingBy(InfoNoticeContactEntity::getConfigId));
        // 节点
        List<NoticeLevelRelationConfigEntity> relations = noticeLevelRelationConfigService.list();
        Map<String, NoticeLevelRelationConfigEntity> relationCodeMap = relations.stream().collect(Collectors.toMap(NoticeLevelRelationConfigEntity::getCode, Function.identity()));
        // 创建dfs服务名，用于推送消息至精制平台
        String defaultAppId = pushProxyService.getServiceIdByDfsService();

        for (InfoNoticeConfigEntity configEntity : configEntities) {
            configEntity.setRedisKey(builder.getRedisKey());
            //判断是否需要发送消息
            List<InfoNoticeContactEntity> sendContacts = sendContactMap.get(configEntity.getId());
            if (!isSendMessage(builder, sendContacts)) {
                continue;
            }
            // 获取需要通知的人员
            List<InfoNoticeContactEntity> receiveContacts = receiveContactMap.get(configEntity.getId());
            //没有传入通知人员是用默认
            List<String> usernames = builder.getUsernames();
            if (CollectionUtils.isEmpty(usernames)) {
                usernames = receiveContacts.stream().map(InfoNoticeContactEntity::getUserName).collect(Collectors.toList());
            }
            // 通知节点
            NoticeLevelRelationConfigEntity relation = relationCodeMap.get(configEntity.getNoticeType());
            List<AppMessageV2DTO.ContentInfo> description = configEntity.getNoticeDetailList().stream().filter(Objects::nonNull).map(e -> AppMessageV2DTO.ContentInfo.builder()
                    .label(e.getLabel())
                    // 替换占位符
                    .description(replaceMessage(e.getValue(), builder))
                    .build()
            ).collect(Collectors.toList());
            String serviceNumId = builder.getAppId();
            if (StringUtils.isBlank(serviceNumId) && StringUtils.isNotBlank(builder.getApplicationId())) {
                serviceNumId = jingZhiService.getAppid(builder.getApplicationId());
            }
            if (StringUtils.isBlank(serviceNumId)) {
                serviceNumId = defaultAppId;
            }
            // 通知详情 用占位符来
            AppMessageV2DTO v2DTO = AppMessageV2DTO.builder()
                    .serviceNumId(serviceNumId)
                    .contentTitle(configEntity.getNoticeContent())
                    .keyMessage(Optional.of(relation).map(NoticeLevelRelationConfigEntity::getName).orElse("新消息通知"))
                    .description(description)
                    .userIds(usernames)
                    .build();
            if (CollectionUtils.isEmpty(builder.getApps())) {
                // 找到业务主体小程序id
                String applicationId = getApplicationId(relationCodeMap, configEntity.getNoticeType(), new HashSet<>());
                if(StringUtils.isNotBlank(applicationId)) {
                    // ?id=1&name=123
                    String urlParam = null;
                    if (!CollectionUtils.isEmpty(builder.getUrlParam())) {
                        List<String> kvs = new ArrayList<>();
                        for (Map.Entry<String, String> entry : builder.getUrlParam().entrySet()) {
                            if (StringUtils.isNotBlank(entry.getValue())) {
                                kvs.add(entry.getKey() + "=" + entry.getValue());
                            }
                        }
                        urlParam = "?" + String.join("&", kvs);
                    }
                    v2DTO.setApps(Collections.singletonList(AppMessageDataV2DTO.builder()
                            .applicationId(applicationId)
                            .data(urlParam)
                            .build()
                    ));
                }
            } else {
                v2DTO.setApps(builder.getApps());
            }
            sendMessageV2(v2DTO);

        }
    }

    private String getApplicationId(Map<String, NoticeLevelRelationConfigEntity> map, String code, Set<String> checkedSet) {
        // 防止死循环
        if(checkedSet.contains(code)) {
            return null;
        }
        NoticeLevelRelationConfigEntity relation = map.get(code);
        if(relation == null) {
            return null;
        }
        checkedSet.add(code);
        if(StringUtils.isNotBlank(relation.getApplicationId())) {
            return relation.getApplicationId();
        }
        // 递归：自己的找不到则找父类
        return getApplicationId(map, relation.getParentCode(), checkedSet);
    }

    /**
     * 获取配置并发送消息
     *
     * @param builder
     */
    @Async
    @Override
    public void sendInfoNoticeAppointUsernam(NoticeConfigBuilder builder, List<String> userNames) {
        String noticeType = builder.getNoticeType();
        //无消息类型
        if (StringUtils.isBlank(noticeType)) {
            return;
        }
        //查询配置
        List<InfoNoticeConfigEntity> configEntities = this.lambdaQuery()
                .eq(InfoNoticeConfigEntity::getState, NoticeStateEnum.ENABLE.getCode())
                .eq(InfoNoticeConfigEntity::getNoticeType, noticeType)
                .list();
        if (CollectionUtils.isEmpty(configEntities)) {
            return;
        }
        //获取消息接收和发送人
        List<Integer> configIds = configEntities.stream().map(InfoNoticeConfigEntity::getId).collect(Collectors.toList());
        Map<Integer, List<InfoNoticeContactEntity>> sendContactMap = infoNoticeContactService.getSendContacts(configIds)
                .stream().collect(Collectors.groupingBy(InfoNoticeContactEntity::getConfigId));
        for (InfoNoticeConfigEntity configEntity : configEntities) {
            configEntity.setRedisKey(builder.getRedisKey());
            //替换占位符
            String message = replaceMessage(configEntity.getNoticeContent(), builder);
            //判断是否需要发送消息
            List<InfoNoticeContactEntity> sendContacts = sendContactMap.get(configEntity.getId());
            Boolean sendMessage = isSendMessage(builder, sendContacts);
            if (!sendMessage) {
                continue;
            }
            String typeName = NoticeTypeEnum.getNameByCode(configEntity.getNoticeType());

            //发送消息
            sendMessage(userNames, typeName + ":" + message, configEntity.getNoticeType(), null);
        }
    }

    /**
     * 判断是否需要发送消息
     */
    private Boolean isSendMessage(NoticeConfigBuilder builder, List<InfoNoticeContactEntity> sendContacts) {
        // 如果消息发送方不为空，需要判断该人员是否包含在消息配置中
        if (StringUtils.isNotBlank(builder.getSendUsername()) && !CollectionUtils.isEmpty(sendContacts)) {
            List<String> sendContactNames = sendContacts.stream().map(InfoNoticeContactEntity::getUserName).collect(Collectors.toList());
            if (!sendContactNames.contains(builder.getSendUsername())) {
                return false;
            }
        }
        return true;
        // 如果消息配置关联了工序和制造单元，则需要限制
        //if (builder.getLineId() != null) {
        //    List<InfoNoticeLineEntity> noticeLineEntities = infoNoticeLineService.lambdaQuery()
        //            .eq(InfoNoticeLineEntity::getConfigId, configEntity.getId()).list();
        //    List<Integer> lineIds = noticeLineEntities.stream().map(InfoNoticeLineEntity::getLineId).collect(Collectors.toList());
        //    if (!CollectionUtils.isEmpty(lineIds) && !lineIds.contains(builder.getLineId())) {
        //        return false;
        //    }
        //}
        //if (StringUtils.isNotBlank(builder.getProcedureId())) {
        //    List<InfoNoticeProcedureEntity> noticeProcedureEntities = infoNoticeProcedureService.lambdaQuery()
        //            .eq(InfoNoticeProcedureEntity::getConfigId, configEntity.getId()).list();
        //    List<Integer> configProcedureIds = noticeProcedureEntities.stream().map(InfoNoticeProcedureEntity::getProcedureId).collect(Collectors.toList());
        //    List<Integer> sendProcedureIds = Arrays.stream(builder.getProcedureId().split(Constant.SEP)).map(o -> Integer.parseInt(o)).collect(Collectors.toList());
        //    //工单有多道工序，如果与消息配置的多道工序没有交集则不发送
        //    if (!CollectionUtils.containsAny(configProcedureIds, sendProcedureIds)) {
        //        return false;
        //    }
        //}

        // 根据消息通知记录及消息通知配置，判断是否允许发送消息
        //Boolean sendMsg = infoNoticeRecordService.isSendMsg(configEntity, message);
        //if (!sendMsg) {
        //    return false;
        //}
        //// 没有设置频率的可以直接发
        //if (frequency == null) {
        //    return true;
        //}
        //long minutes = (long) (frequency * 60);
        //String key = noticeType + "_" + id + "_" + configEntity.getRedisKey();
        //return redisTemplate.opsForValue().setIfAbsent("CIRCULATION_NOTICE_" + key, key, minutes, TimeUnit.MINUTES);
    }

    @Override
    @Async
    public void sendMessage(List<String> usernames, String message, String noticeType, String contentTitle) {
        if (CollectionUtils.isEmpty(usernames) || StringUtils.isBlank(message)) {
            return;
        }
        // 去重
        usernames = usernames.stream().distinct().collect(Collectors.toList());
        // 创建dfs服务名，用于推送消息至精致平台
        String serviceId = pushProxyService.getServiceIdByDfsService();
        //appId,app路由,username(List),消息内容
        AppMessageDTO messageDTO = AppMessageDTO.builder()
                .serviceNumId(serviceId)
                .contentTitle(contentTitle)
                .data(Constant.DFS_SERVICE_NICK_NAME)
                .userIds(usernames)
                .description(AppMessageDTO.getDescriptionByMsg(message))
                .build();
        log.info("给" + usernames + "发送消息:" + message);
        OpenApiDTO openApiDTO = OpenApiDTO.builder()
                .sendReqObject(messageDTO)
                .modelCode(OpenApiEnum.PUSH_MESSAGE_TO_JZ.getModelCode())
                .interfaceCode(OpenApiEnum.PUSH_MESSAGE_TO_JZ.getInterfaceCode())
                .build();
        openApiConfigService.callOpenUrl(openApiDTO);
//        appsInterface.pushMessage(appsService.getToken(), messageDTO);
        // 新增or更新消息通知记录
        infoNoticeRecordService.insertOrUpdateInfoRecord(noticeType, message);
        //同步给工位机发一份
        kafkaWebSocketPublisher.sendMessage(TopicEnum.JIN_ZHI_DFS_TOPIC.getTopic(), MessageContent.builder()
                        .time(new Date())
                        .message(message)
                        .build(),
                usernames);
    }

    @Override
    @Async
    public void sendMessage(List<String> usernames, String message, String appId, Map<String, String> urlParam, String contentTitle) {
        if (CollectionUtils.isEmpty(usernames) || StringUtils.isBlank(message)) {
            return;
        }
        // 去重
        usernames = usernames.stream().distinct().collect(Collectors.toList());
        String urlParamStr = urlParam == null ? "" :
                "?" + urlParam.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).collect(Collectors.joining("&"));
        AppMessageDTO messageDTO = AppMessageDTO.builder()
                .serviceNumId(appId)
                .contentTitle(contentTitle)
                .data(urlParamStr)
                .userIds(usernames)
                .description(AppMessageDTO.getDescriptionByMsg(message))
                .build();
        OpenApiDTO openApiDTO = OpenApiDTO.builder()
                .sendReqObject(messageDTO)
                .modelCode(OpenApiEnum.PUSH_MESSAGE_TO_JZ.getModelCode())
                .interfaceCode(OpenApiEnum.PUSH_MESSAGE_TO_JZ.getInterfaceCode())
                .build();
        // 发送精制
        openApiConfigService.callOpenUrl(openApiDTO);
        // 消息通知记录
        infoNoticeRecordService.insertOrUpdateInfoRecord(null, message);
    }

    @Override
    @Async
    public void sendMessageV2(AppMessageV2DTO dto) {
        if(StringUtils.isBlank(dto.getServiceNumId())) {
            log.warn("服务号账号为空");
            return;
        }
        if(StringUtils.isBlank(dto.getContentTitle())) {
            log.warn("消息标题为空");
            return;
        }
        OpenApiDTO openApiDTO = OpenApiDTO.builder()
                .sendReqObject(dto)
                .modelCode(OpenApiEnum.PUSH_MESSAGE_TO_JZ_V2.getModelCode())
                .interfaceCode(OpenApiEnum.PUSH_MESSAGE_TO_JZ_V2.getInterfaceCode())
                .build();
        // 发送精制
        openApiConfigService.callOpenUrl(openApiDTO);
        // 消息通知记录
        infoNoticeRecordService.insertOrUpdateInfoRecord(null, dto.buildMsg());
    }

    @Override
    public List<NoticeLevelRelationConfigEntity> getLevelTree() {
        // 获取所有的消息通知类型
        List<NoticeLevelRelationConfigEntity> configEntities = noticeLevelRelationConfigService.list();
        Map<String, List<NoticeLevelRelationConfigEntity>> childrenMap = configEntities.stream().filter(o -> StringUtils.isNotBlank(o.getParentCode())).collect(Collectors.groupingBy(NoticeLevelRelationConfigEntity::getParentCode));
        List<NoticeLevelRelationConfigEntity> parentCodeList = configEntities.stream().filter(o -> StringUtils.isBlank(o.getParentCode())).collect(Collectors.toList());
        for (NoticeLevelRelationConfigEntity configEntity : parentCodeList) {
            List<NoticeLevelRelationConfigEntity> childrenConfigList = childrenMap.get(configEntity.getCode());
            configEntity.setChildren(childrenConfigList);
        }
        return parentCodeList;
    }

    @Override
    public List<CommonType> getPlaceholders(String noticeType) {
        List<CommonType> list = new ArrayList<>();
        if (StringUtils.isNotBlank(noticeType)) {
            List<NoticeTypePlaceholderEntity> entities = typePlaceholderService.lambdaQuery()
                    .eq(NoticeTypePlaceholderEntity::getNoticeTypeCode, noticeType).list();
            entities.forEach(o -> list.add(CommonType.builder().name(o.getPlaceholder()).build()));
            return list;
        }
        // 不传默认获取所有
        NoticeMessagePlaceholder[] values = NoticeMessagePlaceholder.values();
        for (NoticeMessagePlaceholder anEnum : values) {
            list.add(CommonType.builder().name(anEnum.getName()).build());
        }
        return list;
    }

    @Override
    public List<CommonType> getThirdPartyPlaceholders(String noticeType) {
        List<CommonType> list = new ArrayList<>();
        if (StringUtils.isNotBlank(noticeType)) {
            NoticeLevelRelationConfigEntity configEntity = noticeLevelRelationConfigService.lambdaQuery().eq(NoticeLevelRelationConfigEntity::getCode, noticeType).one();
            if (StringUtils.isBlank(configEntity.getThirdPartyConfPlaceholder())) {
                return list;
            }
            List<String> placeholders = Arrays.asList(configEntity.getThirdPartyConfPlaceholder().split(Constant.SEP));
            placeholders.forEach(o -> list.add(CommonType.builder().name(o).build()));
            return list;
        }
        // 不传默认则返回空
        return list;
    }

    @Override
    public void exportNoticeConfig(HttpServletResponse response) {
        List<InfoNoticeConfigEntity> noticeConfigEntities = this.list();
        // 名称转换
        setNameAndState(noticeConfigEntities);
        // 转换为DTO
        List<NoticeConfigExportExcelDTO> exportExcelDTOS = JacksonUtil.convertArray(noticeConfigEntities, NoticeConfigExportExcelDTO.class);
        for (NoticeConfigExportExcelDTO exportExcelDTO : exportExcelDTOS) {
            String contactNames = CollectionUtils.isEmpty(exportExcelDTO.getContacts()) ? "" : exportExcelDTO.getContacts().stream().map(InfoNoticeContactEntity::getNickName).filter(StringUtils::isNotBlank).collect(Collectors.joining(Constant.SEP));
            exportExcelDTO.setContactName(contactNames);
            String lineNames = CollectionUtils.isEmpty(exportExcelDTO.getLines()) ? "" : exportExcelDTO.getLines().stream().map(InfoNoticeLineEntity::getLineName).filter(StringUtils::isNotBlank).collect(Collectors.joining(Constant.SEP));
            exportExcelDTO.setLineName(lineNames);
            String defectNames = CollectionUtils.isEmpty(exportExcelDTO.getDefects()) ? "" : exportExcelDTO.getDefects().stream().map(InfoNoticeDefectEntity::getDefectName).filter(StringUtils::isNotBlank).collect(Collectors.joining(Constant.SEP));
            exportExcelDTO.setDefectName(defectNames);
            String procedureNames = CollectionUtils.isEmpty(exportExcelDTO.getProcedures()) ? "" : exportExcelDTO.getProcedures().stream().map(InfoNoticeProcedureEntity::getProcedureName).filter(StringUtils::isNotBlank).collect(Collectors.joining(Constant.SEP));
            exportExcelDTO.setProcedureName(procedureNames);
            String inspectTypeNames = CollectionUtils.isEmpty(exportExcelDTO.getInspectTypes()) ? "" : exportExcelDTO.getInspectTypes().stream().map(InfoNoticeInspectTypeEntity::getInspectTypeName).filter(StringUtils::isNotBlank).collect(Collectors.joining(Constant.SEP));
            exportExcelDTO.setInspectTypeName(inspectTypeNames);
            String inspectProcessNames = CollectionUtils.isEmpty(exportExcelDTO.getInspectProcesses()) ? "" : exportExcelDTO.getInspectProcesses().stream().map(InfoNoticeInspectProcessEntity::getInspectProcessName).filter(StringUtils::isNotBlank).collect(Collectors.joining(Constant.SEP));
            exportExcelDTO.setInspectProcessName(inspectProcessNames);
        }

        List<NoticeLevelRelationConfigEntity> relationConfigEntities = noticeLevelRelationConfigService.list();
        // 获取  单据新增通知类型  下的所有子类型
        List<String> addNoticeType = relationConfigEntities.stream().filter(o -> StringUtils.isNotBlank(o.getParentCode())).filter(o -> o.getParentCode().equals(NoticeTypeEnum.ORDER_ADD_NOTICE.getCode())).collect(Collectors.toList()).stream().map(NoticeLevelRelationConfigEntity::getCode).collect(Collectors.toList());
        List<NoticeConfigExportExcelDTO> addNotices = exportExcelDTOS.stream().filter(o -> addNoticeType.contains(o.getNoticeType())).collect(Collectors.toList());
        // 获取  单据审批通知类型  下的所有子类型
        List<String> approvalNoticeType = relationConfigEntities.stream().filter(o -> StringUtils.isNotBlank(o.getParentCode())).filter(o -> o.getParentCode().equals(NoticeTypeEnum.ORDER_APPROVAL_NOTICE.getCode())).collect(Collectors.toList()).stream().map(NoticeLevelRelationConfigEntity::getCode).collect(Collectors.toList());
        List<NoticeConfigExportExcelDTO> approvalNotices = exportExcelDTOS.stream().filter(o -> approvalNoticeType.contains(o.getNoticeType())).collect(Collectors.toList());
        // 获取  单据状态变更通知类型  下的所有子类型
        List<String> stateChangNoticeType = relationConfigEntities.stream().filter(o -> StringUtils.isNotBlank(o.getParentCode())).filter(o -> o.getParentCode().equals(NoticeTypeEnum.ORDER_STATE_CHANGE_NOTICE.getCode())).collect(Collectors.toList()).stream().map(NoticeLevelRelationConfigEntity::getCode).collect(Collectors.toList());
        List<NoticeConfigExportExcelDTO> stateChangeNotices = exportExcelDTOS.stream().filter(o -> stateChangNoticeType.contains(o.getNoticeType())).collect(Collectors.toList());
        // 获取  任务消息通知类型  下的所有子类型
        List<String> taskNoticeType = relationConfigEntities.stream().filter(o -> StringUtils.isNotBlank(o.getParentCode())).filter(o -> o.getParentCode().equals(NoticeTypeEnum.TASK_INFO_NOTICE.getCode())).collect(Collectors.toList()).stream().map(NoticeLevelRelationConfigEntity::getCode).collect(Collectors.toList());
        List<NoticeConfigExportExcelDTO> taskNotices = exportExcelDTOS.stream().filter(o -> taskNoticeType.contains(o.getNoticeType())).collect(Collectors.toList());
        // 获取  任务消息通知类型  下的所有子类型
        List<String> unusualNoticeType = relationConfigEntities.stream().filter(o -> StringUtils.isNotBlank(o.getParentCode())).filter(o -> o.getParentCode().equals(NoticeTypeEnum.UNUSUAL_INFO_NOTICE.getCode())).collect(Collectors.toList()).stream().map(NoticeLevelRelationConfigEntity::getCode).collect(Collectors.toList());
        List<NoticeConfigExportExcelDTO> unusualNotices = exportExcelDTOS.stream().filter(o -> unusualNoticeType.contains(o.getNoticeType())).collect(Collectors.toList());
        // 获取  任务消息通知类型  下的所有子类型
        List<String> productCirculationNoticeType = relationConfigEntities.stream().filter(o -> StringUtils.isNotBlank(o.getParentCode())).filter(o -> o.getParentCode().equals(NoticeTypeEnum.PRODUCT_CIRCULATION_NOTICE.getCode())).collect(Collectors.toList()).stream().map(NoticeLevelRelationConfigEntity::getCode).collect(Collectors.toList());
        List<NoticeConfigExportExcelDTO> productCirculationNotices = exportExcelDTOS.stream().filter(o -> productCirculationNoticeType.contains(o.getNoticeType())).collect(Collectors.toList());
        // 获取  任务消息通知类型  下的所有子类型
        List<String> productCollaborationNoticeType = relationConfigEntities.stream().filter(o -> StringUtils.isNotBlank(o.getParentCode())).filter(o -> o.getParentCode().equals(NoticeTypeEnum.PRODUCT_COLLABORATION_NOTICE.getCode())).collect(Collectors.toList()).stream().map(NoticeLevelRelationConfigEntity::getCode).collect(Collectors.toList());
        List<NoticeConfigExportExcelDTO> productCollaborationNotices = exportExcelDTOS.stream().filter(o -> productCollaborationNoticeType.contains(o.getNoticeType())).collect(Collectors.toList());
        // 获取  任务消息通知类型  下的所有子类型
        List<String> qualityNoticeType = relationConfigEntities.stream().filter(o -> StringUtils.isNotBlank(o.getParentCode())).filter(o -> o.getParentCode().equals(NoticeTypeEnum.QUALITY_INFO_NOTICE.getCode())).collect(Collectors.toList()).stream().map(NoticeLevelRelationConfigEntity::getCode).collect(Collectors.toList());
        List<NoticeConfigExportExcelDTO> qualityNotices = exportExcelDTOS.stream().filter(o -> qualityNoticeType.contains(o.getNoticeType())).collect(Collectors.toList());

        // 找到导出的模板
        String location = "classpath:template/noticeConfigExportTemplate.xlsx";
        byte[] bytes = ExcelUtil.exportDefaultExcel(location);

        List<SheetExportDataDTO> sheetExportDataList = new ArrayList<>();
        sheetExportDataList.add(SheetExportDataDTO.builder().sheetName("单据新增通知").data(addNotices).tClass(NoticeConfigExportExcelDTO.class).build());
        sheetExportDataList.add(SheetExportDataDTO.builder().sheetName("单据审批通知").data(approvalNotices).tClass(NoticeConfigExportExcelDTO.class).build());
        sheetExportDataList.add(SheetExportDataDTO.builder().sheetName("单据状态变更通知").data(stateChangeNotices).tClass(NoticeConfigExportExcelDTO.class).build());
        sheetExportDataList.add(SheetExportDataDTO.builder().sheetName("任务消息通知").data(taskNotices).tClass(NoticeConfigExportExcelDTO.class).build());
        sheetExportDataList.add(SheetExportDataDTO.builder().sheetName("异常消息通知").data(unusualNotices).tClass(NoticeConfigExportExcelDTO.class).build());
        sheetExportDataList.add(SheetExportDataDTO.builder().sheetName("生产流转通知").data(productCirculationNotices).tClass(NoticeConfigExportExcelDTO.class).build());
        sheetExportDataList.add(SheetExportDataDTO.builder().sheetName("生产协同通知").data(productCollaborationNotices).tClass(NoticeConfigExportExcelDTO.class).build());
        sheetExportDataList.add(SheetExportDataDTO.builder().sheetName("质量消息通知").data(qualityNotices).tClass(NoticeConfigExportExcelDTO.class).build());
        // 填充sheet页
        EasyExcelUtil.writeToExcelTemplate(response, "消息通知配置导出文件" + ExcelUtil.XLSX, bytes, sheetExportDataList);
    }

    /**
     * 处理消息
     *
     * @param noticeContent
     * @return
     */
    private String replaceMessage(String noticeContent, NoticeConfigBuilder builder) {
        Object orderObject = builder.getOrderObject();
        if (orderObject == null) {
            orderObject = builder;
        }
        return formatMessage(noticeContent, orderObject);
    }

    /**
     * 获取对象中的所有不为null的字段及值内容
     *
     * @param obj
     * @return
     */
    private Map<String, Object> getAllFieldNotNull(Object obj) {
        Map<String, Object> map = new HashMap<>();
        if (obj == null) {
            return map;
        }
        try {
            Field[] fields = obj.getClass().getDeclaredFields();
            for (Field field : fields) {
                field.setAccessible(true);
                Object value = field.get(obj);
                if (value != null) {
                    map.put(field.getName(), value);
                }
            }
        } catch (IllegalAccessException e) {
            log.error("通过反射获取字段值错误", e);
        }
        return map;
    }

    /**
     * 格式化字符串 字符串中使用{key}表示占位符
     *
     * @param sourStr 需要匹配的字符串
     * @param orderObject   参数集
     * @return
     */
    private String formatMessage(String sourStr, Object orderObject) {
        String targetStr = sourStr;
        JsonNode jsonNode = JacksonUtil.convertObject(orderObject, JsonNode.class);
        // 字段取值编码map
        Map<String, String> codeMap = noticeFieldInfoService.list().stream()
                .collect(Collectors.toMap(NoticeFieldInfoEntity::getPlaceholder, NoticeFieldInfoEntity::getCode));
        try {
            Matcher matcher = PATTERN.matcher(targetStr);
            while (matcher.find()) {
                String key = matcher.group();
                String propertyPath = codeMap.get(key);
                // 从json对象中获取实际值
                String value = JacksonUtil.getStringValue(jsonNode, propertyPath);
                if (value != null) {
                    targetStr = targetStr.replace(key, value);
                } else {
                    targetStr = targetStr.replace(key, "");
                }
            }
        } catch (Exception e) {
            log.error("字符串替换占位符出错", e);
            return "字符串替换占位符出错";
        }
        return targetStr;
    }

    @Override
    @Async
    public void sendLocationMachineNotice(NoticeConfigBuilder builder) {
        // 找到所有的工位机消息
        List<InfoNoticeConfigEntity> configEntityList = lambdaQuery()
                .eq(InfoNoticeConfigEntity::getNoticeType, builder.getNoticeType())
                .eq(InfoNoticeConfigEntity::getNoticeMethod, NoticeMethodEnum.LOCATION_MACHINE.getCode())
                .eq(InfoNoticeConfigEntity::getState, NoticeStateEnum.ENABLE.getCode())
                .list();
        List<Integer> configIds = configEntityList.stream().map(InfoNoticeConfigEntity::getId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(configIds)) {
            return;
        }
        // 找到联系人
        List<InfoNoticeContactEntity> allContacts = infoNoticeContactService.lambdaQuery()
                .in(InfoNoticeContactEntity::getConfigId, configIds).list();
        Map<Integer, List<InfoNoticeContactEntity>> contactMap = allContacts.stream()
                .collect(Collectors.groupingBy(InfoNoticeContactEntity::getConfigId));

        // 发布消息
        for (InfoNoticeConfigEntity config : configEntityList) {
            List<InfoNoticeContactEntity> contacts = contactMap.getOrDefault(config.getId(), Collections.emptyList());
            // 没有通知人则不处理
            if (CollectionUtils.isEmpty(contacts)) {
                continue;
            }
            // 限制范围
            NoticeLimitScopeEnum limitScopeEnum = NoticeLimitScopeEnum.getByCode(config.getLimitScope());
            if (limitScopeEnum == null) {
                log.error("工位机流转通知的限制范围配置有误, config:{}", config);
                continue;
            }
            String topic = null;
            switch (limitScopeEnum) {
                case LINE:
                    topic = TopicEnum.WORK_ORDER_STATE_NOTICE_LINE_TOPIC.getTopic().replace("+", String.valueOf(builder.getLineId()));
                    break;
                case WORK_CENTER:
                    topic = TopicEnum.WORK_ORDER_STATE_NOTICE_WORK_CENTER_TOPIC.getTopic().replace("+", String.valueOf(builder.getWorkCenterId()));
                    break;
                case NO:
                    topic = TopicEnum.WORK_ORDER_STATE_NOTICE_ALL_TOPIC.getTopic();
                    break;
                default:
            }
            //替换占位符
            String detail = replaceMessage(config.getNoticeContent(), builder);
            kafkaWebSocketPublisher.sendMessage(topic, MessageContent.builder()
                            .time(new Date())
                            .message(detail)
                            .build(),
                    contacts.stream().map(InfoNoticeContactEntity::getUserName).collect(Collectors.toList())
            );
        }
    }

    @Override
    public void addConfigOpen(InfoNoticeConfigInsertDTO dto) {
        // 校验数据
        boolean existsNoticeType = noticeLevelRelationConfigService.lambdaQuery().eq(NoticeLevelRelationConfigEntity::getCode, dto.getNoticeType()).exists();
        if(!existsNoticeType) {
            throw new ResponseException("通知类型不存在");
        }
        // 用户
        // 很坑的字段 eg--> "[[12],[12,11],[54]]"
        if(CollectionUtils.isEmpty(dto.getContacts()) ) {
            throw new ResponseException("必须存在至少一个接收方");
        }
        Tuple contact = buildContact(dto.getContacts(), "接收方");
        Tuple sendContact = buildContact(dto.getSends(), "发送方");
        String contactIds = contact.get(0).toString();
        List<InfoNoticeContactEntity> contacts = contact.get(1);
        List<Integer> contactRoleList = contact.get(2);
        String contactRoles = contactRoleList.stream().map(Object::toString).collect(Collectors.joining(Constant.SEP));
        String sendContactIds = sendContact.get(0).toString();
        List<InfoNoticeContactEntity> sendContacts = sendContact.get(1);
        List<Integer> sendContactRoleList = sendContact.get(2);
        String sendContactRoles = sendContactRoleList.stream().map(Object::toString).collect(Collectors.joining(Constant.SEP));
        // 保存对象
        InfoNoticeConfigEntity saver = BeanUtil.copyProperties(dto, InfoNoticeConfigEntity.class);
        saver.setContactIds(contactIds);
        saver.setContacts(contacts);
        saver.setContactRoles(contactRoles);
        saver.setSendContactIds(sendContactIds);
        saver.setSendContacts(sendContacts);
        saver.setSendContactRoles(sendContactRoles);
        saver.setNoticeMethod(NoticeMethodEnum.JINGZHI.getCode());
        saver.setState(NoticeStateEnum.ENABLE.getCode());
        saver.setTriggerMode(NoticeTriggerModeEnum.MANUAL.getCode());
        addConfig(saver);
    }

    private Tuple buildContact(List<RoleUserDTO> contacts, String type) {
        List<List<Integer>> contactIdList = new ArrayList<>();
        List<InfoNoticeContactEntity> contactList = new ArrayList<>();
        List<Integer> roleIds = new ArrayList<>();
        Map<String, List<RoleUserDTO>> roleUsersGroup = contacts.stream().collect(Collectors.groupingBy(RoleUserDTO::getRoleName));
        for (Map.Entry<String, List<RoleUserDTO>> entry : roleUsersGroup.entrySet()) {
            String roleName = entry.getKey();
            if(StringUtils.isBlank(roleName)) {
                throw new ResponseException(type + "的角色名存在一个为空");
            }
            SysRoleEntity role = roleService.lambdaQuery().eq(SysRoleEntity::getName, roleName).last("limit 1").one();
            if(role == null) {
                throw new ResponseException(String.format(type + "的角色名=%s不存在", roleName));
            }
            roleIds.add(role.getId());
            List<String> usernames = entry.getValue().stream().map(RoleUserDTO::getUsername).collect(Collectors.toList());
            for (String username : usernames) {
                List<Integer> innerList = new ArrayList<>();
                contactIdList.add(innerList);
                innerList.add(role.getId());
                if(StringUtils.isBlank(username)) {
                    continue;
                }
                SysUserEntity user = userService.getUserByUsername(username);
                if(user == null) {
                    throw new ResponseException(String.format(type + "的用户名=%s不存在", username));
                }
                innerList.add(user.getId());
                contactList.add(
                        InfoNoticeContactEntity.builder()
                                .userId(user.getId())
                                .userName(user.getUsername())
                                .nickName(user.getNickname())
                                .build()
                );
            }
        }
        return new Tuple(contactIdList, contactList, roleIds);
    }
}
