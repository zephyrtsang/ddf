package com.yelink.dfs.service.impl.user;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.user.SysFieldPermissionEntity;
import com.yelink.dfs.entity.user.SysRoleFieldPermissionEntity;
import com.yelink.dfs.entity.user.dto.FieldBindPermissionDTO;
import com.yelink.dfs.entity.user.vo.PermissionLogVO;
import com.yelink.dfs.mapper.user.SysFieldPermissionMapper;
import com.yelink.dfs.service.common.config.FormFieldConfigService;
import com.yelink.dfs.service.common.config.FormFieldRuleConfigService;
import com.yelink.dfs.service.user.SysFieldPermissionService;
import com.yelink.dfs.service.user.SysRoleFieldPermissionService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.DictConstant;
import com.yelink.dfscommon.entity.dfs.FormFieldConfigEntity;
import com.yelink.dfscommon.entity.dfs.FormFieldRuleConfigEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: shuang
 * @time: 2020/4/20
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysFieldPermissionServiceImpl extends ServiceImpl<SysFieldPermissionMapper, SysFieldPermissionEntity> implements SysFieldPermissionService {

    @Autowired
    private SysRoleFieldPermissionService roleFieldPermissionService;
    @Autowired
    private FormFieldConfigService formFieldConfigService;
    @Resource
    @Lazy
    private FormFieldRuleConfigService formFieldRuleConfigService;

    @Override
    public List<SysFieldPermissionEntity> getFieldPermissionListByRole(Integer roleId) {
        List<SysFieldPermissionEntity> allList = this.list();
        // 获取角色绑定的字段权限列表
        List<String> permissionUniqueCodes = roleFieldPermissionService.lambdaQuery().eq(SysRoleFieldPermissionEntity::getRoleId, roleId)
                .list().stream()
                .map(SysRoleFieldPermissionEntity::getPermissionUniqueCode).collect(Collectors.toList());
        // 过滤得到菜单
        List<SysFieldPermissionEntity> menuList = allList.stream().filter(o -> Objects.isNull(o.getParentCode())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(menuList)) {
            return new ArrayList<>();
        }
        for (SysFieldPermissionEntity permissionEntity : menuList) {
            List<SysFieldPermissionEntity> children = allList.stream()
                    .filter(o -> Objects.nonNull(o.getParentCode()) && o.getParentCode().equals(permissionEntity.getCode()))
                    .collect(Collectors.toList());
            // 获取自定义名称
            List<String> fieldCodes = children.stream().map(SysFieldPermissionEntity::getCode).collect(Collectors.toList());
            String route = children.stream().map(SysFieldPermissionEntity::getRoute).collect(Collectors.toList()).get(0);
            List<String> fullPathCodes = formFieldRuleConfigService.lambdaQuery().eq(FormFieldRuleConfigEntity::getRoute, route)
                    .in(FormFieldRuleConfigEntity::getFieldCode, fieldCodes)
                    .list().stream()
                    .map(FormFieldRuleConfigEntity::getFieldNameFullPathCode)
                    .collect(Collectors.toList());
            Map<String, String> map = formFieldConfigService.lambdaQuery().in(FormFieldConfigEntity::getFullPathCode, fullPathCodes)
                    .in(FormFieldConfigEntity::getFieldCode, fieldCodes)
                    .eq(FormFieldConfigEntity::getTypeCode, DictConstant.CUSTOM_FIELD)
                    .eq(FormFieldConfigEntity::getModuleCode, Constants.BASE_FIELD)
                    .list().stream()
                    .collect(Collectors.toMap(FormFieldConfigEntity::getFieldCode, FormFieldConfigEntity::getFieldName, (k1, k2) -> k1));

            if (!permissionUniqueCodes.contains(permissionEntity.getUniqueCode())) {
                permissionEntity.setIsBind(false);
                children.forEach(child -> {
                    child.setIsBind(false);
                    // 获取重命名
                    child.setCustomName(map.get(child.getCode()));
                });
                permissionEntity.setFieldList(children);
                continue;
            }
            permissionEntity.setIsBind(true);
            for (SysFieldPermissionEntity child : children) {
                if (permissionUniqueCodes.contains(child.getUniqueCode())) {
                    child.setIsBind(true);
                }
                // 获取重命名
                child.setCustomName(map.get(child.getCode()));
            }
            permissionEntity.setFieldList(children);
        }
        return menuList;
    }

    @Override
    public void updateFieldPermissionByRole(FieldBindPermissionDTO dto) {
        roleFieldPermissionService.lambdaUpdate().eq(SysRoleFieldPermissionEntity::getRoleId, dto.getRoleId()).remove();
        List<String> permissionCodes = dto.getPermissionCodes();
        if (CollectionUtils.isEmpty(permissionCodes)) {
            return;
        }
        // 找到父级权限
        List<String> parentCodes = this.lambdaQuery().in(SysFieldPermissionEntity::getUniqueCode, permissionCodes)
                .list().stream()
                .map(SysFieldPermissionEntity::getParentCode)
                .collect(Collectors.toList());
        permissionCodes.addAll(parentCodes);

        List<SysRoleFieldPermissionEntity> entities = permissionCodes.stream()
                .map(permissionCode ->
                        SysRoleFieldPermissionEntity.builder()
                                .permissionUniqueCode(permissionCode)
                                .roleId(dto.getRoleId())
                                .build()
                ).collect(Collectors.toList());
        roleFieldPermissionService.saveBatch(entities);
    }
}
