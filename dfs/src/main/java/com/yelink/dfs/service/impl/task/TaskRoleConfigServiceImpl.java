package com.yelink.dfs.service.impl.task;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.user.SysRoleEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.entity.user.SysUserRoleEntity;
import com.yelink.dfs.mapper.task.TaskRoleConfigMapper;
import com.yelink.dfs.service.task.OrderCategoryService;
import com.yelink.dfs.service.task.TaskRoleConfigService;
import com.yelink.dfs.service.user.SysRoleService;
import com.yelink.dfs.service.user.SysUserRoleService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.entity.task.OrderCategoryEntity;
import com.yelink.dfs.entity.task.TaskRoleConfigEntity;
import com.yelink.dfs.entity.task.dto.TaskRoleConfigSelectDTO;
import com.yelink.dfs.entity.task.dto.TaskRoleConfigUpdateDTO;
import com.yelink.dfs.entity.task.vo.TaskRoleConfigVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.text.Collator;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * @author idea
 */
@Slf4j
@Service
public class TaskRoleConfigServiceImpl extends ServiceImpl<TaskRoleConfigMapper, TaskRoleConfigEntity> implements TaskRoleConfigService {
    @Resource
    private SysUserRoleService userRoleService;
    @Resource
    private SysRoleService roleService;
    @Resource
    private SysUserService userService;
    @Resource
    private OrderCategoryService orderCategoryService;

    @Override
    public List<TaskRoleConfigVO> listConfig(TaskRoleConfigSelectDTO dto) {
        List<TaskRoleConfigEntity> taskRoles = this.list();
        boolean needFilter = StrUtil.isNotBlank(dto.getOrderCategory()) || CollUtil.isNotEmpty(dto.getRoleIds());
        // 条件过滤
        Set<String> filterCategories = !needFilter? Collections.emptySet() :taskRoles.stream().filter(e -> {
            boolean flag = true;
            if (StrUtil.isNotBlank(dto.getOrderCategory())) {
                flag = Objects.equals(e.getOrderCategory(), dto.getOrderCategory());
            }
            if (CollUtil.isNotEmpty(dto.getRoleIds())) {
                flag = flag && dto.getRoleIds().contains(e.getRoleId());
            }
            return flag;
        }).map(TaskRoleConfigEntity::getOrderCategory).collect(Collectors.toSet());

        Map<String, String> codeNameMap = orderCategoryService.getCodeNameMap();
        // 当前只开放工单、工单用料清单
        List<Map.Entry<String, String>> mainRow = codeNameMap.entrySet().stream()
                // 存在过滤条件
                .filter(e -> {
                    if (!needFilter) {
                        return true;
                    }
                    return filterCategories.contains(e.getKey());
                }).collect(Collectors.toList());
        if(mainRow.isEmpty()) {
            return Collections.emptyList();
        }
        // 角色
        List<Integer> allRoleIds = taskRoles.stream().map(TaskRoleConfigEntity::getRoleId).distinct().collect(Collectors.toList());
        List<SysRoleEntity> allRoles = CollUtil.isEmpty(allRoleIds) ? Collections.emptyList() : roleService.listByIds(allRoleIds);
        Map<Integer, String> roleIdNameMap = allRoles.stream().collect(Collectors.toMap(SysRoleEntity::getId, SysRoleEntity::getName));

        // 按单据类型分组
        Map<String, List<Integer>> taskRoleIdGroup = taskRoles.stream().collect(Collectors.groupingBy(
                TaskRoleConfigEntity::getOrderCategory,
                Collectors.mapping(TaskRoleConfigEntity::getRoleId, Collectors.toList()))
        );
        List<TaskRoleConfigVO> vos = mainRow.stream().map(e -> {
                    List<Integer> roleIds = taskRoleIdGroup.getOrDefault(e.getKey(), Collections.emptyList());
                    return TaskRoleConfigVO.builder()
                            .orderCategory(e.getKey())
                            .orderCategoryName(e.getValue())
                            .roles(
                                    roleIds.stream().map(roleId -> TaskRoleConfigVO.RoleVO.builder()
                                            .id(roleId)
                                            .name(roleIdNameMap.get(roleId))
                                            .build()
                                    ).collect(Collectors.toList())
                            ).build();
                }
        ).collect(Collectors.toList());
        // 应德彰需求，按单据类型首字母排序
        Collator collator = Collator.getInstance(Locale.CHINA);
        vos.sort((e1, e2) -> collator.compare(e1.getOrderCategoryName(), e2.getOrderCategoryName()));
        return vos;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConfig(TaskRoleConfigUpdateDTO dto) {
        boolean exists = orderCategoryService.lambdaQuery().eq(OrderCategoryEntity::getOrderCategory, dto.getOrderCategory()).exists();
        if(!exists) {
            throw new RuntimeException("单据类型不存在");
        }
        this.lambdaUpdate().eq(TaskRoleConfigEntity::getOrderCategory, dto.getOrderCategory()).remove();
        List<TaskRoleConfigEntity> saver = dto.getRoleIds().stream().distinct()
                .map(roleId -> TaskRoleConfigEntity.builder()
                        .orderCategory(dto.getOrderCategory())
                        .roleId(roleId)
                        .build()
                ).collect(Collectors.toList());
        this.saveBatch(saver);
    }
    @Override
    public List<String> curUserRoleOrderCategory(String username) {
        SysUserEntity user = userService.getUserByUsername(username);
        if(user == null) {
            return Collections.emptyList();
        }
        List<SysUserRoleEntity> userRoles = userRoleService.lambdaQuery().eq(SysUserRoleEntity::getUserId, user.getId()).list();
        if(CollUtil.isEmpty(userRoles)) {
            return Collections.emptyList();
        }
        List<Integer> roleIds = userRoles.stream().map(SysUserRoleEntity::getRoleId).distinct().collect(Collectors.toList());
        List<TaskRoleConfigEntity> taskRoleConfigs = this.lambdaQuery().in(TaskRoleConfigEntity::getRoleId, roleIds).list();
        return taskRoleConfigs.stream().map(TaskRoleConfigEntity::getOrderCategory).collect(Collectors.toList());
    }
}

