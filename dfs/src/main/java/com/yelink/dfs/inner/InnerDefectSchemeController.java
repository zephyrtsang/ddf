package com.yelink.dfs.inner;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.entity.defect.DefectSchemeEntity;
import com.yelink.dfs.entity.product.ProcedureDefectSchemeEntity;
import com.yelink.dfs.service.defect.DefectSchemeService;
import com.yelink.dfs.service.product.ProcedureDefectSchemeService;
import com.yelink.dfscommon.api.dfs.DefectSchemeInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.vo.DefectSchemeVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author idea
 */
@RestController
@Slf4j
public class InnerDefectSchemeController implements DefectSchemeInterface {
    @Resource
    private ProcedureDefectSchemeService procedureDefectSchemeService;

    @Resource
    private DefectSchemeService defectSchemeService;


    @Override
    public ResponseData listByCraftProcedureIds(List<Integer> craftProcedureIds) {
        if(CollUtil.isEmpty(craftProcedureIds)) {
            return ResponseData.success(Collections.emptyList());
        }
        // 查工艺工序-质检方案关联
        List<ProcedureDefectSchemeEntity> procedureDefectSchemes = procedureDefectSchemeService.lambdaQuery()
                .in(ProcedureDefectSchemeEntity::getProcedureId, craftProcedureIds)
                .list();
        List<Integer> schemeIds = procedureDefectSchemes.stream().map(ProcedureDefectSchemeEntity::getSchemeId).collect(Collectors.toList());
        if(CollUtil.isEmpty(schemeIds)) {
            return ResponseData.success(Collections.emptyList());
        }
        // 查质检方案
        List<DefectSchemeEntity> defectSchemeEntities = defectSchemeService.listByIds(schemeIds);
        List<DefectSchemeVO> result = JacksonUtil.convertArray(defectSchemeEntities, DefectSchemeVO.class);
        return ResponseData.success(result);
    }

    @Override
    public ResponseData defectSchemeDetail(Integer schemeId) {
        DefectSchemeEntity entity = defectSchemeService.getSchemeDetail(schemeId);
        DefectSchemeVO result = JacksonUtil.convertObject(entity, DefectSchemeVO.class);
        return ResponseData.success(result);
    }
}
