package com.yelink.dfs.service.impl.product;

import com.yelink.dfs.entity.defect.DefectSchemeEntity;
import com.yelink.dfs.entity.product.ProcedureDefDefectSchemeEntity;
import com.yelink.dfs.mapper.product.ProcedureDefDefectSchemeMapper;
import com.yelink.dfs.service.defect.DefectSchemeService;
import com.yelink.dfs.service.product.ProcedureDefDefectSchemeService;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

/**
 * Service
 *
 * @author shiqidi
 */
@Service
public class ProcedureDefDefectSchemeServiceImpl extends BaseProcedureDefServiceImpl<ProcedureDefDefectSchemeMapper, ProcedureDefDefectSchemeEntity> implements ProcedureDefDefectSchemeService {

    @Resource
    @Lazy
    private DefectSchemeService defectSchemeService;
    @Override
    public void saveByProcedure(ProcedureDefDefectSchemeEntity defModel, String procedureCode) {
        if(defModel == null || defModel.getSchemeId() == null) {
            return;
        }
        DefectSchemeEntity defectScheme = defectSchemeService.getById(defModel.getSchemeId());
        if(defectScheme != null) {
            defModel.setSchemeName(defectScheme.getSchemeName());
            super.saveByProcedure(defModel, procedureCode);
        }
    }
    @Override
    public void updateByProcedure(ProcedureDefDefectSchemeEntity defModel, String procedureCode) {
        if(defModel == null || defModel.getSchemeId() == null) {
            super.removeByProcedureCode(procedureCode);
            return;
        }
        DefectSchemeEntity defectScheme = defectSchemeService.getById(defModel.getSchemeId());
        if(defectScheme != null) {
            defModel.setSchemeName(defectScheme.getSchemeName());
            super.updateByProcedure(defModel, procedureCode);
        }
    }

}
