package com.yelink.dfs.service.impl.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.user.ModuleRoleConfEntity;
import com.yelink.dfs.entity.user.dto.ModuleRoleSelectDTO;
import com.yelink.dfs.entity.user.dto.ModuleRoleUpdateDTO;
import com.yelink.dfs.entity.valuation.vo.ValuationReportUserVO;
import com.yelink.dfs.mapper.user.ModuleRoleConfMapper;
import com.yelink.dfs.service.user.ModuleRoleConfService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: yejiarun
 * @time: 2020/12/10
 */
@Slf4j
@Service
@AllArgsConstructor
public class ModuleRoleConfServiceImpl extends ServiceImpl<ModuleRoleConfMapper, ModuleRoleConfEntity> implements ModuleRoleConfService {

    @Override
    public Page<ModuleRoleConfEntity> list(ModuleRoleSelectDTO selectDTO) {
        int current = selectDTO.getCurrent() == null ? 1 : selectDTO.getCurrent();
        int size = selectDTO.getSize() == null ? Integer.MAX_VALUE : selectDTO.getSize();

        LambdaQueryWrapper<ModuleRoleConfEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModuleRoleConfEntity::getModuleCode, selectDTO.getModuleCode());

        return this.page(new Page<>(current, size), wrapper);
    }

    @Override
    public void updateModuleRole(ModuleRoleUpdateDTO updateDTO) {
        this.lambdaUpdate().eq(ModuleRoleConfEntity::getModuleCode, updateDTO.getModuleCode()).remove();
        List<ModuleRoleConfEntity> moduleRoleConfEntities = updateDTO.getRoleNames().stream().map(roleName -> ModuleRoleConfEntity.builder()
                .moduleCode(updateDTO.getModuleCode())
                .roleName(roleName)
                .build()).collect(Collectors.toList());
        this.saveBatch(moduleRoleConfEntities);
    }
}
