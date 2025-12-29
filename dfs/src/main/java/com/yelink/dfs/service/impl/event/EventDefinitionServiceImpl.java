package com.yelink.dfs.service.impl.event;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.AppendixTypeEnum;
import com.yelink.dfs.constant.alarm.AlarmDataEnum;
import com.yelink.dfs.constant.event.DefaultEventClassifyEnum;
import com.yelink.dfs.constant.event.DefaultEventDefinitionEnum;
import com.yelink.dfs.constant.event.EventDataEnum;
import com.yelink.dfs.entity.event.EventClassifyEntity;
import com.yelink.dfs.entity.event.EventDefinitionEntity;
import com.yelink.dfs.entity.event.dto.EventDefinitionExcelDTO;
import com.yelink.dfs.entity.event.dto.EventDefinitionVo;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.event.EventDefinitionMapper;
import com.yelink.dfs.service.common.AppendixService;
import com.yelink.dfs.service.event.EventClassifyService;
import com.yelink.dfs.service.event.EventDefinitionService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2022-01-07 11:52
 */
@Slf4j
@Service
public class EventDefinitionServiceImpl extends ServiceImpl<EventDefinitionMapper, EventDefinitionEntity> implements EventDefinitionService {

    @Resource
    private EventClassifyService eventClassifyService;
    @Resource
    private SysUserService userService;
    @Resource
    private AppendixService appendixService;
    @Resource
    private UserAuthenService userAuthenService;

    @Override
    public Page<EventDefinitionEntity> listByPage(Integer pageSize, Integer currentPage, String eventClassifyName, String eventDefinitionName) {
        Page<EventDefinitionEntity> page = new Page<>();
        LambdaQueryWrapper<EventDefinitionEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.eq(wrapper, EventDefinitionEntity::getEventClassifyName, eventClassifyName);
        WrapperUtil.eq(wrapper, EventDefinitionEntity::getEventDefinitionName, eventDefinitionName);
        if (currentPage == null || pageSize == null) {
            List<EventDefinitionEntity> list = this.list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(currentPage, pageSize), wrapper);
        }
        showName(page.getRecords());
        return page;
    }

    private void showName(List<EventDefinitionEntity> record) {
        Map<String, SysUserEntity> usernameMap = userService.selectList().stream().collect(Collectors.toMap(SysUserEntity::getUsername, Function.identity()));
        for (EventDefinitionEntity eventDefinitionEntity : record) {
            eventDefinitionEntity.setDataSourcesName(EventDataEnum.getNameByCode(eventDefinitionEntity.getDataSources()));
            eventDefinitionEntity.setCreateByName(
                    Optional.ofNullable(usernameMap.get(eventDefinitionEntity.getCreateBy())).map(SysUserEntity::getNickname).orElse(null)
            );
            eventDefinitionEntity.setUpdateByName(
                    Optional.ofNullable(usernameMap.get(eventDefinitionEntity.getUpdateBy())).map(SysUserEntity::getNickname).orElse(null)
            );
        }
    }

    @Override
    public void saveEventDefinition(EventDefinitionEntity entity) {
        LambdaQueryWrapper<EventDefinitionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EventDefinitionEntity::getEventDefinitionCode, entity.getEventDefinitionCode());
        EventDefinitionEntity definitionEntity = this.getOne(wrapper);
        if (definitionEntity != null) {
            throw new ResponseException(RespCodeEnum.EVENT_DEFINITION_CODE_ID_ADD_REPEAT);
        }
        EventClassifyEntity eventClassifyEntity = eventClassifyService.getById(entity.getEventClassifyId());
        entity.setEventClassifyName(eventClassifyEntity == null ? null : eventClassifyEntity.getEventClassifyName());
        entity.setDataSources(EventDataEnum.MANUAL_ENTRY.getCode());
        this.save(entity);
        saveAppendix(entity, false);
    }


    @Override
    public void updateEventDefinition(EventDefinitionEntity entity) {
        EventClassifyEntity eventClassifyEntity = eventClassifyService.getById(entity.getEventClassifyId());
        entity.setEventDefinitionName(entity.getEventDefinitionName());
        entity.setEventClassifyName(eventClassifyEntity == null ? null : eventClassifyEntity.getEventClassifyName());
        entity.setDataSources(EventDataEnum.MANUAL_ENTRY.getCode());
        this.updateById(entity);
        saveAppendix(entity, true);
    }

    private void saveAppendix(EventDefinitionEntity entity, boolean deleteOld) {
        String relateId = String.valueOf(entity.getId());
        if (deleteOld) {
            appendixService.removeByRelateId(relateId, AppendixTypeEnum.EVENT_DEFINITION_APPENDIX.getCode());
        }
        List<AppendixEntity> appendixList = entity.getAppendixList();
        if (!CollectionUtils.isEmpty(appendixList)) {
            String username = userAuthenService.getUsername();
            appendixService.addAppendix(appendixList, AppendixTypeEnum.EVENT_DEFINITION_APPENDIX, relateId, entity.getEventDefinitionName(), username);
        }
    }

    @Override
    public List<EventDefinitionVo> getAllList(Integer classifyId) {
        List<EventDefinitionEntity> list = lambdaQuery()
                .eq(classifyId != null, EventDefinitionEntity::getEventClassifyId, classifyId)
                .list();
        return list.stream().map(o -> EventDefinitionVo.builder()
                .eventDefinitionCode(o.getEventDefinitionCode())
                .name(o.getEventDefinitionName())
                .code(o.getEventDefinitionCode())
                .remark(o.getRemark())
                .build()
        ).collect(Collectors.toList());
    }

    @Override
    public JSONObject importExcel(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (!ExcelUtil.isExcelFile(originalFilename)) {
            throw new ResponseException(RespCodeEnum.PARSING_DATA_IS_EMPTY);
        }
        List<EventDefinitionExcelDTO> dtos = EasyExcelUtil.analysisExcel(file, EventDefinitionExcelDTO.class);
        JSONObject jsonObject = new JSONObject();
        if (!CollectionUtils.isEmpty(dtos)) {
            //实体类中
            List<String> definitionCodes = this.list().stream().map(EventDefinitionEntity::getEventDefinitionCode).collect(Collectors.toList());
            //导入的
            Map<String, Integer> countMap = dtos.stream().collect(Collectors.toMap(EventDefinitionExcelDTO::getEventDefinitionCode, o -> 1, Integer::sum));
            Map<String, Integer> classifyNameIdMap = eventClassifyService.list().stream().collect(Collectors.toMap(EventClassifyEntity::getEventClassifyName, EventClassifyEntity::getId, (v1, v2) -> v2));
            //过滤出可以导入的数据
            List<EventDefinitionExcelDTO> wrongs = new ArrayList<>();
            for (EventDefinitionExcelDTO dto : dtos) {
                if (StringUtils.isEmpty(dto.getEventDefinitionCode())
                        || StringUtils.isEmpty(dto.getEventDefinitionName())
                        || StringUtils.isEmpty(dto.getEventClassifyName())) {
                    wrongs.add(dto);
                    dto.setImportReason("必要字段缺失");
                    continue;
                }
                // id重复
                Integer count = countMap.get(dto.getEventDefinitionCode());
                if (count != null && count > 1) {
                    dto.setImportReason("事件ID重复");
                    wrongs.add(dto);
                    continue;
                }
                // id之前已经存在
                if (definitionCodes.contains(dto.getEventDefinitionCode())) {
                    dto.setImportReason("事件ID已存在");
                    wrongs.add(dto);
                    continue;
                }
                // 告警类型名称未定义
                Integer classifyId = classifyNameIdMap.get(dto.getEventClassifyName());
                dto.setEventClassifyId(classifyId);
                if (classifyId == null) {
                    dto.setImportReason("事件类型名称未定义");
                    wrongs.add(dto);
                }
            }
            jsonObject.put("wrong", wrongs);
            dtos.removeAll(wrongs);
            jsonObject.put("import", dtos);
            return jsonObject;
        }
        return jsonObject;
    }

    @Override
    public void saveDefinitionImport(List<EventDefinitionExcelDTO> dtoList) {
        if (CollectionUtils.isEmpty(dtoList)) {
            return;
        }
        List<EventDefinitionEntity> definitionEntityArrayList = new ArrayList<>();
        for (EventDefinitionExcelDTO dto : dtoList) {
            definitionEntityArrayList.add(EventDefinitionEntity.builder()
                    .eventDefinitionCode(dto.getEventDefinitionCode())
                    .eventDefinitionName(dto.getEventDefinitionName())
                    .eventClassifyName(dto.getEventClassifyName())
                    .eventClassifyId(dto.getEventClassifyId())
                    .remark(dto.getRemark())
                    .improvementMeasure(dto.getImprovementMeasure())
                    .dataSources(AlarmDataEnum.MANUAL_ENTRY.getCode())
                    .dataSourcesName(AlarmDataEnum.MANUAL_ENTRY.getName())
                    .createTime(Objects.nonNull(dto.getCreateTime()) ? dto.getCreateTime() : new Date())
                    .build());
        }
        this.saveBatch(definitionEntityArrayList);
    }


    @Override
    public EventDefinitionEntity detailEventDefinition(Integer id) {
        EventDefinitionEntity one = getById(id);
        showName(Collections.singletonList(one));
        one.setAppendixList(
                appendixService.listByRelateId(String.valueOf(one.getId()), AppendixTypeEnum.EVENT_DEFINITION_APPENDIX.getCode())
        );
        return one;
    }

    @Override
    public EventDefinitionEntity getDefaultDefinition(DefaultEventDefinitionEnum definitionEnum) {
        // 类型
        DefaultEventClassifyEnum classifyEnum = definitionEnum.getDefaultClassifyEnum();
        EventClassifyEntity classify = eventClassifyService.lambdaQuery().eq(EventClassifyEntity::getEventClassifyCode, classifyEnum.getClassifyCode()).one();
        if (classify == null) {
            // 删除相关的定义
            lambdaUpdate().eq(EventDefinitionEntity::getEventDefinitionCode, definitionEnum.getDefinitionCode()).remove();
            classify = EventClassifyEntity.builder()
                    .eventClassifyCode(classifyEnum.getClassifyCode())
                    .eventClassifyName(classifyEnum.getClassifyName())
                    .eventClassifyDesc(Collections.emptyList().toString())
                    .dataSources(classifyEnum.getDataSources())
                    .build();
            eventClassifyService.save(classify);
        }
        // 定义
        EventDefinitionEntity definition = lambdaQuery().eq(EventDefinitionEntity::getEventDefinitionCode, definitionEnum.getDefinitionCode()).one();
        if (definition == null) {
            definition = EventDefinitionEntity.builder()
                    .eventDefinitionCode(definitionEnum.getDefinitionCode())
                    .eventDefinitionName(definitionEnum.getDefinitionName())
                    .eventClassifyId(classify.getId())
                    .eventClassifyName(classify.getEventClassifyName())
                    .dataSources(classifyEnum.getDataSources())
                    .build();
            this.save(definition);
        }
        return definition;
    }
}
