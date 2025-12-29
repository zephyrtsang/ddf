package com.yelink.dfs.service.impl.event;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.alarm.AlarmClassifyDescEnum;
import com.yelink.dfs.constant.event.EventClassifyDescEnum;
import com.yelink.dfs.constant.event.EventDataEnum;
import com.yelink.dfs.entity.event.EventClassifyEntity;
import com.yelink.dfs.entity.event.EventDefinitionEntity;
import com.yelink.dfs.entity.event.dto.EventClassifyDescDTO;
import com.yelink.dfs.entity.event.dto.EventClassifyVo;
import com.yelink.dfs.entity.event.dto.EventDetailDTO;
import com.yelink.dfs.entity.event.dto.EventDetailTempDTO;
import com.yelink.dfs.entity.model.ModelSnapshot;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.event.EventClassifyMapper;
import com.yelink.dfs.service.alarm.AlarmAndEventExtendService;
import com.yelink.dfs.service.event.EventClassifyService;
import com.yelink.dfs.service.event.EventDefinitionService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
public class EventClassifyServiceImpl extends ServiceImpl<EventClassifyMapper, EventClassifyEntity> implements EventClassifyService {
    @Resource
    private EventDefinitionService eventDefinitionService;
    @Resource
    private AlarmAndEventExtendService alarmAndEventExtendService;
    @Resource
    private SysUserService userService;
    @Override
    public List<EventClassifyDescDTO> getEventClassifyField() {
        return Arrays.stream(EventClassifyDescEnum.values()).map(
                item -> EventClassifyDescDTO.builder()
                        .model(item.getModel())
                        .name(item.getName())
                        .ename(item.getEname())
                        .build()).collect(Collectors.toList());
    }

    @Override
    public Page<EventClassifyEntity> listByPage(Integer pageSize, Integer currentPage, String eventClassifyName) {
        LambdaQueryWrapper<EventClassifyEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.like(wrapper, EventClassifyEntity::getEventClassifyName, eventClassifyName);
        Page<EventClassifyEntity> page;
        if (currentPage == null || pageSize == null) {
            List<EventClassifyEntity> list = this.list(wrapper);
            page = new Page<>(1, list.size(), list.size());
            page.setRecords(list);
        } else {
            page = this.page(new Page<>(currentPage, pageSize), wrapper);
        }
        Map<String, SysUserEntity> usernameMap = userService.selectList().stream().collect(Collectors.toMap(SysUserEntity::getUsername, Function.identity()));
        for (EventClassifyEntity entity : page.getRecords()) {
            List<EventClassifyDescDTO> eventClassifyDescDTOList = JSONArray.parseArray(entity.getEventClassifyDesc(), EventClassifyDescDTO.class);
            List<EventClassifyDescDTO> classifyDescList = new ArrayList<>();
            List<String> titleNameList = new ArrayList<>();
            for (int i = 0; i < eventClassifyDescDTOList.size(); i++) {
                int s = i + 1;
                String title = Constant.DETAIL_MESSAGE + s;
                EventClassifyDescDTO dto = eventClassifyDescDTOList.get(i);
                titleNameList.add(title);
                classifyDescList.add(EventClassifyDescDTO.builder().ename(dto.getName()).name(title).build());
            }
            entity.setDataSourcesName(EventDataEnum.getNameByCode(entity.getDataSources()));
            entity.setEventClassifyDescTitleList(titleNameList);
            entity.setEventClassifyDescDateList(classifyDescList);
            entity.setEventClassifyDesc(null);
            entity.setCreateByName(
                    Optional.ofNullable(usernameMap.get(entity.getCreateBy())).map(SysUserEntity::getNickname).orElse(null)
            );
            entity.setUpdateByName(
                    Optional.ofNullable(usernameMap.get(entity.getUpdateBy())).map(SysUserEntity::getNickname).orElse(null)
            );
        }
        return page;
    }


    @Override
    public String getEventClassifyDetail(Integer eventClassifyId, ModelSnapshot fobSnapshot) {
        if(fobSnapshot == null) {
            return null;
        }
        //目前版本只需考虑设备告警
        EventClassifyEntity entity = this.getById(eventClassifyId);
        String eventClassifyDesc = entity.getEventClassifyDesc();
        if(StringUtils.isEmpty(eventClassifyDesc)) {
            return null;
        }
        List<EventClassifyDescDTO> classifyDescArray = JSONArray.parseArray(eventClassifyDesc, EventClassifyDescDTO.class);
        List<EventDetailDTO> eventDetailList = new ArrayList<>();
        Map<String, String> map = dealFobSnapshotInfo(fobSnapshot);
        for (EventClassifyDescDTO eventClassifyDescDTO : classifyDescArray) {
            eventDetailList.add(EventDetailDTO.builder().ename(eventClassifyDescDTO.getEname())
                    .model(eventClassifyDescDTO.getModel())
                    .ename(eventClassifyDescDTO.getEname())
                    .name(eventClassifyDescDTO.getName())
                    .value(map.get(eventClassifyDescDTO.getEname()))
                    .build());
        }
        return JSONObject.toJSONString(eventDetailList);
    }

    /**
     * 处理快照信息
     *
     * @param fobSnapshot
     * @return
     */
    private Map<String, String> dealFobSnapshotInfo(ModelSnapshot fobSnapshot) {
        HashMap<String, String> map = new HashMap<>();
        map.put(EventClassifyDescEnum.GRID_NAME.getEname(), fobSnapshot.getGname());
        map.put(EventClassifyDescEnum.GRID_CODE.getEname(), fobSnapshot.getGcode());
        map.put(EventClassifyDescEnum.GRID_ID.getEname(), fobSnapshot.getGid() == null ? null : String.valueOf(fobSnapshot.getGid()));
        map.put(EventClassifyDescEnum.WORK_CENTER_NAME.getEname(), fobSnapshot.getWorkCenterName());
        map.put(EventClassifyDescEnum.WORK_CENTER_CODE.getEname(), fobSnapshot.getWorkCenterCode());
        map.put(EventClassifyDescEnum.TEAM_NAME.getEname(), fobSnapshot.getTeamName());
        map.put(EventClassifyDescEnum.TEAM_CODE.getEname(), fobSnapshot.getTeamCode());
        map.put(EventClassifyDescEnum.LINE_NAME.getEname(), fobSnapshot.getProductionLineName());
        map.put(EventClassifyDescEnum.LINE_CODE.getEname(), fobSnapshot.getProductionLineCode());
        map.put(EventClassifyDescEnum.LINE_ID.getEname(), fobSnapshot.getProductionLineId() == null ? null : String.valueOf(fobSnapshot.getProductionLineId()));
        map.put(EventClassifyDescEnum.DEVICE_NAME.getEname(), fobSnapshot.getDeviceName());
        map.put(EventClassifyDescEnum.DEVICE_CODE.getEname(), fobSnapshot.getDeviceCode());
        map.put(EventClassifyDescEnum.DEVICE_ID.getEname(), fobSnapshot.getDeviceId() == null ? null : String.valueOf(fobSnapshot.getDeviceId()));
//        map.put(EventClassifyDescEnum.WORK_ORDER_NAME.getEname(), fobSnapshot.getWorkOrderName());
        map.put(EventClassifyDescEnum.WORK_ORDER_NUMBER.getEname(), fobSnapshot.getWorkOrderNumber());
//        map.put(EventClassifyDescEnum.WORK_ORDER_ID.getEname(), fobSnapshot.getWorkOrderId() == null ? null : String.valueOf(fobSnapshot.getWorkOrderId()));
        map.put(AlarmClassifyDescEnum.INFLUENCE_WORK_HOUR.getEname(), fobSnapshot.getInfluenceWorkHour() == null ? null : String.valueOf(fobSnapshot.getInfluenceWorkHour()));
//        map.put(AlarmClassifyDescEnum.PRODUCT_ORDER_NUMBER.getEname(), fobSnapshot.getProductOrderNumber());
//        map.put(AlarmClassifyDescEnum.SALE_ORDER_NUMBER.getEname(), fobSnapshot.getSaleOrderNumber());
        map.put(EventClassifyDescEnum.MATERIAL_NAME.getEname(), fobSnapshot.getMaterialName());
        map.put(EventClassifyDescEnum.MATERIAL_CODE.getEname(), fobSnapshot.getMaterialCode());
//        map.put(EventClassifyDescEnum.MATERIAL_ID.getEname(), fobSnapshot.getMaterialId() == null ? null : String.valueOf(fobSnapshot.getMaterialId()));
//        map.put(AlarmClassifyDescEnum.MATERIAL_BATCH.getEname(), fobSnapshot.getMaterialStandard());
        map.put(EventClassifyDescEnum.MATERIAL_STANDARD.getEname(), fobSnapshot.getMaterialStandard());
        // 如果没有进行备注，则默认为事件定义的备注
        if (StringUtils.isNotBlank(fobSnapshot.getRemark())) {
            map.put(EventClassifyDescEnum.REMARK.getEname(), fobSnapshot.getRemark());
        }
        return map;
    }


    @Override
    public EventClassifyEntity getByCode(String eventClassifyCode) {
        LambdaQueryWrapper<EventClassifyEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EventClassifyEntity::getEventClassifyCode, eventClassifyCode);
        return this.getOne(wrapper);
    }

    @Override
    public Boolean updateEventClassify(EventClassifyEntity entity) {
        //处理关键字段信息
        JSONArray array = JSONArray.parseArray(JSON.toJSONString(entity.getEventClassifyDescDateList()));
        entity.setEventClassifyDesc(array.toString());
        return this.updateById(entity);
    }

    @Override
    public Boolean addEventClassify(EventClassifyEntity entity) {
        entity.setDataSources(EventDataEnum.MANUAL_ENTRY.getCode());
        //处理关键字段信息
        JSONArray array = JSONArray.parseArray(JSON.toJSONString(entity.getEventClassifyDescDateList()));
        entity.setEventClassifyDesc(array.toString());
        return this.save(entity);
    }

    @Override
    public EventClassifyEntity getEventClassifyDetail(Integer id) {
        EventClassifyEntity eventClassifyEntity = this.getById(id);
        List<EventClassifyDescDTO> dtos = JSONArray.parseArray(eventClassifyEntity.getEventClassifyDesc(), EventClassifyDescDTO.class);
        eventClassifyEntity.setEventClassifyDescDateList(dtos);
        eventClassifyEntity.setEventClassifyDesc(null);

        Map<String, SysUserEntity> usernameMap = userService.selectList().stream().collect(Collectors.toMap(SysUserEntity::getUsername, Function.identity()));
        eventClassifyEntity.setCreateByName(
                Optional.ofNullable(usernameMap.get(eventClassifyEntity.getCreateBy())).map(SysUserEntity::getNickname).orElse(null)
        );
        eventClassifyEntity.setUpdateByName(
                Optional.ofNullable(usernameMap.get(eventClassifyEntity.getUpdateBy())).map(SysUserEntity::getNickname).orElse(null)
        );
        return eventClassifyEntity;
    }

    @Override
    public Boolean remove(Integer id) {
        QueryWrapper<EventDefinitionEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(EventDefinitionEntity::getEventClassifyId, id);
        List<EventDefinitionEntity> list = eventDefinitionService.list(wrapper);
        if (!CollectionUtils.isEmpty(list)) {
            throw new ResponseException(RespCodeEnum.EVENT_CLASSIFY_ALREADY_ASSOCIATED);

        }
        return this.removeById(id);
    }

    @Override
    public List<EventClassifyVo> getEventClassifyName() {
        List<EventClassifyEntity> eventClassifyEntityList = this.list();
        if (!CollectionUtils.isEmpty(eventClassifyEntityList)) {
            return eventClassifyEntityList.stream().map(o ->
                    EventClassifyVo.builder()
                            .eventClassifyId(o.getId())
                            .eventClassifyCode(o.getEventClassifyCode())
                            .eventClassifyName(o.getEventClassifyName())
                            .classifyId(o.getId())
                            .classifyCode(o.getEventClassifyCode())
                            .classifyName(o.getEventClassifyName())
                            .build())
                    .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    /**
     * 获取事件的字段列表(用于pad端新增事件)
     *
     * @param classifyId
     * @return
     */
    @Override
    public List<EventDetailTempDTO> getEventFieldList(Integer classifyId) {
        EventClassifyEntity classifyEntity = this.getById(classifyId);
        List<EventDetailTempDTO> list = new ArrayList<>();
        if (classifyEntity == null || StringUtils.isBlank(classifyEntity.getEventClassifyDesc())) {
            return list;
        }
        String classifyDesc = classifyEntity.getEventClassifyDesc();
        List<EventClassifyDescDTO> dtos = JSONArray.parseArray(classifyDesc, EventClassifyDescDTO.class);
        for (EventClassifyDescDTO dto : dtos) {
            String model = dto.getModel();
            EventDetailTempDTO build = EventDetailTempDTO.builder()
                    .model(model)
                    .ename(dto.getEname())
                    .name(dto.getName())
                    .type("select")
                    .build();
            if (EventClassifyDescEnum.ABNORMAL_INFORMATION.getModel().equals(model)
                    || EventClassifyDescEnum.REMARK.getModel().equals(model)) {
                build.setType("text");
            }
            list.add(build);
        }
        return list;
    }

    /**
     * 通过字段的值判断当前字段的列表(用于pad端新增事件)
     *
     * @param currentEname
     * @param fieldList
     * @return
     */
    @Override
    public List<String> getCurrentFieldList(String currentEname, List<EventDetailTempDTO> fieldList) {
        String model = EventClassifyDescEnum.getModelByEname(currentEname);
        if (StringUtils.isBlank(model) || CollectionUtils.isEmpty(fieldList)) {
            return new ArrayList<>();
        }
        HashMap<String, String> higherModelMap = new HashMap<>(7);
        higherModelMap.put(EventClassifyDescEnum.GRID_ID.getModel(), null);
        higherModelMap.put(EventClassifyDescEnum.LINE_ID.getModel(), EventClassifyDescEnum.GRID_ID.getModel());
        higherModelMap.put(EventClassifyDescEnum.DEVICE_ID.getModel(), EventClassifyDescEnum.LINE_ID.getModel());
        higherModelMap.put(EventClassifyDescEnum.WORK_ORDER_ID.getModel(), EventClassifyDescEnum.LINE_ID.getModel());
        higherModelMap.put(EventClassifyDescEnum.MATERIAL_ID.getModel(), EventClassifyDescEnum.WORK_ORDER_ID.getModel());
        higherModelMap.put(EventClassifyDescEnum.ABNORMAL_INFORMATION.getModel(), null);
        higherModelMap.put(EventClassifyDescEnum.REMARK.getModel(), null);
        String higherModel = higherModelMap.get(model);
        String ename = null;
        String value = null;
        //2.判断当前字段的上一级有没有值，有则筛选,没有则查询全部
        if (StringUtils.isNotBlank(higherModel)) {
            List<EventDetailTempDTO> highers = fieldList.stream().filter(o -> higherModel.equals(o.getModel())).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(highers)) {
                ename = highers.get(0).getEname();
                value = highers.get(0).getValue();
            }
        }
        return alarmAndEventExtendService.getCurrentListForEvent(ename, value, currentEname);
    }

}
