package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.product.CraftProcedureInspectMethodEnum;
import com.yelink.dfs.entity.common.VersionChangeCraftProcedureDTO;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.CraftProcedureInspectControllerEntity;
import com.yelink.dfs.mapper.product.CraftProcedureInspectControllerMapper;
import com.yelink.dfs.mapper.product.CraftProcedureMapper;
import com.yelink.dfs.service.common.VersionChangeRecordService;
import com.yelink.dfs.service.product.CraftProcedureInspectControllerService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.qms.InspectionsSchemeTypeEnum;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author shenzm
 * @Date 2022-09-21 10:40
 */
@Service
@AllArgsConstructor
public class CraftProcedureInspectControllerServiceImpl extends ServiceImpl<CraftProcedureInspectControllerMapper, CraftProcedureInspectControllerEntity> implements CraftProcedureInspectControllerService {

    @Resource
    private VersionChangeRecordService versionChangeRecordService;
    @Resource
    private CraftProcedureMapper craftProcedureMapper;

    @Override
    public List<CraftProcedureInspectControllerEntity> getCraftProcedureInspectControllerById(Integer craftProcedureId) {
        List<CraftProcedureInspectControllerEntity> inspectControllerEntities = this.lambdaQuery().eq(CraftProcedureInspectControllerEntity::getCraftProcedureId, craftProcedureId).list();
        for (CraftProcedureInspectControllerEntity inspectControllerEntity : inspectControllerEntities) {
            // 获取检验控制方式
            if (StringUtils.isNotBlank(inspectControllerEntity.getInspectMethodCode())) {
                List<String> inspectMethodCodes = Arrays.asList(inspectControllerEntity.getInspectMethodCode().split(Constant.SEP));
                String inspectMethodNames = inspectMethodCodes.stream().map(CraftProcedureInspectMethodEnum::getNameByCode).collect(Collectors.joining(Constant.SEP));
                inspectControllerEntity.setInspectMethodName(inspectMethodNames);
            }
        }
        return inspectControllerEntities;
    }

    @Override
    public void saveConfig(Integer craftProcedureId) {
        CraftProcedureEntity craftProcedureEntity = craftProcedureMapper.selectById(craftProcedureId);
        if (craftProcedureEntity == null) {
            throw new ResponseException("找不到对应工艺工序");
        }
        List<CraftProcedureInspectControllerEntity> list = new ArrayList<>();
        // 获取检验类型
        List<String> inspectSchemeTypeNames = InspectionsSchemeTypeEnum.getNames();
        for (String inspectSchemeTypeName : inspectSchemeTypeNames) {
            CraftProcedureInspectControllerEntity build = CraftProcedureInspectControllerEntity.builder()
                    .craftId(craftProcedureEntity.getCraftId())
                    .craftProcedureId(craftProcedureId)
                    .inspectTypeCode(InspectionsSchemeTypeEnum.getCodeByName(inspectSchemeTypeName))
                    .inspectTypeName(inspectSchemeTypeName)
                    .build();
            list.add(build);
        }
        this.saveBatch(list);
    }

    @Override
    public void updateCraftProcedureInspectController(List<CraftProcedureInspectControllerEntity> list) {
        // 不能只绑定检验方式或者只绑定检验方案
        for (CraftProcedureInspectControllerEntity controllerEntity : list) {
            if (StringUtils.isNotBlank(controllerEntity.getInspectMethodCode()) && StringUtils.isBlank(controllerEntity.getInspectSchemeName())) {
                throw new ResponseException(RespCodeEnum.CRAFT_PROCEDURE_NEED_BIND_INSPECTION_SCHEME_AND_METHOD);
            }
        }
        this.updateBatchById(list);
        if(!CollectionUtils.isEmpty(list)) {
            versionChangeRecordService.changeVersionCraftProcedure(VersionChangeCraftProcedureDTO.builder()
                    .description("检验方案 - 更新")
                    .craftProcedureId(list.get(0).getCraftProcedureId())
                    .build()
            );
        }
    }
}
