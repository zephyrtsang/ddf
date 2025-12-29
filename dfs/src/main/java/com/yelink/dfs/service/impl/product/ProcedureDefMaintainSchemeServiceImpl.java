package com.yelink.dfs.service.impl.product;

import com.yelink.dfs.entity.maintain.MaintainSchemeEntity;
import com.yelink.dfs.entity.product.ProcedureDefMaintainSchemeEntity;
import com.yelink.dfs.mapper.product.ProcedureDefMaintainSchemeMapper;
import com.yelink.dfs.service.maintain.MaintainSchemeService;
import com.yelink.dfs.service.product.ProcedureDefMaintainSchemeService;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

/**
 * Service
 *
 * @author shiqidi
 */
@Service
public class ProcedureDefMaintainSchemeServiceImpl extends BaseProcedureDefServiceImpl<ProcedureDefMaintainSchemeMapper, ProcedureDefMaintainSchemeEntity> implements ProcedureDefMaintainSchemeService {

    @Resource
    @Lazy
    private MaintainSchemeService maintainSchemeService;
    @Override
    public void saveByProcedure(ProcedureDefMaintainSchemeEntity defModel, String procedureCode) {
        if(defModel == null || defModel.getMaintainId() == null) {
            super.removeByProcedureCode(procedureCode);
            return;
        }
        MaintainSchemeEntity maintainScheme = maintainSchemeService.getById(defModel.getMaintainId());
        if(maintainScheme != null) {
            defModel.setMaintainName(maintainScheme.getSchemeName());
            super.saveByProcedure(defModel, procedureCode);
        }
    }
    @Override
    public void updateByProcedure(ProcedureDefMaintainSchemeEntity defModel, String procedureCode) {
        if(defModel == null || defModel.getMaintainId() == null) {
            return;
        }
        MaintainSchemeEntity maintainScheme = maintainSchemeService.getById(defModel.getMaintainId());
        if(maintainScheme != null) {
            defModel.setMaintainName(maintainScheme.getSchemeName());
            super.updateByProcedure(defModel, procedureCode);
        }
    }

}
