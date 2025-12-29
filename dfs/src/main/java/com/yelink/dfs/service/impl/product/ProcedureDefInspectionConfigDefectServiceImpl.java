package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.product.ProcedureDefInspectionConfigDefectEntity;
import com.yelink.dfs.entity.product.ProcedureDefInspectionConfigEntity;
import com.yelink.dfs.mapper.product.ProcedureDefInspectionConfigDefectMapper;
import com.yelink.dfs.service.product.ProcedureDefInspectionConfigDefectService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-03-24 10:40
 */
@Slf4j
@Service
@AllArgsConstructor
public class ProcedureDefInspectionConfigDefectServiceImpl extends ServiceImpl<ProcedureDefInspectionConfigDefectMapper, ProcedureDefInspectionConfigDefectEntity> implements ProcedureDefInspectionConfigDefectService {

    @Override
    public void updateDefectEntities(String procedureCode, List<ProcedureDefInspectionConfigEntity> inspectionConfigEntities) {
        // 删除旧数据
        this.lambdaUpdate().eq(ProcedureDefInspectionConfigDefectEntity::getProcedureCode, procedureCode).remove();
        if (CollectionUtils.isEmpty(inspectionConfigEntities)) {
            return;
        }
        List<ProcedureDefInspectionConfigDefectEntity> list = new ArrayList<>();
        for (ProcedureDefInspectionConfigEntity inspectionConfigEntity : inspectionConfigEntities) {
            List<ProcedureDefInspectionConfigDefectEntity> defectEntities = inspectionConfigEntity.getDefectEntities();
            if (CollectionUtils.isEmpty(defectEntities)) {
                continue;
            }
            for (ProcedureDefInspectionConfigDefectEntity defectEntity : defectEntities) {
                defectEntity.setId(null);
                defectEntity.setProcedureCode(procedureCode);
                defectEntity.setInspectionConfigId(inspectionConfigEntity.getId());
            }
            list.addAll(defectEntities);
        }
        // 保存新数据
        this.saveBatch(list);
    }
}
