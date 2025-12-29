package com.yelink.dfs.filter.selection.provider;

import com.yelink.dfs.entity.user.SysRoleEntity;
import com.yelink.dfs.service.user.SysRoleService;
import com.yelink.filter.orm.metadata.SelectionOption;
import com.yelink.filter.orm.selection.DynamicSelectionProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 角色动态选择提供器
 * 从系统中获取角色列表，用于用户模型中的角色字段选择
 *
 * @author cwp
 * @date 2025/8/20
 */
@Slf4j
@Component("roleProvider")
@RequiredArgsConstructor
public class RoleProvider implements DynamicSelectionProvider {

    private final SysRoleService sysRoleService;
    
    @Override
    public List<SelectionOption> getSelectionOptions(Map<String, Object> parameters) {
        try {
            // 获取所有角色列表
            return fetchRolesFromSystem();
            
        } catch (Exception e) {
            log.error("获取角色选择项失败", e);
            return new ArrayList<>();
        }
    }
    
    /**
     * 从系统中获取角色列表
     *
     * @return 角色选择项列表
     */
    private List<SelectionOption> fetchRolesFromSystem() {
        List<SelectionOption> options = new ArrayList<>();

        try {
            // 从角色服务获取所有角色
            List<SysRoleEntity> roles = sysRoleService.list();

            if (!CollectionUtils.isEmpty(roles)) {
                for (SysRoleEntity role : roles) {
                    String value = role.getId().toString(); // 使用角色ID作为值
                    String label = role.getName(); // 使用角色名称作为显示标签
                    options.add(new SelectionOption(value, label));
                }
            }

            log.debug("获取到 {} 个角色选择项", options.size());

        } catch (Exception e) {
            log.error("从系统获取角色列表时发生异常", e);
        }

        return options;
    }
}
