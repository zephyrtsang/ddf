package com.yelink.dfs.service.impl.terminal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.user.PermissionTypeEnum;
import com.yelink.dfs.entity.terminal.SysPadBindPermissionEntity;
import com.yelink.dfs.entity.terminal.SysPadBindRoleEntity;
import com.yelink.dfs.entity.terminal.SysPadEntity;
import com.yelink.dfs.entity.terminal.vo.PadPermissionVO;
import com.yelink.dfs.entity.user.SysPermissionEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.entity.user.SysUserRoleEntity;
import com.yelink.dfs.entity.user.dto.SysPermissionDTO;
import com.yelink.dfs.entity.user.vo.SysPermissionVO;
import com.yelink.dfs.manager.YelinkAppsInterface;
import com.yelink.dfs.mapper.terminal.SysPadBindPermissionMapper;
import com.yelink.dfs.mapper.terminal.SysPadMapper;
import com.yelink.dfs.mapper.user.SysPermissionMapper;
import com.yelink.dfs.mapper.user.SysRoleMapper;
import com.yelink.dfscommon.constant.dfs.EnabledEnum;
import com.yelink.dfs.open.v1.aksk.dto.OpenApiDTO;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfs.service.terminal.SysPadService;
import com.yelink.dfs.service.user.SysPermissionService;
import com.yelink.dfs.service.user.SysUserRoleService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.OpenApiEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.FreeLoginDTO;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.WrapperUtil;
import com.yelink.inner.common.AppsService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * @description: 终端权限管理
 * @author: Chensn
 * @time: 2021/12/21
 */
@Service
@AllArgsConstructor
@Slf4j
public class SysPadServiceImpl extends ServiceImpl<SysPadMapper, SysPadEntity> implements SysPadService {

    private SysPadMapper sysPadMapper;
    private SysPadBindPermissionMapper sysPadBindPermissionMapper;
    private SysPermissionMapper sysPermissionMapper;
    private SysPermissionService permissionService;
    private SysUserRoleService userRoleService;
    private SysRoleMapper sysRoleMapper;
    private YelinkAppsInterface yelinkAppsInterface;
    private AppsService appsService;
    private SysUserService userService;
    private static final String ZERO = "0";
    private MessagePushToKafkaService kafkaService;
    private final OpenApiConfigService openApiConfigService;

    @Override

    public Page<PadPermissionVO> list(Integer current, Integer size, String name, String mac, String username) {
        ArrayList<PadPermissionVO> padPermissionList = new ArrayList<>();
        LambdaQueryWrapper<SysPadEntity> qw = new LambdaQueryWrapper<>();
        WrapperUtil.like(qw, SysPadEntity::getName, name);
        WrapperUtil.like(qw, SysPadEntity::getMac, mac);
        List<SysPadEntity> padEntityList = sysPadMapper.selectList(qw);
        for (SysPadEntity sysPadEntity : padEntityList) {
            // 通过Pad id查Pad对应权限（不做权限交叉，pad拥有独立权限）
            List<SysPermissionEntity> padPermission = sysPadMapper.getPadPermission(sysPadEntity.getId());
            List<String> permissionList = padPermission.stream().map(SysPermissionEntity::getName).collect(Collectors.toList());
            List<String> permissionId = padPermission.stream().map(SysPermissionEntity::getId).collect(Collectors.toList());
            PadPermissionVO build = PadPermissionVO.builder()
                    .id(sysPadEntity.getId())
                    .mac(sysPadEntity.getMac())
                    .name(sysPadEntity.getName())
                    .freeLogin(sysPadEntity.getFreeLogin())
                    .permissionList(permissionList)
                    .permissionId(permissionId)
                    .build();
            padPermissionList.add(build);
        }
        Page<PadPermissionVO> page = new Page<>();
        page.setRecords(padPermissionList).setSize(size).setCurrent(current).setTotal(padPermissionList.size());
        return page;
    }


    @Override
    public List<SysPermissionDTO> getPermissionListByPadId(String padId) {
        List<SysPermissionDTO> dto = new ArrayList<>();
        List<SysPermissionEntity> listAll = permissionService.lambdaQuery().eq(SysPermissionEntity::getIsWeb, 0).list();
        // 查询该Pad对应的权限列表
        List<SysPermissionEntity> listByPadId = sysPermissionMapper.getPermissionListByPadId(padId);
        // 获取权限列表
        selectPermissionList(listByPadId, dto, listAll);
        return dto;
    }

    @Override
    public List<SysPermissionDTO> getAllPermissionList() {
        List<SysPermissionDTO> dto = new ArrayList<>();
        List<SysPermissionEntity> listAll = permissionService.lambdaQuery().eq(SysPermissionEntity::getIsWeb, 0).list();
        selectPermissionList(null, dto, listAll);
        return dto;
    }

    @Override
    public SysPadEntity addTerminal(SysPadEntity sysPadEntity) {
        LambdaQueryWrapper<SysPadEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysPadEntity::getMac, sysPadEntity.getMac());
        List<SysPadEntity> list = this.list(queryWrapper);
        if (list != null && list.size() != 0) {
            throw new ResponseException(RespCodeEnum.PAD_MAC_REPEAT);
        } else {
            //新增pad基础信息
            sysPadMapper.insert(sysPadEntity);
            //推送消息
            kafkaService.pushNewMessage(sysPadEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.TERMINAL_EQUIPMENT_ADD_MESSAGE);
        }
        return sysPadEntity;
    }

    @Override
    public SysPadEntity updateDetailById(SysPadEntity entity, String username) {
        // 修改Pad基础信息
        sysPadMapper.updatePad(entity);
        //推送消息
        kafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.TERMINAL_EQUIPMENT_UPDATE_MESSAGE);
        return entity;
    }

    @Override
    public List<SysPermissionEntity> getAppPermissionById(String id) {
        return permissionService.lambdaQuery()
                .and(wrapper -> wrapper.eq(SysPermissionEntity::getId, id).or().eq(SysPermissionEntity::getParentId, id))
                .list();
    }

    @Override
    public SysPadEntity getByMac(String mac) {
        QueryWrapper<SysPadEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysPadEntity::getMac, mac);
        SysPadEntity sysPadEntity = this.getOne(queryWrapper);
        if (sysPadEntity != null) {
            return sysPadEntity;
        }
        return null;
    }

    @Override
    public List<SysPermissionEntity> getPermissionByUser(String username) {
        ArrayList<SysPermissionEntity> permissionList = new ArrayList<>();
        SysPadEntity sysPadEntity = sysPadMapper.selectByPadMac(username);
        SysUserEntity userEntity = userService.selectByUsername(username);
        // 如果有此用户/pad 则获取此用户/pad对应的小程序权限
        if (sysPadEntity != null) {
            List<SysPadBindRoleEntity> bindList = sysRoleMapper.selectRoleBindPad(sysPadEntity.getId());
            // 遍历pad绑定的所有角色 获取角色对应的小程序权限列表
            for (SysPadBindRoleEntity sysPadBindRoleEntity : bindList) {
                permissionList.addAll(sysPermissionMapper.getAppPermissionListByRoleId(sysPadBindRoleEntity.getRoleId()));
            }
            return getSysPermissionEntities(permissionList);
        } else if (userEntity != null) {
            List<SysUserRoleEntity> bindList = userRoleService.lambdaQuery()
                    .eq(SysUserRoleEntity::getEnabled, EnabledEnum.ENABLE.getCode())
                    .eq(SysUserRoleEntity::getUserId, userEntity.getId()).list();
            // 遍历用户绑定的所有角色 获取角色对应的小程序权限列表
            for (SysUserRoleEntity sysUserRoleEntity : bindList) {
                permissionList.addAll(sysPermissionMapper.getAppPermissionListByRoleId(sysUserRoleEntity.getRoleId()));
            }
            return getSysPermissionEntities(permissionList);
        }
        throw new ResponseException(RespCodeEnum.USER_NOT_EXIST);
    }

    /**
     * 获取按钮权限列表
     *
     * @param permissionList
     * @return
     */
    private List<SysPermissionEntity> getSysPermissionEntities(ArrayList<SysPermissionEntity> permissionList) {
        if (!CollectionUtils.isEmpty(permissionList)) {
            // 过滤掉重复值、空值 和web端权限
            List<SysPermissionEntity> collect = permissionList.stream().distinct()
                    .filter(Objects::nonNull).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(collect)) {
                return collect;
            }
        }
        // 如果角色权限管理->移动端权限维护 数据为空 则放开所有小程序权限
        return sysPermissionMapper.selectAllAppPermission();
    }

    @Override
    public boolean padIdIsExist(Integer id) {
        SysPadEntity sysPadEntity = sysPadMapper.selectById(id);
        return sysPadEntity == null;
    }

    @Override
    public SysPadEntity selectById(Integer id) {
        SysPadEntity entity = sysPadMapper.selectById(id);
        List<SysPermissionEntity> padPermission = sysPadMapper.getPadPermission(id);
        List<String> list = padPermission.stream().map(SysPermissionEntity::getId).collect(Collectors.toList());
        entity.setPermissionList(list);
        return entity;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertEntity(List<SysPadEntity> entityList, String username) {
        // 只有管理员角色才能操作
        //sysRoleService.judgeIsPermission(username);
        if (entityList.size() != 0) {
            for (SysPadEntity entity : entityList) {
                // pad Mac不能重复
                LambdaQueryWrapper<SysPadEntity> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(SysPadEntity::getMac, entity.getMac());
                List<SysPadEntity> list = this.list(queryWrapper);
                if (list != null && list.size() != 0) {
                    throw new ResponseException(RespCodeEnum.PAD_MAC_REPEAT);
                } else {
                    //绑定pad权限信息
                    bindPadPermission(entity);
                }
            }
        } else {
            throw new ResponseException(RespCodeEnum.PAD_ADD_FAILED);
        }
    }

    @Override
    public void updateById(SysPadEntity entity, String username) {
        // 只有管理员角色才能操作
        //sysRoleService.judgeIsPermission(username);
        // 绑定Pad权限信息
        bindPadPermission(entity);
    }

    @Override
    public SysPadEntity deleteByPadId(Integer padId, String username) {
        // 只有管理员角色才能操作
        //sysRoleService.judgeIsPermission(username);
        SysPadEntity sysPadEntity = sysPadMapper.selectById(padId);
        // 远程调用ECM 删除Pad时关闭免密登录
        try {
            FreeLoginDTO build = FreeLoginDTO.builder().username(sysPadEntity.getMac()).zhName(sysPadEntity.getName()).freeLogin(0).build();
            OpenApiDTO openApiDTO = OpenApiDTO.builder()
                    .sendReqObject(build)
                    .modelCode(OpenApiEnum.JZ_REGISTERED_PAD.getModelCode())
                    .interfaceCode(OpenApiEnum.JZ_REGISTERED_PAD.getInterfaceCode())
                    .build();
            openApiConfigService.callOpenUrl(openApiDTO);
//            yelinkAppsInterface.registeredPad(appsService.getToken(), build);
        } catch (Exception e) {
            log.error("", e);
        }
        // 删除Pad
        sysPadMapper.deleteByPadId(padId);
        // 删除Pad_Permission绑定关系
        sysPadBindPermissionMapper.deletePermissionByPadId(padId);
        //推送消息
        kafkaService.pushNewMessage(sysPadEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.TERMINAL_EQUIPMENT_DELETE_MESSAGE);
        return sysPadEntity;
    }


    /**
     * 绑定Pad权限信息
     */
    private void bindPadPermission(SysPadEntity entity) {
        List<String> permissionIdsList = entity.getPermissionList();
        Integer padId = entity.getId();
        // 先删除绑定信息
        sysPadBindPermissionMapper.deletePermissionByPadId(padId);
        // 获取Pad绑定权限list
        List<SysPadBindPermissionEntity> sysPadBindPermissionList = getBindPermissionList(padId, permissionIdsList);
        // 重新绑定Pad权限信息
        if (sysPadBindPermissionList != null) {
            sysPadBindPermissionMapper.bandPadPermission(sysPadBindPermissionList);
        }
    }

    /**
     * 获取Pad绑定权限list
     */
    private List<SysPadBindPermissionEntity> getBindPermissionList(Integer padId, List<String> permissionIdsList) {
        List<SysPadBindPermissionEntity> list = new ArrayList<>();
        if (permissionIdsList.size() != 0) {
            for (String permissionId : permissionIdsList) {
                list.add(
                        SysPadBindPermissionEntity.builder().padId(padId).permissionId(permissionId).build()
                );
            }
            return list;
        }
        return null;
    }

    /**
     * 查询该角色对应的权限列表
     */
    private void selectPermissionList(List<SysPermissionEntity> listById, List<SysPermissionDTO> dto, List<SysPermissionEntity> listAll) {
        // 过滤得到一级目录
        List<SysPermissionEntity> firstCatalogueList = listAll.stream().filter(sysPermissionEntity -> sysPermissionEntity.getParentId()
                .equals(ZERO)).collect(Collectors.toList());
        firstCatalogueList.forEach(sysPermissionEntity -> {
            // 查询二级菜单
            List<SysPermissionEntity> secondMenuList = permissionService.lambdaQuery()
                    .eq(SysPermissionEntity::getParentId, sysPermissionEntity.getId())
                    .eq(SysPermissionEntity::getType, PermissionTypeEnum.MENU.getCode())
                    .list();
            if (CollectionUtils.isEmpty(secondMenuList)) {
                // 获取二级菜单下的操作按钮列表
                List<SysPermissionVO> operateButtonList = getOperateButtonList(sysPermissionEntity, listById);
                // 组装dto给前端展示
                SysPermissionDTO sysPermissionDTO = SysPermissionDTO.builder()
                        .firstMenuId(sysPermissionEntity.getId())
                        .secondMenuId(null)
                        .operateList(operateButtonList)
                        .firstMenu(sysPermissionEntity.getName())
                        .secondMenu(null)
                        .children(secondMenuList.size())
                        .isCheckedFirstMenu(false)
                        .isCheckedSecondMenu(false)
                        .hasChildren(false)
                        .build();
                judgePermission(sysPermissionEntity, sysPermissionDTO, null, listById);
                dto.add(sysPermissionDTO);
            } else {
                secondMenuList.forEach(sysPermissionEntity1 -> {
                    // 获取操作按钮列表
                    List<SysPermissionVO> operateButtonList = getOperateButtonList(sysPermissionEntity1, listById);
                    // 组装dto给前端展示
                    SysPermissionDTO sysPermissionDTO = SysPermissionDTO.builder()
                            .firstMenuId(sysPermissionEntity.getId())
                            .secondMenuId(sysPermissionEntity1.getId())
                            .operateList(operateButtonList)
                            .firstMenu(sysPermissionEntity.getName())
                            .secondMenu(sysPermissionEntity1.getName())
                            .children(secondMenuList.size())
                            .isCheckedFirstMenu(false)
                            .isCheckedSecondMenu(false)
                            .hasChildren(true)
                            .build();
                    // 判断当前pad是否有该权限
                    judgePermission(sysPermissionEntity1, sysPermissionDTO, null, listById);
                    dto.add(sysPermissionDTO);
                });
            }
        });
    }

    private List<SysPermissionVO> getOperateButtonList(SysPermissionEntity sysPermissionEntity, List<SysPermissionEntity> listById) {
        // 查询操作按钮（增、删、改、查）
        List<SysPermissionEntity> operateButtonList = permissionService.lambdaQuery().eq(SysPermissionEntity::getParentId, sysPermissionEntity.getId())
                .eq(SysPermissionEntity::getType, PermissionTypeEnum.BUTTON.getCode())
                .orderByAsc(SysPermissionEntity::getSort)
                .list();
        // 组装vo对象
        List<SysPermissionVO> sysPermissionVOS = new ArrayList<>();
        operateButtonList.forEach(sysPermissionEntity2 -> {
            SysPermissionVO vo = SysPermissionVO.builder()
                    .functionId(sysPermissionEntity2.getId())
                    .function(sysPermissionEntity2.getName())
                    .path(sysPermissionEntity2.getPath())
                    .isChecked(false).build();
            // 判断当前角色是否有该权限
            judgePermission(sysPermissionEntity2, null, vo, listById);
            sysPermissionVOS.add(vo);
        });
        return sysPermissionVOS;
    }

    /**
     * 判断当前pad是否有该权限
     */
    private void judgePermission(SysPermissionEntity sysPermissionEntity,
                                 SysPermissionDTO sysPermissionDTO,
                                 SysPermissionVO sysPermissionVO,
                                 List<SysPermissionEntity> listById) {
        if (listById != null && listById.contains(sysPermissionEntity)) {
            // 为目录（一级菜单）
            if (sysPermissionEntity.getType() == PermissionTypeEnum.CATALOGUE.getCode()) {
                sysPermissionDTO.setIsCheckedFirstMenu(true);
            }
            // 为二级菜单，如果存在，则父节点也存在
            if (sysPermissionEntity.getType() == PermissionTypeEnum.MENU.getCode()) {
                sysPermissionDTO.setIsCheckedSecondMenu(true);
                sysPermissionDTO.setIsCheckedFirstMenu(true);
            }
            // 为操作按钮
            if (sysPermissionEntity.getType() == PermissionTypeEnum.BUTTON.getCode()) {
                sysPermissionVO.setIsChecked(true);
            }
        } else {
            // 为目录（一级菜单）
            if (sysPermissionEntity.getType() == PermissionTypeEnum.CATALOGUE.getCode()) {
                sysPermissionDTO.setIsCheckedFirstMenu(false);
            }
            // 为二级菜单，如果存在，则父节点也存在
            if (sysPermissionEntity.getType() == PermissionTypeEnum.MENU.getCode()) {
                sysPermissionDTO.setIsCheckedFirstMenu(false);
                sysPermissionDTO.setIsCheckedSecondMenu(false);
            }
            // 为操作按钮
            if (sysPermissionEntity.getType() == PermissionTypeEnum.BUTTON.getCode()) {
                sysPermissionVO.setIsChecked(false);
            }
        }
    }
}
