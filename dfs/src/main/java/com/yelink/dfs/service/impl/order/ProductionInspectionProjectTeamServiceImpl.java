package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.ProductionInspectionProjectTeamEntity;
import com.yelink.dfs.entity.order.dto.ProductionInspectionProjectTeamSelectDTO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.order.ProductionInspectionProjectTeamMapper;
import com.yelink.dfs.service.order.ProductionInspectionProjectTeamService;
import com.yelink.dfs.service.user.SysUserService;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-06 18:04
 */
@Service
@AllArgsConstructor
public class ProductionInspectionProjectTeamServiceImpl extends ServiceImpl<ProductionInspectionProjectTeamMapper, ProductionInspectionProjectTeamEntity> implements ProductionInspectionProjectTeamService {
    private SysUserService sysUserService;

    @Override
    public Page<ProductionInspectionProjectTeamEntity> getList(ProductionInspectionProjectTeamSelectDTO selectDTO) {
        LambdaQueryWrapper<ProductionInspectionProjectTeamEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(selectDTO.getTeamName()), ProductionInspectionProjectTeamEntity::getProductionInspectionProjectTeamName, selectDTO.getTeamName());
        wrapper.between(StringUtils.isNoneBlank(selectDTO.getCreateStartTime(), selectDTO.getCreateEndTime()),
                ProductionInspectionProjectTeamEntity::getCreateTime, selectDTO.getCreateStartTime(), selectDTO.getCreateEndTime());
        wrapper.between(StringUtils.isNoneBlank(selectDTO.getUpdateStartTime(), selectDTO.getUpdateEndTime()),
                ProductionInspectionProjectTeamEntity::getUpdateTime, selectDTO.getUpdateStartTime(), selectDTO.getUpdateEndTime());
        if (StringUtils.isNotBlank(selectDTO.getCreateByName())) {
            String createByName = selectDTO.getCreateByName();
            List<SysUserEntity> userEntities = sysUserService.listKeyword(createByName);
            List<String> userNames = userEntities.stream().map(SysUserEntity::getUsername).collect(Collectors.toList());
            wrapper.in(!CollectionUtils.isEmpty(userNames), ProductionInspectionProjectTeamEntity::getCreateBy, userNames);
        }
        if (StringUtils.isNotBlank(selectDTO.getUpdateByName())) {
            String updateByName = selectDTO.getUpdateByName();
            List<SysUserEntity> userEntities = sysUserService.listKeyword(updateByName);
            List<String> userNames = userEntities.stream().map(SysUserEntity::getUsername).collect(Collectors.toList());
            wrapper.in(!CollectionUtils.isEmpty(userNames), ProductionInspectionProjectTeamEntity::getUpdateBy, userNames);
        }
        wrapper.orderByDesc(ProductionInspectionProjectTeamEntity::getCreateTime)
                .orderByDesc(ProductionInspectionProjectTeamEntity::getId);
        Page<ProductionInspectionProjectTeamEntity> page = new Page<>();
        Integer current = selectDTO.getCurrent();
        Integer size = selectDTO.getSize();
        if (current == null || size == null) {
            List<ProductionInspectionProjectTeamEntity> list = list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = page(new Page<>(current, size), wrapper);
        }
        if (!CollectionUtils.isEmpty(page.getRecords())) {
            page.getRecords().forEach(this::showStateAndName);
        }
        return page;
    }

    @Override
    public Boolean add(ProductionInspectionProjectTeamEntity entity) {
        return this.save(entity);
    }

    @Override
    public Boolean edit(ProductionInspectionProjectTeamEntity entity) {
        return this.updateById(entity);
    }

    @Override
    public Boolean delete(Integer id) {
        return this.removeById(id);
    }

    @Override
    public ProductionInspectionProjectTeamEntity getEntityById(Integer id) {
        ProductionInspectionProjectTeamEntity entity = this.getById(id);
        this.showStateAndName(entity);
        return entity;
    }

    /**
     * 展示中文名称
     *
     * @param entity
     */
    private void showStateAndName(ProductionInspectionProjectTeamEntity entity) {
        //创建人
        entity.setCreateByName(Optional.ofNullable(sysUserService.getNicknameByUsername(entity.getCreateBy())).orElse(entity.getCreateBy()));
        //修改人
        entity.setUpdateByName(Optional.ofNullable(sysUserService.getNicknameByUsername(entity.getUpdateBy())).orElse(entity.getUpdateBy()));
    }
}
