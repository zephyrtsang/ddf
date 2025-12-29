package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderTeamEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.order.WorkOrderTeamMapper;
import com.yelink.dfs.service.order.WorkOrderTeamService;
import com.yelink.dfs.service.user.SysPostUserService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.TeamRoleEnum;
import com.yelink.dfscommon.entity.dfs.OrderPushDownRecordEntity;
import com.yelink.dfscommon.entity.dfs.SysPostUserEntity;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-07-20 19:08
 */
@AllArgsConstructor
@Service
public class WorkOrderTeamServiceImpl extends ServiceImpl<WorkOrderTeamMapper, WorkOrderTeamEntity> implements WorkOrderTeamService {

    private SysUserService sysUserService;
    private SysPostUserService sysPostUserService;

    @Override
    public void add(WorkOrderEntity workOrderEntity) {
        if (workOrderEntity == null || CollectionUtils.isEmpty(workOrderEntity.getWorkOrderTeamEntities())) {
            return;
        }
        String workOrderNumber = workOrderEntity.getWorkOrderNumber();
        List<WorkOrderTeamEntity> list = workOrderEntity.getWorkOrderTeamEntities();
        list.forEach(o -> {
            o.setWorkOrderNumber(workOrderNumber);
            o.setCreateBy(workOrderEntity.getCreateBy());
            o.setCreateDate(workOrderEntity.getCreateDate());
            o.setUpdateBy(workOrderEntity.getUpdateBy());
            o.setUpdateDate(workOrderEntity.getUpdateDate());
            o.setId(null);
        });
        //删除旧组员
        this.lambdaUpdate().eq(WorkOrderTeamEntity::getWorkOrderNumber, workOrderNumber).remove();
        //插入最新组员信息
        // 需要去重
        list = list.stream().filter(WrapperUtil.distinctByKey(WorkOrderTeamEntity::getMemberName)).distinct().collect(Collectors.toList());
        this.saveBatch(list);
    }

    @Override
    public List<WorkOrderTeamEntity> getWorkOrderTeams(String workOrderNumber) {
        return getWorkOrderTeams(Collections.singletonList(workOrderNumber)).getOrDefault(workOrderNumber, Collections.emptyList());
    }

    @Override
    public Map<String, List<WorkOrderTeamEntity>> getWorkOrderTeams(List<String> workOrderNumbers) {
        if(CollectionUtils.isEmpty(workOrderNumbers)) {
            return Maps.newHashMap();
        }
        List<WorkOrderTeamEntity> list = this.lambdaQuery().in(WorkOrderTeamEntity::getWorkOrderNumber, workOrderNumbers).list();
        if (CollectionUtils.isEmpty(list)) {
            return Maps.newHashMap();
        }
        //查询用户昵称
        List<String> userNames = list.stream().map(WorkOrderTeamEntity::getMemberName).collect(Collectors.toList());
        Map<String, SysUserEntity> userMap = sysUserService.getListByUserNames(userNames)
                .stream().collect(Collectors.toMap(SysUserEntity::getUsername, entity -> entity));
        //查询岗位
        Map<String, SysPostUserEntity> postMap = sysPostUserService.getPostNameMap(userNames);
        list.forEach(o -> {
            o.setMemberNickName(userMap.get(o.getMemberName()) == null ? o.getMemberName() : userMap.get(o.getMemberName()).getNickname());
            o.setMemberId(userMap.get(o.getMemberName()) == null ? null : userMap.get(o.getMemberName()).getId());
            o.setTeamRoleName(TeamRoleEnum.getNameByCode(o.getTeamRole()));
            SysPostUserEntity sysPostUserEntity = postMap.get(o.getMemberName());
            o.setPostIds(sysPostUserEntity == null ? null : sysPostUserEntity.getPostIds());
            o.setPostNames(sysPostUserEntity == null ? null : sysPostUserEntity.getPostNames());
        });
        return list.stream().collect(Collectors.groupingBy(WorkOrderTeamEntity::getWorkOrderNumber));
    }
}
