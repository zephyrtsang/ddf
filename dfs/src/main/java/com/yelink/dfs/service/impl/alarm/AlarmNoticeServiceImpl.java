package com.yelink.dfs.service.impl.alarm;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.alarm.AlarmRecoveryTypeEnum;
import com.yelink.dfs.constant.alarm.AlarmTypesEnum;
import com.yelink.dfs.constant.alarm.NoticeEnum;
import com.yelink.dfs.constant.target.TargetAlarmLevelEnum;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.alarm.AlarmNoticeEntity;
import com.yelink.dfs.entity.alarm.dto.AlarmCycleDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmLevelTimeDTO;
import com.yelink.dfs.entity.model.ModelSnapshot;
import com.yelink.dfs.entity.notice.NoticeEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.alarm.AlarmNoticeMapper;
import com.yelink.dfs.service.alarm.AlarmNoticeService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.notice.WebSocketService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.cache.RedisCache;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 这个告警发送需要进行优化成可配置
 *
 * @description: 告警通知业务
 * 单位管理员：火灾(短信、电话、弹窗、推送)、告警（app、web）、故障（app、web）、离线（app、web）
 * 区域管理员：火灾(短信、电话、弹窗、推送)、告警（app、web）
 * 网格管理员：火灾(短信、电话、弹窗、推送)、告警（短信、app）
 * 场所业主：火灾(短信、电话、弹窗、推送)、告警（短信、app）
 * 维装人员：测试（app推送）
 * 重复告警：app推送 web推送
 * @author: shuang
 * @time: 2020/6/23
 */
@Slf4j
@Service
@AllArgsConstructor
public class AlarmNoticeServiceImpl extends ServiceImpl<AlarmNoticeMapper, AlarmNoticeEntity> implements AlarmNoticeService {

    public static final String ADMIN = "admin";
    private WebSocketService webSocketService;
    private SysUserService sysUserService;
    private AlarmNoticeMapper alarmNoticeMapper;
    private SysUserService userService;
    private DictService dictService;

    @Override
    public void pushReAlarmAlarmNotice(AlarmEntity aggregateAlarm, ModelSnapshot modelSnapshot) {
        //重复告警暂时不通知
    }

    @Override
    public void pushFireAlarmNotice(AlarmEntity alarmEntity, ModelSnapshot modelSnapshot) {
        pushWeb(alarmEntity, modelSnapshot.getCmagName());
        pushWeb(alarmEntity, modelSnapshot.getAmagName());
        pushWeb(alarmEntity, modelSnapshot.getGmagName());
        pushWeb(alarmEntity, modelSnapshot.getFmagName());
    }


    @Override
    public void pushNormalAlarmNotice(AlarmEntity alarmEntity, ModelSnapshot modelSnapshot) {
        pushWeb(alarmEntity, modelSnapshot.getCmagName());
        pushWeb(alarmEntity, modelSnapshot.getAmagName());
        pushWeb(alarmEntity, modelSnapshot.getGmagName());
        pushWeb(alarmEntity, modelSnapshot.getFmagName());
    }

    @Override
    public void pushFaultOfflineAlarmNotice(AlarmEntity alarmEntity, ModelSnapshot modelSnapshot) {
        pushWeb(alarmEntity, modelSnapshot.getCmagName());
        pushWeb(alarmEntity, modelSnapshot.getAmagName());
    }


    @Override
    public AlarmNoticeEntity editNotice(AlarmNoticeEntity entity) {
        entity.setAlarmLevel(null);
        entity.setCreateBy(null);
        entity.setCreateTime(null);
        entity.setUpdateTime(new Date());
        updateById(entity);
        return getById(entity.getId());
    }

    @Override
    public List<AlarmNoticeEntity> list(Integer alarmLevel, String userId, String type) {
        QueryWrapper<AlarmNoticeEntity> wrapper = new QueryWrapper<>();
        LambdaQueryWrapper<AlarmNoticeEntity> lambda = wrapper.lambda();
        WrapperUtil.eq(lambda, AlarmNoticeEntity::getAlarmLevel, alarmLevel);
        WrapperUtil.like(lambda, AlarmNoticeEntity::getUserId, userId);
        WrapperUtil.like(lambda, AlarmNoticeEntity::getType, type);
        lambda.orderByDesc(AlarmNoticeEntity::getCreateTime);
        List<AlarmNoticeEntity> list = list(wrapper);
        list.forEach(alarmNoticeEntity -> {
            List<String> userIds = Arrays.asList(alarmNoticeEntity.getUserId().split(Constant.SEP));
            if (!CollectionUtils.isEmpty(userIds)) {
                List<Integer> ids = userIds.stream().map(Integer::valueOf).collect(Collectors.toList());
                List<SysUserEntity> sysUserEntities = sysUserService.listByIds(ids);
                List<String> nameList = new ArrayList<>();
                for (SysUserEntity sysUserEntity : sysUserEntities) {
                    nameList.add(sysUserEntity.getNickname());
                }
                alarmNoticeEntity.setNickName(StringUtils.join(nameList, Constant.SEP));

            }
            String[] noticeType = alarmNoticeEntity.getType().split(Constant.SEP);
            if (!CollectionUtils.isEmpty(Arrays.asList(noticeType))) {
                List<String> typeNames = new ArrayList<>();
                for (String noType : noticeType) {
                    String name = NoticeEnum.getNameByCode(Integer.parseInt(noType));
                    typeNames.add(name);
                }
                alarmNoticeEntity.setNoticeName(StringUtils.join(typeNames, Constant.SEP));
            }
        });
        return list;


    }

    private void pushWeb(AlarmEntity alarmEntity, String username) {
        if (StringUtils.isBlank(username)) {
            return;
        }
        NoticeEntity noticeEntity = NoticeEntity.builder()
                .username(username)
                .msgContent(JSON.toJSONString(alarmEntity))
                .build();
        webSocketService.sendMsg(noticeEntity);
    }

    @Override
    public void pushNotice(AlarmEntity alarmEntity) {
//        QueryWrapper<AlarmNoticeEntity> queryWrapper = new QueryWrapper<>();
//        queryWrapper.lambda().eq(AlarmNoticeEntity::getAlarmLevel, alarmEntity.getAlarmLevel());
//        AlarmNoticeEntity alarmNoticeEntity = getOne(queryWrapper);
//
//        String userIds = alarmNoticeEntity.getUserId();
//        String[] split = userIds.split(Constant.SEP);
//        int[] ids = new int[split.length];
//        for (int i = 0; i < split.length; i++) {
//            ids[i] = Integer.parseInt(split[i]);
//        }
//        List<SysUserEntity> sysUserEntities = sysUserService.selectListByIds(ids);
//
//        String types = alarmNoticeEntity.getType();
//        String[] noticeTypeArray = types.split(Constant.SEP);
//        for (String noticeType : noticeTypeArray) {
//            int noticeTypeInt = Integer.parseInt(noticeType);
//            if (NoticeEnum.WEBSOCKET.getCode() == noticeTypeInt) {
//                batchPushByWebsocket(sysUserEntities, alarmEntity);
//            }
//        }
    }

    @Override
    public void pushSystemNotice(AlarmEntity alarmEntity) {
        pushWeb(alarmEntity, ADMIN);
    }

    @Override
    public AlarmNoticeEntity editLevelTime(AlarmLevelTimeDTO alarmLevelTimeDTO, String username) {
        //等级
        Integer level = alarmLevelTimeDTO.getLevel();
        //时长
        Integer time = alarmLevelTimeDTO.getTime();
        LambdaQueryWrapper<AlarmNoticeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AlarmNoticeEntity::getAlarmLevel, level);
        AlarmNoticeEntity entity = this.getOne(wrapper);
        entity.setUpgradeDuration(time);
        this.updateById(entity);
        return entity;
    }

    @Override
    @RedisCache(prefix = "ALARM_LEVEL")
    public int getUpgradeDurationByLevelCode(String levelCode) {
        LambdaQueryWrapper<AlarmNoticeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AlarmNoticeEntity::getAlarmLevel, levelCode);
        AlarmNoticeEntity entity = this.getOne(wrapper);
        //默认告警升级时间是30s
        int upgradeDuration = 30;
        if (entity != null) {
            return entity.getUpgradeDuration();
        } else {
            return upgradeDuration;
        }


    }

    @Override
    public List<AlarmLevelTimeDTO> getLevelTime() {
        List<AlarmNoticeEntity> list = this.list();
        if (!CollectionUtils.isEmpty(list)) {
            Map<Integer, AlarmLevelTimeDTO> dtoMap = list.stream()
                    .map(o -> AlarmLevelTimeDTO.builder()
                            .level(o.getAlarmLevel())
                            .levelName(o.getAlarmLevelName())
                            .time(o.getUpgradeDuration())
                            .editFlag(true).build())
                    .collect(Collectors.toMap(AlarmLevelTimeDTO::getLevel, o -> o));
            Integer slightlevelCode = Integer.valueOf(TargetAlarmLevelEnum.SLIGHT_ALARM.getLevelCode());
            if (dtoMap.containsKey(slightlevelCode)) {
                AlarmLevelTimeDTO dto = dtoMap.get(slightlevelCode);
                dto.setNextLevelName(TargetAlarmLevelEnum.COMMONLY_ALARM.getLevelName());
            }
            Integer commonlylevelCode = Integer.valueOf(TargetAlarmLevelEnum.COMMONLY_ALARM.getLevelCode());
            if (dtoMap.containsKey(commonlylevelCode)) {
                AlarmLevelTimeDTO dto = dtoMap.get(commonlylevelCode);
                dto.setNextLevelName(TargetAlarmLevelEnum.SERIOUS_ALARM.getLevelName());
            }
            return new ArrayList<>(dtoMap.values());
        }
        return null;
    }

    @Override
    public Boolean editAlarmCycle(AlarmCycleDTO alarmCycleDTO, String username) {
        LambdaUpdateWrapper<DictEntity> wrapper = new LambdaUpdateWrapper<>();
        if (alarmCycleDTO.getAlarmType().equals(AlarmTypesEnum.FAULT_ALARM.getCode())) {
            //故障告警周期设置
            wrapper.eq(DictEntity::getType, Constant.ALARM_CYCLE_SETTING)
                    .eq(DictEntity::getCode, alarmCycleDTO.getAlarmType())
                    .set(DictEntity::getDes, alarmCycleDTO.getCycle().toString())
                    .set(DictEntity::getUpdateBy, username)
                    .set(DictEntity::getUpdateTime, new Date());
        } else if (alarmCycleDTO.getAlarmType().equals(AlarmTypesEnum.RECOVERY_ALARM.getCode())) {
            //恢复告警周期设置
            wrapper.eq(DictEntity::getType, Constant.ALARM_CYCLE_SETTING)
                    .eq(DictEntity::getCode, alarmCycleDTO.getAlarmType())
                    .set(DictEntity::getDes, alarmCycleDTO.getCycle().toString())
                    .set(DictEntity::getUpdateTime, new Date());
        }
        return dictService.update(wrapper);

    }

    @Override
    public AlarmCycleDTO getAlarmCycle(String alarmType) {
        LambdaQueryWrapper<DictEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictEntity::getType, Constant.ALARM_CYCLE_SETTING)
                .eq(DictEntity::getCode, alarmType)
                .orderByDesc(DictEntity::getId)
                .last("limit 1");
        DictEntity entity = dictService.getOne(wrapper);
        return AlarmCycleDTO.builder().alarmType(alarmType).cycle(Integer.valueOf(entity.getDes())).build();
    }


    private void batchPushByWebsocket(List<SysUserEntity> sysUserEntities, AlarmEntity alarmEntity) {
        for (SysUserEntity entity : sysUserEntities) {
            if (StringUtils.isBlank(entity.getUsername())) {
                return;
            }
            NoticeEntity noticeEntity = NoticeEntity.builder()
                    .username(entity.getUsername())
                    .msgContent(JSON.toJSONString(alarmEntity))
                    .build();
            webSocketService.sendMsg(noticeEntity);
        }
    }

    public AlarmNoticeEntity detail(Integer id) {
        AlarmNoticeEntity alarmNoticeEntity = alarmNoticeMapper.selectById(id);
        //获取通知类型
        String[] noticeType = alarmNoticeEntity.getType().split(Constant.SEP);
        if (!CollectionUtils.isEmpty(Arrays.asList(noticeType))) {
            List<String> typeNames = new ArrayList<>();
            for (String noType : noticeType) {
                String name = NoticeEnum.getNameByCode(Integer.parseInt(noType));
                typeNames.add(name);
            }
            alarmNoticeEntity.setNoticeName(StringUtils.join(typeNames, Constant.SEP));
        }
        //获取通知人员名字
        String[] userIds = alarmNoticeEntity.getUserId().split(Constant.SEP);
        if (!CollectionUtils.isEmpty(Arrays.asList(userIds))) {
            List<String> userNames = new ArrayList<>();
            for (String userId : userIds) {
                SysUserEntity entity = userService.getUserById(Integer.valueOf(userId));
                if (Objects.nonNull(entity)) {
                    userNames.add(entity.getNickname());
                }
            }
            alarmNoticeEntity.setNickName(StringUtils.join(userNames, Constant.SEP));
        }
        return alarmNoticeEntity;
    }

    @Override
    public AlarmCycleDTO getSmartRecoverAlarm() {
        String recoveryCode = AlarmRecoveryTypeEnum.SMART_RECOVERY.getCode();
        LambdaQueryWrapper<DictEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictEntity::getType, Constant.ALARM_CYCLE_SETTING)
                .eq(DictEntity::getCode, recoveryCode)
                .orderByDesc(DictEntity::getCreateTime)
                .orderByDesc(DictEntity::getId)
                .last("limit 1");
        DictEntity entity = dictService.getOne(wrapper);
        // 不存在则默认初始化
        if (entity == null) {
            entity = DictEntity.builder()
                    .type(Constant.ALARM_CYCLE_SETTING)
                    .code(recoveryCode)
                    .name(AlarmRecoveryTypeEnum.SMART_RECOVERY.getName())
                    // 单位为min
                    .des("10")
                    .build();
            dictService.save(entity);
        }
        return AlarmCycleDTO.builder().alarmType(recoveryCode).cycle(Integer.valueOf(entity.getDes())).build();
    }

    @Override
    public void updateSmartRecoverAlarm(Integer durationMin) {
        LambdaUpdateWrapper<DictEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(DictEntity::getType, Constant.ALARM_CYCLE_SETTING)
                .eq(DictEntity::getCode, AlarmRecoveryTypeEnum.SMART_RECOVERY.getCode())
                .set(DictEntity::getDes, durationMin.toString())
                .set(DictEntity::getUpdateTime, new Date());
        dictService.update(wrapper);
    }
}
