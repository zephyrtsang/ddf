package com.yelink.dfs.service.impl.user;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.BooleanUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.user.PermissionTypeEnum;
import com.yelink.dfs.constant.user.RoleEnum;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.common.config.AppletsFuncConfigEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.dto.WorkCenterSelectDTO;
import com.yelink.dfs.entity.terminal.AppsEntity;
import com.yelink.dfs.entity.terminal.AppsV2Entity;
import com.yelink.dfs.entity.user.SysAppPermissionEntity;
import com.yelink.dfs.entity.user.SysPermissionEntity;
import com.yelink.dfs.entity.user.SysRoleAppEntity;
import com.yelink.dfs.entity.user.SysRoleBindPermissionEntity;
import com.yelink.dfs.entity.user.SysRoleEntity;
import com.yelink.dfs.entity.user.SysRoleProductionBasicUnitEntity;
import com.yelink.dfs.entity.user.dto.BindPermissionDTO;
import com.yelink.dfs.entity.user.dto.PermissionExportDTO;
import com.yelink.dfs.entity.user.dto.PermissionImportDTO;
import com.yelink.dfs.entity.user.dto.SysPermissionDTO;
import com.yelink.dfs.entity.user.dto.WorkCenterPermissionExportDTO;
import com.yelink.dfs.entity.user.dto.WorkCenterPermissionImportDTO;
import com.yelink.dfs.entity.user.vo.PermissionLogVO;
import com.yelink.dfs.entity.user.vo.SysPermissionVO;
import com.yelink.dfs.mapper.common.ImportDataRecordMapper;
import com.yelink.dfs.mapper.user.SysPermissionMapper;
import com.yelink.dfscommon.constant.OperationType;
import com.yelink.dfscommon.constant.dfs.EnabledEnum;
import com.yelink.dfs.open.v1.aksk.dto.OpenApiDTO;
import com.yelink.dfs.open.v1.permission.dto.RolePermissionBindDTO;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.app.AppOnlineService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.common.config.AppletsLicenseConfigService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfs.service.user.SysAppPermissionService;
import com.yelink.dfs.service.user.SysPermissionService;
import com.yelink.dfs.service.user.SysRoleAppService;
import com.yelink.dfs.service.user.SysRolePermissionService;
import com.yelink.dfs.service.user.SysRoleProductionBasicUnitService;
import com.yelink.dfs.service.user.SysRoleService;
import com.yelink.dfs.utils.ExtApiUtil;
import com.yelink.dfs.utils.NacosUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.OpenApiEnum;
import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.EasyExcelDataDTO;
import com.yelink.dfscommon.dto.ProductionBasicUnitDTO;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.dfscommon.entity.dfs.app.AppOnlineEntity;
import com.yelink.dfscommon.entity.sync.dto.JzRoleAppBindDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.PathUtils;
import com.yelink.inner.common.AppsService;
import com.yelink.oplog.context.RequestContextHelper;
import com.yelink.oplog.manual.OpLogManualRecorder;
import com.yelink.oplog.manual.OpLogRecordRequest;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @description:
 * @author: shuang
 * @time: 2020/4/20
 */
@Slf4j
@Service
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermissionEntity> implements SysPermissionService {
    @Resource
    private SysPermissionMapper sysPermissionMapper;
    @Resource
    @Lazy
    private AppsService appsService;
    @Resource
    private SysRoleService roleService;
    private static final String ZERO = "0";
    @Resource
    private AppletsLicenseConfigService appletsLicenseConfigService;
    @Resource
    private MessagePushToKafkaService messagePushToKafkaService;
    @Resource
    private SysRoleProductionBasicUnitService roleProductionBasicUnitService;
    @Resource
    private OpLogManualRecorder opLogManualRecorder;
    @Resource
    @Lazy
    private WorkCenterService workCenterService;
    @Resource
    private OpenApiConfigService openApiConfigService;
    @Resource
    private SysRolePermissionService sysRolePermissionService;
    @Resource
    private SysRoleAppService sysRoleAppService;
    @Resource
    private ImportProgressService importProgressService;
    @Resource
    private ImportDataRecordMapper importDataRecordMapper;
    @Resource
    private SysAppPermissionService sysAppPermissionService;
    @Resource
    private AppOnlineService appOnlineService;

    private static final String Y = "有";
    private static final String N = "无";
    private static final String ALL = "全选";

    @Override
    public Set<SysPermissionEntity> list(Integer id) {
        return sysPermissionMapper.selectListByUserId(id);
    }

    @Override
    public List<SysPermissionDTO> getAllPermissionListByRoleId(Integer roleId, String username) {
        List<SysPermissionDTO> dto = new ArrayList<>();
        List<String> names = roleService.selectByUsername(username).stream().map(SysRoleEntity::getName).collect(Collectors.toList());
        SysRoleEntity sysRoleEntity = roleService.getById(roleId);
        boolean isOnCall = sysRoleEntity.getName().equals(RoleEnum.SYSTEM_ADMIN.getName()) && sysRoleEntity.getRoleCode().equals(Constant.ONCALL_CODE);
        if (names.contains(RoleEnum.SYSTEM_ADMIN.getName()) && username.equals(Constant.YELINK_ONCALL) && isOnCall) {
            // 查询所有的权限列表
            List<SysPermissionEntity> listAll = this.lambdaQuery().eq(SysPermissionEntity::getIsWeb, 1).list();
            // 查询该角色对应的权限列表
            selectRolePermissionList(roleId, dto, listAll, true);
            return dto;
        } else {
            // 查询所有启用的权限列表
            List<SysPermissionEntity> listAll = this.lambdaQuery().eq(SysPermissionEntity::getIsWeb, 1).eq(SysPermissionEntity::getIsEnable, 1).list();
            // 查询该角色对应updateAppPermission的权限列表
            selectRolePermissionList(roleId, dto, listAll, false);
            return dto;
        }
    }

    @Override
    public List<ProductionLineEntity> getLineByRoleId(Integer roleId) {
        return sysPermissionMapper.getLineByRoleId(roleId);
    }

    @Override
    public List<SysPermissionEntity> getPermissionListByUsername(String username) {
        List<String> serviceNames = NacosUtil.getServiceNames();
        return sysPermissionMapper.getPermissionListByUsername(username, 1, serviceNames);
    }

    @Override
    public List<SysPermissionEntity> getAppPermissionListByUsername(String username) {
        return sysPermissionMapper.getPermissionListByUsername(username, 0, null);
    }

    @Override
    public SysPermissionEntity getDetailById(String id) {
        SysPermissionEntity permissionEntity = this.getById(id);
        if (permissionEntity == null) {
            return null;
        }
        // 查询操作按钮（增、删、改、查）
        List<SysPermissionEntity> operateButtonList = this.lambdaQuery().eq(SysPermissionEntity::getParentId, id)
                .eq(SysPermissionEntity::getType, PermissionTypeEnum.BUTTON.getCode())
                .orderByAsc(SysPermissionEntity::getSort)
                .list();
        permissionEntity.setOperateButtonList(operateButtonList);
        return permissionEntity;
    }

    @Override
    public List<SysPermissionEntity> getAppList() {
        List<SysPermissionEntity> allFirstPadPermission = sysPermissionMapper.getAllFirstPadPermission();
        return allFirstPadPermission;
    }

    @Override
    public SysPermissionEntity getAppDetailById(String id) {
        SysPermissionEntity permissionEntity = sysPermissionMapper.getAppByAppId(id);
        if (permissionEntity == null) {
            return null;
        }
        // 查询操作按钮（增、删、改、查）
        List<SysPermissionEntity> operateButtonList = sysPermissionMapper.getButtonByAppId(id);
        permissionEntity.setOperateButtonList(operateButtonList);
        return permissionEntity;
    }

    @Override
    public List<SysPermissionEntity> getPermissionAllList() {
        return this.lambdaQuery().eq(SysPermissionEntity::getIsWeb, 1).orderByAsc(SysPermissionEntity::getSort).list();
    }

    /**
     * 判断当前角色是否有该权限
     */
    private void judgeIsExistPermission(SysPermissionEntity sysPermissionEntity,
                                        SysPermissionDTO sysPermissionDTO,
                                        SysPermissionVO sysPermissionVO,
                                        List<SysPermissionEntity> listByRoleId) {
        if (listByRoleId.contains(sysPermissionEntity)) {
            // 为目录（一级菜单）
            if (sysPermissionEntity.getType() == PermissionTypeEnum.CATALOGUE.getCode()) {
                sysPermissionDTO.setIsCheckedFirstMenu(true);
            }
            // 为二级菜单，如果存在，则父节点也存在
            if (sysPermissionEntity.getType() == PermissionTypeEnum.MENU.getCode()) {
                sysPermissionDTO.setIsCheckedFirstMenu(true);
                sysPermissionDTO.setIsCheckedSecondMenu(true);
            }
            // 为三级菜单，如果存在，则父节点也存在
            if (sysPermissionEntity.getType() == PermissionTypeEnum.THIRD_MENU.getCode()) {
                sysPermissionDTO.setIsCheckedFirstMenu(true);
                sysPermissionDTO.setIsCheckedSecondMenu(true);
                sysPermissionDTO.setIsCheckedThirdMenu(true);
            }
            // 为操作按钮
            if (sysPermissionEntity.getType() == PermissionTypeEnum.BUTTON.getCode() && sysPermissionVO != null) {
                sysPermissionVO.setIsChecked(true);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bind(Integer roleId, BindPermissionDTO sysPermissionDTO, String username, com.yelink.oplog.context.RequestContextHelper.RequestContext context) {
        List<PermissionLogVO> oldPermissionLogVOS = getPermissionLogVOS(roleId);
        // 数据库查询当前用户的Pad权限
        List<SysPermissionEntity> allPadPermissionList = sysPermissionMapper.selectPadPermissionById(roleId);
        // 获取需绑定权限list
        List<SysRoleBindPermissionEntity> permissionList = getBindPermission(roleId, sysPermissionDTO.getPermissionIds(), allPadPermissionList, username);
        // 重新绑定权限关系
        if (CollectionUtils.isNotEmpty(permissionList)) {
            sysPermissionMapper.insertUserPermissionBatch(permissionList);
        }
        // 删除历史数据
        roleProductionBasicUnitService.lambdaUpdate().eq(SysRoleProductionBasicUnitEntity::getRoleId, roleId).remove();
        // 保存全选信息，给角色赋予所有产线权限
        roleService.lambdaUpdate().eq(SysRoleEntity::getId, roleId).set(SysRoleEntity::getAllWorkCenter, sysPermissionDTO.getAllWorkCenter()).update();
        List<SysRoleProductionBasicUnitEntity> permissionDTOList = sysPermissionDTO.getList();
        if (CollectionUtils.isNotEmpty(permissionDTOList)) {
            // 设置生产基本单元类型
            List<Integer> workCenterIds = permissionDTOList.stream().map(SysRoleProductionBasicUnitEntity::getWorkCenterId).collect(Collectors.toList());
            Map<Integer, WorkCenterEntity> workCenterMap = workCenterService.lambdaQuery().in(WorkCenterEntity::getId, workCenterIds).list()
                    .stream().collect(Collectors.groupingBy(WorkCenterEntity::getId, Collectors.collectingAndThen(Collectors.toList(), o -> o.get(0))));
            permissionDTOList.forEach(o -> {
                Integer workCenterId = o.getWorkCenterId();
                WorkCenterEntity workCenterEntity = workCenterMap.get(workCenterId);
                if (workCenterEntity == null) {
                    throw new ResponseException("工作中心不存在，id为：" + workCenterId);
                }
                if (StringUtils.isBlank(workCenterEntity.getType())) {
                    throw new ResponseException("工作中心的生产基本单元类型为空，id为：" + workCenterId);
                }
                o.setProductionBasicUnitType(workCenterEntity.getType());
            });
            //插入最新权限隔离关系
            roleProductionBasicUnitService.saveBatch(permissionDTOList);
        }
        // 告知精制端，精制角色-在线小程序变更
        noticeJingZhiRolebindApp(roleId);
        // 操作日志记录
        recordLog(roleId, sysPermissionDTO, username, context, oldPermissionLogVOS);
        /*if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
                @Override
                public void afterCommit() {
                    // 同步精制
                    appsService.syncRoleBindUserInfo(null);
                }
            });
        }*/
    }

    private List<PermissionLogVO> getPermissionLogVOS(Integer roleId) {
        // 查询旧绑定的权限关系
        List<SysRoleBindPermissionEntity> oldPermissionEntities = sysRolePermissionService.lambdaQuery()
                .eq(SysRoleBindPermissionEntity::getRoleId, roleId)
                .list();
        // 只记录菜单，不记录按钮权限
        List<String> oldPermissionIds = oldPermissionEntities.stream().map(SysRoleBindPermissionEntity::getPermissionId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(oldPermissionIds)) {
            return Collections.emptyList();
        }
        List<SysPermissionEntity> permissionEntities = this.lambdaQuery().in(SysPermissionEntity::getId, oldPermissionIds)
                .notIn(SysPermissionEntity::getType, PermissionTypeEnum.BUTTON.getCode())
                .eq(SysPermissionEntity::getIsWeb, 1)
                .list();
        return JacksonUtil.convertArray(permissionEntities, PermissionLogVO.class);
    }

    /**
     * 操作日志记录
     */
    private void recordLog(Integer roleId, BindPermissionDTO sysPermissionDTO, String username, RequestContextHelper.RequestContext context, List<PermissionLogVO> oldPermissionLogVOS) {
        SysRoleEntity roleEntity = roleService.selectById(roleId);
        List<String> newPermissionIds = Arrays.stream(sysPermissionDTO.getPermissionIds().split(Constant.SEP)).collect(Collectors.toList());
        List<PermissionLogVO> newPermissionLogVOs = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(newPermissionIds)) {
            List<SysPermissionEntity> newPermissionEntities = this.lambdaQuery().in(SysPermissionEntity::getId, newPermissionIds)
                    .notIn(SysPermissionEntity::getType, PermissionTypeEnum.BUTTON.getCode())
                    .eq(SysPermissionEntity::getIsWeb, 1)
                    .list();
            newPermissionLogVOs = JacksonUtil.convertArray(newPermissionEntities, PermissionLogVO.class);
        }
        opLogManualRecorder.recordWithContext(
                OpLogRecordRequest.withChange(
                        "角色管理",
                        OperationType.UPDATE,
                        "角色",
                        roleEntity.getName(),
                        "修改了角色为" + roleEntity.getName() + "的权限",
                        username,
                        oldPermissionLogVOS,
                        newPermissionLogVOs
                ),
                context  // 传入从主线程获取的上下文
        );
    }

    /**
     * 告知精制端，精制角色-在线小程序变更
     */
    @Override
    public void noticeJingZhiRolebindApp(Integer roleId) {
        try {
            SysRoleEntity roleEntity = roleService.getById(roleId);
            List<SysPermissionEntity> bindPermissions = sysPermissionMapper.selectWebPermissionById(roleId);
            List<String> bindPermissionIds = bindPermissions.stream().filter(o -> o.getType().equals(PermissionTypeEnum.MENU.getCode())).map(SysPermissionEntity::getId).collect(Collectors.toList());
            List<String> bindApplicationIds = appOnlineService.lambdaQuery().in(AppOnlineEntity::getPermissionId, bindPermissionIds).list().stream().map(AppOnlineEntity::getApplicationId).collect(Collectors.toList());
            // 同步角色关联的小程序
            if (CollectionUtils.isNotEmpty(bindApplicationIds)) {
                JzRoleAppBindDTO bindDTO = JzRoleAppBindDTO.builder().applicationIds(bindApplicationIds).roleName(roleEntity.getName()).build();
                OpenApiDTO bindApi = OpenApiDTO.builder()
                        .sendReqObject(bindDTO)
                        .modelCode(OpenApiEnum.BIND_ROLE_APP.getModelCode())
                        .interfaceCode(OpenApiEnum.BIND_ROLE_APP.getInterfaceCode())
                        .token(ExtApiUtil.getTokenBasedOnContext())
                        .build();
                openApiConfigService.callOpenUrl(bindApi);
            }
            // 解绑角色-小程序关系
            List<String> unbindPermissionIds = this.lambdaQuery().eq(SysPermissionEntity::getIsWeb, true)
                    .eq(SysPermissionEntity::getType, PermissionTypeEnum.MENU.getCode())
                    .notIn(SysPermissionEntity::getId, bindPermissionIds)
                    .list().stream().map(SysPermissionEntity::getId).collect(Collectors.toList());
            List<String> unbindApplicationIds = appOnlineService.lambdaQuery().in(AppOnlineEntity::getPermissionId, unbindPermissionIds).list().stream().map(AppOnlineEntity::getApplicationId).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(unbindApplicationIds)) {
                JzRoleAppBindDTO unbindDTO = JzRoleAppBindDTO.builder().applicationIds(unbindApplicationIds).roleName(roleEntity.getName()).build();
                OpenApiDTO unbindApi = OpenApiDTO.builder()
                        .sendReqObject(unbindDTO)
                        .modelCode(OpenApiEnum.UNBIND_ROLE_APP.getModelCode())
                        .interfaceCode(OpenApiEnum.UNBIND_ROLE_APP.getInterfaceCode())
                        .token(ExtApiUtil.getTokenBasedOnContext())
                        .build();
                openApiConfigService.callOpenUrl(unbindApi);
            }

        } catch (Exception e) {
            log.error("dfs角色-在线小程序关系同步到精制平台失败！");
        }
    }

    @Override
    public void bindRolePermission(RolePermissionBindDTO dto) {
        if (CollectionUtils.isEmpty(dto.getPermissionIds()) || StringUtils.isBlank(dto.getRoleName())) {
            return;
        }
        SysRoleEntity role = roleService.lambdaQuery().eq(SysRoleEntity::getName, dto.getRoleName()).last("limit 1").one();
        if (role == null) {
            return;
        }
        // 获取已经存在的绑定关系
        List<SysRoleBindPermissionEntity> rolePermissions = sysRolePermissionService.lambdaQuery().eq(SysRoleBindPermissionEntity::getRoleId, role.getId()).list();
        Set<String> exitBindSet = rolePermissions.stream().map(e -> e.getRoleId() + Constant.UNDERLINE + e.getPermissionId()).collect(Collectors.toSet());

        // 构建本次需要增加的
        List<SysRoleBindPermissionEntity> saver = dto.getPermissionIds().stream()
                // 过滤掉已经存在的
                .filter(e -> !exitBindSet.contains(role.getId() + Constant.UNDERLINE + e))
                .map(e -> SysRoleBindPermissionEntity.builder().roleId(role.getId()).permissionId(e).build())
                .collect(Collectors.toList());
        if (CollUtil.isNotEmpty(saver)) {
            sysPermissionMapper.insertUserPermissionBatch(saver);
        }
    }

    @Override
    public void unbindRolePermission(RolePermissionBindDTO dto) {
        if (CollectionUtils.isEmpty(dto.getPermissionIds()) || StringUtils.isBlank(dto.getRoleName())) {
            return;
        }
        SysRoleEntity role = roleService.lambdaQuery().eq(SysRoleEntity::getName, dto.getRoleName()).last("limit 1").one();
        if (role == null) {
            return;
        }
        // 删除角色-权限关系
        sysPermissionMapper.deletePermissionRoleByRoleId(role.getId(), dto.getPermissionIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindPad(Integer roleId, String permissionIds, String username) {
        // 只有管理员角色才能操作

        // 数据库查询所有web权限
        List<SysPermissionEntity> allWebPermissionList = sysPermissionMapper.selectWebPermissionById(roleId);
        // 获取需绑定权限list
        List<SysRoleBindPermissionEntity> permissionList = getBindPermission(roleId, permissionIds, allWebPermissionList, username);
        if (CollectionUtils.isNotEmpty(permissionList)) {
            sysPermissionMapper.insertUserPermissionBatch(permissionList);
        }
        /*if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
                @Override
                public void afterCommit() {
                    // 同步精制
                    appsService.syncRoleBindUserInfo(null);
                }
            });
        }*/
    }


    @Override
    public void updateAppPermission() {
        ArrayList<AppsEntity> appEntityList = new ArrayList<>();

        // 获取精制小程序详情
        OpenApiDTO openApiDTO = OpenApiDTO.builder()
                .modelCode(OpenApiEnum.GET_JZ_APP_DETAIL.getModelCode())
                .interfaceCode(OpenApiEnum.GET_JZ_APP_DETAIL.getInterfaceCode())
                .build();
        JSONObject res = openApiConfigService.callOpenUrl(openApiDTO);
        // 如果为空说明服务不可用
        if (res == null) {
            throw new ResponseException(RespCodeEnum.SERVICE_NOT_USE);
        }
        ResponseData appDetail = JacksonUtil.convertObject(res, ResponseData.class);
        if (ResponseData.JZ_SUCCESS_CODE.equals(appDetail.getCode())) {
            if (appDetail.getData() != null) {
                // 处理响应数据，拿到某厂的小程序列表
                Map<String, Object> resData = JacksonUtil.getResponseObject(appDetail, new TypeReference<Map<String, Object>>() {
                });
                List<AppsEntity> appsEntities = JacksonUtil.convertObject(resData.get(Constant.APPS), new TypeReference<List<AppsEntity>>() {
                });
                // 更新小程序权限
                if (!appsEntities.isEmpty()) {
                    appsEntities.forEach(appsEntity -> appsEntity.setApplicationId(appsEntity.getReleases().get(0).getApplicationId()));
                    appEntityList.addAll(appsEntities);
                }
            } else {
                log.info("GET_JZ_APP_DETAIL获取小程序列表为空");
            }
        } else {
            log.error("GET_JZ_APP_DETAIL获取小程序列表失败，精制错误码: {}", appDetail.getCode());
        }

        //查询边端的本地小程序
        HashMap<String, String> param = new HashMap<>();
        param.put("tag", "1");
        //来源；边端
        param.put("isFromLocal", "1");
        //获取边端本地小程序
        OpenApiDTO openApiDTO2 = OpenApiDTO.builder()
                .modelCode(OpenApiEnum.GET_JZ_APP_V2.getModelCode())
                .interfaceCode(OpenApiEnum.GET_JZ_APP_V2.getInterfaceCode())
                .sendReqParam(param)
                .build();
        JSONObject res2 = openApiConfigService.callOpenUrl(openApiDTO2);
        // 如果为空说明服务不可用
        if (res2 == null) {
            throw new ResponseException(RespCodeEnum.SERVICE_NOT_USE);
        }
        ResponseData appDetail2 = JacksonUtil.convertObject(res2, ResponseData.class);
        if (ResponseData.JZ_SUCCESS_CODE.equals(appDetail2.getCode())) {
            if (appDetail2.getData() != null) {
                // 处理响应数据，拿到某厂的小程序列表
                Map<String, Object> resData = JacksonUtil.getResponseObject(appDetail2, new TypeReference<Map<String, Object>>() {
                });
                List<AppsV2Entity> appsEntities = JacksonUtil.convertObject(resData.get(Constant.ITEMS), new TypeReference<List<AppsV2Entity>>() {
                });
                // 更新小程序权限
                if (!appsEntities.isEmpty()) {
                    appsEntities.forEach(appsEntity -> appsEntity.setApplicationId(appsEntity.getApplicationId()));
                    for (AppsV2Entity appsV2Entity : appsEntities) {
                        AppsEntity appsEntity = JacksonUtil.convertObject(appsV2Entity, AppsEntity.class);
                        appEntityList.add(appsEntity);
                    }
                }
            } else {
                log.info("GET_JZ_APP_V2获取小程序列表为空");
            }
        } else {
            log.error("GET_JZ_APP_V2获取小程序列表失败，精制错误码: {}", appDetail2.getCode());
        }
        //更新小程序权限
        updateAppPermissions(appEntityList);
    }

    /**
     * 更新小程序权限
     *
     * @param appsEntities 精制平台获取的某企业小程序列表
     */
    private void updateAppPermissions(List<AppsEntity> appsEntities) {
        // 获取小程序的applicationId列表
        List<String> applicationIds = appsEntities.stream().map(AppsEntity::getApplicationId).collect(Collectors.toList());
        // 获取全量表sys_app_permission_info 小程序一级权限数据
        List<String> allApplicationIds = sysPermissionMapper.getAllFirstPadPermission().stream().map(SysPermissionEntity::getId).collect(Collectors.toList());
        //过滤没有dfs没有权限数据的小程序id
        // 如果精制有未配置权限的小程序（小程序先上架，dfs中权限数据未配置）
        List<String> newCollectionIds = new ArrayList<>(applicationIds);
        if (!new HashSet<>(allApplicationIds).containsAll(applicationIds)) {
            // 获取到未配置权限的小程序列表collectSome
            applicationIds.removeAll(allApplicationIds);
            // 获取到已配置权限的小程序列表newCollection
            newCollectionIds.removeAll(applicationIds);
            appsEntities = appsEntities.stream().filter(o -> newCollectionIds.contains(o.getApplicationId())).collect(Collectors.toList());
            // 根据精制小程序的名称 更新权限名称
            if (CollectionUtils.isNotEmpty(appsEntities)) {
                //更新小程序全量权限表的一级权限字段名称
                sysPermissionMapper.updateAppNameById(appsEntities);
                //更新权限表
                sysPermissionMapper.updatePermissionNameById(appsEntities);
            }
            log.debug("获取到id为:{}的新增小程序", applicationIds);
        }
        updateAppPermissionToDfs(newCollectionIds);
    }

    /**
     * 从小程序全量表刷数据到用户权限表
     *
     * @param applicationIds
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateAppPermissionToDfs(List<String> applicationIds) {
        // 如果精制小程序权限已全部配置，删除当前allApplicationIds权限列表中不存在applicationIds的权限
        if (CollectionUtils.isEmpty(applicationIds)) {
            this.lambdaUpdate().eq(SysPermissionEntity::getIsWeb, 0).remove();
            return;
        }

        List<String> oldPadPermissionIds = this.lambdaQuery()
                .eq(SysPermissionEntity::getIsWeb, 0).eq(SysPermissionEntity::getType, 0)
                .list().stream()
                .map(SysPermissionEntity::getId)
                .collect(Collectors.toList());
        // 比对原有权限数据 判断权限数据是否变更
        boolean noChange = applicationIds.stream().sorted().collect(Collectors.joining()).equals(oldPadPermissionIds.stream().sorted().collect(Collectors.joining()));
        if (!noChange) {
            try {
                // 如果权限数据有变更
                // 获取新增权限列表 someAppIds - oldPadPermissionId = addList
                List<String> addList = applicationIds.stream().filter(o -> !oldPadPermissionIds.contains(o)).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(addList)) {
                    List<SysPermissionEntity> appsPermissionList = sysPermissionMapper.getListByAppPermissionIds(addList);
                    appsPermissionList = licenseFilter(appsPermissionList);
                    // 批量新增小程序权限信息
                    // 先删除旧数据，确保新数据插入不会重复导致报错
//                    sysPermissionMapper.deleteBatchIds(oldPadPermissionIds);
                    sysPermissionMapper.insertPermissionBatch(appsPermissionList);

                    if (CollUtil.isNotEmpty(appsPermissionList)) {
                        // 系统默认角色 - 小程序appId集合 分组。 角色需要 根据 roleAppIdsGroup去过滤出自己的权限
                        Map<String, Set<String>> roleAppIdsGroup = sysRoleAppService.list().stream().collect(Collectors.groupingBy(SysRoleAppEntity::getRoleName, Collectors.mapping(SysRoleAppEntity::getApplicationId, Collectors.toSet())));
                        List<SysRoleEntity> roleEntities = roleService.list();
                        for (SysRoleEntity role : roleEntities) {
                            // 最终绑定的权限id
                            List<String> bindPermissionIds;
                            if (roleAppIdsGroup.containsKey(role.getName())) {
                                // 属于默认角色
                                Set<String> defaultAppIdSet = roleAppIdsGroup.getOrDefault(role.getName(), Collections.emptySet());
                                bindPermissionIds = appsPermissionList.stream().filter(e -> defaultAppIdSet.contains(e.getId()) || defaultAppIdSet.contains(e.getParentId()))
                                        .map(SysPermissionEntity::getId).collect(Collectors.toList());
                            } else {
                                // 其他角色直接添加
                                bindPermissionIds = appsPermissionList.stream().map(SysPermissionEntity::getId).collect(Collectors.toList());
                            }
                            if (CollUtil.isNotEmpty(bindPermissionIds)) {
                                List<SysRoleBindPermissionEntity> bindList = bindPermissionIds.stream().map(permissionId ->
                                        SysRoleBindPermissionEntity.builder()
                                                .roleId(role.getId())
                                                .permissionId(permissionId)
                                                .build()
                                ).collect(Collectors.toList());
                                // 给角色赋予新增小程序权限
                                sysPermissionMapper.insertUserPermissionBatch(bindList);
                            }
                        }
                    }
                }
                // 获取删除权限列表 oldPadPermissionId - someAppIds = deleteList
                List<String> deleteList = oldPadPermissionIds.stream().filter(item -> !applicationIds.contains(item)).collect(Collectors.toList());
                //此处过滤掉二开配置的小程序id
                deleteList = this.lambdaQuery()
                        .select(SysPermissionEntity::getIsSysData)
                        .eq(SysPermissionEntity::getIsSysData, true)
                        .in(SysPermissionEntity::getId, deleteList)
                        .list().stream().map(SysPermissionEntity::getId).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(deleteList)) {
                    // 删除权限及关联表数据
                    deletePermissions(deleteList);
                }
                log.info("小程序权限数据已更新");
            } catch (Exception e) {
                log.error("小程序权限数据更新失败", e);
            }
        } else {
            log.info("小程序权限数据无变更");
        }
        /*if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
                @Override
                public void afterCommit() {
                    // 同步精制
                    appsService.syncRoleBindUserInfo(null);
                }
            });
        }*/
    }

    /**
     * 批量删除权限信息及子权限
     */
    private void deletePermissionByIds(List<String> permissionIds) {
        this.lambdaUpdate().and(
                        wrapper -> wrapper.in(SysPermissionEntity::getId, permissionIds).or().in(SysPermissionEntity::getParentId, permissionIds))
                .remove();
    }

    /**
     * license过滤权限数据
     *
     * @param appsPermissionList
     * @return
     */
    private List<SysPermissionEntity> licenseFilter(List<SysPermissionEntity> appsPermissionList) {
        //license过滤
        List<AppletsFuncConfigEntity> appletsFuncConfigEntities = appletsLicenseConfigService.listBy();
        return appsPermissionList.stream().filter(sysPermissionEntity -> {
            for (AppletsFuncConfigEntity appletsFuncConfigEntity : appletsFuncConfigEntities) {
                if (sysPermissionEntity.getId().equals(appletsFuncConfigEntity.getId())) {
                    return appletsFuncConfigEntity.getEnable();
                }
            }
            return true;
        }).collect(Collectors.toList());
    }


    /**
     * 获取需绑定权限list
     */
    private List<SysRoleBindPermissionEntity> getBindPermission(Integer roleId, String permissionIds, List<SysPermissionEntity> padOrWebPermission, String username) {
//        SysRoleEntity sysRoleEntity = roleService.getById(roleId);
        // 当前角色对应的pad or web 权限
        List<String> collect = padOrWebPermission.stream().map(SysPermissionEntity::getId).collect(Collectors.toList());
        // 获取前端传权限列表
        if (StringUtils.isNotEmpty(permissionIds)) {
            List<String> permissionIdsList = Arrays.stream(permissionIds.split(Constant.SEP)).collect(Collectors.toList());
            // 取并集得到当前角色要更新的权限列表
            permissionIdsList.addAll(collect);
            // 删除绑定关系
            sysPermissionMapper.deletePermissionRoleByRoleId(roleId, null);
            //判断用户是否为系统管理员
            //if (sysRoleEntity.getName().contains(RoleEnum.SYSTEM_ADMIN.getName()) && username.equals(Constant.YELINK_ONCALL)) {
            //    //系统管理员 设置菜单是否启用
            //    this.lambdaUpdate().set(SysPermissionEntity::getIsEnable, Constant.ZERO).update();
            //    this.lambdaUpdate().in(SysPermissionEntity::getId, permissionIdsList)
            //            .set(SysPermissionEntity::getIsEnable, 1)
            //            .update();
            //}
            sysPermissionMapper.deleteUserPermissionBatch();
            // 角色绑定权限
            return roleBindPermission(roleId, permissionIdsList);
        } else if (CollectionUtils.isNotEmpty(collect)) {
            // 删除绑定关系
            sysPermissionMapper.deletePermissionRoleByRoleId(roleId, null);
            //判断用户是否为系统管理员
            //if (sysRoleEntity.getName().contains(RoleEnum.SYSTEM_ADMIN.getName()) && username.equals(Constant.YELINK_ONCALL)) {
            //    //系统管理员 设置菜单是否启用
            //    this.lambdaUpdate().set(SysPermissionEntity::getIsEnable, Constant.ZERO).update();
            //    this.lambdaUpdate().in(SysPermissionEntity::getId, collect)
            //            .set(SysPermissionEntity::getIsEnable, 1)
            //            .update();
            //}
            // 角色绑定权限
            return roleBindPermission(roleId, collect);
        } else {
            throw new ResponseException(RespCodeEnum.ROLE_PERMISSION_NOT_EMPTY);
        }
    }

    /**
     * 角色绑定权限
     */
    private List<SysRoleBindPermissionEntity> roleBindPermission(Integer roleId, List<String> permissionIdsList) {
        List<SysRoleBindPermissionEntity> list = new ArrayList<>();
        if (!permissionIdsList.isEmpty()) {
            for (String permissionId : permissionIdsList) {
                list.add(
                        SysRoleBindPermissionEntity.builder().roleId(roleId).permissionId(permissionId).build()
                );
            }
        }
        return list;
    }


    /**
     * 获取操作按钮列表
     * allIds表示该用户可用菜单，需要用来做过滤
     * yelinkoncall包含所有菜单id
     * admin只包含yelinkoncall账户设置后的菜单
     */
    private List<SysPermissionVO> getOperateButtonList(SysPermissionEntity sysPermissionEntity, List<SysPermissionEntity> listByRoleId, List<String> allIds) {
        // 查询操作按钮（增、删、改、查）
        List<SysPermissionEntity> operateButtonList = this.lambdaQuery().eq(SysPermissionEntity::getParentId, sysPermissionEntity.getId())
                .eq(SysPermissionEntity::getType, PermissionTypeEnum.BUTTON.getCode())
                .orderByAsc(SysPermissionEntity::getSort)
                .list();
        // 组装vo对象
        List<SysPermissionVO> sysPermissionVOS = new ArrayList<>();
        for (SysPermissionEntity permissionEntity : operateButtonList) {
            //过滤可用菜单
            if (!allIds.contains(permissionEntity.getId())) {
                continue;
            }
            SysPermissionVO vo = SysPermissionVO.builder()
                    .functionId(permissionEntity.getId())
                    .function(permissionEntity.getName())
                    .path(permissionEntity.getPath())
                    .extend(permissionEntity.getDescription())
                    .isChecked(false)
                    .isSysData(sysPermissionEntity.getIsSysData())
                    .build();
            // 判断当前角色是否有该权限
            judgeIsExistPermission(permissionEntity, null, vo, listByRoleId);
            sysPermissionVOS.add(vo);
        }
        return sysPermissionVOS;
    }

    @Override
    public List<SysPermissionDTO> getAllPadPermissionListByRoleId(Integer roleId, String username) {
        List<SysPermissionDTO> dto = new ArrayList<>();
        List<SysRoleEntity> list = roleService.selectByUsername(username);
        List<String> names = list.stream().map(SysRoleEntity::getName).collect(Collectors.toList());
        // 判断是否为系统管理员
        boolean isSystemAdmin = names.contains(RoleEnum.SYSTEM_ADMIN.getName()) && username.equals(Constant.YELINK_ONCALL);
        if (isSystemAdmin) {
            // 查询所有Pad权限列表
            List<SysPermissionEntity> listAll = this.lambdaQuery().eq(SysPermissionEntity::getIsWeb, 0).list();
            // 查询该角色对应的权限列表
            selectRolePermissionList(roleId, dto, listAll, true);
        } else {
            // 查询所有Pad权限列表
            List<SysPermissionEntity> listAll = sysPermissionMapper.selectAllEnablePadPermission();
            // 查询该角色对应的权限列表
            selectRolePermissionList(roleId, dto, listAll, false);
        }

        List<String> roleBindApps = new ArrayList<>();
        SysRoleEntity sysRoleEntity = roleService.getById(roleId);
        //通过精制查询所绑定的小程序
        if (StringUtils.isNotBlank(sysRoleEntity.getKeycloakId())) {
            roleBindApps = appsService.getRoleBindApps(sysRoleEntity.getKeycloakId());
        }
        if (CollectionUtils.isNotEmpty(roleBindApps)) {
            List<String> finalRoleBindApps = roleBindApps;
            // 找出在精制上没有绑定当前角色的小程序，二开小程序除外
            /*List<SysPermissionDTO> notIncludePermissionApps = dto.stream()
                    .filter(o -> !finalRoleBindApps.contains(o.getFirstMenuId()) && o.getIsSysData().equals(true))
                    .collect(Collectors.toList());
            List<String> notIncludeIds = notIncludePermissionApps.stream().map(SysPermissionDTO::getFirstMenuId).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(notIncludeIds)) {
                List<String> notIncludeChildrenIds = this.lambdaQuery().in(SysPermissionEntity::getParentId, notIncludeIds).list().stream().map(SysPermissionEntity::getId).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(notIncludeChildrenIds)) {
                    notIncludeIds.addAll(notIncludeChildrenIds);
                }
                // 未绑定的app，角色需要解绑权限
                sysPermissionMapper.deletePermissionRoleByRoleId(roleId, notIncludeIds);
            }*/
            //返回角色在精制上绑定的小程序的权限且是系统数据的权限,和返回二开自定义的权限
            return dto.stream().filter(
                    o -> (finalRoleBindApps.contains(o.getFirstMenuId()) && o.getIsSysData().equals(true)) || o.getIsSysData().equals(false)
            ).collect(Collectors.toList());
        } else {
            return dto;
        }

    }

    /**
     * 判断当前企业小程序按钮权限是否缺失
     * 如果权限表里存在，全量表里不存在，则权限表里的权限会被删除
     */
    @Override
    public void judgeAppButtonPermission() {
        // 解决按钮同步问题
        List<String> appIds = this.lambdaQuery()
                .eq(SysPermissionEntity::getIsWeb, 0).eq(SysPermissionEntity::getType, 0)
                .list().stream()
                .map(SysPermissionEntity::getId)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(appIds)) {
            return;
        }
        //小程序全量表的全部按钮权限
        List<SysPermissionEntity> sysAllPermissionEntities = sysPermissionMapper.getAllButtonPermission(appIds);
        //license过滤
        List<String> allButtonPermissions = licenseFilter(sysAllPermissionEntities).stream().map(SysPermissionEntity::getId).collect(Collectors.toList());
        //权限表里面已经存在的按钮权限
        List<String> buttonPermissions = this.lambdaQuery().in(SysPermissionEntity::getParentId, appIds)
                .eq(SysPermissionEntity::getType, PermissionTypeEnum.BUTTON.getCode())
                .eq(SysPermissionEntity::getIsWeb, 0)
                .list().stream().map(SysPermissionEntity::getId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(allButtonPermissions)) {
            //获取交集
            List<String> intersectionPermissions = allButtonPermissions.stream().filter(buttonPermissions::contains).collect(Collectors.toList());
            //获取减集  全量表数据 - 交集
            allButtonPermissions.removeAll(intersectionPermissions);
            //获取减集  权限表中的数据 - 交集
            buttonPermissions.removeAll(intersectionPermissions);
            //得到目标数据
            List<String> targetPermissions = new ArrayList<>();
            targetPermissions.addAll(allButtonPermissions);
            targetPermissions.addAll(buttonPermissions);
            //删除两个表中差异性的数据
            //通过@Link {com.yelink.dfs.service.user.SysPermissionService.updateAppPermission} 方法重新刷新权限
            ArrayList<String> parentList = new ArrayList<>();
            for (String newButton : targetPermissions) {
                String parentId = sysPermissionMapper.selectPermissionParentId(newButton);
                parentList.add(parentId);
            }
            List<String> collect = parentList.stream().distinct().collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(collect)) {
                List<SysPermissionEntity> permissionEntities = sysPermissionMapper.getListByAppPermissionIds(collect);
                List<String> listByPermissionIds = permissionEntities.stream().map(SysPermissionEntity::getId).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(listByPermissionIds)) {
                    deletePermissionByIds(listByPermissionIds);
                }
            }
        }
    }


    @Override
    public List<SysPermissionEntity> getPadPermissionListByUsername(String username) {
        return sysPermissionMapper.getPadPermissionListByUsername(username);
    }

    /**
     * 查询该角色对应的权限列表(添加三级菜单权限)
     */
    private void selectRolePermissionList(Integer roleId, List<SysPermissionDTO> dto, List<SysPermissionEntity> listAll, boolean isSystemAdmin) {
        List<SysPermissionEntity> listByRoleId = sysPermissionMapper.getPermissionListByRoleId(roleId);
        // 过滤得到一级目录
        List<SysPermissionEntity> firstCatalogueList = listAll.stream().filter(sysPermissionEntity -> sysPermissionEntity.getParentId()
                .equals(ZERO)).collect(Collectors.toList());
        List<String> allIds = listAll.stream().map(SysPermissionEntity::getId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(firstCatalogueList)) {
            return;
        }
        // 一级目录不为空
        for (SysPermissionEntity sysPermissionEntity : firstCatalogueList) {
            // 查询二级菜单
            List<SysPermissionEntity> secondSecondMenuList;
            secondSecondMenuList = this.lambdaQuery().eq(SysPermissionEntity::getParentId, sysPermissionEntity.getId())
                    .eq(SysPermissionEntity::getType, PermissionTypeEnum.MENU.getCode())
                    .eq(!isSystemAdmin, SysPermissionEntity::getIsEnable, 1)
                    .list();
            if (CollectionUtils.isNotEmpty(secondSecondMenuList)) {
                // 获取三级菜单
                Integer children = getChildren(secondSecondMenuList, isSystemAdmin);

                for (SysPermissionEntity sysPermissionEntitySecond : secondSecondMenuList) {

                    List<SysPermissionEntity> thirdMenuList;
                    thirdMenuList = this.lambdaQuery().eq(SysPermissionEntity::getParentId, sysPermissionEntitySecond.getId())
                            .eq(SysPermissionEntity::getType, PermissionTypeEnum.THIRD_MENU.getCode())
                            .eq(!isSystemAdmin, SysPermissionEntity::getIsEnable, 1)
                            .list();

                    // 无三级菜单
                    if (thirdMenuList.isEmpty()) {
                        // 获取操作按钮列表 只有二级
                        List<SysPermissionVO> operateButtonList = getOperateButtonList(sysPermissionEntitySecond, listByRoleId, allIds);
                        // 组装dto给前端展示
                        SysPermissionDTO sysPermissionDTO = SysPermissionDTO.builder()
                                .firstMenuId(sysPermissionEntity.getId())
                                .secondMenuId(sysPermissionEntitySecond.getId())
                                .thirdMenuId(null)
                                .operateList(operateButtonList)
                                .firstMenu(sysPermissionEntity.getName())
                                .secondMenu(sysPermissionEntitySecond.getName())
                                .thirdMenu(null)
                                .children(children)
                                .childrenSecond(0)
                                .isCheckedFirstMenu(false)
                                .isCheckedSecondMenu(false)
                                .isCheckedSecondMenu(false)
                                .isSysData(sysPermissionEntity.getIsSysData())
                                .hasChildren(false)
                                .build();
                        // 判断当前角色是否有该权限
                        judgeIsExistPermission(sysPermissionEntity, sysPermissionDTO, null, listByRoleId);
                        judgeIsExistPermission(sysPermissionEntitySecond, sysPermissionDTO, null, listByRoleId);
                        dto.add(sysPermissionDTO);
                    } else {
                        for (SysPermissionEntity sysPermissionEntityThird : thirdMenuList) {
                            List<SysPermissionVO> operateButtonList = getOperateButtonList(sysPermissionEntityThird, listByRoleId, allIds);
                            // 组装dto给前端展示
                            SysPermissionDTO sysPermissionDTO = SysPermissionDTO.builder()
                                    .firstMenuId(sysPermissionEntity.getId())
                                    .secondMenuId(sysPermissionEntitySecond.getId())
                                    .thirdMenuId(sysPermissionEntityThird.getId())
                                    .operateList(operateButtonList)
                                    .firstMenu(sysPermissionEntity.getName())
                                    .secondMenu(sysPermissionEntitySecond.getName())
                                    .thirdMenu(sysPermissionEntityThird.getName())
                                    .children(children)
                                    .childrenSecond(thirdMenuList.size())
                                    .isCheckedFirstMenu(false)
                                    .isCheckedSecondMenu(false)
                                    .isCheckedThirdMenu(false)
                                    .hasChildren(true)
                                    .isSysData(sysPermissionEntity.getIsSysData())
                                    .build();
                            // 判断当前角色是否有该权限
                            judgeIsExistPermission(sysPermissionEntity, sysPermissionDTO, null, listByRoleId);
                            judgeIsExistPermission(sysPermissionEntitySecond, sysPermissionDTO, null, listByRoleId);
                            judgeIsExistPermission(sysPermissionEntityThird, sysPermissionDTO, null, listByRoleId);
                            dto.add(sysPermissionDTO);
                        }
                    }
                }
            } else {
                // 只有一级
                List<SysPermissionVO> operateButtonList = getOperateButtonList(sysPermissionEntity, listByRoleId, allIds);
                // 组装dto给前端展示
                SysPermissionDTO sysPermissionDTO = SysPermissionDTO.builder()
                        .firstMenuId(sysPermissionEntity.getId())
                        .secondMenuId(null)
                        .thirdMenuId(null)
                        .operateList(operateButtonList)
                        .firstMenu(sysPermissionEntity.getName())
                        .secondMenu(null)
                        .thirdMenu(null)
                        .children(0)
                        .childrenSecond(0)
                        .isCheckedFirstMenu(false)
                        .isCheckedSecondMenu(false)
                        .isCheckedSecondMenu(false)
                        .hasChildren(false)
                        .isSysData(sysPermissionEntity.getIsSysData())
                        .build();
                // 判断当前角色是否有该权限
                judgeIsExistPermission(sysPermissionEntity, sysPermissionDTO, null, listByRoleId);
                dto.add(sysPermissionDTO);
            }
        }
    }

    /**
     * 获取二级下边的三级菜单
     *
     * @param secondSecondMenuList
     * @param isSystemAdmin
     * @return
     */
    private Integer getChildren(List<SysPermissionEntity> secondSecondMenuList, boolean isSystemAdmin) {
        int children = 0;
        for (SysPermissionEntity sysPermissionEntity : secondSecondMenuList) {
            List<SysPermissionEntity> thirdMenuList = this.lambdaQuery().eq(SysPermissionEntity::getParentId, sysPermissionEntity.getId())
                    .eq(SysPermissionEntity::getType, PermissionTypeEnum.THIRD_MENU.getCode())
                    .eq(!isSystemAdmin, SysPermissionEntity::getIsEnable, 1)
                    .list();
            if (!thirdMenuList.isEmpty()) {
                children += thirdMenuList.size();
            } else {
                children++;
            }
        }
        return children;
    }

    @Override
    public SysPermissionEntity addPermission(SysPermissionEntity sysPermissionEntity) {
        //设置为空串避免查询失败
        if (sysPermissionEntity.getServiceName() == null) {
            sysPermissionEntity.setServiceName("");
        }
        // 判断id和路径是否在系统中已存在
        Long idCount = this.lambdaQuery().eq(SysPermissionEntity::getId, sysPermissionEntity.getId()).count();
        Long pathCount = this.lambdaQuery().eq(SysPermissionEntity::getPath, sysPermissionEntity.getPath()).count();
        if (idCount > 0) {
            throw new ResponseException(RespCodeEnum.PERMISSION_IDS_DUPLICATE);
        }
        if (pathCount > 0) {
            throw new ResponseException(RespCodeEnum.CONFIG_CODE_DUPLICATE);
        }

        sysPermissionMapper.insertPermission(sysPermissionEntity);
        sysPermissionMapper.initRolePermission(sysPermissionEntity.getId());
        if (!sysPermissionEntity.getParentId().equals(Constants.ZERO)) {
            sysPermissionMapper.initRolePermission(sysPermissionEntity.getParentId());
        }
        // 推送消息
        messagePushToKafkaService.pushNewMessage(sysPermissionEntity, Constants.KAFKA_AUTHORITY_AUDIT_TOPIC, KafkaMessageTypeEnum.PERMISSION_ADD_MESSAGE);
        return sysPermissionEntity;
    }

    @Override
    public void removeById(String id) {
        SysPermissionEntity sysPermissionEntity = this.getById(id);
        if (Objects.nonNull(sysPermissionEntity)) {
            if (sysPermissionEntity.getIsSysData()) {
                throw new ResponseException(RespCodeEnum.SYS_DATA_NOT_DELETE);
            }
        }

        List<String> permissionIds = new ArrayList<>();
        // 批量删除小程序权限信息
        permissionIds.add(id);
        deletePermissions(permissionIds);
        sysPermissionMapper.deleteAppPermissions(permissionIds);
        // 推送消息
        messagePushToKafkaService.pushNewMessage(sysPermissionEntity, Constants.KAFKA_AUTHORITY_AUDIT_TOPIC, KafkaMessageTypeEnum.PERMISSION_DELETE_MESSAGE);
    }

    /**
     * 删除权限及关联表数据
     */
    private void deletePermissions(List<String> permissionIds) {
        // 获取所有权限
        List<String> subPermissionIds = this.lambdaQuery().in(SysPermissionEntity::getParentId, permissionIds)
                .list().stream().map(SysPermissionEntity::getId)
                .collect(Collectors.toList());
        permissionIds.addAll(subPermissionIds);
        getSubPermissionIds(permissionIds, subPermissionIds);

        // 删除所有权限
        deletePermissionByIds(permissionIds);
        sysPermissionMapper.deleteRolePermissions(permissionIds);
        sysPermissionMapper.deleteUserPermissionBatch();
    }

    /**
     * 获取子权限
     */
    private void getSubPermissionIds(List<String> allPermissionIds, List<String> subPermissionIds) {
        if (CollectionUtils.isEmpty(subPermissionIds)) {
            return;
        }
        List<String> permissionIds = this.lambdaQuery().in(SysPermissionEntity::getParentId, subPermissionIds)
                .list().stream().map(SysPermissionEntity::getId)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(permissionIds)) {
            return;
        }
        allPermissionIds.addAll(permissionIds);
        getSubPermissionIds(allPermissionIds, permissionIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysPermissionEntity update(SysPermissionEntity sysPermission) {
        if (StringUtils.isBlank(sysPermission.getId()) || StringUtils.isBlank(sysPermission.getNewId())) {
            throw new ResponseException("id不能为空");
        }
        if (!Objects.equals(sysPermission.getId(), sysPermission.getNewId())) {
            SysPermissionEntity oldAppPermission = sysPermissionMapper.getAppByAppId(sysPermission.getNewId());
            if (oldAppPermission != null) {
                throw new ResponseException("该id已经存在无法修改");
            }
        }
        SysPermissionEntity oldPermission = getById(sysPermission.getId());
        if (oldPermission != null) {
            if (Boolean.TRUE.equals(oldPermission.getIsSysData())) {
                throw new ResponseException("内置数据无法修改");
            }
            //更新子菜单的parentPath 和 parentId
            this.lambdaUpdate()
                    .set(SysPermissionEntity::getParentPath, sysPermission.getPath())
                    .set(SysPermissionEntity::getParentId, sysPermission.getNewId())
                    .eq(SysPermissionEntity::getParentId, sysPermission.getId())
                    .update();
            // 更新permission表
            this.lambdaUpdate()
                    .set(SysPermissionEntity::getId, sysPermission.getNewId())
                    .set(SysPermissionEntity::getName, sysPermission.getName())
                    .set(SysPermissionEntity::getPath, sysPermission.getPath())
                    .set(SysPermissionEntity::getDescription, sysPermission.getDescription())
                    .eq(SysPermissionEntity::getId, sysPermission.getId()).update();
        }
        // 同步更新sys_app_permission_info表
        sysPermissionMapper.updateAppById(sysPermission);
        // 推送消息
        messagePushToKafkaService.pushNewMessage(sysPermission, Constants.KAFKA_AUTHORITY_AUDIT_TOPIC, KafkaMessageTypeEnum.PERMISSION_UPDATE_MESSAGE);
        sysPermission.setId(sysPermission.getNewId());
        return sysPermission;
    }

    @Override
    public void changeEnable(String name, Boolean isEnable) {
        SysPermissionEntity permission = getOne(
                Wrappers.lambdaQuery(SysPermissionEntity.class).eq(SysPermissionEntity::getName, name)
        );
        if (permission != null) {
            permission.setIsEnable(BooleanUtil.toInt(isEnable));
            updateById(permission);
        } else {
            log.error("未找到[{}]的权限", name);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysPermissionEntity addAppPermission(SysPermissionEntity permissionEntity) {
        // 不能和小程序权限id冲突
        SysPermissionEntity entity = sysPermissionMapper.getAppByAppId(permissionEntity.getId());
        // 不能和系统权限id冲突
        Long count = this.lambdaQuery().eq(SysPermissionEntity::getId, permissionEntity.getId()).count();
        if (Objects.nonNull(entity) || count > 0) {
            throw new ResponseException("权限id: " + permissionEntity.getId() + "已存在");
        }

        sysPermissionMapper.addAppPermission(permissionEntity);
        sysPermissionMapper.insertPermission(permissionEntity);
        sysPermissionMapper.initRolePermission(permissionEntity.getId());
        return sysPermissionMapper.getAppByAppId(permissionEntity.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysPermissionEntity copyAppPermission(String originId) throws InterruptedException {
        SysPermissionEntity originPermission = getAppDetailById(originId);
        if (originPermission == null) {
            throw new ResponseException("权限id: " + originId + "不存在");
        }
        if (!PermissionTypeEnum.CATALOGUE.getCode().equals(originPermission.getType())) {
            throw new ResponseException("权限id: " + originId + "不是目录节点");
        }
        // 分隔获取前缀
        String idPrefix = getPrefix(originPermission.getId());
        // 通用的后缀
        String suffix = getSuffix(idPrefix);
        // 新的权限
        SysPermissionEntity newPermission = BeanUtil.copyProperties(originPermission, SysPermissionEntity.class);

        newPermission.setId(idPrefix + suffix);
        newPermission.setPath(getPrefix(originPermission.getPath()) + suffix);
        newPermission.setName(getPrefix(originPermission.getName()) + suffix);

        List<SysPermissionEntity> saveList = originPermission.getOperateButtonList().stream().map(e -> {
            SysPermissionEntity newE = BeanUtil.copyProperties(e, SysPermissionEntity.class);
            newE.setId(getPrefix(newE.getId()) + suffix);
            newE.setPath(getPrefix(newE.getPath()) + suffix);
            newE.setParentId(newPermission.getId());
            newE.setParentPath(newPermission.getPath());
            return newE;
        }).collect(Collectors.toList());
        saveList.add(newPermission);
        // 保存
        Date now = new Date();
        for (SysPermissionEntity saver : saveList) {
            saver.setIsSysData(false);
            saver.setCreateTime(now);
            saver.setUpdateTime(null);
            addAppPermission(saver);
        }
        return newPermission;
    }

    private String getSuffix(String idPrefix) throws InterruptedException {
        while (true) {
            // 根据时间获取后缀
            String idSuffix = Constant.COPY_SPLIT + DateUtil.format(new Date(), DateUtil.yyyyMMddHHmmss_FORMAT);
            String id = idPrefix + idPrefix;
            // 检查是否已经存在
            if (sysAppPermissionService.lambdaQuery().eq(SysAppPermissionEntity::getId, id).exists()) {
                Thread.sleep(1000);
            } else {
                return idSuffix;
            }
        }
    }

    private String getPrefix(String str) {
        if (StringUtils.isBlank(str)) {
            return "";
        }
        return str.split(Constant.COPY_SPLIT)[0];
    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public void batchAddPermissions(List<SysPermissionEntity> sysPermissionEntities) {
        if (CollectionUtils.isEmpty(sysPermissionEntities)) {
            throw new ResponseException("权限列表不能为空");
        }
        //先删除再插入，确保不会出错
        sysPermissionMapper.deletePermissionBatch(sysPermissionEntities);
        sysPermissionMapper.insertPermissionBatch(sysPermissionEntities);
        for (SysPermissionEntity sysPermissionEntity : sysPermissionEntities) {
            // 初始化角色权限
            sysPermissionMapper.initRolePermission(sysPermissionEntity.getId());
            // 推送消息
            messagePushToKafkaService.pushNewMessage(sysPermissionEntity, Constants.KAFKA_AUTHORITY_AUDIT_TOPIC, KafkaMessageTypeEnum.PERMISSION_ADD_MESSAGE);
        }
        //初始化父级菜单的角色权限
        List<String> idList = sysPermissionEntities.stream().map(SysPermissionEntity::getParentId).collect(Collectors.toList());
        for (SysPermissionEntity sysPermissionEntity : sysPermissionEntities) {
            //跳过已经初始化的菜单
            String parentId = sysPermissionEntity.getParentId();
            if (idList.contains(parentId)) {
                continue;
            }
            sysPermissionMapper.initRolePermission(parentId);
        }
    }

    @Override
    public List<WorkCenterPermissionExportDTO> getWorkCenterPermissions(List<Integer> roleIds) {
        List<WorkCenterPermissionExportDTO> result = new ArrayList<>();
        List<SysRoleEntity> roleEntities = roleService.listByIds(roleIds);
        Map<Integer, String> roleNameMap = roleEntities.stream().collect(Collectors.toMap(SysRoleEntity::getId, SysRoleEntity::getName));
        Map<Integer, Boolean> allWorkCenterMap = roleEntities.stream().collect(Collectors.toMap(SysRoleEntity::getId, SysRoleEntity::getAllWorkCenter));
        // 查询所有的生产基本单元
        List<ProductionBasicUnitDTO> basicUnitList = getAllBasicUnitList();

        for (Integer roleId : roleIds) {
            if (Boolean.TRUE.equals(allWorkCenterMap.get(roleId))) {
                WorkCenterPermissionExportDTO build = WorkCenterPermissionExportDTO.builder().roleName(roleNameMap.get(roleId))
                        .workCenterName("").productionBasicUnitName("").hasPermission(ALL)
                        .build();
                result.add(build);
            } else {
                Set<String> isolationIdSet = roleProductionBasicUnitService.lambdaQuery().eq(SysRoleProductionBasicUnitEntity::getRoleId, roleId).list()
                        .stream().map(o -> o.getWorkCenterId() + Constants.CROSSBAR + o.getProductionBasicUnitId()).collect(Collectors.toSet());
                for (ProductionBasicUnitDTO unitDTO : basicUnitList) {
                    WorkCenterPermissionExportDTO build = WorkCenterPermissionExportDTO.builder().roleName(roleNameMap.get(roleId))
                            .workCenterName(unitDTO.getWorkCenterName()).productionBasicUnitName(unitDTO.getName())
                            .isChecked(isolationIdSet.contains(unitDTO.getIsolationId()))
                            .build();
                    build.setHasPermission(Boolean.TRUE.equals(build.getIsChecked()) ? Y : N);
                    result.add(build);
                }
            }
        }
        return result;
    }

    @Override
    public List<PermissionExportDTO> getPermissions(List<Integer> roleIds) {
        List<PermissionExportDTO> result = new ArrayList<>();

        // 查询所有启用的权限列表
        List<SysPermissionEntity> listAll = this.lambdaQuery().eq(SysPermissionEntity::getIsWeb, 1).eq(SysPermissionEntity::getIsEnable, 1).list();
        Map<Integer, String> roleNameMap = roleService.listByIds(roleIds).stream().collect(Collectors.toMap(SysRoleEntity::getId, SysRoleEntity::getName));

        // 查询该角色对应updateAppPermission的权限列表
        for (Integer roleId : roleIds) {
            List<SysPermissionDTO> dtos = new ArrayList<>();
            selectRolePermissionList(roleId, dtos, listAll, false);
            for (SysPermissionDTO dto : dtos) {
                List<SysPermissionVO> operateList = dto.getOperateList();
                if (CollectionUtils.isEmpty(operateList)) {
                    PermissionExportDTO build = PermissionExportDTO.builder().roleName(roleNameMap.get(roleId))
                            .firstMenu(dto.getFirstMenu()).secondMenu(dto.getSecondMenu()).thirdMenu(dto.getThirdMenu())
                            .firstMenuId(dto.getFirstMenuId()).secondMenuId(dto.getSecondMenuId()).thirdMenuId(dto.getThirdMenuId())
                            .build();
                    Boolean isChecked = dto.getIsCheckedThirdMenu();
                    if (isChecked == null) {
                        isChecked = dto.getIsCheckedSecondMenu();
                        if (isChecked == null) {
                            isChecked = dto.getIsCheckedFirstMenu();
                        }
                    }
                    build.setIsChecked(isChecked);
                    build.setHasPermission(Boolean.TRUE.equals(build.getIsChecked()) ? Y : N);
                    result.add(build);
                } else {
                    for (SysPermissionVO operate : operateList) {
                        PermissionExportDTO build = PermissionExportDTO.builder().roleName(roleNameMap.get(roleId))
                                .firstMenu(dto.getFirstMenu()).secondMenu(dto.getSecondMenu()).thirdMenu(dto.getThirdMenu())
                                .firstMenuId(dto.getFirstMenuId()).secondMenuId(dto.getSecondMenuId()).thirdMenuId(dto.getThirdMenuId())
                                .function(operate.getFunction()).isChecked(operate.getIsChecked()).functionId(operate.getFunctionId())
                                .build();
                        build.setHasPermission(Boolean.TRUE.equals(build.getIsChecked()) ? Y : N);
                        result.add(build);
                    }
                }
            }
        }

        return result;
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Override
    public void importExcel(String fileName, InputStream inputStream, String username, String token) {
        String importProgressKey = RedisKeyPrefix.ROLE_PERMISSION_IMPORT_PROGRESS;
        String lockKey = RedisKeyPrefix.ROLE_PERMISSION_IMPORT_LOCK;
        //初始化锁 + 进度
        importProgressService.initLockProgress(lockKey, importProgressKey);
        File templateFile = null;
        try {
            // 将上传的文件保存到临时文件,方便后面多次读取
            templateFile = new File(PathUtils.getAbsolutePath(this.getClass()) + "/temp/" + UUID.randomUUID() + ExcelUtil.XLSX);
            if (!templateFile.getParentFile().exists()) {
                templateFile.getParentFile().mkdirs();
            }
            FileOutputStream fileOutputStream = new FileOutputStream(templateFile);
            IOUtils.copy(inputStream, fileOutputStream);
            fileOutputStream.close();
            inputStream.close();

            // 列表sheet的顺序不能更改,导入是按顺序的,从第3行开始读的数据
            int sheetNo = 1, readRowNum = 2;
            // 角色操作权限，读取excel第2个sheet
            List<PermissionImportDTO> permissions = EasyExcelUtil.read(new FileInputStream(templateFile), PermissionImportDTO.class, sheetNo++, readRowNum);
            // 工作中心权限，读取excel第3个sheet
            List<WorkCenterPermissionImportDTO> workCenterPermissions = EasyExcelUtil.read(new FileInputStream(templateFile), WorkCenterPermissionImportDTO.class, sheetNo++, readRowNum);
            importProgressService.updateProgress(importProgressKey, "校验权限数据中...", 0.1, false, null);

            List<SysRoleEntity> list = roleService.list();
            // 角色操作权限
            List<PermissionImportDTO> canImportRecords = verifyFormatPermission(permissions, list);
            // 有角色操作权限列表
            List<PermissionImportDTO> hasPermissions = canImportRecords.stream().filter(o -> Boolean.TRUE.equals(o.getIsChecked())).collect(Collectors.toList());
            // 工作中心权限
            List<WorkCenterPermissionImportDTO> canImportWorkCenterPermissions = verifyFormatWorkCenterPermissions(workCenterPermissions, list);
            // 有工作中心权限列表
            List<WorkCenterPermissionImportDTO> hasWorkCenterPermissions = canImportWorkCenterPermissions.stream()
                    .filter(o -> Boolean.TRUE.equals(o.getIsChecked())).collect(Collectors.toList());
            // 保存权限
            savePermissions(hasPermissions, hasWorkCenterPermissions, token);

            // 处理日志
            ImportTypeEnum importType = ImportTypeEnum.ROLE_PERMISSION_IMPORT;
            //验证结果上传文件服务器
            List<EasyExcelDataDTO> excelDatas = new ArrayList<>();
            excelDatas.add(EasyExcelDataDTO.builder().excelDataList(permissions).headerClass(PermissionImportDTO.class).sheetName("角色操作权限").build());
            excelDatas.add(EasyExcelDataDTO.builder().excelDataList(workCenterPermissions).headerClass(WorkCenterPermissionImportDTO.class).sheetName("工作中心权限").build());
            String importUrl = importProgressService.verifyResultToExcelUploadTo(excelDatas, username);

            // 保存导入记录
            int totalCount = permissions.size() + workCenterPermissions.size();
            int successCount = canImportRecords.size() + canImportWorkCenterPermissions.size();
            int failCount = totalCount - successCount;
            importDataRecordMapper.insert(ImportDataRecordEntity.builder()
                    .importFileName(fileName)
                    .importType(importType.getType())
                    .importTypeName(importType.getTypeName())
                    .createBy(username)
                    .createTime(new Date())
                    .failNumber(failCount)
                    .successNumber(successCount)
                    .importTime(new Date())
                    .logUrl(importUrl)
                    .operator(username).build());

            importProgressService.updateProgress(importProgressKey, "成功" + successCount + "条，" + "失败" + failCount + "条。", 1.0, true, importUrl);
        } catch (Exception e) {
            importProgressService.importProgressException(importProgressKey, e);
            log.warn("excel导入数据错误", e);
            // 手动触发事务回滚
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        } finally {
            // 释放锁
            IOUtils.closeQuietly(inputStream);
            FileUtils.deleteQuietly(templateFile);
            importProgressService.releaseLock(lockKey);
        }
    }

    private List<PermissionImportDTO> verifyFormatPermission(List<PermissionImportDTO> imports, List<SysRoleEntity> list) {
        List<PermissionImportDTO> canImports = new ArrayList<>();
        Set<String> roleNameSet = list.stream().map(SysRoleEntity::getName).collect(Collectors.toSet());
        List<PermissionExportDTO> permissions = getPermissions(Stream.of(list.get(0).getId()).collect(Collectors.toList()));
        // key:一级菜单，value:一级权限ID
        Map<String, String> firstMenuMap = permissions.stream().filter(o -> StringUtils.isNotBlank(o.getFirstMenu()))
                .collect(Collectors.groupingBy(PermissionExportDTO::getFirstMenu,
                        Collectors.collectingAndThen(Collectors.toList(), o -> o.get(0).getFirstMenuId())));
        // key:一级菜单,二级菜单，value:二级权限ID
        Map<String, String> secondMenuMap = permissions.stream().filter(o -> StringUtils.isNotBlank(o.getSecondMenu()))
                .collect(Collectors.groupingBy(o -> o.getFirstMenu() + Constants.SEP + o.getSecondMenu(),
                        Collectors.collectingAndThen(Collectors.toList(), o -> o.get(0).getSecondMenuId())));
        // key:一级菜单,二级菜单,三级菜单，value:三级权限ID
        Map<String, String> thirdMenuMap = permissions.stream().filter(o -> StringUtils.isNotBlank(o.getThirdMenu()))
                .collect(Collectors.groupingBy(o -> o.getFirstMenu() + Constants.SEP + o.getSecondMenu() + Constants.SEP + o.getThirdMenu(),
                        Collectors.collectingAndThen(Collectors.toList(), o -> o.get(0).getThirdMenuId())));
        // key:一级菜单,二级菜单,三级菜单,操作，value:操作权限ID
        Map<String, String> functionMap = permissions.stream().filter(o -> StringUtils.isNotBlank(o.getFunction()))
                .collect(Collectors.groupingBy(o -> o.getFirstMenu() + Constants.SEP + o.getSecondMenu() + Constants.SEP + o.getThirdMenu()
                        + Constants.SEP + o.getFunction(), Collectors.collectingAndThen(Collectors.toList(), o -> o.get(0).getFunctionId())));
        boolean canImport;
        StringBuilder importResult;
        for (PermissionImportDTO importDTO : imports) {
            importResult = new StringBuilder();
            canImport = true;
            // 校验角色
            if (StringUtils.isBlank(importDTO.getRoleName())) {
                importResult.append("角色不能为空;");
                canImport = false;
            } else {
                if (roleNameSet.contains(importDTO.getRoleName())) {
                    importResult.append("该角色已存在;");
                    canImport = false;
                }
            }

            // 一级菜单
            String firstMenu = importDTO.getFirstMenu();
            String secondMenu = importDTO.getSecondMenu();
            String thirdMenu = importDTO.getThirdMenu();
            if (StringUtils.isBlank(firstMenu)) {
                importResult.append("一级菜单不能为空;");
                canImport = false;
            } else {
                // 判断一级菜单
                if (!firstMenuMap.containsKey(firstMenu)) {
                    importResult.append("一级菜单不存在;");
                    canImport = false;
                } else {
                    importDTO.setFirstMenuId(firstMenuMap.get(firstMenu));
                    // 判断二级菜单
                    if (StringUtils.isNotBlank(secondMenu)) {
                        String secondMenuKey = firstMenu + Constants.SEP + secondMenu;
                        if (!secondMenuMap.containsKey(secondMenuKey)) {
                            importResult.append("二级菜单不存在;");
                            canImport = false;
                        } else {
                            importDTO.setSecondMenuId(secondMenuMap.get(secondMenuKey));
                            // 判断三级菜单
                            if (StringUtils.isNotBlank(thirdMenu)) {
                                String thirdMenuKey = firstMenu + Constants.SEP + secondMenu + Constants.SEP + thirdMenu;
                                if (!thirdMenuMap.containsKey(thirdMenuKey)) {
                                    importResult.append("三级菜单不存在;");
                                    canImport = false;
                                } else {
                                    importDTO.setThirdMenuId(thirdMenuMap.get(thirdMenuKey));
                                }
                            }
                        }
                    }
                }
            }

            // 操作
            String function = importDTO.getFunction();
            if (StringUtils.isNotBlank(function)) {
                String functionKey = firstMenu + Constants.SEP + secondMenu + Constants.SEP + thirdMenu + Constants.SEP + function;
                if (!functionMap.containsKey(functionKey)) {
                    importResult.append("操作不存在;");
                    canImport = false;
                } else {
                    importDTO.setFunctionId(functionMap.get(functionKey));
                }
            }

            // 有无权限
            String hasPermission = importDTO.getHasPermission();
            if (StringUtils.isBlank(hasPermission)) {
                importResult.append("有无权限不能为空;");
                canImport = false;
            } else if (N.equals(hasPermission)) {
                importDTO.setIsChecked(Boolean.FALSE);
            } else if (Y.equals(hasPermission)) {
                importDTO.setIsChecked(Boolean.TRUE);
            } else {
                importResult.append("有无权限不合法;");
                canImport = false;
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

    private List<WorkCenterPermissionImportDTO> verifyFormatWorkCenterPermissions(List<WorkCenterPermissionImportDTO> imports, List<SysRoleEntity> list) {
        List<WorkCenterPermissionImportDTO> canImports = new ArrayList<>();
        Set<String> roleNameSet = list.stream().map(SysRoleEntity::getName).collect(Collectors.toSet());
        // 查询所有的生产基本单元
        List<ProductionBasicUnitDTO> basicUnitList = getAllBasicUnitList();
        // key:工作中心，value:工作中心实体
        Map<String, WorkCenterEntity> workCenterMap = basicUnitList.stream().filter(o -> StringUtils.isNotBlank(o.getWorkCenterName()))
                .collect(Collectors.groupingBy(ProductionBasicUnitDTO::getWorkCenterName,
                        Collectors.collectingAndThen(Collectors.toList(), o -> o.get(0).getWorkCenterEntity())));
        // key:工作中心,生产基本单元，value:生产基本单元ID
        Map<String, Integer> basicUnitMap = basicUnitList.stream().filter(o -> StringUtils.isNotBlank(o.getName()))
                .collect(Collectors.groupingBy(o -> o.getWorkCenterName() + Constants.SEP + o.getName(),
                        Collectors.collectingAndThen(Collectors.toList(), o -> o.get(0).getId())));
        boolean canImport;
        StringBuilder importResult;
        for (WorkCenterPermissionImportDTO importDTO : imports) {
            importResult = new StringBuilder();
            canImport = true;
            // 校验角色
            if (StringUtils.isBlank(importDTO.getRoleName())) {
                importResult.append("角色不能为空;");
                canImport = false;
            } else {
                if (roleNameSet.contains(importDTO.getRoleName())) {
                    importResult.append("该角色已存在;");
                    canImport = false;
                }
            }
            String hasPermission = importDTO.getHasPermission();
            if (ALL.equals(hasPermission)) {
                importDTO.setAllWorkCenter(Boolean.TRUE);
                importDTO.setIsChecked(Boolean.TRUE);
            } else {
                importDTO.setAllWorkCenter(Boolean.FALSE);
                // 有无权限
                if (StringUtils.isBlank(hasPermission)) {
                    importResult.append("有无权限不能为空;");
                    canImport = false;
                } else if (N.equals(hasPermission)) {
                    importDTO.setIsChecked(Boolean.FALSE);
                } else if (Y.equals(hasPermission)) {
                    importDTO.setIsChecked(Boolean.TRUE);
                } else {
                    importResult.append("有无权限不合法;");
                    canImport = false;
                }
                // 工作中心
                String workCenterName = importDTO.getWorkCenterName();
                String basicUnitName = importDTO.getProductionBasicUnitName();
                if (StringUtils.isBlank(workCenterName)) {
                    importResult.append("工作中心不能为空;");
                    canImport = false;
                } else {
                    // 判断工作中心
                    if (!workCenterMap.containsKey(workCenterName)) {
                        importResult.append("工作中心不存在;");
                        canImport = false;
                    } else {
                        WorkCenterEntity centerEntity = workCenterMap.get(workCenterName);
                        // 判断生产基本单元
                        if (StringUtils.isBlank(basicUnitName)) {
                            importResult.append("生产基本单元不能为空;");
                            canImport = false;
                        } else {
                            String basicUnitKey = workCenterName + Constants.SEP + basicUnitName;
                            if (!basicUnitMap.containsKey(basicUnitKey)) {
                                importResult.append("生产基本单元不存在;");
                                canImport = false;
                            } else {
                                Integer productionBasicUnitId = basicUnitMap.get(basicUnitKey);
                                SysRoleProductionBasicUnitEntity build = SysRoleProductionBasicUnitEntity.builder().workCenterId(centerEntity.getId())
                                        .productionBasicUnitId(productionBasicUnitId).productionBasicUnitType(centerEntity.getType())
                                        .build();
                                importDTO.setBasicUnitEntity(build);
                                importDTO.setIsolationId(centerEntity.getId() + Constants.CROSSBAR + productionBasicUnitId);
                            }
                        }
                    }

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

    /**
     * 查询所有的生产基本单元
     *
     * @return
     */
    private List<ProductionBasicUnitDTO> getAllBasicUnitList() {
        List<ProductionBasicUnitDTO> allUnitList = new ArrayList<>();
        List<WorkCenterEntity> workCenterEntities = workCenterService.list(new WorkCenterSelectDTO()).getRecords();
        for (WorkCenterEntity centerEntity : workCenterEntities) {
            List<ProductionBasicUnitDTO> unitList = centerEntity.getProductionBasicUnitDTOList();
            if (CollectionUtils.isEmpty(unitList)) {
                continue;
            }
            unitList.forEach(o -> {
                o.setIsolationId(centerEntity.getId() + Constants.CROSSBAR + o.getId());
                o.setWorkCenterName(centerEntity.getName());
                o.setWorkCenterEntity(centerEntity);
            });
            allUnitList.addAll(unitList);
        }
        return allUnitList;
    }

    private void savePermissions(List<PermissionImportDTO> permissions, List<WorkCenterPermissionImportDTO> workCenterPermissions, String token) {
        Set<String> roleNameSet = permissions.stream().map(PermissionImportDTO::getRoleName).collect(Collectors.toSet());
        roleNameSet.addAll(workCenterPermissions.stream().map(WorkCenterPermissionImportDTO::getRoleName).collect(Collectors.toSet()));
        // 全选工作中心的角色列表
        Set<String> allWorkCenterRoleNameSet = workCenterPermissions.stream().filter(o -> Boolean.TRUE.equals(o.getAllWorkCenter()))
                .map(WorkCenterPermissionImportDTO::getRoleName).collect(Collectors.toSet());
        List<SysRoleEntity> list = new ArrayList<>();
        for (String roleName : roleNameSet) {
            SysRoleEntity build = SysRoleEntity.builder().name(roleName).status(EnabledEnum.ENABLE.getCode())
                    .allWorkCenter(allWorkCenterRoleNameSet.contains(roleName)).build();
            list.add(roleService.insert(build, token));
        }
        List<SysRoleBindPermissionEntity> rolePermissionList = new ArrayList<>();
        List<SysRoleProductionBasicUnitEntity> roleWorkCenterPermissionList = new ArrayList<>();
        // key:角色，value:角色操作权限
        Map<String, List<PermissionImportDTO>> rolePermissionMap = permissions.stream().collect(Collectors.groupingBy(PermissionImportDTO::getRoleName));
        // 所有非全选工作中心权限列表
        List<WorkCenterPermissionImportDTO> noAllWorkCenterPermissions = workCenterPermissions.stream()
                .filter(o -> Boolean.FALSE.equals(o.getAllWorkCenter())).collect(Collectors.toList());
        // key:角色，value:工作中心权限
        Map<String, List<WorkCenterPermissionImportDTO>> workCenterPermissionMap = noAllWorkCenterPermissions.stream()
                .collect(Collectors.groupingBy(WorkCenterPermissionImportDTO::getRoleName));
        // key:隔离ID，value:生产基本单元对象
        Map<String, SysRoleProductionBasicUnitEntity> basicUnitMap = noAllWorkCenterPermissions.stream()
                .collect(Collectors.toMap(WorkCenterPermissionImportDTO::getIsolationId, WorkCenterPermissionImportDTO::getBasicUnitEntity));
        for (SysRoleEntity roleEntity : list) {
            String roleName = roleEntity.getName();
            Integer roleId = roleEntity.getId();
            // 角色操作权限
            List<PermissionImportDTO> rolePermissions = rolePermissionMap.getOrDefault(roleName, Collections.emptyList());
            Set<String> permissionIds = new HashSet<>();
            for (PermissionImportDTO dto : rolePermissions) {
                if (StringUtils.isNotBlank(dto.getFirstMenu())) {
                    permissionIds.add(dto.getFirstMenuId());
                }
                if (StringUtils.isNotBlank(dto.getSecondMenu())) {
                    permissionIds.add(dto.getSecondMenuId());
                }
                if (StringUtils.isNotBlank(dto.getThirdMenu())) {
                    permissionIds.add(dto.getThirdMenuId());
                }
                if (StringUtils.isNotBlank(dto.getFunction())) {
                    permissionIds.add(dto.getFunctionId());
                }
            }
            for (String permissionId : permissionIds) {
                rolePermissionList.add(
                        SysRoleBindPermissionEntity.builder().roleId(roleId).permissionId(permissionId).build()
                );
            }
            // 工作中心权限
            if (allWorkCenterRoleNameSet.contains(roleName)) {
                continue;
            }
            Set<String> roleIsolationIds = workCenterPermissionMap.getOrDefault(roleName, Collections.emptyList())
                    .stream().map(WorkCenterPermissionImportDTO::getIsolationId).collect(Collectors.toSet());
            for (String isolationId : roleIsolationIds) {
                SysRoleProductionBasicUnitEntity basicUnitEntity = basicUnitMap.get(isolationId);
                basicUnitEntity.setRoleId(roleId);
                roleWorkCenterPermissionList.add(basicUnitEntity);
            }
        }
        if (CollectionUtils.isNotEmpty(rolePermissionList)) {
            sysPermissionMapper.insertUserPermissionBatch(rolePermissionList);
        }
        if (CollectionUtils.isNotEmpty(roleWorkCenterPermissionList)) {
            roleProductionBasicUnitService.saveBatch(roleWorkCenterPermissionList);
        }
    }

}
