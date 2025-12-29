package com.yelink.dfs.service.impl.product;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.entity.product.ProcedureDefInspectControllerEntity;
import com.yelink.dfs.mapper.product.ProcedureDefInspectControllerMapper;
import com.yelink.dfs.service.product.ProcedureDefInspectControllerService;
import com.yelink.dfscommon.constant.qms.InspectionsSchemeTypeEnum;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author shiqidi
 */
@Service
public class ProcedureDefInspectControllerServiceImpl extends BaseProcedureDefServiceImpl<ProcedureDefInspectControllerMapper, ProcedureDefInspectControllerEntity> implements ProcedureDefInspectControllerService {

    private static final List<ProcedureDefInspectControllerEntity> DEFAULT_DEFS = Arrays.stream(InspectionsSchemeTypeEnum.values())
            .map(e -> ProcedureDefInspectControllerEntity.builder()
                    .inspectTypeCode(e.getCode())
                    .inspectTypeName(e.getName())
                    .build()
            ).collect(Collectors.toList());
    @Override
    public void saveListByProcedure(List<ProcedureDefInspectControllerEntity> defModels, String procedureCode) {
        super.saveListByProcedure(getSaver(defModels), procedureCode);
    }



    @Override
    public void updateListByProcedure(List<ProcedureDefInspectControllerEntity> defModels, String procedureCode) {
        super.updateListByProcedure(getSaver(defModels), procedureCode);
    }

    private List<ProcedureDefInspectControllerEntity> getSaver(List<ProcedureDefInspectControllerEntity> defModels) {
        if(CollUtil.isEmpty(defModels)) {
            return DEFAULT_DEFS;
        }
        Map<Integer, ProcedureDefInspectControllerEntity> codeTypeMap = defModels.stream().collect(Collectors.toMap(ProcedureDefInspectControllerEntity::getInspectTypeCode, Function.identity(), (v1, v2) -> v1));
        List<ProcedureDefInspectControllerEntity> saver = new ArrayList<>();
        for (ProcedureDefInspectControllerEntity defaultDef : DEFAULT_DEFS) {
            saver.add(codeTypeMap.getOrDefault(defaultDef.getInspectTypeCode(), defaultDef));
        }
        return saver;
    }

}
