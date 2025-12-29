package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.order.ProductionInspectionItemEntity;
import com.yelink.dfs.entity.order.ProductionInspectionProjectTeamEntity;
import com.yelink.dfs.entity.order.dto.ProductionInspectionItemSelectDTO;
import com.yelink.dfs.mapper.order.ProductionInspectionItemMapper;
import com.yelink.dfs.service.order.ProductionInspectionItemService;
import com.yelink.dfs.service.order.ProductionInspectionProjectTeamService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.qms.QualityInspectionSchemeEnum;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-06 18:04
 */
@Service
@AllArgsConstructor
public class ProductionInspectionItemServiceImpl extends ServiceImpl<ProductionInspectionItemMapper, ProductionInspectionItemEntity> implements ProductionInspectionItemService {
    private SysUserService sysUserService;
    private ProductionInspectionProjectTeamService projectTeamService;

    @Override
    public Page<ProductionInspectionItemEntity> getList(ProductionInspectionItemSelectDTO selectDTO) {
        LambdaQueryWrapper<ProductionInspectionItemEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(selectDTO.getTeamName()), ProductionInspectionItemEntity::getProductionInspectionProjectTeamName, selectDTO.getTeamName());
        wrapper.like(StringUtils.isNotBlank(selectDTO.getItemCode()), ProductionInspectionItemEntity::getProductionInspectionItemCode, selectDTO.getItemCode());
        wrapper.like(StringUtils.isNotBlank(selectDTO.getItemName()), ProductionInspectionItemEntity::getProductionInspectionItemName, selectDTO.getItemName());
        wrapper.like(StringUtils.isNotBlank(selectDTO.getStandardName()), ProductionInspectionItemEntity::getInspectionStandardName, selectDTO.getStandardName());
        wrapper.like(StringUtils.isNotBlank(selectDTO.getInspectionContents()), ProductionInspectionItemEntity::getInspectionContents, selectDTO.getInspectionContents());
        wrapper.like(StringUtils.isNotBlank(selectDTO.getKnowledgeBase()), ProductionInspectionItemEntity::getKnowledgeBase, selectDTO.getKnowledgeBase());
        wrapper.like(StringUtils.isNotBlank(selectDTO.getRemark()), ProductionInspectionItemEntity::getRemark, selectDTO.getRemark());
        if (StringUtils.isNotBlank(selectDTO.getStates())){
            wrapper.in(ProductionInspectionItemEntity::getState, Arrays.asList(selectDTO.getStates().split(Constant.SEP)));
        }
        wrapper.orderByDesc(ProductionInspectionItemEntity::getCreateTime)
                .orderByDesc(ProductionInspectionItemEntity::getId);
        Page<ProductionInspectionItemEntity> page = new Page<>();
        Integer current = selectDTO.getCurrent();
        Integer size = selectDTO.getSize();
        if (current == null || size == null) {
            List<ProductionInspectionItemEntity> list = list(wrapper);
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
    public Boolean add(ProductionInspectionItemEntity entity) {
        entity.setState(QualityInspectionSchemeEnum.CREATE.getCode());
        return this.save(entity);
    }

    @Override
    public Boolean edit(ProductionInspectionItemEntity entity) {
        return this.updateById(entity);
    }

    @Override
    public ProductionInspectionItemEntity getEntityById(Integer id) {
        ProductionInspectionItemEntity entity = this.getById(id);
        this.showStateAndName(entity);
        return entity;
    }

    @Override
    public Boolean delete(Integer id) {
        return this.removeById(id);
    }

    /**
     * 展示中文名称
     *
     * @param entity
     */
    private void showStateAndName(ProductionInspectionItemEntity entity) {
        ProductionInspectionProjectTeamEntity projectTeamEntity = projectTeamService.getById(entity.getProductionInspectionProjectTeamId());
        if (projectTeamEntity != null) {
            entity.setProductionInspectionProjectTeamCode(projectTeamEntity.getProductionInspectionProjectTeamCode());
        }
        //状态
        entity.setStateName(QualityInspectionSchemeEnum.getNameByCode(entity.getState()));
        //创建人
        entity.setCreateByName(Optional.ofNullable(sysUserService.getNicknameByUsername(entity.getCreateBy())).orElse(entity.getCreateBy()));
        //修改人
        entity.setUpdateByName(Optional.ofNullable(sysUserService.getNicknameByUsername(entity.getUpdateBy())).orElse(entity.getUpdateBy()));
    }

}
