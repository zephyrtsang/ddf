package com.yelink.dfs.service.statement.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.statement.ManageReportTypeRelationEntity;
import com.yelink.dfs.mapper.statement.ManageReportTypeRelationMapper;
import com.yelink.dfs.service.statement.ManageReportTypeRelationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * 报表和类型关联表(DfsManageReportTypeRelation)表服务实现类
 *
 * @author makejava
 * @since 2024-08-16 11:26:59
 */
@Service
public class ManageReportTypeRelationServiceImpl extends ServiceImpl<ManageReportTypeRelationMapper, ManageReportTypeRelationEntity> implements ManageReportTypeRelationService {

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void reportTypeRelate(List<ManageReportTypeRelationEntity> reportTypeRelations) {
        for (ManageReportTypeRelationEntity relation : reportTypeRelations) {
            ManageReportTypeRelationEntity one = this.lambdaQuery()
                    .eq(ManageReportTypeRelationEntity::getReportId, relation.getReportId())
                    .eq(ManageReportTypeRelationEntity::getTypeId, relation.getTypeId())
                    .one();
            if (Objects.isNull(one)) {
                this.save(relation);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void removeReportTypeRelate(List<ManageReportTypeRelationEntity> reportTypeRelations) {
        for (ManageReportTypeRelationEntity relation : reportTypeRelations) {
            if (Objects.nonNull(relation.getReportId()) && Objects.nonNull(relation.getTypeId())) {
                this.lambdaUpdate()
                        .eq(ManageReportTypeRelationEntity::getReportId, relation.getReportId())
                        .eq(ManageReportTypeRelationEntity::getTypeId, relation.getTypeId())
                        .remove();
            }
        }
    }

    @Override
    public void removeReportTypeRelate(Integer reportId) {
        this.lambdaUpdate()
                .eq(ManageReportTypeRelationEntity::getReportId, reportId)
                .remove();
    }

}

