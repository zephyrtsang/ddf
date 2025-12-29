package com.yelink.dfs.service.impl.alarm;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.alarm.AlarmClassifyDescEnum;
import com.yelink.dfs.constant.alarm.AlarmDataEnum;
import com.yelink.dfs.constant.event.EventClassifyDescEnum;
import com.yelink.dfs.entity.alarm.AlarmClassifyEntity;
import com.yelink.dfs.entity.alarm.dto.AlarmClassifyDescDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmClassifyVo;
import com.yelink.dfs.entity.alarm.dto.AlarmDetailDTO;
import com.yelink.dfs.entity.model.ModelSnapshot;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.alarm.AlarmClassifyMapper;
import com.yelink.dfs.service.alarm.AlarmClassifyService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.utils.WrapperUtil;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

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
 * @author yangyang
 * @Date 2021-11-02 19:23
 */
@Service
@AllArgsConstructor
public class AlarmClassifyServiceImpl extends ServiceImpl<AlarmClassifyMapper, AlarmClassifyEntity> implements AlarmClassifyService {

    @Resource
    private SysUserService userService;

    @Override
    public List<AlarmClassifyDescDTO> getAlarmClassifyField() {
        return Arrays.stream(AlarmClassifyDescEnum.values()).map(
                item -> AlarmClassifyDescDTO.builder()
                        .model(item.getModel())
                        .name(item.getName())
                        .ename(item.getEname())
                        .build()).collect(Collectors.toList());
    }


    @Override
    public Page<AlarmClassifyEntity> listByPage(Integer pageSize, Integer currentPage, String alarmClassifyName) {
        LambdaQueryWrapper<AlarmClassifyEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.like(wrapper, AlarmClassifyEntity::getAlarmClassifyName, alarmClassifyName);
        Page<AlarmClassifyEntity> page;
        if (currentPage == null || pageSize == null) {
            List<AlarmClassifyEntity> list = this.list(wrapper);
            page = new Page<>(1, list.size(), list.size());
            page.setRecords(list);
        } else {
            page = this.page(new Page<>(currentPage, pageSize), wrapper);
        }
        Map<String, SysUserEntity> usernameMap = userService.selectList().stream().collect(Collectors.toMap(SysUserEntity::getUsername, Function.identity()));
        for (AlarmClassifyEntity entity : page.getRecords()) {
            List<AlarmClassifyDescDTO> alarmClassifyDescDTOList = JSONArray.parseArray(entity.getAlarmClassifyDesc(), AlarmClassifyDescDTO.class);
            List<AlarmClassifyDescDTO> classifyDescList = new ArrayList<>();
            List<String> titleNameList = new ArrayList<>();
            for (int i = 0; i < alarmClassifyDescDTOList.size(); i++) {
                int s = i + 1;
                String title = Constant.DETAIL_MESSAGE + s;
                AlarmClassifyDescDTO dto = alarmClassifyDescDTOList.get(i);
                titleNameList.add(title);
                classifyDescList.add(AlarmClassifyDescDTO.builder().ename(dto.getName()).name(title).build());
            }
            entity.setDataSourcesName(AlarmDataEnum.getNameByCode(entity.getDataSources()));
            entity.setAlarmClassifyDescTitleList(titleNameList);
            entity.setAlarmClassifyDescDateList(classifyDescList);
            entity.setAlarmClassifyDesc(null);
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
    public String getAlarmClassifyDetail(Integer alarmClassifyId, ModelSnapshot modelSnapshot, String abnormalInformation) {
        if (modelSnapshot == null) {
            return null;
        }
        //目前版本只需考虑设备告警
        AlarmClassifyEntity entity = this.getById(alarmClassifyId);
        String alarmClassifyDesc = entity.getAlarmClassifyDesc();
        if(StringUtils.isEmpty(alarmClassifyDesc)) {
            return null;
        }
        List<AlarmClassifyDescDTO> classifyDescArray = JSONArray.parseArray(alarmClassifyDesc, AlarmClassifyDescDTO.class);
        Map<String, String> map = dealFobSnapshotInfo(modelSnapshot);
        map.put(AlarmClassifyDescEnum.ABNORMAL_INFORMATION.getEname(), abnormalInformation);
        List<AlarmDetailDTO> alarmDetailList = new ArrayList<>();
        for (AlarmClassifyDescDTO alarmClassifyDescDTO : classifyDescArray) {
            alarmDetailList.add(AlarmDetailDTO.builder()
                    .model(alarmClassifyDescDTO.getModel())
                    .ename(alarmClassifyDescDTO.getEname())
                    .name(alarmClassifyDescDTO.getName())
                    .value(map.get(alarmClassifyDescDTO.getEname()))
                    .build());
        }
        return JSONObject.toJSONString(alarmDetailList);
    }

    /**
     * 处理快照信息
     *
     * @param modelSnapshot
     * @return
     */
    private Map<String, String> dealFobSnapshotInfo(ModelSnapshot modelSnapshot) {
        HashMap<String, String> map = new HashMap<>(16);
        map.put(AlarmClassifyDescEnum.GRID_NAME.getEname(), modelSnapshot.getGname());
        map.put(AlarmClassifyDescEnum.GRID_CODE.getEname(), modelSnapshot.getGcode());
        map.put(AlarmClassifyDescEnum.GRID_ID.getEname(), modelSnapshot.getGid() == null ? null : String.valueOf(modelSnapshot.getGid()));
        map.put(EventClassifyDescEnum.WORK_CENTER_NAME.getEname(), modelSnapshot.getWorkCenterName());
        map.put(EventClassifyDescEnum.WORK_CENTER_CODE.getEname(), modelSnapshot.getWorkCenterCode());
        map.put(EventClassifyDescEnum.TEAM_NAME.getEname(), modelSnapshot.getTeamName());
        map.put(EventClassifyDescEnum.TEAM_CODE.getEname(), modelSnapshot.getTeamCode());
        map.put(AlarmClassifyDescEnum.LINE_NAME.getEname(), modelSnapshot.getProductionLineName());
        map.put(AlarmClassifyDescEnum.LINE_CODE.getEname(), modelSnapshot.getProductionLineCode());
        map.put(AlarmClassifyDescEnum.LINE_ID.getEname(), modelSnapshot.getProductionLineId() == null ? null : String.valueOf(modelSnapshot.getProductionLineId()));
        map.put(AlarmClassifyDescEnum.DEVICE_NAME.getEname(), modelSnapshot.getDeviceName());
        map.put(AlarmClassifyDescEnum.DEVICE_CODE.getEname(), modelSnapshot.getDeviceCode());
//        map.put(AlarmClassifyDescEnum.DEVICE_ID.getEname(), modelSnapshot.getDeviceId() == null ? null : String.valueOf(modelSnapshot.getDeviceId()));
//        map.put(AlarmClassifyDescEnum.WORK_ORDER_NAME.getEname(), modelSnapshot.getWorkOrderName());
        map.put(AlarmClassifyDescEnum.WORK_ORDER_NUMBER.getEname(), modelSnapshot.getWorkOrderNumber());
//        map.put(AlarmClassifyDescEnum.WORK_ORDER_ID.getEname(), modelSnapshot.getWorkOrderId() == null ? null : String.valueOf(modelSnapshot.getWorkOrderId()));
        map.put(AlarmClassifyDescEnum.INFLUENCE_WORK_HOUR.getEname(), modelSnapshot.getInfluenceWorkHour() == null ? null : String.valueOf(modelSnapshot.getInfluenceWorkHour()));
//        map.put(AlarmClassifyDescEnum.PRODUCT_ORDER_NUMBER.getEname(), modelSnapshot.getProductOrderNumber());
//        map.put(AlarmClassifyDescEnum.SALE_ORDER_NUMBER.getEname(), modelSnapshot.getSaleOrderNumber());
        map.put(AlarmClassifyDescEnum.MATERIAL_NAME.getEname(), modelSnapshot.getMaterialName());
        map.put(AlarmClassifyDescEnum.MATERIAL_CODE.getEname(), modelSnapshot.getMaterialCode());
//        map.put(AlarmClassifyDescEnum.MATERIAL_ID.getEname(), modelSnapshot.getMaterialId() == null ? null : String.valueOf(modelSnapshot.getMaterialId()));
//        map.put(AlarmClassifyDescEnum.MATERIAL_STANDARD.getEname(), modelSnapshot.getMaterialStandard());
//        map.put(AlarmClassifyDescEnum.MATERIAL_BATCH.getEname(), modelSnapshot.getMaterialStandard());
        map.put(EventClassifyDescEnum.REMARK.getEname(), modelSnapshot.getRemark());
        return map;
    }


    @Override
    public AlarmClassifyEntity getByCode(String alarmClassifyCode) {
        LambdaQueryWrapper<AlarmClassifyEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AlarmClassifyEntity::getAlarmClassifyCode, alarmClassifyCode);
        return this.getOne(wrapper);
    }

    @Override
    public Boolean updateAlarmClassify(AlarmClassifyEntity entity) {
        //过滤掉alarmClassifyDescDateList中model为空的
        if(!CollectionUtils.isEmpty(entity.getAlarmClassifyDescDateList())){
            entity.setAlarmClassifyDescDateList(entity.getAlarmClassifyDescDateList().stream().filter(o -> StringUtils.isNotBlank(o.getModel())).toList());
        }
        //处理关键字段信息
        JSONArray array = JSONArray.parseArray(JSON.toJSONString(entity.getAlarmClassifyDescDateList()));
        entity.setAlarmClassifyDesc(array.toString());
        return this.updateById(entity);
    }

    @Override
    public AlarmClassifyEntity addAlarmClassify(AlarmClassifyEntity entity) {
        entity.setDataSources(AlarmDataEnum.MANUAL_ENTRY.getCode());
        //过滤掉alarmClassifyDescDateList中model为空的
        if(!CollectionUtils.isEmpty(entity.getAlarmClassifyDescDateList())){
            entity.setAlarmClassifyDescDateList(entity.getAlarmClassifyDescDateList().stream().filter(o -> StringUtils.isNotBlank(o.getModel())).toList());
        }
        //处理关键字段信息
        JSONArray array = JSONArray.parseArray(JSON.toJSONString(entity.getAlarmClassifyDescDateList()));
        entity.setAlarmClassifyDesc(array.toString());
        this.save(entity);
        return entity;
    }

    @Override
    public AlarmClassifyEntity getAlarmClassifyDetail(Integer id) {
        AlarmClassifyEntity alarmClassifyEntity = this.getById(id);
        Map<String, SysUserEntity> usernameMap = userService.selectList().stream().collect(Collectors.toMap(SysUserEntity::getUsername, Function.identity()));
        List<AlarmClassifyDescDTO> dtos = JSONArray.parseArray(alarmClassifyEntity.getAlarmClassifyDesc(), AlarmClassifyDescDTO.class);
        alarmClassifyEntity.setAlarmClassifyDescDateList(dtos);
        alarmClassifyEntity.setAlarmClassifyDesc(null);
        alarmClassifyEntity.setCreateByName(
                Optional.ofNullable(usernameMap.get(alarmClassifyEntity.getCreateBy())).map(SysUserEntity::getNickname).orElse(null)
        );
        alarmClassifyEntity.setUpdateByName(
                Optional.ofNullable(usernameMap.get(alarmClassifyEntity.getUpdateBy())).map(SysUserEntity::getNickname).orElse(null)
        );
        return alarmClassifyEntity;
    }

    @Override
    public List<AlarmClassifyVo> getAlarmClassifyName() {
        List<AlarmClassifyEntity> alarmClassifyEntityList = this.list();
        if (!CollectionUtils.isEmpty(alarmClassifyEntityList)) {
            return alarmClassifyEntityList.stream().map(o ->
                    AlarmClassifyVo.builder()
                            .alarmClassifyId(o.getAlarmClassifyId())
                            .classifyId(o.getAlarmClassifyId())
                            .alarmClassifyName(o.getAlarmClassifyName())
                            .classifyName(o.getAlarmClassifyName())
                            .alarmClassifyCode(o.getAlarmClassifyCode())
                            .classifyCode(o.getAlarmClassifyCode())
                            .build())
                    .collect(Collectors.toList());
        }
        return new ArrayList<>();

    }
}
