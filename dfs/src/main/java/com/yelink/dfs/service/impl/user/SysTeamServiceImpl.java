package com.yelink.dfs.service.impl.user;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.maintain.MaintainSchemeStatusEnum;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.maintain.MaintainSchemeEntity;
import com.yelink.dfs.entity.model.WorkCenterTeamEntity;
import com.yelink.dfs.entity.model.WorkCenterTeamRelevanceEntity;
import com.yelink.dfs.entity.model.dto.ExcelTeamDTO;
import com.yelink.dfs.entity.model.dto.ExcelTeamTypeDTO;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderTeamEntity;
import com.yelink.dfs.entity.order.WorkOrderTeamRelevanceEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderBasicUnitQueryDTO;
import com.yelink.dfs.entity.user.SysTeamBindWarehouseEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.entity.user.dto.TeamImportDTO;
import com.yelink.dfs.mapper.maintain.MaintainSchemeMapper;
import com.yelink.dfs.mapper.model.WorkCenterMapper;
import com.yelink.dfs.mapper.order.WorkOrderMapper;
import com.yelink.dfs.mapper.order.WorkOrderTeamRelevanceMapper;
import com.yelink.dfs.mapper.user.SysTeamMapper;
import com.yelink.dfs.open.v1.user.dto.SysTeamPageDTO;
import com.yelink.dfs.open.v2.common.constant.BatchOperationErrorType;
import com.yelink.dfs.open.v2.common.util.BatchOperationResultBuilder;
import com.yelink.dfs.open.v2.model.dto.TeamBatchInsertDTO;
import com.yelink.dfs.open.v2.model.dto.TeamBatchSyncDTO;
import com.yelink.dfs.open.v2.model.dto.TeamBatchUpdateDTO;
import com.yelink.dfs.open.v2.model.dto.TeamDetailQueryDTO;
import com.yelink.dfs.open.v2.model.dto.TeamInsertOrUpdateDTO;
import com.yelink.dfs.open.v2.model.dto.TeamQueryDTO;
import com.yelink.dfs.open.v2.model.vo.TeamBatchDeleteResultVO;
import com.yelink.dfs.open.v2.model.vo.TeamBatchInsertResultVO;
import com.yelink.dfs.open.v2.model.vo.TeamBatchUpdateResultVO;
import com.yelink.dfs.open.v2.model.vo.TeamSyncResultVO;
import com.yelink.dfs.open.v2.model.vo.TeamVO;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.model.WorkCenterTeamRelevanceService;
import com.yelink.dfs.service.model.WorkCenterTeamService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderTeamService;
import com.yelink.dfs.service.user.SysTeamBindWarehouseService;
import com.yelink.dfs.service.user.SysTeamService;
import com.yelink.dfs.service.user.SysTeamUserService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.service.user.TeamTypeDefService;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.TeamRoleEnum;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import com.yelink.dfscommon.entity.dfs.SysTeamUserEntity;
import com.yelink.dfscommon.entity.dfs.TeamTypeDefEntity;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.dfscommon.exception.BatchOperationException;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.ValidateUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service
 *
 * @author zhenghengqiu
 * @Date 2022-05-31 15:59
 */
@Slf4j
@Service
@AllArgsConstructor
public class SysTeamServiceImpl extends ServiceImpl<SysTeamMapper, SysTeamEntity> implements SysTeamService {

    private SysTeamUserService sysTeamUserService;
    private SysUserService sysUserService;
    private SysTeamBindWarehouseService sysTeamBindWarehouseService;
    private SysTeamMapper sysTeamMapper;
    private WorkCenterTeamService workCenterTeamService;
    private WorkCenterMapper workCenterMapper;
    private WorkOrderMapper workOrderMapper;
    private WorkOrderTeamRelevanceMapper workOrderTeamRelevanceMapper;
    private WorkOrderTeamService workOrderTeamService;
    //    private AssignmentInterface assignmentInterface;
    private MessagePushToKafkaService messagePushToKafkaService;
    private WorkCenterTeamRelevanceService workCenterTeamRelevanceService;
    private ImportProgressService importProgressService;
    private ImportDataRecordService importDataRecordService;
    private MaintainSchemeMapper maintainSchemeMapper;
    private TeamTypeDefService teamTypeDefService;
    private UserAuthenService userAuthenService;
    private WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService;
    private RedisTemplate redisTemplate;

    @Override
    public Page<SysTeamEntity> list(SysTeamPageDTO dto) {
        LambdaQueryWrapper<SysTeamEntity> queryWrapper = new LambdaQueryWrapper<>();
        WrapperUtil.eq(queryWrapper, SysTeamEntity::getTeamType, dto.getTeamType());
        WrapperUtil.eq(queryWrapper, SysTeamEntity::getTeamCode, dto.getTeamCode());
        WrapperUtil.like(queryWrapper, SysTeamEntity::getTeamName, dto.getTeamName());
        WrapperUtil.eq(queryWrapper, SysTeamEntity::getLeaderName, dto.getLeaderName());
        //工作中心筛选
        if (dto.getWorkCenterId() != null) {
            List<WorkCenterTeamEntity> workCenterTeamEntityList = workCenterTeamService.lambdaQuery()
                    .eq(WorkCenterTeamEntity::getWorkCenterId, dto.getWorkCenterId()).list();
            if (CollectionUtils.isEmpty(workCenterTeamEntityList)) {
                return new Page<>();
            }
            queryWrapper.in(SysTeamEntity::getId, workCenterTeamEntityList.stream().map(WorkCenterTeamEntity::getTeamId)
                    .collect(Collectors.toList()));
        }
        if (StringUtils.isNotBlank(dto.getUserName())) {
            List<Integer> teamIds = sysTeamUserService.lambdaQuery().select(SysTeamUserEntity::getTeamId)
                    .eq(SysTeamUserEntity::getUserName, dto.getUserName()).list()
                    .stream().map(SysTeamUserEntity::getTeamId).collect(Collectors.toList());
            queryWrapper.and(qw -> qw.eq(SysTeamEntity::getLeaderName, dto.getUserName())
                    .or().in(!CollectionUtils.isEmpty(teamIds), SysTeamEntity::getId, teamIds));
        }
        if (StringUtils.isNotBlank(dto.getTeamTypes())) {
            List<Integer> teamTypes = Arrays.stream(dto.getTeamTypes().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
            queryWrapper.in(SysTeamEntity::getTeamType, teamTypes);
        }
        // 班组类型名称(精准查询)
        if (StringUtils.isNotBlank(dto.getFullTypeDefName())) {
            TeamTypeDefEntity defEntity = teamTypeDefService.lambdaQuery().eq(TeamTypeDefEntity::getTypeDefName, dto.getFullTypeDefName()).one();
            if (defEntity == null) {
                return new Page<>();
            }
            queryWrapper.eq(SysTeamEntity::getTeamType, defEntity.getId());
        }
        queryWrapper.in(!CollectionUtils.isEmpty(dto.getTeamCodes()), SysTeamEntity::getTeamCode, dto.getTeamCodes());
        queryWrapper.orderByDesc(SysTeamEntity::getCreateTime)
                .orderByDesc(SysTeamEntity::getId);
        Page<SysTeamEntity> page = this.page(new Page<>(dto.getCurrent(), dto.getSize()), queryWrapper);
        List<SysTeamEntity> records = page.getRecords();
        //设置名称
        showName(records);
        page.setRecords(records);
        return page;
    }

    /**
     * 设置名称
     */
    @Override
    public void showName(List<SysTeamEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        List<Integer> teamIdList = records.stream().map(SysTeamEntity::getId).collect(Collectors.toList());
        //查询班组的组员信息
        Map<Integer, String> nameMap = getMemberNameMap(teamIdList);
        //查询班组长信息
        List<SysUserEntity> sysUserEntityList = sysUserService.selectByUsernames(records.stream().map(SysTeamEntity::getLeaderName).toArray(String[]::new));
        Map<String, SysUserEntity> leaderMap = sysUserEntityList.stream().collect(Collectors.toMap(SysUserEntity::getUsername, item -> item));
        // 查询工作中心
        Map<Integer, List<WorkCenterEntity>> workCenterMap = getWorkCenterMap(teamIdList);
        // 维修方案
        List<Integer> schemeIds = records.stream().map(SysTeamEntity::getSchemeId).collect(Collectors.toList());
        List<MaintainSchemeEntity> maintainSchemes = CollectionUtils.isEmpty(schemeIds) ? Collections.emptyList() : maintainSchemeMapper.selectBatchIds(schemeIds);
        Map<Integer, MaintainSchemeEntity> schemeIdMap = maintainSchemes.stream().collect(Collectors.toMap(MaintainSchemeEntity::getSchemeId, Function.identity()));

        records.forEach(o -> {
            List<WorkCenterEntity> workCenterEntities = workCenterMap.get(o.getId());
            if (!CollectionUtils.isEmpty(workCenterEntities)) {
                // 展示工作中心id
                o.setWorkCenterIds(workCenterEntities.stream().map(WorkCenterEntity::getId).map(String::valueOf)
                        .collect(Collectors.joining(Constant.SEP)));
                // 展示工作中心名称
                o.setWorkCenterNames(workCenterEntities.stream().map(WorkCenterEntity::getName).collect(Collectors.joining(Constant.SEP)));
            }

            //展示班组长名称
            SysUserEntity leader = leaderMap.get(o.getLeaderName());
            o.setLeaderNickName(leader == null ? o.getLeaderName() : leader.getNickname());
            o.setLeaderPhone(leader == null ? null : leader.getMobile());
            //展示组员名称
            o.setTeamMemberNames(nameMap.get(o.getId()));
            //展示班组类型名称
            TeamTypeDefEntity teamTypeDefEntity = teamTypeDefService.lambdaQuery().eq(TeamTypeDefEntity::getId, o.getTeamType()).one();
            o.setTeamTypeName(teamTypeDefEntity.getTypeDefName());
            // 维修方案
            MaintainSchemeEntity maintainScheme = schemeIdMap.get(o.getSchemeId());
            if (maintainScheme != null) {
                o.setSchemeName(maintainScheme.getSchemeName());
            }
        });
    }

    private Map<Integer, List<WorkCenterEntity>> getWorkCenterMap(List<Integer> teamIdList) {
        Map<Integer, List<WorkCenterEntity>> workCenterMap = new HashMap<>();
        Map<Integer, List<WorkCenterTeamEntity>> collect1 = workCenterTeamService.lambdaQuery().in(WorkCenterTeamEntity::getTeamId, teamIdList).list()
                .stream().collect(Collectors.groupingBy(WorkCenterTeamEntity::getTeamId));
        for (Map.Entry<Integer, List<WorkCenterTeamEntity>> entry : collect1.entrySet()) {
            List<Integer> workCenterIds = entry.getValue().stream().map(WorkCenterTeamEntity::getWorkCenterId).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(workCenterIds)) {
                continue;
            }
            LambdaQueryWrapper<WorkCenterEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.in(WorkCenterEntity::getId, workCenterIds);
            List<WorkCenterEntity> workCenterEntities = workCenterMapper.selectList(queryWrapper);
            workCenterMap.put(entry.getKey(), workCenterEntities);
        }
        return workCenterMap;
    }

    private Map<Integer, String> getMemberNameMap(List<Integer> teamIdList) {
        LambdaQueryWrapper<SysTeamUserEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(SysTeamUserEntity::getTeamId, teamIdList);
        //查询班组用户关联表信息
        List<SysTeamUserEntity> teamUserEntities = sysTeamUserService.list(wrapper);
        Map<Integer, List<SysTeamUserEntity>> collect = teamUserEntities.stream().collect(Collectors.groupingBy(SysTeamUserEntity::getTeamId));
        Map<Integer, String> nameMap = new HashMap<>();
        for (Map.Entry<Integer, List<SysTeamUserEntity>> entry : collect.entrySet()) {
            List<Integer> userIds = entry.getValue().stream().map(SysTeamUserEntity::getUserId).collect(Collectors.toList());
            //查询班组的组员信息
            List<SysUserEntity> userList = sysUserService.selectListByIdList(userIds);
            if (CollectionUtils.isEmpty(userList)) {
                continue;
            }
            String teamMemberNames = userList.stream().map(SysUserEntity::getNickname).collect(Collectors.joining(Constant.SEP));
            nameMap.put(entry.getKey(), teamMemberNames);
        }
        return nameMap;
    }

    @Override
    public boolean saveEntity(SysTeamEntity teamEntity) {
        if (StringUtils.isBlank(teamEntity.getTeamCode())) {
            teamEntity.setTeamCode(RandomUtil.randomString(10));
        }
        LambdaQueryWrapper<SysTeamEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysTeamEntity::getTeamCode, teamEntity.getTeamCode())
                .eq(SysTeamEntity::getTeamType, teamEntity.getTeamType());
        SysTeamEntity entity = this.getOne(wrapper);
        if (entity != null) {
            throw new ResponseException(RespCodeEnum.TEAM_CODE_REPEAT);
        }
        // 名称唯一
        boolean exists = this.lambdaQuery().eq(SysTeamEntity::getTeamName, teamEntity.getTeamName()).exists();
        if (exists) {
            throw new ResponseException(RespCodeEnum.TEAM_NAME_REPEAT);
        }
        boolean result = this.save(teamEntity);
        // 推送消息
        messagePushToKafkaService.pushNewMessage(teamEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.TEAM_ADD_MESSAGE);
        //保存工作中心-班组关系
        saveWorkCenterTeam(teamEntity.getId(), teamEntity.getWorkCenterIds());
        return result;
    }

    private void saveWorkCenterTeam(Integer teamId, String workCenterIds) {
        if (StringUtils.isBlank(workCenterIds)) {
            return;
        }
        List<Integer> workCenterIdList = Arrays.stream(workCenterIds.split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
        List<WorkCenterTeamEntity> list = workCenterIdList.stream().map(workCenterId -> WorkCenterTeamEntity.builder().teamId(teamId)
                .workCenterId(workCenterId).build()).collect(Collectors.toList());
        workCenterTeamService.saveBatch(list);

        for (Integer workCenterId : workCenterIdList) {
            redisTemplate.delete(RedisKeyPrefix.getWorkCenterDetail(workCenterId));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteById(Integer id) {
        SysTeamEntity entity = this.getById(id);
        //工单相关
        List<String> relateWorkOrderNumbers = workOrderBasicUnitRelationService.queryWorkOrderNumbers(WorkOrderBasicUnitQueryDTO.buildTeam(Collections.singletonList(id), null));
        if (!CollectionUtils.isEmpty(relateWorkOrderNumbers)) {
            throw new ResponseException("已有关联工单，无法删除");
        }
        Long count2 = workOrderTeamRelevanceMapper.selectCount(Wrappers.lambdaQuery(WorkOrderTeamRelevanceEntity.class).eq(WorkOrderTeamRelevanceEntity::getTeamId, id));
        if (count2 > 0) {
            throw new ResponseException("已成为工单'关联资源'，无法删除");
        }

        // 解绑 工作中心关联
        List<WorkCenterTeamEntity> list = workCenterTeamService.lambdaQuery().eq(WorkCenterTeamEntity::getTeamId, id).list();
        List<WorkCenterTeamRelevanceEntity> relevanceEntities = workCenterTeamRelevanceService.lambdaQuery().eq(WorkCenterTeamRelevanceEntity::getTeamId, id).list();
        List<Integer> workCenterIds = list.stream().map(WorkCenterTeamEntity::getWorkCenterId).collect(Collectors.toList());
        workCenterIds.addAll(relevanceEntities.stream().map(WorkCenterTeamRelevanceEntity::getWorkCenterId).collect(Collectors.toList()));

        workCenterTeamService.lambdaUpdate().eq(WorkCenterTeamEntity::getTeamId, id).remove();
        workCenterTeamRelevanceService.lambdaUpdate().eq(WorkCenterTeamRelevanceEntity::getTeamId, id).remove();
        // 删除
        boolean result = this.removeById(id);
        LambdaUpdateWrapper<SysTeamUserEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SysTeamUserEntity::getTeamId, id);
        //删除组员
        sysTeamUserService.remove(wrapper);
        // 删除班组-仓库关联表
        LambdaUpdateWrapper<SysTeamBindWarehouseEntity> teamBindWarehouseQW = new LambdaUpdateWrapper<>();
        teamBindWarehouseQW.eq(SysTeamBindWarehouseEntity::getTeamId, id);
        sysTeamBindWarehouseService.remove(teamBindWarehouseQW);
        // 推送消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.TEAM_DELETE_MESSAGE);
        if (!CollectionUtils.isEmpty(workCenterIds)) {
            for (Integer workCenterId : workCenterIds) {
                redisTemplate.delete(RedisKeyPrefix.getWorkCenterDetail(workCenterId));
            }
        }
        return result;
    }

    @Override
    public void bind(Integer teamId, String userIds) {
        //首先删除旧组员
        LambdaUpdateWrapper<SysTeamUserEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SysTeamUserEntity::getTeamId, teamId);
        sysTeamUserService.remove(wrapper);
        //插入最新组员信息
        if (StringUtils.isBlank(userIds)) {
            return;
        }
        //查询用户名
        List<Integer> userIdList = Arrays.stream(userIds.split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
        Map<Integer, String> nameMap = sysUserService.selectListByIdList(userIdList)
                .stream().collect(Collectors.toMap(SysUserEntity::getId, SysUserEntity::getUsername));

        List<SysTeamUserEntity> list = userIdList.stream().map(userId -> SysTeamUserEntity.builder().teamId(teamId)
                .userId(userId).userName(nameMap.get(userId)).build()).collect(Collectors.toList());
        sysTeamUserService.saveBatch(list);
    }

    @Override
    public List<SysUserEntity> getMemberList(Integer id) {
        LambdaQueryWrapper<SysTeamUserEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysTeamUserEntity::getTeamId, id);
        List<SysTeamUserEntity> list = sysTeamUserService.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.EMPTY_LIST;
        }
        List<Integer> userIds = list.stream().map(SysTeamUserEntity::getUserId).collect(Collectors.toList());
        return sysUserService.selectListByIdList(userIds);
    }

    @Override
    public List getList(Integer teamType, Integer isMaintain) {
        List<SysTeamEntity> list = this.lambdaQuery()
//                .eq(teamType != null, SysTeamEntity::getTeamType, teamType)
                .eq(isMaintain != null, SysTeamEntity::getIsScheme, isMaintain).list();
        if (CollectionUtils.isEmpty(list)) {
            return Collections.EMPTY_LIST;
        }
        //设置班组长信息
        List<String> leaderList = list.stream().map(SysTeamEntity::getLeaderName).collect(Collectors.toList());
        Map<String, String> leaderMap = sysUserService.getUserNameNickMap(leaderList);
        list.forEach(o -> o.setLeaderNickName(leaderMap.get(o.getLeaderName())));
        return list;
    }

    @Override
    public List<WorkOrderTeamEntity> getPersonnelList(String teamIds, String userIds, String leaderIds, String orderNumber, Boolean isOperation) {
        if (StringUtils.isBlank(teamIds) || StringUtils.isBlank(leaderIds)) {
            return Collections.emptyList();
        }
        //查询班组长
        List<Integer> teamIdList = Arrays.stream(teamIds.split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
        List<Integer> leaderIdList = Arrays.stream(leaderIds.split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
        List<WorkOrderTeamEntity> leaderList = sysTeamMapper.getPostInfos(leaderIdList);
        leaderList.forEach(o -> {
            o.setTeamRole(TeamRoleEnum.LEADER.getCode());
            o.setTeamRoleName(TeamRoleEnum.LEADER.getName());
        });
        List<WorkOrderTeamEntity> personnelList = new ArrayList<>(leaderList);
        List<Integer> userIdList = new ArrayList<>();
        if (StringUtils.isNotBlank(userIds)) {
            userIdList = Arrays.stream(userIds.split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
        }
        //只有班组长
        if (CollectionUtils.isEmpty(userIdList)) {
            return personnelList;
        }

        List<WorkOrderTeamEntity> workOrderTeamEntities = null;
        // 工单新增或工单修改时变更过班组，值为true
        boolean teamChange = true;
        if (StringUtils.isNotBlank(orderNumber)) {
//            if (isOperation == null || !isOperation) {
            workOrderTeamEntities = workOrderTeamService.lambdaQuery().eq(WorkOrderTeamEntity::getWorkOrderNumber, orderNumber).list();
            /*} else {
                // 作业工单
                workOrderTeamEntities = JacksonUtil.getResponseArray(assignmentInterface.getOperationOrderTeamMembers(orderNumber), WorkOrderTeamEntity.class);
            }*/
            String oldLeaderNames = workOrderTeamEntities.stream().filter(o -> TeamRoleEnum.LEADER.getCode().equals(o.getTeamRole()))
                    .map(WorkOrderTeamEntity::getMemberName).collect(Collectors.joining(Constant.SEP));
            String newLeaderNames = leaderList.stream().map(WorkOrderTeamEntity::getMemberName).collect(Collectors.joining(Constant.SEP));
            if (newLeaderNames.equals(oldLeaderNames)) {
                teamChange = false;
            }
        }

        List<WorkOrderTeamEntity> memberList = sysTeamMapper.getPostInfos(userIdList);
        // 组员和临时组员角色map
        Map<String, Integer> teamRoleMap = new HashMap<>();
        // 获取班组角色，班组变更过，以最新的班组信息为准，未变更则以原来的工单投产班组为准
        if (teamChange) {
            sysTeamUserService.lambdaQuery().in(SysTeamUserEntity::getTeamId, teamIdList).list()
                    .forEach(o -> teamRoleMap.put(o.getUserName(), TeamRoleEnum.MEMBER.getCode()));
        } else {
            workOrderTeamEntities.stream().filter(o -> !TeamRoleEnum.LEADER.getCode().equals(o.getTeamRole()))
                    .forEach(o -> teamRoleMap.put(o.getMemberName(), o.getTeamRole()));
        }
        memberList.forEach(o -> {
            Integer teamRole = teamRoleMap.get(o.getMemberName()) == null ? TeamRoleEnum.TEMP_MEMBER.getCode() : teamRoleMap.get(o.getMemberName());
            o.setTeamRole(teamRole);
            o.setTeamRoleName(TeamRoleEnum.getNameByCode(teamRole));
        });
        personnelList.addAll(memberList);
        return personnelList.stream().sorted(Comparator.comparing(WorkOrderTeamEntity::getTeamRole)).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEntity(SysTeamEntity teamEntity) {
        this.updateById(teamEntity);
        if (teamEntity.getSchemeId() == null) {
            this.lambdaUpdate().eq(SysTeamEntity::getId, teamEntity.getId()).set(SysTeamEntity::getSchemeId, null).update();
        }
        // 推送消息
        messagePushToKafkaService.pushNewMessage(teamEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.TEAM_UPDATE_MESSAGE);
        Integer teamId = teamEntity.getId();
        //新增关联工作中心
        if (!CollectionUtils.isEmpty(teamEntity.getAddWorkCenterIds())) {
            for (Integer workCenterId : teamEntity.getAddWorkCenterIds()) {
                WorkCenterTeamEntity workCenterTeamEntity = WorkCenterTeamEntity.builder()
                        .workCenterId(workCenterId)
                        .teamId(teamId)
                        .build();
                workCenterTeamService.save(workCenterTeamEntity);
                redisTemplate.delete(RedisKeyPrefix.getWorkCenterDetail(workCenterId));
            }
        }
        //删除关联班组
        if (!CollectionUtils.isEmpty(teamEntity.getDeleteWorkCenterIds())) {
            List<String> relateWorkOrderNumbers = workOrderBasicUnitRelationService.queryWorkOrderNumbers(WorkOrderBasicUnitQueryDTO.buildTeam(Collections.singletonList(teamId), null));
            for (Integer workCenterId : teamEntity.getDeleteWorkCenterIds()) {
                if (!CollectionUtils.isEmpty(relateWorkOrderNumbers)) {
                    LambdaQueryWrapper<WorkOrderEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                    lambdaQueryWrapper.in(WorkOrderEntity::getWorkOrderNumber, relateWorkOrderNumbers)
                            .eq(WorkOrderEntity::getWorkCenterId, workCenterId);
                    Long count = workOrderMapper.selectCount(lambdaQueryWrapper);
                    if (count > 0) {
                        throw new ResponseException("班组" + teamEntity.getTeamName() + "已绑定工单，无法取消绑定");
                    }
                }
                //删除班组和工作中心关系
                LambdaUpdateWrapper<WorkCenterTeamEntity> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                lambdaUpdateWrapper.eq(WorkCenterTeamEntity::getWorkCenterId, workCenterId)
                        .eq(WorkCenterTeamEntity::getTeamId, teamId);
                workCenterTeamService.remove(lambdaUpdateWrapper);
                redisTemplate.delete(RedisKeyPrefix.getWorkCenterDetail(workCenterId));
            }
        }
    }

    @Override
    public List<WorkOrderTeamEntity> getDefaultPersonnelList(String teamIds) {
        List<Integer> teamIdList = new ArrayList<>();
        if (StringUtils.isNotBlank(teamIds)) {
            teamIdList = Arrays.stream(teamIds.split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
        }
        if (CollectionUtils.isEmpty(teamIdList)) {
            return Collections.emptyList();
        }
        List<WorkOrderTeamEntity> personnelList = sysTeamMapper.getDefaultPersonnelList(teamIdList);
        return personnelList;
    }

    /**
     * 根据名字获取班组
     *
     * @param teamName
     * @return
     */
    @Override
    public SysTeamEntity getTeamByName(String teamName) {
        LambdaQueryWrapper<SysTeamEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(SysTeamEntity::getTeamName, teamName);
        return this.getOne(lambdaQueryWrapper);
    }

    @Override
    public List<SysUserEntity> getMemberByTeams(List<Integer> teamIds) {
        LambdaQueryWrapper<SysTeamUserEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(SysTeamUserEntity::getTeamId, teamIds);
        List<SysTeamUserEntity> list = sysTeamUserService.list(wrapper);
        List<Integer> userIds = list.stream().map(SysTeamUserEntity::getUserId).distinct().collect(Collectors.toList());
        // 要包含班组长
        List<String> leaderUsernames = this.lambdaQuery().in(SysTeamEntity::getId, teamIds)
                .list().stream()
                .map(SysTeamEntity::getLeaderName)
                .collect(Collectors.toList());
        List<Integer> leaderUserIds = sysUserService.getListByUserNames(leaderUsernames)
                .stream().map(SysUserEntity::getId).collect(Collectors.toList());
        userIds.addAll(leaderUserIds);
        if (CollectionUtils.isEmpty(userIds)) {
            return new ArrayList<>();
        }
        return sysUserService.selectListByIdList(userIds);
    }

    @Override
    public SysTeamEntity detailById(Integer id) {
        SysTeamEntity teamEntity = this.getById(id);
        if (teamEntity == null) {
            return null;
        }
        List<SysTeamUserEntity> teamUserEntities = sysTeamUserService.lambdaQuery().eq(SysTeamUserEntity::getTeamId, teamEntity.getId()).list();
        teamEntity.setTeamUserEntities(teamUserEntities);
        this.showName(Stream.of(teamEntity).collect(Collectors.toList()));
        return teamEntity;
    }

    @Override
    public SysTeamEntity getTeamByCode(String resourceTeamCode) {
        if (StringUtils.isBlank(resourceTeamCode)) {
            return null;
        }
        LambdaQueryWrapper<SysTeamEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysTeamEntity::getTeamCode, resourceTeamCode);
        return this.getOne(queryWrapper);
    }

    @Override
    public Map<Integer, String> getIdNameMap(Collection<Integer> teamIds) {
        List<SysTeamEntity> list = CollUtil.isNotEmpty(teamIds) ?
                lambdaQuery().select(SysTeamEntity::getId, SysTeamEntity::getTeamName).in(SysTeamEntity::getId, teamIds).list()
                : Collections.emptyList();
        return list.stream().collect(Collectors.toMap(SysTeamEntity::getId, SysTeamEntity::getTeamName));
    }

    @Override
    public void addTeamType(TeamTypeDefEntity entity) {
        // 重复名称判断
        Long nameCount = teamTypeDefService.lambdaQuery().eq(TeamTypeDefEntity::getTypeDefName, entity.getTypeDefName()).count();
        if (nameCount > 0) {
            throw new ResponseException(RespCodeEnum.TEAM_TYPE_NAME_IS_DUPLICATE);
        }
        entity.setCreateTime(new Date());
        teamTypeDefService.save(entity);
    }

    @Override
    public Page<TeamTypeDefEntity> getTeamTypeList(String typeDefName, Integer current, Integer size) {
        current = Objects.isNull(current) ? 1 : current;
        size = Objects.isNull(size) ? Integer.MAX_VALUE : size;
        LambdaQueryWrapper<TeamTypeDefEntity> queryWrapper = new LambdaQueryWrapper();
        queryWrapper.like(StringUtils.isNotBlank(typeDefName), TeamTypeDefEntity::getTypeDefName, typeDefName);
        Page<TeamTypeDefEntity> page = teamTypeDefService.page(new Page<>(current, size), queryWrapper);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return new Page<>();
        }
        // 获取人名
        List<SysUserEntity> sysUserEntities = sysUserService.selectList();
        Map<String, String> nickNames = sysUserEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        for (TeamTypeDefEntity typeDefEntity : page.getRecords()) {
            typeDefEntity.setCreateByNickname(nickNames.get(typeDefEntity.getCreateBy()) == null ? typeDefEntity.getCreateBy() : nickNames.get(typeDefEntity.getCreateBy()));
            typeDefEntity.setUpdateByNickname(nickNames.get(typeDefEntity.getUpdateBy()) == null ? typeDefEntity.getUpdateBy() : nickNames.get(typeDefEntity.getUpdateBy()));
        }
        return page;
    }

    @Override
    public void updateTeamType(TeamTypeDefEntity entity) {
        // 重复名称判断
        Long nameCount = teamTypeDefService.lambdaQuery()
                .ne(TeamTypeDefEntity::getId, entity.getId())
                .eq(TeamTypeDefEntity::getTypeDefName, entity.getTypeDefName()).count();
        if (nameCount > 0) {
            throw new ResponseException(RespCodeEnum.TEAM_TYPE_NAME_IS_DUPLICATE);
        }
        entity.setUpdateTime(new Date());
        teamTypeDefService.updateById(entity);
    }

    @Override
    public void deleteTeamType(Integer id) {
        // 如果关联了班组，则不能删除
        Long count = this.lambdaQuery().eq(SysTeamEntity::getTeamType, id).count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.TEAM_TYPE_CODE_RELATED_TEAM);
        }
        teamTypeDefService.removeById(id);
    }

    @Override
    public TeamTypeDefEntity getTeamTypeDetail(Integer id) {
        TeamTypeDefEntity typeDefEntity = teamTypeDefService.getById(id);
        // 获取人名
        typeDefEntity.setCreateByNickname(sysUserService.getNicknameByUsername(typeDefEntity.getCreateBy()));
        typeDefEntity.setUpdateByNickname(sysUserService.getNicknameByUsername(typeDefEntity.getUpdateBy()));
        return typeDefEntity;
    }

    @Async
    @Override
    public void sycImportData(String fileName, InputStream inputStream, String operationUsername, String importProgressKey) {
        final String lockKey = RedisKeyPrefix.TEAM_IMPORT_LOCK;
        importProgressKey = RedisKeyPrefix.TEAM_IMPORT_PROGRESS;
        //初始化锁 + 进度
        importProgressService.initLockProgress(lockKey, importProgressKey);
        try {
            //1、读取excel第二个sheet,从第3行开始读的数据
//            List<TeamImportDTO> totalImportRecords = EasyExcelUtil.read(inputStream, TeamImportDTO.class, 1, 2);
            List<TeamImportDTO> totalImportRecords = EasyExcelUtil.dynamicColumnRead(inputStream, TeamImportDTO.class, 1, 2);
            //2、校验数据
            List<TeamImportDTO> canImportRecords = verifyFormat(totalImportRecords);

            //3、验证结果上传文件服务器
            String importUrl = importProgressService.verifyResultToExcelUploadTo(totalImportRecords, TeamImportDTO.class, operationUsername);
            //4、保存导入记录
            int countPass = CollectionUtils.isEmpty(totalImportRecords) ? 0 : (int) totalImportRecords.stream().filter(TeamImportDTO::getVerifyPass).count();
            importDataRecordService.save(ImportDataRecordEntity.builder()
                    .importFileName(fileName)
                    .importType(ImportTypeEnum.TEAM_IMPORT.getType())
                    .importTypeName(ImportTypeEnum.TEAM_IMPORT.getTypeName())
                    .createBy(operationUsername)
                    .createTime(new Date())
                    .failNumber(totalImportRecords.size() - countPass)
                    .successNumber(countPass)
                    .importTime(new Date())
                    .logUrl(importUrl)
                    .operator(operationUsername).build());
            //5、保存数据
            int successCount = 0, failCount = totalImportRecords.size() - canImportRecords.size();
            Date nowDate = new Date();
            // 新增
            for (TeamImportDTO insertImport : canImportRecords) {
                SysTeamEntity saveBuild = parseToSave(insertImport, operationUsername);
                this.saveEntity(saveBuild);
                successCount++;
                importProgressService.updateProgress(importProgressKey, false, totalImportRecords.size(), successCount, failCount, fileName);
            }
            // 完成
            importProgressService.updateProgress(importProgressKey, importUrl, true, totalImportRecords.size(), successCount, failCount);
        } catch (Exception e) {
            importProgressService.importProgressException(importProgressKey, e);
            log.warn("excel导入数据错误", e);
        } finally {
            // 释放锁
            IOUtils.closeQuietly(inputStream);
            importProgressService.releaseLock(lockKey);
        }
    }

    private static SysTeamEntity parseToSave(TeamImportDTO insertImport, String operationUsername) {
        return SysTeamEntity.builder()
                .teamType(insertImport.getTeamType())
                .teamCode(insertImport.getTeamCode())
                .teamName(insertImport.getTeamName())
                .remark(insertImport.getRemark())
                .leaderName(insertImport.getLeaderName())
                .workCenterIds(insertImport.getWorkCenterIds())
                .isScheme(insertImport.getIsScheme())
                .schemeId(insertImport.getSchemeId())
                .createBy(operationUsername)
                .createTime(Objects.nonNull(insertImport.getCreateTime()) ? insertImport.getCreateTime() : new Date())
                .build();
    }

    private List<TeamImportDTO> verifyFormat(List<TeamImportDTO> imports) {
        log.info("校验班组导入数据：{}", JSONObject.toJSONString(imports));

        Set<String> importWorkCentNames = new HashSet<>();
        imports.forEach(res -> {
            if (StringUtils.isNotBlank(res.getWorkCenterNames())) {
                importWorkCentNames.addAll(Arrays.asList(res.getWorkCenterNames().split(Constant.SEP)));
            }
        });
        List<WorkCenterEntity> allWorkCenters = new ArrayList<>(), teamWorkCenters = new ArrayList<>();
        if (!CollectionUtils.isEmpty(importWorkCentNames)) {
            QueryWrapper<WorkCenterEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().in(WorkCenterEntity::getName, importWorkCentNames);
            allWorkCenters = workCenterMapper.selectList(queryWrapper);
            teamWorkCenters = allWorkCenters.stream().filter(res -> WorkCenterTypeEnum.TEAM.getCode().equals(res.getType())).collect(Collectors.toList());
        }
        List<String> teamNames = new ArrayList<>();

        List<TeamImportDTO> canImports = new ArrayList<>();
        boolean canImport;
        StringBuilder importResult;
        for (TeamImportDTO importDTO : imports) {
            importResult = new StringBuilder();
            canImport = true;

            // 班组编码
            if (StringUtils.isBlank(importDTO.getTeamCode())) {
//                importResult.append("班组编码不能为空；");
                importDTO.setTeamCode(RandomUtil.randomString(10));
            } else {
                SysTeamEntity teamEntity = this.getTeamByCode(importDTO.getTeamCode());
                if (Objects.nonNull(teamEntity)) {
                    importResult.append("班组编码已存在；");
                    canImport = false;
                }
            }
            // 班组名称
            if (StringUtils.isBlank(importDTO.getTeamName())) {
                importResult.append("班组名称不能为空；");
                canImport = false;
            } else {
                boolean exists = this.lambdaQuery().eq(SysTeamEntity::getTeamName, importDTO.getTeamName()).exists();
                if (exists && teamNames.contains(importDTO.getTeamName())) {
                    importResult.append("系统已存在名称相同的班组或者excel存在相同名称的班组；");
                    canImport = false;
                } else {
                    teamNames.add(importDTO.getTeamName());
                }
            }
            // 班组类型
            if (StringUtils.isBlank(importDTO.getTeamTypeName())) {
                importResult.append("班组类型不能为空；");
                canImport = false;
            } else {
                TeamTypeDefEntity teamTypeDefEntity = teamTypeDefService.lambdaQuery().eq(TeamTypeDefEntity::getTypeDefName, importDTO.getTeamTypeName()).one();
                if (Objects.isNull(teamTypeDefEntity)) {
                    importResult.append("班组类型填写有误；");
                    canImport = false;
                } else {
                    importDTO.setTeamType(teamTypeDefEntity.getId());
                }
            }
            // 工作中心
            if (StringUtils.isNotBlank(importDTO.getWorkCenterNames())) {
                List<String> workCenterNames = Arrays.stream(importDTO.getWorkCenterNames().split(Constant.SEP)).distinct().collect(Collectors.toList());
                List<WorkCenterEntity> filters = allWorkCenters.stream().filter(res -> workCenterNames.contains(res.getName())).collect(Collectors.toList());
                if (filters.size() != workCenterNames.size()) {
                    // 找出没有在系统的工作中心
                    importResult.append("工作中心必须在系统中存在；");
                    canImport = false;
                }
                filters = teamWorkCenters.stream().filter(res -> workCenterNames.contains(res.getName())).collect(Collectors.toList());
                if (filters.size() != workCenterNames.size()) {
                    importResult.append("工作中心的生产基本单元必须是班组；");
                    canImport = false;
                } else {
                    importDTO.setWorkCenterIds(filters.stream().map(res -> String.valueOf(res.getId())).collect(Collectors.joining(Constant.SEP)));
                }
            }
            // 班组长
            if (StringUtils.isBlank(importDTO.getLeaderNickName())) {
                importResult.append("班组长不能为空；");
                canImport = false;
            } else {
                SysUserEntity user = sysUserService.lambdaQuery()
                        .eq(SysUserEntity::getNickname, importDTO.getLeaderNickName())
                        .last("limit 1").one();
                if (Objects.isNull(user)) {
                    importResult.append("班组长必须在系统中存在；");
                    canImport = false;
                } else {
                    importDTO.setLeaderName(user.getUsername());
                }
            }
            // 是否支持维修
            importDTO.setIsScheme(StringUtils.isNotBlank(importDTO.getIsSchemeStr()) && Constant.TRUE.equals(importDTO.getIsSchemeStr()));
            // 维修方案
            if (StringUtils.isNotEmpty(importDTO.getSchemeName())) {
                QueryWrapper<MaintainSchemeEntity> maintainSchemeWrapper = new QueryWrapper<>();
                maintainSchemeWrapper.lambda()
                        .eq(MaintainSchemeEntity::getStatus, MaintainSchemeStatusEnum.RELEASED.getCode())
                        .eq(MaintainSchemeEntity::getSchemeName, importDTO.getSchemeName())
                        .last("limit 1");
                MaintainSchemeEntity maintainScheme = maintainSchemeMapper.selectOne(maintainSchemeWrapper);
                if (Objects.isNull(maintainScheme)) {
                    importResult.append("维修方案必须是生效状态且在系统中存在；");
                    canImport = false;
                } else {
                    importDTO.setSchemeId(maintainScheme.getSchemeId());
                }
            }

            importDTO.setVerifyPass(canImport);
            if (Boolean.TRUE.equals(importDTO.getVerifyPass())) {
                canImports.add(importDTO);
                importDTO.setImportResult("数据校验通过");
            } else {
                importDTO.setImportResult(importResult.toString());
            }
        }
        return canImports;
    }

    @Override
    public ImportProgressDTO importProgress() {
        return importProgressService.importProgress(RedisKeyPrefix.TEAM_IMPORT_PROGRESS);
    }

    /**
     * 获取工作中心下的班组列表
     *
     * @param workCenterId
     * @return
     */
    @Override
    public List<SysTeamEntity> listByWorkCenter(Integer workCenterId) {
        List<WorkCenterTeamEntity> workCenterTeamEntityList = workCenterTeamService.lambdaQuery()
                .eq(WorkCenterTeamEntity::getWorkCenterId, workCenterId)
                .list();
        List<SysTeamEntity> sysTeamEntityList = new ArrayList<>();
        if (CollectionUtils.isEmpty(workCenterTeamEntityList)) {
            return sysTeamEntityList;
        }
        sysTeamEntityList = this.lambdaQuery()
                .in(SysTeamEntity::getId, workCenterTeamEntityList.stream().map(WorkCenterTeamEntity::getTeamId).collect(Collectors.toSet()))
                .list();
        for (SysTeamEntity sysTeamEntity : sysTeamEntityList) {
            //展示班组类型名称
            TeamTypeDefEntity teamTypeDefEntity = teamTypeDefService.lambdaQuery().eq(TeamTypeDefEntity::getId, sysTeamEntity.getTeamType()).one();
            sysTeamEntity.setTeamTypeName(teamTypeDefEntity.getTypeDefName());
        }
        return sysTeamEntityList;
    }

    @Override
    public ExcelLogVO importTypeData(MultipartFile file) {
        InputStream inputStream = null;
        try {
            inputStream = file.getInputStream();
//            List<ExcelTeamTypeDTO> excels = EasyExcelUtil.read(file.getInputStream(), ExcelTeamTypeDTO.class, 0, 1);
            List<ExcelTeamTypeDTO> excels = EasyExcelUtil.dynamicColumnRead(file.getInputStream(), ExcelTeamTypeDTO.class, 0, 1);
            ExcelLogVO vo = ExcelLogVO.init();
            vo.setImportData(excels);
            for (int i = 0; i < excels.size(); i++) {
                ExcelTeamTypeDTO dto = excels.get(i);
                try {
                    TeamTypeDefEntity teamType = parseDto(dto);
                    addTeamType(teamType);
                    vo.addSuccess();
                    dto.setImportResult("数据校验通过");
                } catch (Exception e) {
                    dto.setImportResult(e.getMessage());
                    vo.appendErr("第" + (i + 1) + "个记录异常, msg:" + e.getMessage() + ";\n");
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

    private TeamTypeDefEntity parseDto(ExcelTeamTypeDTO dto) {
        TeamTypeDefEntity one = TeamTypeDefEntity.builder()
                .typeDefName(dto.getTypeDefName())
                .createBy(userAuthenService.getUsername())
                .createTime(new Date())
                .build();
        ValidateUtil.valid(one, null);
        return one;
    }

    @Override
    public ExcelLogVO importData(MultipartFile file) {
        InputStream inputStream = null;
        try {
            inputStream = file.getInputStream();
//            List<ExcelTeamDTO> excels = EasyExcelUtil.read(file.getInputStream(), ExcelTeamDTO.class, 0, 1);
            List<ExcelTeamDTO> excels = EasyExcelUtil.dynamicColumnRead(file.getInputStream(), ExcelTeamDTO.class, 0, 1);
            ExcelLogVO vo = ExcelLogVO.init();
            vo.setImportData(excels);
            // 转换成系统已有的
            List<TeamImportDTO> totalImportRecords = JacksonUtil.convertArray(excels, TeamImportDTO.class);
            // 数据校验
            verifyFormat(totalImportRecords);
            String username = userAuthenService.getUsername();
            for (int i = 0; i < totalImportRecords.size(); i++) {
                TeamImportDTO dto = totalImportRecords.get(i);
                if (dto.getVerifyPass()) {
                    this.saveEntity(parseToSave(dto, username));
                    vo.addSuccess();
                    excels.get(i).setImportResult("数据校验通过");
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
    @Transactional(rollbackFor = Exception.class)
    public TeamBatchInsertResultVO batchInsertTeams(TeamBatchInsertDTO dto) {
        List<TeamInsertOrUpdateDTO> teams = dto.getTeams();
        // 使用工具类构建结果
        BatchOperationResultBuilder<TeamBatchInsertResultVO.TeamBatchInsertFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 批量查询已存在的班组
        List<String> allTeamCodes = teams.stream()
                .map(TeamInsertOrUpdateDTO::getTeamCode)
                .distinct()
                .collect(Collectors.toList());
        Set<String> existingTeamCodes = this.lambdaQuery()
                .in(SysTeamEntity::getTeamCode, allTeamCodes)
                .list()
                .stream()
                .map(SysTeamEntity::getTeamCode)
                .collect(Collectors.toSet());

        List<SysTeamEntity> validEntities = new ArrayList<>();

        // 验证阶段
        for (TeamInsertOrUpdateDTO teamDto : teams) {
            try {
                // 检查班组编号是否已存在（使用批量查询结果）
                if (existingTeamCodes.contains(teamDto.getTeamCode())) {
                    // 班组已存在，添加到失败列表
                    resultBuilder.addFailure(TeamBatchInsertResultVO.TeamBatchInsertFailureVO.builder()
                            .teamCode(teamDto.getTeamCode())
                            .failureReason(RespCodeEnum.DFS_TEAM_ALREADY_EXISTS.getMsgDes())
                            .errorType(BatchOperationErrorType.DATA_ALREADY_EXISTS)
                            .errorCode(RespCodeEnum.DFS_TEAM_ALREADY_EXISTS.getMsgCode())
                            .build());
                    continue;
                }

                // 验证必填字段
                if (StringUtils.isBlank(teamDto.getTeamCode())) {
                    resultBuilder.addFailure(TeamBatchInsertResultVO.TeamBatchInsertFailureVO.builder()
                            .teamCode(teamDto.getTeamCode())
                            .failureReason(RespCodeEnum.DFS_TEAM_CODE_REQUIRED.getMsgDes())
                            .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                            .errorCode(RespCodeEnum.DFS_TEAM_CODE_REQUIRED.getMsgCode())
                            .build());
                    continue;
                }

                if (StringUtils.isBlank(teamDto.getTeamName())) {
                    resultBuilder.addFailure(TeamBatchInsertResultVO.TeamBatchInsertFailureVO.builder()
                            .teamCode(teamDto.getTeamCode())
                            .failureReason(RespCodeEnum.DFS_TEAM_NAME_REQUIRED.getMsgDes())
                            .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                            .errorCode(RespCodeEnum.DFS_TEAM_NAME_REQUIRED.getMsgCode())
                            .build());
                    continue;
                }

                if (StringUtils.isBlank(teamDto.getTeamTypeName())) {
                    resultBuilder.addFailure(TeamBatchInsertResultVO.TeamBatchInsertFailureVO.builder()
                            .teamCode(teamDto.getTeamCode())
                            .failureReason(RespCodeEnum.DFS_TEAM_TYPE_REQUIRED.getMsgDes())
                            .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                            .errorCode(RespCodeEnum.DFS_TEAM_TYPE_REQUIRED.getMsgCode())
                            .build());
                    continue;
                }

                // 转换为实体（包含类型名称到ID的转换）
                SysTeamEntity entity = convertDtoToEntity(teamDto);
                entity.setCreateTime(new Date());
                validEntities.add(entity);
                resultBuilder.addSuccess(teamDto.getTeamCode());

            } catch (Exception e) {
                log.error("批量新增班组验证失败，班组编号：{}, 错误：{}", teamDto.getTeamCode(), e.getMessage(), e);
                resultBuilder.addFailure(TeamBatchInsertResultVO.TeamBatchInsertFailureVO.builder()
                        .teamCode(teamDto.getTeamCode())
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                        .errorCode(RespCodeEnum.DFS_TEAM_VALIDATION_ERROR.getMsgCode())
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            TeamBatchInsertResultVO result = JacksonUtil.convertObject(resultBuilder, TeamBatchInsertResultVO.class);
            throw new BatchOperationException("批量新增班组操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 第二阶段：执行所有操作（复用已有的saveEntity方法）
        for (SysTeamEntity entity : validEntities) {
            try {
                this.saveEntity(entity);
            } catch (Exception e) {
                log.error("批量新增班组执行失败，班组编号：{}, 错误：{}", entity.getTeamCode(), e.getMessage(), e);
                throw new BatchOperationException("批量新增班组执行失败，班组编号：" + entity.getTeamCode() + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建结果
        return JacksonUtil.convertObject(resultBuilder, TeamBatchInsertResultVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TeamBatchUpdateResultVO batchUpdateTeams(TeamBatchUpdateDTO dto) {
        List<TeamInsertOrUpdateDTO> teams = dto.getTeams();
        // 使用工具类构建结果
        BatchOperationResultBuilder<TeamBatchUpdateResultVO.TeamBatchUpdateFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 批量查询已存在的班组
        List<String> allTeamCodes = teams.stream()
                .map(TeamInsertOrUpdateDTO::getTeamCode)
                .distinct()
                .collect(Collectors.toList());
        Map<String, SysTeamEntity> existingTeamsMap = this.lambdaQuery()
                .in(SysTeamEntity::getTeamCode, allTeamCodes)
                .list()
                .stream()
                .collect(Collectors.toMap(SysTeamEntity::getTeamCode, Function.identity()));

        List<SysTeamEntity> validEntities = new ArrayList<>();

        // 验证阶段
        for (TeamInsertOrUpdateDTO teamDto : teams) {
            try {
                // 检查班组是否存在（使用批量查询结果）
                SysTeamEntity existingEntity = existingTeamsMap.get(teamDto.getTeamCode());
                if (existingEntity == null) {
                    // 班组不存在，添加到失败列表
                    resultBuilder.addFailure(TeamBatchUpdateResultVO.TeamBatchUpdateFailureVO.builder()
                            .teamId(null)
                            .teamCode(teamDto.getTeamCode())
                            .failureReason(RespCodeEnum.DFS_TEAM_NOT_FOUND.getMsgDes())
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .errorCode(RespCodeEnum.DFS_TEAM_NOT_FOUND.getMsgCode())
                            .build());
                    continue;
                }

                // 验证必填字段
                if (StringUtils.isBlank(teamDto.getTeamCode())) {
                    resultBuilder.addFailure(TeamBatchUpdateResultVO.TeamBatchUpdateFailureVO.builder()
                            .teamId(existingEntity.getId())
                            .teamCode(teamDto.getTeamCode())
                            .failureReason(RespCodeEnum.DFS_TEAM_CODE_REQUIRED.getMsgDes())
                            .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                            .errorCode(RespCodeEnum.DFS_TEAM_CODE_REQUIRED.getMsgCode())
                            .build());
                    continue;
                }

                if (StringUtils.isBlank(teamDto.getTeamName())) {
                    resultBuilder.addFailure(TeamBatchUpdateResultVO.TeamBatchUpdateFailureVO.builder()
                            .teamId(existingEntity.getId())
                            .teamCode(teamDto.getTeamCode())
                            .failureReason(RespCodeEnum.DFS_TEAM_NAME_REQUIRED.getMsgDes())
                            .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                            .errorCode(RespCodeEnum.DFS_TEAM_NAME_REQUIRED.getMsgCode())
                            .build());
                    continue;
                }

                if (StringUtils.isBlank(teamDto.getTeamTypeName())) {
                    resultBuilder.addFailure(TeamBatchUpdateResultVO.TeamBatchUpdateFailureVO.builder()
                            .teamId(existingEntity.getId())
                            .teamCode(teamDto.getTeamCode())
                            .failureReason(RespCodeEnum.DFS_TEAM_TYPE_REQUIRED.getMsgDes())
                            .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                            .errorCode(RespCodeEnum.DFS_TEAM_TYPE_REQUIRED.getMsgCode())
                            .build());
                    continue;
                }

                // 转换为实体（包含类型名称到ID的转换）
                SysTeamEntity entity = convertDtoToEntity(teamDto);
                entity.setId(existingEntity.getId()); // 设置ID用于更新
                entity.setUpdateTime(new Date());
                validEntities.add(entity);
                resultBuilder.addSuccess(teamDto.getTeamCode());

            } catch (Exception e) {
                log.error("批量更新班组验证失败，班组编号：{}, 错误：{}", teamDto.getTeamCode(), e.getMessage(), e);
                resultBuilder.addFailure(TeamBatchUpdateResultVO.TeamBatchUpdateFailureVO.builder()
                        .teamCode(teamDto.getTeamCode())
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                        .errorCode(RespCodeEnum.DFS_TEAM_VALIDATION_ERROR.getMsgCode())
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            TeamBatchUpdateResultVO result = JacksonUtil.convertObject(resultBuilder, TeamBatchUpdateResultVO.class);
            throw new BatchOperationException("批量更新班组操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 第二阶段：执行所有操作（复用已有的updateEntity方法）
        for (SysTeamEntity entity : validEntities) {
            try {
                this.updateEntity(entity);
            } catch (Exception e) {
                log.error("批量更新班组执行失败，班组编号：{}, 错误：{}", entity.getTeamCode(), e.getMessage(), e);
                throw new BatchOperationException("批量更新班组执行失败，班组编号：" + entity.getTeamCode() + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建结果
        return JacksonUtil.convertObject(resultBuilder, TeamBatchUpdateResultVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TeamSyncResultVO syncTeams(TeamBatchSyncDTO dto) {
        // 使用工具类构建结果
        BatchOperationResultBuilder<TeamSyncResultVO.TeamSyncFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        List<String> insertedTeamCodes = new ArrayList<>();
        List<String> updatedTeamCodes = new ArrayList<>();

        // 批量查询已存在的班组
        List<String> allTeamCodes = dto.getTeams().stream()
                .map(TeamInsertOrUpdateDTO::getTeamCode)
                .distinct()
                .collect(Collectors.toList());
        Map<String, SysTeamEntity> existingTeamsMap = this.lambdaQuery()
                .in(SysTeamEntity::getTeamCode, allTeamCodes)
                .list()
                .stream()
                .collect(Collectors.toMap(SysTeamEntity::getTeamCode, Function.identity()));

        for (TeamInsertOrUpdateDTO teamDto : dto.getTeams()) {
            try {
                SysTeamEntity existingTeam = existingTeamsMap.get(teamDto.getTeamCode());
                if (existingTeam != null) {
                    // 更新操作（基于班组编号，复用已有的updateEntity方法）
                    SysTeamEntity entity = convertDtoToEntity(teamDto);
                    entity.setId(existingTeam.getId()); // 设置ID用于更新
                    entity.setUpdateTime(new Date());
                    this.updateEntity(entity);
                    resultBuilder.addSuccess(teamDto.getTeamCode());
                    updatedTeamCodes.add(teamDto.getTeamCode());
                } else {
                    // 新增操作（复用已有的saveEntity方法）
                    SysTeamEntity entity = convertDtoToEntity(teamDto);
                    entity.setCreateTime(new Date());
                    this.saveEntity(entity);
                    resultBuilder.addSuccess(teamDto.getTeamCode());
                    insertedTeamCodes.add(teamDto.getTeamCode());

                    // 添加到已存在集合，避免同批次重复
                    existingTeamsMap.put(teamDto.getTeamCode(), entity);
                }
            } catch (Exception e) {
                log.error("班组同步失败，班组编号：{}, 错误：{}", teamDto.getTeamCode(), e.getMessage(), e);
                resultBuilder.addFailure(TeamSyncResultVO.TeamSyncFailureVO.builder()
                        .teamCode(teamDto.getTeamCode())
                        .failureReason("同步失败：" + e.getMessage())
                        .errorType(BatchOperationErrorType.BUSINESS_ERROR)
                        .build());
            }
        }

        // 构建结果
        TeamSyncResultVO result = JacksonUtil.convertObject(resultBuilder, TeamSyncResultVO.class);
        result.setInsertedTeamCodes(insertedTeamCodes);
        result.setUpdatedTeamCodes(updatedTeamCodes);
        return result;
    }

    @Override
    public TeamVO detail(TeamDetailQueryDTO dto) {
        SysTeamEntity entity = null;

        if (StringUtils.isNotBlank(dto.getTeamCode())) {
            entity = this.getTeamByCode(dto.getTeamCode());
        } else if (dto.getTeamId() != null) {
            entity = this.detailById(dto.getTeamId());
        }

        if (entity == null) {
            throw new ResponseException(RespCodeEnum.DFS_TEAM_NOT_FOUND);
        }

        return JacksonUtil.convertObject(entity, TeamVO.class);
    }

    @Override
    public Page<TeamVO> getList2(TeamQueryDTO dto) {
        String sql = SqlUtil.getSql(dto);
        Page<SysTeamEntity> page = this.baseMapper.getList(sql, dto.getPage());
        showName(page.getRecords());
        return JacksonUtil.convertPage(page, TeamVO.class);
    }

    /**
     * 通过班组类型名称获取类型ID
     *
     * @param teamTypeName 班组类型名称
     * @return 类型ID
     */
    private Integer getTeamTypeIdByName(String teamTypeName) {
        if (StringUtils.isBlank(teamTypeName)) {
            return null;
        }
        TeamTypeDefEntity teamTypeDefEntity = teamTypeDefService.lambdaQuery()
                .eq(TeamTypeDefEntity::getTypeDefName, teamTypeName)
                .one();
        if (teamTypeDefEntity == null) {
            throw new ResponseException("班组类型名称不存在：" + teamTypeName);
        }
        return teamTypeDefEntity.getId();
    }

    /**
     * 转换DTO为实体，包含类型名称到ID的转换
     *
     * @param dto 班组DTO
     * @return 班组实体
     */
    private SysTeamEntity convertDtoToEntity(TeamInsertOrUpdateDTO dto) {
        SysTeamEntity entity = dto.convertToEntity();
        // 通过类型名称获取类型ID
        Integer teamTypeId = getTeamTypeIdByName(dto.getTeamTypeName());
        entity.setTeamType(teamTypeId);
        return entity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TeamBatchDeleteResultVO batchDeleteTeamsV2(List<String> teamCodes) {
        // 使用工具类构建结果
        BatchOperationResultBuilder<TeamBatchDeleteResultVO.TeamBatchDeleteFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 批量查询已存在的班组
        Map<String, SysTeamEntity> existingTeamsMap = this.lambdaQuery()
                .in(SysTeamEntity::getTeamCode, teamCodes)
                .list()
                .stream()
                .collect(Collectors.toMap(SysTeamEntity::getTeamCode, Function.identity()));

        // 验证阶段
        for (String teamCode : teamCodes) {
            try {
                SysTeamEntity existingEntity = existingTeamsMap.get(teamCode);
                if (existingEntity == null) {
                    resultBuilder.addFailure(TeamBatchDeleteResultVO.TeamBatchDeleteFailureVO.builder()
                            .teamId(null)
                            .teamCode(teamCode)
                            .failureReason(RespCodeEnum.DFS_TEAM_NOT_FOUND.getMsgDes())
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .errorCode(RespCodeEnum.DFS_TEAM_NOT_FOUND.getMsgCode())
                            .build());
                    continue;
                }

                // 验证班组状态是否允许删除（可以根据业务需求添加更多校验）
                // 这里可以添加业务校验，比如检查班组是否正在使用等
                // if (existingEntity.getState() != null && existingEntity.getState() == 1) {
                //     resultBuilder.addFailure(TeamBatchDeleteResultVO.TeamBatchDeleteFailureVO.builder()
                //             .teamId(existingEntity.getId())
                //             .teamCode(teamCode)
                //             .failureReason(RespCodeEnum.DFS_TEAM_STATE_INVALID.getMsgDes())
                //             .errorType(BatchOperationErrorType.INVALID_STATE)
                //             .errorCode(RespCodeEnum.DFS_TEAM_STATE_INVALID.getMsgCode())
                //             .build());
                //     continue;
                // }

                resultBuilder.addSuccess(teamCode);

            } catch (Exception e) {
                log.error("批量删除班组验证失败，班组编号：{}, 错误：{}", teamCode, e.getMessage(), e);
                resultBuilder.addFailure(TeamBatchDeleteResultVO.TeamBatchDeleteFailureVO.builder()
                        .teamCode(teamCode)
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                        .errorCode(RespCodeEnum.DFS_TEAM_VALIDATION_ERROR.getMsgCode())
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            TeamBatchDeleteResultVO result = JacksonUtil.convertObject(resultBuilder, TeamBatchDeleteResultVO.class);
            throw new BatchOperationException("批量删除班组操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 执行删除操作（复用已有的deleteById方法）
        for (String teamCode : resultBuilder.getSuccessCodes()) {
            try {
                SysTeamEntity existingEntity = existingTeamsMap.get(teamCode);
                if (existingEntity != null) {
                    this.deleteById(existingEntity.getId());
                }
            } catch (Exception e) {
                log.error("批量删除班组执行失败，班组编号：{}, 错误：{}", teamCode, e.getMessage(), e);
                throw new BatchOperationException("批量删除班组执行失败，班组编号：" + teamCode + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建结果
        return JacksonUtil.convertObject(resultBuilder, TeamBatchDeleteResultVO.class);
    }

}
