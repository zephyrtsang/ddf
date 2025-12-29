package com.yelink.dfs.service.impl.common;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.common.ColumnConfigurationTypeEnum;
import com.yelink.dfs.entity.common.ColumnConfigurationDefaultEntity;
import com.yelink.dfs.entity.common.ColumnConfigurationDetailEntity;
import com.yelink.dfs.entity.common.ColumnConfigurationEntity;
import com.yelink.dfs.mapper.common.ColumnConfigurationMapper;
import com.yelink.dfs.service.common.ColumnConfigurationDefaultService;
import com.yelink.dfs.service.common.ColumnConfigurationDetailService;
import com.yelink.dfs.service.common.ColumnConfigurationService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.ResponseException;
import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ColumnConfigurationServiceImpl extends ServiceImpl<ColumnConfigurationMapper, ColumnConfigurationEntity> implements ColumnConfigurationService {

    private ColumnConfigurationDetailService columnConfigurationDetailService;
    private ColumnConfigurationDefaultService columnConfigurationDefaultService;

    @Override
    public ColumnConfigurationEntity getConfigurationByUser(String userName, String modularType) {
        ColumnConfigurationEntity one = this.lambdaQuery().eq(ColumnConfigurationEntity::getUserName, userName)
                .eq(ColumnConfigurationEntity::getModularType, modularType).one();
        if (Objects.isNull(one)) {
            return null;
        }
        List<ColumnConfigurationDetailEntity> list = columnConfigurationDetailService.lambdaQuery().eq(ColumnConfigurationDetailEntity::getColumnConfigurationId, one.getId()).list();
        one.setColumnConfigurationDetailEntities(list);
        return  one;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveEntity(ColumnConfigurationEntity columnConfigurationEntity) {
        //保存列配置主信息
        this.save(columnConfigurationEntity);
        //保存列配置子信息
        List<ColumnConfigurationDetailEntity> columnConfigurationDetailEntities = columnConfigurationEntity.getColumnConfigurationDetailEntities();
        if (CollectionUtils.isEmpty(columnConfigurationDetailEntities)) {
            throw new ResponseException("列配置信息不存在,不可保存");
        }
        columnConfigurationDetailEntities.forEach(columnConfigurationDetailEntity -> {
            columnConfigurationDetailEntity.setColumnConfigurationId(columnConfigurationEntity.getId());
        });
        columnConfigurationDetailService.saveBatch(columnConfigurationDetailEntities);
    }

    @Override
    public void updateEntity(ColumnConfigurationEntity columnConfigurationEntity) {
        //更新主配置信息
        this.updateById(columnConfigurationEntity);
        //更新或保存自配置信息
        List<ColumnConfigurationDetailEntity> columnConfigurationDetailEntities = columnConfigurationEntity.getColumnConfigurationDetailEntities();
        if (CollectionUtils.isEmpty(columnConfigurationDetailEntities)) {
            throw new ResponseException("列配置信息不存在,不可保存");
        }
        columnConfigurationDetailEntities.forEach(columnConfigurationDetailEntity -> {
            columnConfigurationDetailEntity.setColumnConfigurationId(columnConfigurationEntity.getId());
            columnConfigurationDetailService.saveOrUpdate(columnConfigurationDetailEntity);
        });
    }

    @Override
    public ColumnConfigurationDetailEntity getAppointConfiguration(String userName, String modularType) {
        ColumnConfigurationEntity one = this.lambdaQuery().eq(ColumnConfigurationEntity::getUserName, userName)
                .eq(ColumnConfigurationEntity::getModularType, modularType).one();
        if (Objects.isNull(one) || one.getIsDefault() == 1) {
            return null;
        }
        ColumnConfigurationDetailEntity columnConfigurationDetailEntity = columnConfigurationDetailService.lambdaQuery().
                eq(ColumnConfigurationDetailEntity::getColumnConfigurationId, one.getId())
                .eq(ColumnConfigurationDetailEntity::getIsUser, Constant.ONE)
                .one();
        if (!Objects.isNull(columnConfigurationDetailEntity)) {
            return columnConfigurationDetailEntity;
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteEntityByDetailId(Integer id) {
        ColumnConfigurationDetailEntity columnConfigurationDetailEntity = columnConfigurationDetailService.getById(id);
        Integer columnConfigurationId = columnConfigurationDetailEntity.getColumnConfigurationId();
        Long count = columnConfigurationDetailService.lambdaQuery().eq(ColumnConfigurationDetailEntity::getColumnConfigurationId, columnConfigurationId).count();
        if (count == 1) {
            this.removeById(columnConfigurationId);
        }
        columnConfigurationDetailService.removeById(id);
    }

    @Override
    public void updateEntityDetail(ColumnConfigurationDetailEntity columnConfigurationDetailEntity) {
        columnConfigurationDetailService.updateById(columnConfigurationDetailEntity);
    }

    @Override
    @Async
    public void addDefaultColumn(String username) {
        List<ColumnConfigurationDefaultEntity> list = columnConfigurationDefaultService.list();
        if (!CollectionUtils.isEmpty(list)) {
            Map<String, List<ColumnConfigurationDefaultEntity>> collect = list.stream().collect(Collectors.groupingBy(ColumnConfigurationDefaultEntity::getModularType));
            savaEntities(collect.values(), username);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    private void savaEntities(Collection<List<ColumnConfigurationDefaultEntity>> collect, String username) {
        for (List<ColumnConfigurationDefaultEntity> columnConfigurationDetailEntities : collect) {
            ColumnConfigurationDefaultEntity columnConfigurationDefaultEntity = columnConfigurationDetailEntities.get(0);
            List<ColumnConfigurationDetailEntity> configurationDetailEntities = new ArrayList<>();
            columnConfigurationDetailEntities.forEach(columnConfigurationDefaultEntity1 -> {
                configurationDetailEntities.add(ColumnConfigurationDetailEntity.builder()
                        .configurationName(ColumnConfigurationTypeEnum.getNameByCode(columnConfigurationDefaultEntity1.getColumnType()))
                        .columnInformation(columnConfigurationDefaultEntity1.getColumnInformation())
                        .columnSearchInformation(Constant.BRACE)
                        .build());
            });
            ColumnConfigurationEntity build = ColumnConfigurationEntity.builder()
                    .userName(username)
                    .createBy(username)
                    .createTime(new Date())
                    .modularType(columnConfigurationDefaultEntity.getModularType())
                    .columnConfigurationDetailEntities(configurationDetailEntities)
                    .build();
            this.saveEntity(build);
        }
    }
}
