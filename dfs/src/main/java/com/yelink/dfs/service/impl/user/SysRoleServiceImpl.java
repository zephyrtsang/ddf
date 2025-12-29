package com.yelink.dfs.service.impl.user;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.user.RoleEnum;
import com.yelink.dfs.entity.terminal.SysPadBindRoleEntity;
import com.yelink.dfs.entity.terminal.SysPadEntity;
import com.yelink.dfs.entity.user.SysPermissionEntity;
import com.yelink.dfs.entity.user.SysRoleBindPermissionEntity;
import com.yelink.dfs.entity.user.SysRoleEntity;
import com.yelink.dfs.entity.user.SysRoleFieldPermissionEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.entity.user.SysUserRoleEntity;
import com.yelink.dfs.entity.user.vo.RoleUserTreeVO;
import com.yelink.dfs.mapper.terminal.SysPadMapper;
import com.yelink.dfs.mapper.user.SysRoleMapper;
import com.yelink.dfscommon.constant.OperationType;
import com.yelink.dfscommon.constant.dfs.EnabledEnum;
import com.yelink.dfs.open.v1.aksk.dto.OpenApiDTO;
import com.yelink.dfs.open.v1.role.dto.RoleSelectDTO;
import com.yelink.dfs.service.common.config.BusinessConfigValueService;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfs.service.user.SysPermissionService;
import com.yelink.dfs.service.user.SysRoleFieldPermissionService;
import com.yelink.dfs.service.user.SysRolePermissionService;
import com.yelink.dfs.service.user.SysRoleService;
import com.yelink.dfs.service.user.SysUserRoleService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.ExtApiUtil;
import com.yelink.dfscommon.constant.OpenApiEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.sync.dto.JzRoleInfoDTO;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.inner.common.AppsService;
import com.yelink.oplog.context.RequestContextHelper;
import com.yelink.oplog.manual.OpLogManualRecorder;
import com.yelink.oplog.manual.OpLogRecordRequest;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: yejiarun
 * @time: 2020/12/10
 */
@Slf4j
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRoleEntity> implements SysRoleService {

    @Resource
    private SysRoleMapper sysRoleMapper;
    @Resource
    private SysRoleService roleService;
    @Resource
    private SysUserRoleService userRoleService;
    @Resource
    private OpLogManualRecorder opLogManualRecorder;
    @Resource
    @Lazy
    private AppsService appsService;
    @Resource
    private BusinessConfigValueService businessConfigValueService;
    @Resource
    private SysUserService userService;
    @Resource
    private SysPadMapper sysPadMapper;
    @Resource
    private OpenApiConfigService openApiConfigService;
    @Resource
    private SysRoleFieldPermissionService roleFieldPermissionService;
    @Resource
    private SysPermissionService permissionService;
    @Resource
    @Lazy
    private SysRolePermissionService rolePermissionService;

    @Override
    public SysRoleEntity selectById(Integer roleId) {
        return this.getById(roleId);
    }

    @Override
    public List<SysRoleEntity> selectByUsername(String username) {
        SysUserEntity userEntity = userService.lambdaQuery().eq(SysUserEntity::getUsername, username).one();
        if (Objects.isNull(userEntity)) {
            return new ArrayList<>();
        }
        List<SysUserRoleEntity> userRoleEntities = userRoleService.lambdaQuery()
                .eq(SysUserRoleEntity::getEnabled, EnabledEnum.ENABLE.getCode())
                .eq(SysUserRoleEntity::getUserId, userEntity.getId()).list();
        if (CollectionUtils.isEmpty(userRoleEntities)) {
            return new ArrayList<>();
        }
        List<Integer> roleIds = userRoleEntities.stream().map(SysUserRoleEntity::getRoleId).collect(Collectors.toList());
        return this.listByIds(roleIds);
    }

    @Override
    public SysRoleEntity insert(SysRoleEntity sysRoleEntity, String token) {
        String keyClockId = appsService.addJzRole(sysRoleEntity, token);
        sysRoleEntity.setKeycloakId(keyClockId);
        try {
            sysRoleMapper.insert(sysRoleEntity);
        } catch (DuplicateKeyException ex) {
            log.info("插入时已存在角色:{}", JacksonUtil.toJSONString(sysRoleEntity));
        }
        return this.lambdaQuery().eq(SysRoleEntity::getName, sysRoleEntity.getName()).one();
    }

    @Override
    public void insert(SysRoleEntity sysRoleEntity) {
        sysRoleMapper.insert(sysRoleEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateById(SysRoleEntity sysRoleEntity, String username) {
        SysRoleEntity old = this.getById(sysRoleEntity.getId());
        //管理员和系统管理员不允许修改角色名
        if (old.getName().equals(RoleEnum.ADMIN.getName()) || old.getName().equals(RoleEnum.SYSTEM_ADMIN.getName())) {
            if (!old.getName().equals(sysRoleEntity.getName())) {
                throw new ResponseException(RespCodeEnum.NOT_FOUND_DATA);
            }
        }

        // 只有管理员角色才能操作
        judgeIsPermission(username);
        this.updateById(sysRoleEntity);

        //修改角色名同步精制角色、用户角色关系
        if (!old.getName().equals(sysRoleEntity.getName())) {
            // 修改精制对应的角色信息
            OpenApiDTO openApiDTO = OpenApiDTO.builder()
                    .sendReqObject(JzRoleInfoDTO.builder().roleId(old.getKeycloakId()).roleName(sysRoleEntity.getName()).build())
                    .modelCode(OpenApiEnum.UPDATE_JZ_ROLE.getModelCode())
                    .interfaceCode(OpenApiEnum.UPDATE_JZ_ROLE.getInterfaceCode())
                    .token(ExtApiUtil.getTokenBasedOnContext())
                    .build();
            openApiConfigService.callOpenUrl(openApiDTO);
            // 新版本直接调用精制修改角色的接口，无需走下面的逻辑（新增角色，同步角色下的用户）
//            appsService.addJzRole(sysRoleEntity);
//            List<Integer> userIds = userRoleService.lambdaQuery().eq(SysUserRoleEntity::getRoleId, sysRoleEntity.getId())
//                    .eq(SysUserRoleEntity::getEnabled, EnabledEnum.ENABLE.getCode())
//                    .list().stream().map(SysUserRoleEntity::getUserId).collect(Collectors.toList());
//            if (CollectionUtils.isEmpty(userIds)) {
//                return;
//            }
//            List<String> usernames = userService.listByIds(userIds).stream().map(SysUserEntity::getUsername).collect(Collectors.toList());
//            if (TransactionSynchronizationManager.isActualTransactionActive()) {
//                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
//                    @Override
//                    public void afterCommit() {
//                        // 同步精制
//                        appsService.syncRoleBindUserInfo(usernames);
//                    }
//                });
//            }
        }
    }

    @Override
    public void judgeIsPermission(String username) {
        List<SysRoleEntity> list = this.selectByUsername(username);
        List<String> names = list.stream().map(SysRoleEntity::getName).collect(Collectors.toList());
        if (!names.contains(RoleEnum.ADMIN.getName())) {
            throw new ResponseException(RespCodeEnum.ONLY_ADMIN_CAN_OPERATE);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindPadRole(Integer roleId, String padIds, String removePadIds, String username, String token, com.yelink.oplog.context.RequestContextHelper.RequestContext context) {
        // 获取删除前该角色绑定的Pad信息
        List<SysPadEntity> oldPadEntities = sysRoleMapper.getPadMemberList(roleId);

        List<String> changeIds = new ArrayList<>();
//        if (!StringUtils.isEmpty(removePadIds)) {
//            // 移除后的pad必须至少存在一个角色
//            String[] removeIds = removePadIds.split(Constant.SEP);
//            changeIds.addAll(Arrays.asList(removeIds));
//            Arrays.stream(removeIds).map(removeId -> sysRoleMapper.selectRoleBindPad(Integer.parseInt(removeId))).filter(list -> list.size() == 1).forEachOrdered(list -> {
//                throw new ResponseException(RespCodeEnum.USER_AT_LEAST_ONE_ROLE);
//            });
//        }
        //首先删除绑定关系
        sysRoleMapper.deletePadRoleByRoleId(roleId);
        //插入绑定关系
        if (!StringUtils.isEmpty(padIds)) {
            String[] split = padIds.split(Constant.SEP);
            changeIds.addAll(Arrays.asList(split));
            List<SysPadBindRoleEntity> list = Arrays.stream(split).map(userId -> SysPadBindRoleEntity.builder().roleId(roleId).padId(Integer.parseInt(userId)).build()).collect(Collectors.toList());
            sysRoleMapper.insertPadRoleBatch(list);

        }
        // 记录操作日志
        recordPadRoleLog(roleId, username, context, changeIds, oldPadEntities);
        // 同步精制pad-角色映射关系
        List<SysPadEntity> sysPadEntities = sysPadMapper.selectByIds(changeIds);
        if (!CollectionUtils.isEmpty(sysPadEntities)) {
            List<String> collect = sysPadEntities.stream().map(SysPadEntity::getMac).collect(Collectors.toList());
//            if (TransactionSynchronizationManager.isActualTransactionActive()) {
//                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
//                    @Override
//                    public void afterCommit() {
            // 同步精制，精制做限制，失败则回滚
            appsService.syncRoleBindUserInfo(collect, token);
//                    }
//                });
//            }
        }
    }

    private void recordPadRoleLog(Integer roleId, String username, com.yelink.oplog.context.RequestContextHelper.RequestContext context, List<String> padIdList, List<SysPadEntity> oldPads) {
        SysRoleEntity roleEntity = this.selectById(roleId);
        List<SysPadEntity> newPads = CollectionUtils.isEmpty(padIdList) ? new ArrayList<>() : sysPadMapper.selectByIds(padIdList);
        opLogManualRecorder.recordWithContext(
                com.yelink.oplog.manual.OpLogRecordRequest.withChange(
                        "角色管理",
                        com.yelink.oplog.constant.OperationType.UPDATE,
                        "角色",
                        roleEntity.getName(),
                        "修改了角色为" + roleEntity.getName() + "的Pad成员列表",
                        username,
                        oldPads,
                        newPads
                ),
                context  // 传入从主线程获取的上下文
        );
    }

    @Override
    public List<SysPadEntity> getPadMemberList(String id) {
        return sysRoleMapper.getPadMemberList(Integer.valueOf(id));
    }

    @Override
    public Boolean whetherAllLine(Integer roleId) {
        SysRoleEntity sysRoleEntity = selectById(roleId);
        if (sysRoleEntity == null || sysRoleEntity.getAllWorkCenter() == null) {
            return false;
        }
        return sysRoleEntity.getAllWorkCenter();
    }

    @Override
    public SysRoleEntity deleteByRoleId(Integer roleId, String username) {
        // 只有管理员角色才能操作
        judgeIsPermission(username);
        // 判断是否关联了启用态的用户，如果存在关联关系，则删除失败
        Long count = userRoleService.lambdaQuery()
                .eq(SysUserRoleEntity::getEnabled, EnabledEnum.ENABLE.getCode())
                .eq(SysUserRoleEntity::getRoleId, roleId).count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.ROLE_EXIST_RELATE_USER);
        }
        SysRoleEntity sysRoleEntity = this.getById(roleId);
        // 删除角色
        this.removeById(roleId);
        // 删除禁用态的用户角色关联数据
        userRoleService.lambdaUpdate().eq(SysUserRoleEntity::getRoleId, roleId).remove();
        // 同步删除角色信息到精制平台 刪除角色前必需解绑关联用户
        appsService.deleteJzRole(sysRoleEntity);
        // 删除角色字段权限关联表
        roleFieldPermissionService.lambdaUpdate().eq(SysRoleFieldPermissionEntity::getRoleId, roleId).remove();
        return sysRoleEntity;
    }

    @Override
    public boolean roleIdIsExist(Integer id) {
        SysRoleEntity entity = this.getById(id);
        return entity == null;
    }

    @Override
    public Page<SysRoleEntity> list(Page<SysRoleEntity> page, String name, String code) {
        return sysRoleMapper.listAll(page, name, code);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bind(Integer roleId, String userIds, String removeUserIds, String username, String token, com.yelink.oplog.context.RequestContextHelper.RequestContext context) {
        // 系统运维角色不能移除yelinkoncall账号，管理员角色不能移除admin账号（内置用户角色关系不能移除）
        removeJudge(roleId, userIds);

        // 获取删除前该角色绑定的用户信息
        List<Integer> userIdsBeforeRemove = userRoleService.lambdaQuery().eq(SysUserRoleEntity::getRoleId, roleId)
                .list().stream()
                .map(SysUserRoleEntity::getUserId).distinct().collect(Collectors.toList());
        // 删除原绑定关系
        userRoleService.lambdaUpdate().eq(SysUserRoleEntity::getRoleId, roleId).remove();
        // 用户如果为空，说明角色解绑了所有用户
        List<Integer> newUseIdList = new ArrayList<>();
        if (!StringUtils.isEmpty(userIds)) {
            List<Integer> userIdList = Arrays.stream(userIds.split(Constant.SEP)).map(Integer::valueOf).toList();
            newUseIdList = new ArrayList<>(userIdList);
        }
        List<Integer> changeIds = StringUtils.isEmpty(userIds) ? userIdsBeforeRemove : newUseIdList;
        if (!StringUtils.isEmpty(userIds)) {
            List<SysUserRoleEntity> list = changeIds.stream().map(userId -> SysUserRoleEntity.builder().roleId(roleId).userId(userId).build()).collect(Collectors.toList());
            userRoleService.saveBatch(list);
        }
        // 新增和解绑的用户都需要记录起来,用于精制同步
        changeIds.addAll(userIdsBeforeRemove);
        List<String> usernames = userService.listByIds(changeIds).stream().map(SysUserEntity::getUsername).collect(Collectors.toList());
//        if (TransactionSynchronizationManager.isActualTransactionActive()) {
//            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
//                @Override
//                public void afterCommit() {
        // 同步精制，失败则回滚
        appsService.syncRoleBindUserInfo(usernames, token);
//                }
//            });
//        }
        recordLog(roleId, username, context, newUseIdList, userIdsBeforeRemove);

    }

    private void recordLog(Integer roleId, String username, RequestContextHelper.RequestContext context, List<Integer> userIdList, List<Integer> userIdsBeforeRemove) {
        SysRoleEntity roleEntity = roleService.selectById(roleId);
        List<SysUserEntity> oldUsers = CollectionUtils.isEmpty(userIdsBeforeRemove) ? new ArrayList<>() : userService.listByIds(userIdsBeforeRemove);
        List<SysUserEntity> newUsers = CollectionUtils.isEmpty(userIdList) ? new ArrayList<>() : userService.listByIds(userIdList);
        opLogManualRecorder.recordWithContext(
                OpLogRecordRequest.withChange(
                        "角色管理",
                        OperationType.UPDATE,
                        "角色",
                        roleEntity.getName(),
                        "修改了角色为" + roleEntity.getName() + "的成员列表",
                        username,
                        oldUsers,
                        newUsers
                ),
                context  // 传入从主线程获取的上下文
        );
    }

    /**
     * 系统运维角色不能移除yelinkoncall账号，管理员角色不能移除admin账号（内置用户角色关系不能移除）
     */
    private void removeJudge(Integer roleId, String userIds) {
        SysRoleEntity roleEntity = this.getById(roleId);
        if (roleEntity.getName().equals(RoleEnum.SYSTEM_ADMIN.getName())) {
            SysUserEntity userEntity = userService.lambdaQuery().eq(SysUserEntity::getUsername, Constant.YELINK_ONCALL).one();
            List<Integer> ids = StringUtils.isEmpty(userIds) ? new ArrayList<>() : Arrays.stream(userIds.split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
            if (StringUtils.isEmpty(userIds) || !ids.contains(userEntity.getId())) {
                throw new ResponseException(RespCodeEnum.CANNOT_REMOVE_YELINK_ONCALL);
            }
        } else if (roleEntity.getName().equals(RoleEnum.ADMIN.getName())) {
            SysUserEntity userEntity = userService.lambdaQuery().eq(SysUserEntity::getUsername, Constant.ADMIN).one();
            List<Integer> ids = StringUtils.isEmpty(userIds) ? new ArrayList<>() : Arrays.stream(userIds.split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
            if (StringUtils.isEmpty(userIds) || !ids.contains(userEntity.getId())) {
                throw new ResponseException(RespCodeEnum.CANNOT_REMOVE_ADMIN);
            }
        }
    }

    @Override
    public List<SysUserEntity> getMemberList(List<Integer> roleIds) {
        List<Integer> userIds = userRoleService.lambdaQuery().in(SysUserRoleEntity::getRoleId, roleIds)
                .eq(SysUserRoleEntity::getEnabled, EnabledEnum.ENABLE.getCode())
                .list().stream().map(SysUserRoleEntity::getUserId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(userIds)) {
            return new ArrayList<>();
        }
        return userService.listByIds(userIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertEntity(SysRoleEntity entity, String username) {
        // 只有管理员角色才能操作
        judgeIsPermission(username);
        // 角色名称不能重复
        SysRoleEntity sysRoleEntity = roleService.lambdaQuery().eq(SysRoleEntity::getName, entity.getName()).one();
        if (sysRoleEntity != null) {
            throw new ResponseException(RespCodeEnum.ROLE_NAME_REPEAT);
        }
        this.insert(entity, null);
    }

    @Override
    public Page<SysRoleEntity> getPage(RoleSelectDTO dto) {
        Page<SysRoleEntity> page = dto.buildPage();
        // 查权限路径
        List<Integer> roleIds = null;
        if (!CollectionUtils.isEmpty(dto.getPaths())) {
            List<SysPermissionEntity> permissions = permissionService.lambdaQuery()
                    .in(SysPermissionEntity::getPath, dto.getPaths()).select(SysPermissionEntity::getId).list();
            List<String> permissionIds = permissions.stream().map(SysPermissionEntity::getId).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(permissionIds)) {
                return page;
            }
            // 查角色id
            List<SysRoleBindPermissionEntity> rolePermissions = rolePermissionService.lambdaQuery()
                    .in(SysRoleBindPermissionEntity::getPermissionId, permissionIds).select(SysRoleBindPermissionEntity::getRoleId).list();
            roleIds = rolePermissions.stream().map(SysRoleBindPermissionEntity::getRoleId).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(roleIds)) {
                return page;
            }
        }
        // 查角色
        lambdaQuery()
                .eq(SysRoleEntity::getStatus, EnabledEnum.ENABLE.getCode())
                .eq(StringUtils.isNotEmpty(dto.getCode()), SysRoleEntity::getRoleCode, dto.getCode())
                .eq(StringUtils.isNotEmpty(dto.getName()), SysRoleEntity::getName, dto.getName())
                .in(!CollectionUtils.isEmpty(roleIds), SysRoleEntity::getId, roleIds)
                .page(page);
        return page;
    }

    @Override
    public List<RoleUserTreeVO> roleUserTree() {
        // 角色
        List<SysRoleEntity> roles = roleService.list();
        // 用户角色
        List<SysUserRoleEntity> userRoles = userRoleService.list();
        Map<Integer, List<SysUserRoleEntity>> roleIdGroup = userRoles.stream().collect(Collectors.groupingBy(SysUserRoleEntity::getRoleId));
        // 用户
        List<Integer> userIds = userRoles.stream().map(SysUserRoleEntity::getUserId).distinct().collect(Collectors.toList());
        List<SysUserEntity> users = CollectionUtils.isEmpty(userIds) ? Collections.emptyList() : userService.listByIds(userIds);
        Map<Integer, SysUserEntity> userIdMap = users.stream().collect(Collectors.toMap(SysUserEntity::getId, Function.identity()));

        return roles.stream()
                .filter(role -> roleIdGroup.containsKey(role.getId()))
                .map(role -> {
                    List<SysUserRoleEntity> urs = roleIdGroup.get(role.getId());
                    List<RoleUserTreeVO.User> us = urs.stream()
                            .filter(ur -> userIdMap.containsKey(ur.getUserId()))
                            .map(ur -> {
                                SysUserEntity user = userIdMap.get(ur.getUserId());
                                return RoleUserTreeVO.User.builder()
                                        .userId(user.getId())
                                        .username(user.getUsername())
                                        .nickname(user.getNickname())
                                        .build();
                            }).collect(Collectors.toList());
                    return RoleUserTreeVO.builder()
                            .roleId(role.getId())
                            .roleName(role.getName())
                            .users(us)
                            .build();
                }).collect(Collectors.toList());
    }
}
