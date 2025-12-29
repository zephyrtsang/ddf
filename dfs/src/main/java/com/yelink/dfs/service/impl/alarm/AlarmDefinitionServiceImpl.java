package com.yelink.dfs.service.impl.alarm;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.AppendixTypeEnum;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.alarm.AlarmClassifyDescEnum;
import com.yelink.dfs.constant.alarm.AlarmDataEnum;
import com.yelink.dfs.constant.alarm.DefaultAlarmClassifyEnum;
import com.yelink.dfs.constant.alarm.DefaultAlarmDefinitionEnum;
import com.yelink.dfs.constant.target.TargetAlarmLevelEnum;
import com.yelink.dfs.entity.alarm.AlarmClassifyEntity;
import com.yelink.dfs.entity.alarm.AlarmDefinitionEntity;
import com.yelink.dfs.entity.alarm.dto.AlarmClassifyDescDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmDefinitionBatchUpdateDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmDefinitionExcelDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmDefinitionVo;
import com.yelink.dfs.entity.alarm.dto.AlarmDetailTempDTO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.AlarmModelEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.alarm.AlarmDefinitionMapper;
import com.yelink.dfs.service.alarm.AlarmAndEventExtendService;
import com.yelink.dfs.service.alarm.AlarmClassifyService;
import com.yelink.dfs.service.alarm.AlarmDefinitionService;
import com.yelink.dfs.service.common.AppendixService;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.target.AlarmModelService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import com.yelink.oplog.constant.OperationType;
import com.yelink.oplog.manual.OpLogManualRecorder;
import com.yelink.oplog.manual.OpLogRecordRequest;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service
 *
 * @author yangyang
 * @Date 2021-11-02 19:22
 */
@Service
@AllArgsConstructor
public class AlarmDefinitionServiceImpl extends ServiceImpl<AlarmDefinitionMapper, AlarmDefinitionEntity> implements AlarmDefinitionService {


    private AlarmClassifyService alarmClassifyService;
    private AlarmAndEventExtendService alarmAndEventExtendService;
    private AlarmModelService alarmModelService;
    private SysUserService userService;
    private UserAuthenService userAuthenService;
    private AppendixService appendixService;
    private RedisTemplate<String, Object> redisTemplate;
    private OpLogManualRecorder opLogManualRecorder;


    @Override
    public AlarmDefinitionEntity getOneByAlarmDefinitionCode(String definitionCode) {
        //从缓存中获取
        String alarmDefinitionCodeKey = RedisKeyPrefix.getAlarmDefinitionCodeKey(definitionCode);
        AlarmDefinitionEntity parse = JSON.parseObject((String) redisTemplate.opsForValue().get(alarmDefinitionCodeKey), AlarmDefinitionEntity.class);
        if (parse != null) {
            return parse;
        }
        LambdaQueryWrapper<AlarmDefinitionEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(AlarmDefinitionEntity::getAlarmDefinitionCode, definitionCode);
        AlarmDefinitionEntity one = getOne(lambdaQueryWrapper);
        redisTemplate.opsForValue().set(alarmDefinitionCodeKey, JSON.toJSONString(one), 3, TimeUnit.MINUTES);
        return one;
    }

    @Override
    public List<CommonType> getAlarmDefinitionLevel() {
        return Arrays.stream(TargetAlarmLevelEnum.values()).map(item ->
                CommonType.builder().code(String.valueOf(item.getLevelCode())).name(item.getLevelName()).build()).collect(Collectors.toList());

    }

    @Override
    public List<CommonType> getAlarmDataSources() {
        return Arrays.stream(AlarmDataEnum.values()).map(item ->
                CommonType.builder().code(String.valueOf(item.getCode())).name(item.getName()).build()).collect(Collectors.toList());
    }

    @Override
    public Page<AlarmDefinitionEntity> listByPage(Integer pageSize, Integer currentPage, String alarmClassifyName, String alarmLevelName, String alarmDefinitionName) {
        Page<AlarmDefinitionEntity> page = new Page<>();
        LambdaQueryWrapper<AlarmDefinitionEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.eq(wrapper, AlarmDefinitionEntity::getAlarmLevelName, alarmLevelName);

        if (StringUtils.isNotBlank(alarmDefinitionName)) {
            List<String> names = Arrays.stream(alarmDefinitionName.split(Constant.SEP)).collect(Collectors.toList());
            wrapper.in(AlarmDefinitionEntity::getAlarmDefinitionName, names);
        }
        if (StringUtils.isNotBlank(alarmClassifyName)) {
            List<String> names = Arrays.stream(alarmClassifyName.split(Constant.SEP)).collect(Collectors.toList());
            wrapper.in(AlarmDefinitionEntity::getAlarmClassifyName, names);
        }
        if (currentPage == null || pageSize == null) {
            List<AlarmDefinitionEntity> list = this.list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(currentPage, pageSize), wrapper);
        }
        showName(page.getRecords());
        return page;
    }

    private void showName(List<AlarmDefinitionEntity> record) {
        Map<String, SysUserEntity> usernameMap = userService.selectList().stream().collect(Collectors.toMap(SysUserEntity::getUsername, Function.identity()));
        for (AlarmDefinitionEntity alarmDefinitionEntity : record) {
            alarmDefinitionEntity.setDataSourcesName(AlarmDataEnum.getNameByCode(alarmDefinitionEntity.getDataSources()));
            alarmDefinitionEntity.setAlarmLevelName(TargetAlarmLevelEnum.getNameByCode(alarmDefinitionEntity.getAlarmLevel()));
            alarmDefinitionEntity.setCreateByName(
                    Optional.ofNullable(usernameMap.get(alarmDefinitionEntity.getCreateBy())).map(SysUserEntity::getNickname).orElse(null)
            );
            alarmDefinitionEntity.setUpdateByName(
                    Optional.ofNullable(usernameMap.get(alarmDefinitionEntity.getUpdateBy())).map(SysUserEntity::getNickname).orElse(null)
            );
            alarmDefinitionEntity.setDefaultDealNickname(
                    Optional.ofNullable(usernameMap.get(alarmDefinitionEntity.getDefaultDealName())).map(SysUserEntity::getNickname).orElse(null)
            );
        }
    }

    @Override
    public AlarmDefinitionEntity detailAlarmDefinition(Integer id) {
        AlarmDefinitionEntity one = getById(id);
        showName(Collections.singletonList(one));
        one.setAppendixList(
                appendixService.listByRelateId(String.valueOf(one.getId()), AppendixTypeEnum.ALARM_DEFINITION_APPENDIX.getCode())
        );
        return one;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAlarmDefinition(AlarmDefinitionEntity entity) {
        String defaultDealName = entity.getDefaultDealName();
        // 校验处理人信息
        checkDealName(defaultDealName);
        LambdaQueryWrapper<AlarmDefinitionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AlarmDefinitionEntity::getAlarmDefinitionCode, entity.getAlarmDefinitionCode());
        AlarmDefinitionEntity definitionEntity = this.getOne(wrapper);
        if (definitionEntity != null) {
            throw new ResponseException(RespCodeEnum.ALARM_DEFINITION_CODE_ID_ADD_REPEAT);
        }
        AlarmClassifyEntity alarmClassifyEntity = alarmClassifyService.getById(entity.getAlarmClassifyId());
        entity.setDefaultDealName(StringUtils.isEmpty(defaultDealName) ? null : defaultDealName);
        entity.setAlarmClassifyName(alarmClassifyEntity == null ? null : alarmClassifyEntity.getAlarmClassifyName());
        entity.setDataSources(AlarmDataEnum.MANUAL_ENTRY.getCode());
        entity.setAlarmLevelName(TargetAlarmLevelEnum.getNameByCode(entity.getAlarmLevel()));
        this.save(entity);
        // 附件
        saveAppendix(entity, false);
    }

    private void saveAppendix(AlarmDefinitionEntity entity, boolean deleteOld) {
        String relateId = String.valueOf(entity.getId());
        if (deleteOld) {
            appendixService.removeByRelateId(relateId, AppendixTypeEnum.ALARM_DEFINITION_APPENDIX.getCode());
        }
        List<AppendixEntity> appendixList = entity.getAppendixList();
        if (!CollectionUtils.isEmpty(appendixList)) {
            String username = userAuthenService.getUsername();
            appendixService.addAppendix(appendixList, AppendixTypeEnum.ALARM_DEFINITION_APPENDIX, relateId, entity.getAlarmDefinitionName(), username);
        }
    }


    @Override
    public void updateAlarmDefinition(AlarmDefinitionEntity entity) {
        String defaultDealName = entity.getDefaultDealName();
        // 校验处理人信息
        checkDealName(defaultDealName);

        AlarmClassifyEntity alarmClassifyEntity = alarmClassifyService.getById(entity.getAlarmClassifyId());
        entity.setDefaultDealName(StringUtils.isEmpty(defaultDealName) ? null : defaultDealName);
        entity.setAlarmDefinitionName(entity.getAlarmDefinitionName());
        entity.setAlarmClassifyName(alarmClassifyEntity == null ? null : alarmClassifyEntity.getAlarmClassifyName());
        entity.setAlarmLevelName(TargetAlarmLevelEnum.getNameByCode(entity.getAlarmLevel()));
        entity.setDataSources(AlarmDataEnum.MANUAL_ENTRY.getCode());
        this.updateById(entity);
        saveAppendix(entity, true);
        //删除告警定义id
        redisTemplate.delete(RedisKeyPrefix.getAlarmDefinitionCodeKey(entity.getAlarmDefinitionCode()));
    }

    private void checkDealName(String defaultDealName) {
        if (!StringUtils.isEmpty(defaultDealName)) {
            SysUserEntity user = userService.selectByUsername(defaultDealName);
            if (user == null) {
                throw new ResponseException("默认处理人: " + defaultDealName + " 不存在");
            }
        }
    }

    @Override
    public JSONObject importExcel(MultipartFile file) {
        JSONObject jsonObject = new JSONObject();
        String originalFilename = file.getOriginalFilename();
        if (!ExcelUtil.isExcelFile(originalFilename)) {
            throw new ResponseException(RespCodeEnum.PARSING_DATA_IS_EMPTY);
        }
        List<AlarmDefinitionExcelDTO> dtos = EasyExcelUtil.analysisExcel(file, AlarmDefinitionExcelDTO.class);
        if (!CollectionUtils.isEmpty(dtos)) {
            //导入的
            Map<String, Integer> countMap = dtos.stream().collect(Collectors.toMap(AlarmDefinitionExcelDTO::getAlarmDefinitionCode, o -> 1, Integer::sum));
            //实体类中
            List<String> definitionCodes = this.list().stream().map(AlarmDefinitionEntity::getAlarmDefinitionCode).collect(Collectors.toList());
            Map<String, Integer> classifyNameIdMap = alarmClassifyService.list().stream().collect(Collectors.toMap(AlarmClassifyEntity::getAlarmClassifyName, AlarmClassifyEntity::getAlarmClassifyId, (v1, v2) -> v2));
            Set<String> usernameSet = userService.selectList().stream().map(SysUserEntity::getUsername).collect(Collectors.toSet());
            //过滤出可以导入的数据
            List<AlarmDefinitionExcelDTO> wrongs = new ArrayList<>();
            for (AlarmDefinitionExcelDTO dto : dtos) {
                if (StringUtils.isEmpty(dto.getAlarmDefinitionCode())
                        || StringUtils.isEmpty(dto.getAlarmDefinitionName())
                        || StringUtils.isEmpty(dto.getAlarmLevelName())
                        || StringUtils.isEmpty(dto.getAlarmClassifyName())) {
                    wrongs.add(dto);
                    dto.setImportReason("必要字段缺失");
                    continue;
                }
                // id重复
                Integer count = countMap.get(dto.getAlarmDefinitionCode());
                if (count != null && count > 1) {
                    dto.setImportReason("告警ID重复");
                    wrongs.add(dto);
                    continue;
                }
                // id之前已经存在
                if (definitionCodes.contains(dto.getAlarmDefinitionCode())) {
                    dto.setImportReason("告警ID已存在");
                    wrongs.add(dto);
                    continue;
                }
                // 告警类型名称未定义
                Integer classifyId = classifyNameIdMap.get(dto.getAlarmClassifyName());
                dto.setAlarmClassifyId(classifyId);
                if (classifyId == null) {
                    dto.setImportReason("告警类型名称未定义");
                    wrongs.add(dto);
                    continue;
                }
                // level 错误
                if (TargetAlarmLevelEnum.getCodeByName(dto.getAlarmLevelName()) == null) {
                    dto.setImportReason("告警级别不存在");
                    wrongs.add(dto);
                    continue;
                }
                if (!StringUtils.isEmpty(dto.getDefaultDealName()) && !usernameSet.contains(dto.getDefaultDealName())) {
                    dto.setImportReason("默认处理人不存在");
                    wrongs.add(dto);
                }
                dto.setCreateTime(Objects.nonNull(dto.getCreateTime()) ? dto.getCreateTime() : new Date());
            }
            jsonObject.put("wrong", wrongs);
            dtos.removeAll(wrongs);
            jsonObject.put("import", dtos);
            return jsonObject;
        }
        return jsonObject;
    }

    @Override
    public List<AlarmDefinitionVo> getAllList(Integer alarmClassifyId, Integer classifyId) {
        LambdaQueryWrapper<AlarmDefinitionEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.eq(wrapper, AlarmDefinitionEntity::getAlarmClassifyId, alarmClassifyId);
        WrapperUtil.eq(wrapper, AlarmDefinitionEntity::getAlarmClassifyId, classifyId);
        List<AlarmDefinitionEntity> list = this.list(wrapper);
        if (!CollectionUtils.isEmpty(list)) {
            return list.stream().map(o -> AlarmDefinitionVo.builder()
                    .alarmDefinitionCode(o.getAlarmDefinitionCode())
                    .code(o.getAlarmDefinitionCode())
                    .name(o.getAlarmDefinitionName())
                    .defaultDealName(o.getDefaultDealName())
                    .improvementMeasure(o.getImprovementMeasure())
                    .build()
            ).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }


    @Override
    public List<AlarmDefinitionVo> getAlarmDefinitionId() {
        List<AlarmDefinitionEntity> alarmDefinitionEntityList = this.list();
        if (!CollectionUtils.isEmpty(alarmDefinitionEntityList)) {
            return alarmDefinitionEntityList.stream().map(o -> AlarmDefinitionVo.builder().alarmDefinitionCode(o.getAlarmDefinitionCode()).build())
                    .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    @Override
    public void saveDefinitionImport(List<AlarmDefinitionExcelDTO> alarmDefinitionExcelDTOS) {
        if (CollectionUtils.isEmpty(alarmDefinitionExcelDTOS)) {
            return;
        }
        List<AlarmDefinitionEntity> definitionEntityArrayList = new ArrayList<>();
        for (AlarmDefinitionExcelDTO alarmDefinitionExcelDTO : alarmDefinitionExcelDTOS) {
            //保存导入的告警定义数据到数据库中
            definitionEntityArrayList.add(AlarmDefinitionEntity.builder()
                    .alarmDefinitionCode(alarmDefinitionExcelDTO.getAlarmDefinitionCode())
                    .alarmDefinitionName(alarmDefinitionExcelDTO.getAlarmDefinitionName())
                    .alarmLevel(TargetAlarmLevelEnum.getCodeByName(alarmDefinitionExcelDTO.getAlarmLevelName()))
                    .alarmLevelName(alarmDefinitionExcelDTO.getAlarmLevelName())
                    .alarmClassifyName(alarmDefinitionExcelDTO.getAlarmClassifyName())
                    .alarmClassifyId(alarmDefinitionExcelDTO.getAlarmClassifyId())
                    .defaultDealName(alarmDefinitionExcelDTO.getDefaultDealName())
                    .remark(alarmDefinitionExcelDTO.getRemark())
                    .improvementMeasure(alarmDefinitionExcelDTO.getImprovementMeasure())
                    .dataSources(AlarmDataEnum.MANUAL_ENTRY.getCode())
                    .dataSourcesName(AlarmDataEnum.MANUAL_ENTRY.getName())
                    .createTime(Objects.nonNull(alarmDefinitionExcelDTO.getCreateTime()) ? alarmDefinitionExcelDTO.getCreateTime() : new Date())
                    .build());
        }
        this.saveBatch(definitionEntityArrayList);
    }


    @Override
    public AlarmDefinitionEntity getDefinitionByCode(String code) {
        AlarmDefinitionEntity alarmDefinitionEntity = this.lambdaQuery().eq(AlarmDefinitionEntity::getAlarmDefinitionCode, code).one();
        if (Objects.isNull(alarmDefinitionEntity)) {
            return AlarmDefinitionEntity.builder().build();
        }
        // 根据告警定义id查询告警分类
        List<String> textList = Stream.of(AlarmClassifyDescEnum.ABNORMAL_INFORMATION.getModel(), AlarmClassifyDescEnum.REMARK.getModel(), AlarmClassifyDescEnum.INFLUENCE_WORK_HOUR.getModel()).collect(Collectors.toList());
        AlarmClassifyEntity alarmClassifyEntity = alarmClassifyService.getById(alarmDefinitionEntity.getAlarmClassifyId());
        if (alarmClassifyEntity != null && StringUtils.isNotBlank(alarmClassifyEntity.getAlarmClassifyDesc())) {
            String alarmClassifyDesc = alarmClassifyEntity.getAlarmClassifyDesc();
            List<AlarmClassifyDescDTO> dtos = JSONArray.parseArray(alarmClassifyDesc, AlarmClassifyDescDTO.class);
            List<AlarmDetailTempDTO> list = dtos.stream().map(o -> AlarmDetailTempDTO.builder()
                    .model(o.getModel())
                    .ename(o.getEname())
                    .name(o.getName())
                    .type(textList.contains(o.getModel()) ? "text" : "select")
                    .build()).collect(Collectors.toList());
            alarmDefinitionEntity.setDetailTemps(list);
        }
        return alarmDefinitionEntity;
    }

    /**
     * 删除告警类型
     *
     * @param id
     * @return
     */
    @Override
    public Boolean removeAlarmClassifyById(Integer id) {
        LambdaQueryWrapper<AlarmDefinitionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AlarmDefinitionEntity::getAlarmClassifyId, id);
        if (count(wrapper) > 0) {
            throw new ResponseException(RespCodeEnum.ALARM_CLASSIFY_ALREADY_ASSOCIATED);
        }
        return alarmClassifyService.removeById(id);
    }

    /**
     * 通过字段的值判断当前字段的列表(用于pad端新增事件)
     *
     * @param currentEname
     * @param fieldList
     * @return
     */
    @Override
    public List<String> getCurrentFieldList(String currentEname, List<AlarmDetailTempDTO> fieldList) {
        String model = AlarmClassifyDescEnum.getModelByEname(currentEname);
        if (StringUtils.isBlank(model) || CollectionUtils.isEmpty(fieldList)) {
            return new ArrayList<>();
        }
        Map<String, String> higherModelMap = new HashMap<>(6);
        higherModelMap.put(AlarmClassifyDescEnum.GRID_ID.getModel(), null);
        higherModelMap.put(AlarmClassifyDescEnum.LINE_ID.getModel(), AlarmClassifyDescEnum.GRID_ID.getModel());
//        higherModelMap.put(AlarmClassifyDescEnum.DEVICE_ID.getModel(), AlarmClassifyDescEnum.LINE_ID.getModel());
//        higherModelMap.put(AlarmClassifyDescEnum.WORK_ORDER_ID.getModel(), AlarmClassifyDescEnum.LINE_ID.getModel());
//        higherModelMap.put(AlarmClassifyDescEnum.MATERIAL_ID.getModel(), AlarmClassifyDescEnum.WORK_ORDER_ID.getModel());
        higherModelMap.put(AlarmClassifyDescEnum.ABNORMAL_INFORMATION.getModel(), null);
        String higherModel = higherModelMap.get(model);
        String ename = null;
        String value = null;
        //判断当前字段的上一级有没有值,有则筛选,没有则查询全部
        if (StringUtils.isNotBlank(higherModel)) {
            List<AlarmDetailTempDTO> highers = fieldList.stream().filter(o -> higherModel.equals(o.getModel())).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(highers)) {
                ename = highers.get(0).getEname();
                value = highers.get(0).getValue();
            }
        }
        List<String> strings = alarmAndEventExtendService.getCurrentListForAlarm(ename, value, currentEname);
        return strings;
    }

    @Override
    public List<AlarmDefinitionEntity> listByModelId(Integer deviceModelId) {
        if (deviceModelId != null) {
            List<Integer> integers = new ArrayList<>();
            integers.add(deviceModelId);
            List<AlarmModelEntity> alarmModelEntities = alarmModelService.getListByModelIds(integers);
            if (!CollectionUtils.isEmpty(alarmModelEntities)) {
                List<AlarmDefinitionEntity> alarmDefinitionEntities = new ArrayList<>();
                for (AlarmModelEntity alarmModelEntity : alarmModelEntities) {
                    AlarmDefinitionEntity alarmDefinitionEntity = this.getDefinitionByCode(alarmModelEntity.getAlarmDefinitionCode());
                    if (alarmDefinitionEntity != null) {
                        alarmDefinitionEntities.add(alarmDefinitionEntity);
                    }
                }
                return alarmDefinitionEntities;
            }
        } else {
            return this.list();
        }
        return new ArrayList<>();
    }

    @Override
    public AlarmDefinitionEntity getDefaultDefinition(DefaultAlarmDefinitionEnum definitionEnum) {
        // 类型
        DefaultAlarmClassifyEnum classifyEnum = definitionEnum.getDefaultClassifyEnum();
        AlarmClassifyEntity classify = alarmClassifyService.lambdaQuery().eq(AlarmClassifyEntity::getAlarmClassifyCode, classifyEnum.getClassifyCode()).one();
        if (classify == null) {
            // 删除相关的定义
            lambdaUpdate().eq(AlarmDefinitionEntity::getAlarmDefinitionCode, definitionEnum.getDefinitionCode()).remove();
            classify = AlarmClassifyEntity.builder()
                    .alarmClassifyCode(classifyEnum.getClassifyCode())
                    .alarmClassifyName(classifyEnum.getClassifyName())
                    .alarmClassifyDesc(Collections.emptyList().toString())
                    .dataSources(classifyEnum.getDataSources())
                    .build();
            alarmClassifyService.save(classify);
        }
        // 定义
        AlarmDefinitionEntity definition = lambdaQuery().eq(AlarmDefinitionEntity::getAlarmDefinitionCode, definitionEnum.getDefinitionCode()).one();
        if (definition == null) {
            definition = AlarmDefinitionEntity.builder()
                    .alarmDefinitionCode(definitionEnum.getDefinitionCode())
                    .alarmDefinitionName(definitionEnum.getDefinitionName())
                    .alarmClassifyId(classify.getAlarmClassifyId())
                    .alarmClassifyName(classify.getAlarmClassifyName())
                    .dataSources(classifyEnum.getDataSources())
                    .build();
            this.save(definition);
        }
        return definition;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @Async
    public void batchUpdate(AlarmDefinitionBatchUpdateDTO dto, String username,
                            com.yelink.oplog.context.RequestContextHelper.RequestContext context) {
        // 初始化处理进度
        ImportProgressDTO build = ImportProgressDTO.builder()
                .code(Result.SUCCESS_CODE)
                .progress(Double.valueOf(Constant.ZERO_VALUE))
                .executionDescription("正在处理中，请耐心等候...")
                .executionStatus(false)
                .build();
        redisTemplate.opsForValue().set(RedisKeyPrefix.ALARM_DEFINITION_BATCH_EDIT_TASK, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
        List<AlarmDefinitionEntity> list = dto.getList();
        int rowTotal = list.size();
        try {
            for (int i = 0; i < list.size(); i++) {
                AlarmDefinitionEntity definitionEntity = list.get(i);

                // 更新告警定义
                definitionEntity.setAlarmClassifyId(dto.getAlarmClassifyId());
                definitionEntity.setUpdateBy(username);
                definitionEntity.setUpdateTime(new Date());
                updateAlarmDefinition(definitionEntity);
                // 处理进度
                Double processPercent = MathUtil.divideDouble(i + 1, rowTotal, 2);
                boolean finish = processPercent.compareTo(1.0) == 0;
                build = ImportProgressDTO.builder()
                        .code(Result.SUCCESS_CODE)
                        .progress(processPercent)
                        .executionDescription(finish ? "处理完成!" : "正在处理中，请耐心等候...")
                        .executionStatus(finish)
                        .importUrl(null)
                        .build();
                redisTemplate.opsForValue().set(RedisKeyPrefix.ALARM_DEFINITION_BATCH_EDIT_TASK, JSONObject.toJSONString(build), 2, TimeUnit.HOURS);
            }


            // 🔥 手动记录操作日志（批量操作，使用传入的上下文）
            String batchId = opLogManualRecorder.startBatch();
            for (int i = 0; i < list.size(); i++) {
                AlarmDefinitionEntity oldEntity = list.get(i);
                AlarmDefinitionEntity newEntity = list.get(i);

                // 使用 recordWithContext() 方法，传入上下文信息
                opLogManualRecorder.recordWithContext(
                        OpLogRecordRequest.inBatchWithChange(
                                batchId,
                                "工单管理",
                                OperationType.UPDATE,
                                "生产工单",
                                newEntity.getAlarmDefinitionCode(),
                                "批量更新生产工单",
                                username,
                                oldEntity,
                                newEntity
                        ),
                        context  // 传入从主线程获取的上下文
                );
            }
        } catch (Exception e) {
            CommonService commonService = SpringUtil.getBean(CommonService.class);
            build = commonService.getImportProgressDTO(RedisKeyPrefix.ALARM_DEFINITION_BATCH_EDIT_TASK, e);
            redisTemplate.opsForValue().set(RedisKeyPrefix.ALARM_DEFINITION_BATCH_EDIT_TASK, JSONObject.toJSONString(build), 2, TimeUnit.HOURS);
            // 手动触发事务回滚
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        }
    }

    @Override
    public String getBatchUpdateProgress() {
        return (String) redisTemplate.opsForValue().get(RedisKeyPrefix.ALARM_DEFINITION_BATCH_EDIT_TASK);
    }
}
