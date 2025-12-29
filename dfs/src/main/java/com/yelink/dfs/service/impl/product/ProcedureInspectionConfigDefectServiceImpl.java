package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.mapper.product.ProcedureInspectionConfigDefectMapper;
import com.yelink.dfs.service.product.ProcedureInspectionConfigDefectService;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigDefectEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-03-24 10:40
 */
@Slf4j
@Service
@AllArgsConstructor
public class ProcedureInspectionConfigDefectServiceImpl extends ServiceImpl<ProcedureInspectionConfigDefectMapper, ProcedureInspectionConfigDefectEntity> implements ProcedureInspectionConfigDefectService {

    @Override
    public void updateDefectEntities(List<ProcedureInspectionConfigEntity> configEntities) {
        if (CollectionUtils.isEmpty(configEntities)) {
            return;
        }
        // 删除旧数据
        List<Integer> configIds = configEntities.stream().map(ProcedureInspectionConfigEntity::getId).collect(Collectors.toList());
        this.lambdaUpdate().in(ProcedureInspectionConfigDefectEntity::getInspectionConfigId, configIds).remove();
        List<ProcedureInspectionConfigDefectEntity> list = new ArrayList<>();
        for (ProcedureInspectionConfigEntity configEntity : configEntities) {
            List<ProcedureInspectionConfigDefectEntity> defectEntities = configEntity.getDefectEntities();
            if (CollectionUtils.isEmpty(defectEntities)) {
                continue;
            }
            for (ProcedureInspectionConfigDefectEntity defectEntity : defectEntities) {
                defectEntity.setId(null);
                defectEntity.setCraftProcedureId(configEntity.getCraftProcedureId());
                defectEntity.setInspectionConfigId(configEntity.getId());
            }
            list.addAll(defectEntities);
        }
        // 保存新数据
        this.saveBatch(list);
    }
}