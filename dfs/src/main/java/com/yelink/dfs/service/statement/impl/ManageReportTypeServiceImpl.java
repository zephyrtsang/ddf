package com.yelink.dfs.service.statement.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.entity.statement.ManageReportEntity;
import com.yelink.dfs.entity.statement.ManageReportTypeEntity;
import com.yelink.dfs.entity.statement.ManageReportTypeRelationEntity;
import com.yelink.dfs.mapper.statement.ManageReportTypeMapper;
import com.yelink.dfs.service.statement.ManageReportService;
import com.yelink.dfs.service.statement.ManageReportTypeRelationService;
import com.yelink.dfs.service.statement.ManageReportTypeService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.ResponseException;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 报表类型(DfsManageReportType)表服务实现类
 *
 * @author makejava
 * @since 2024-08-16 11:26:38
 */
@Service
public class ManageReportTypeServiceImpl extends ServiceImpl<ManageReportTypeMapper, ManageReportTypeEntity> implements ManageReportTypeService {
    @Resource
    private UserAuthenService userAuthenService;
    @Resource
    private ManageReportTypeRelationService manageReportTypeRelationService;
    @Resource
    private ManageReportService manageReportService;


    @Override
    public List<ManageReportTypeEntity> listReportType(Integer typeId) {
        List<ManageReportTypeEntity> list = this.lambdaQuery()
                .eq(Objects.nonNull(typeId), ManageReportTypeEntity::getTypeId, typeId)
                .list();
        return list;
    }

    @Override
    public ManageReportTypeEntity addReportType(ManageReportTypeEntity reportType) {
        String username = userAuthenService.getUsername();
        if (StringUtils.isEmpty(username)) {
            username = Constant.ADMIN;
        }
        reportType.setCreateBy(username);
        reportType.setCreateTime(new Date());

        // 校验名称是否已经存在
        ManageReportTypeEntity one = this.lambdaQuery()
                .eq(ManageReportTypeEntity::getTypeName, reportType.getTypeName())
                .last("limit 1").one();
        if (Objects.nonNull(one)) {
            throw new ResponseException("名称已存在,不能重复创建");
        }
        this.save(reportType);
        return reportType;
    }

    @Override
    public ManageReportTypeEntity updateReportType(ManageReportTypeEntity reportType) {
        ManageReportTypeEntity byId = this.getById(reportType.getTypeId());
        if (Objects.isNull(byId)) {
            return null;
        }
        String username = userAuthenService.getUsername();
        reportType.setUpdateBy(username);
        reportType.setUpdateTime(new Date());
        // 校验名称是否已经存在
        ManageReportTypeEntity one = this.lambdaQuery()
                .ne(ManageReportTypeEntity::getTypeId, reportType.getTypeId())
                .eq(ManageReportTypeEntity::getTypeName, reportType.getTypeName())
                .last("limit 1").one();
        if (Objects.nonNull(one)) {
            throw new ResponseException("名称已存在,不能重复创建");
        }
        this.updateById(reportType);
        return this.getById(reportType.getTypeId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void removeReportType(Integer typeId) {
        this.removeById(typeId);
        // 删除该类型与报表的关联
        manageReportTypeRelationService.lambdaUpdate()
                .eq(ManageReportTypeRelationEntity::getTypeId, typeId)
                .remove();
    }

    @Override
    public List<ManageReportEntity> listCanAddReport(Integer typeId) {
        // 类型已经关联的报表
        List<ManageReportTypeRelationEntity> list = manageReportTypeRelationService.lambdaQuery()
                .eq(ManageReportTypeRelationEntity::getTypeId, typeId)
                .list();
        List<Integer> alreadySelectReportIds = list.stream().map(ManageReportTypeRelationEntity::getReportId).collect(Collectors.toList());

        List<ManageReportEntity> manageReports = manageReportService.lambdaQuery()
                .select(ManageReportEntity::getReportId, ManageReportEntity::getReportName)
                .notIn(CollectionUtils.isNotEmpty(alreadySelectReportIds), ManageReportEntity::getReportId, alreadySelectReportIds)
                .list();
        return manageReports;
    }

    @Override
    public List<ManageReportTypeEntity> listRelateReport(Integer typeId) {
        List<ManageReportTypeEntity> types = listReportType(typeId);
        if (CollectionUtils.isEmpty(types)) {
            return new ArrayList<>();
        }
        List<Integer> typeIds = types.stream().map(ManageReportTypeEntity::getTypeId).collect(Collectors.toList());
        List<ManageReportTypeRelationEntity> relates = manageReportTypeRelationService.lambdaQuery()
                .in(ManageReportTypeRelationEntity::getTypeId, typeIds)
                .list();
        Map<Integer, List<ManageReportTypeRelationEntity>> typeIdReportsMap = relates.stream().collect(Collectors.groupingBy(ManageReportTypeRelationEntity::getTypeId));
        Map<Integer, ManageReportEntity> reportIdReportMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(relates)) {
            Set<Integer> reportIds = relates.stream().map(ManageReportTypeRelationEntity::getReportId).collect(Collectors.toSet());
            List<ManageReportEntity> reports = manageReportService.listManageReport(reportIds, null);
            manageReportService.setStateNameForList(reports);
            reportIdReportMap = reports.stream().collect(Collectors.toMap(ManageReportEntity::getReportId, v -> v));
        }
        for (ManageReportTypeEntity type : types) {
            List<ManageReportTypeRelationEntity> relateReports = typeIdReportsMap.get(type.getTypeId());
            if (CollectionUtils.isNotEmpty(relateReports)) {
                List<ManageReportEntity> manageReports = new ArrayList<>();
                for (ManageReportTypeRelationEntity relation : relateReports) {
                    manageReports.add(reportIdReportMap.get(relation.getReportId()));
                }
                type.setManageReports(manageReports);
            }
        }
        return types;
    }

}

