package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.order.ProductionInspectionItemEntity;
import com.yelink.dfs.entity.order.ProductionInspectionPlanEntity;
import com.yelink.dfs.entity.order.ProductionInspectionPlanItemEntity;
import com.yelink.dfs.entity.order.dto.ProductionInspectionPlanSelectDTO;
import com.yelink.dfs.mapper.order.ProductionInspectionPlanMapper;
import com.yelink.dfs.service.order.ProductionInspectionItemService;
import com.yelink.dfs.service.order.ProductionInspectionPlanItemService;
import com.yelink.dfs.service.order.ProductionInspectionPlanService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.qms.QualityInspectionSchemeEnum;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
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
public class ProductionInspectionPlanServiceImpl extends ServiceImpl<ProductionInspectionPlanMapper, ProductionInspectionPlanEntity> implements ProductionInspectionPlanService {
    private SysUserService sysUserService;
    private ProductionInspectionPlanItemService planItemService;
    private ProductionInspectionItemService itemService;

    @Override
    public Page<ProductionInspectionPlanEntity> getList(ProductionInspectionPlanSelectDTO selectDTO) {

        LambdaQueryWrapper<ProductionInspectionPlanEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(selectDTO.getStates())) {
            wrapper.in(ProductionInspectionPlanEntity::getState, Arrays.asList(selectDTO.getStates().split(Constant.SEP)));
        }
        wrapper.like(StringUtils.isNotBlank(selectDTO.getPlanCode()), ProductionInspectionPlanEntity::getProductionInspectionPlanCode, selectDTO.getPlanCode());
        wrapper.like(StringUtils.isNotBlank(selectDTO.getPlanName()), ProductionInspectionPlanEntity::getProductionInspectionPlanName, selectDTO.getPlanName());
        wrapper.like(StringUtils.isNotBlank(selectDTO.getRemark()), ProductionInspectionPlanEntity::getRemark, selectDTO.getRemark());
        wrapper.orderByDesc(ProductionInspectionPlanEntity::getCreateTime)
                .orderByDesc(ProductionInspectionPlanEntity::getId);
        Page<ProductionInspectionPlanEntity> page = new Page<>();
        Integer current = selectDTO.getCurrent();
        Integer size = selectDTO.getSize();
        if (current == null || size == null) {
            List<ProductionInspectionPlanEntity> list = list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = page(new Page<>(current, size), wrapper);
        }
        if (!CollectionUtils.isEmpty(page.getRecords())) {
            page.getRecords().forEach(this::showStateAndName);
        }
        return page;
    }

    /**
     * 展示中文名称
     *
     * @param entity
     */
    private void showStateAndName(ProductionInspectionPlanEntity entity) {
        //状态
        entity.setStateName(QualityInspectionSchemeEnum.getNameByCode(entity.getState()));
        //创建人
        entity.setCreateByName(Optional.ofNullable(sysUserService.getNicknameByUsername(entity.getCreateBy())).orElse(entity.getCreateBy()));
        //修改人
        entity.setUpdateByName(Optional.ofNullable(sysUserService.getNicknameByUsername(entity.getUpdateBy())).orElse(entity.getUpdateBy()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean add(ProductionInspectionPlanEntity entity) {
        //新增检查方案
        entity.setState(QualityInspectionSchemeEnum.CREATE.getCode());
        boolean save = this.save(entity);
        //新增绑定的检查项目
        if (save) {
            List<ProductionInspectionPlanItemEntity> list = new ArrayList<>();
            for (Integer productionInspectionItemId : entity.getProductionInspectionItemIds()) {
                list.add(ProductionInspectionPlanItemEntity.builder().productionInspectionItemId(productionInspectionItemId).productionInspectionPlanId(entity.getId()).build());
            }
            planItemService.saveBatch(list);
        }
        return save;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean edit(ProductionInspectionPlanEntity entity) {
        boolean update = this.updateById(entity);
        if (update) {
            //移除绑定关系
            planItemService.deleteByPlanId(entity.getId());
            //重新绑定
            List<ProductionInspectionPlanItemEntity> list = new ArrayList<>();
            for (Integer productionInspectionItemId : entity.getProductionInspectionItemIds()) {
                list.add(ProductionInspectionPlanItemEntity.builder().productionInspectionItemId(productionInspectionItemId).productionInspectionPlanId(entity.getId()).build());
            }
            planItemService.saveBatch(list);
        }
        return update;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean delete(Integer id) {
        Boolean delete = this.removeById(id);
        if (delete) {
            //移除绑定关系
            planItemService.deleteByPlanId(id);
        }
        return delete;
    }

    @Override
    public ProductionInspectionPlanEntity getEntityById(Integer id) {
        ProductionInspectionPlanEntity entity = this.getById(id);
        showStateAndName(entity);
        //获取生产检查方案的数据
        List<ProductionInspectionPlanItemEntity> planItemEntities = planItemService.getByPlanId(id);
        List<Integer> itemIds = planItemEntities.stream().map(ProductionInspectionPlanItemEntity::getProductionInspectionItemId).collect(Collectors.toList());
        List<ProductionInspectionItemEntity> itemEntities = new ArrayList<>();
        for (Integer itemId : itemIds) {
            ProductionInspectionItemEntity itemEntity = itemService.getEntityById(itemId);
            itemEntities.add(itemEntity);
        }
        entity.setItemEntities(itemEntities);
        return entity;
    }
}
