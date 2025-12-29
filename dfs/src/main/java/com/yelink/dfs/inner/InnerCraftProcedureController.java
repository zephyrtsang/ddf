package com.yelink.dfs.inner;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.CraftProcedureInspectControllerEntity;
import com.yelink.dfs.entity.product.ProcedureFileEntity;
import com.yelink.dfs.service.intelligentcreation.production.ProductionOrderProgressService;
import com.yelink.dfs.service.order.OrderWorkOrderService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.CraftProcedureInspectControllerService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfs.service.product.ProcedureControllerConfigService;
import com.yelink.dfs.service.product.ProcedureFileService;
import com.yelink.dfscommon.api.dfs.CraftProcedureInterface;
import com.yelink.dfscommon.dto.qms.CraftProcedureImpactAnalysisSelectDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.PageUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author sunwu
 * @Date 2022/9/1 20:21
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerCraftProcedureController implements CraftProcedureInterface {

    private final OrderWorkOrderService orderWorkOrderService;
    private final ProductionOrderProgressService productionOrderProgressService;
    private final CraftProcedureService craftProcedureService;
    private final ProcedureFileService procedureFileService;
    private final WorkOrderService workOrderService;
    private final ProcedureControllerConfigService procedureControllerConfigService;
    private final CraftProcedureInspectControllerService procedureInspectControllerService;
    private final CraftService craftService;

    @Override
    public ResponseData getCraftProcedureListByOrderId(String materialCode, Integer productOrderId) {
        List<WorkOrderEntity> workOrderEntities = orderWorkOrderService.listWorkOrdersByIdAndType(productOrderId, Constant.PRODUCT_ORDER);
        return ResponseData.success(productionOrderProgressService.getCraftProcedureList(materialCode, workOrderEntities));
    }

    @Override
    public ResponseData listCraftProcedureByMaterialCode(String materialCode) {
        List<CraftProcedureEntity> craftProcedures = craftProcedureService.listCraftProcedureByMaterialCode(materialCode);
        return ResponseData.success(craftProcedures);
    }

    @Override
    public ResponseData listCraftProcedureByProductOrderId(Integer productOrderId) {
        List<CraftProcedureEntity> craftProcedures = workOrderService.listCraftProcedureByProductOrderId(productOrderId);
        return ResponseData.success(craftProcedures);
    }

    @Override
    public ResponseData getCraftTree(Integer craftId) {
        return ResponseData.success(craftProcedureService.getCraftTree(craftId));
    }

    @Override
    public ResponseData getCraftProcedureList(Integer craftId) {
        return ResponseData.success(craftProcedureService.getProcedureList(craftId));
    }

    @Override
    public ResponseData getCraftProcedureById(Integer craftProcedureId) {
        CraftProcedureEntity craftProcedureEntity = craftProcedureService.getById(craftProcedureId);
        return ResponseData.success(craftProcedureEntity);
    }

    @Override
    public ResponseData getCraftProcedureByIds(List<Integer> craftProcedureIds) {
        List<CraftProcedureEntity> craftProcedureEntities = craftProcedureService.listByIds(craftProcedureIds);
        return ResponseData.success(craftProcedureEntities);
    }

    @Override
    public ResponseData listAppendixFile(Integer craftId, Integer craftProcedureId) {
        List<ProcedureFileEntity> list = procedureFileService.lambdaQuery()
                .eq(ProcedureFileEntity::getCraftId, craftId)
                .eq(ProcedureFileEntity::getProcedureId, craftProcedureId)
                .list();
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getLastProcedure(Integer craftId) {
        return ResponseData.success(craftProcedureService.getLastProcedure(craftId));
    }

    @Override
    public ResponseData getCraftProcedureListByFidAndWorkOrder(Integer fid, String workOrderNumber) {
        return ResponseData.success(craftProcedureService.getCraftProcedureListByFidAndWorkOrder(fid,workOrderNumber));
    }

    @Override
    public ResponseData getEntityByCraftProcedureId(Integer craftProcedureId) {
        return ResponseData.success(procedureControllerConfigService.getEntityByCraftProcedureId(craftProcedureId));
    }

    @Override
    public ResponseData getCraftProcedureBySchemeName(CraftProcedureImpactAnalysisSelectDTO selectDTO) {
        int current = selectDTO.getCurrent() == null ? 1 : selectDTO.getCurrent();
        int size = selectDTO.getSize() == null ? Integer.MAX_VALUE : selectDTO.getSize();
        // 找到通过模糊查询匹配的数据
        List<CraftProcedureInspectControllerEntity> controllerEntities = procedureInspectControllerService.lambdaQuery().like(CraftProcedureInspectControllerEntity::getInspectSchemeName, selectDTO.getQualityInspectionSchemeName()).list();
        List<CraftProcedureInspectControllerEntity> inspectControllerEntities = controllerEntities.stream().filter(o -> {
            List<String> inspectSchemeNames = Arrays.asList(o.getInspectSchemeName().split(Constant.SEP));
            return inspectSchemeNames.contains(selectDTO.getQualityInspectionSchemeName());
        }).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(inspectControllerEntities)) {
            return ResponseData.success(new Page<>());
        }
        // 分页展示
        List<Integer> craftProcedureIds = inspectControllerEntities.stream().map(CraftProcedureInspectControllerEntity::getCraftProcedureId).collect(Collectors.toList());
        List<CraftProcedureEntity> craftProcedureEntities = craftProcedureService.listByIds(craftProcedureIds);
        Page<CraftProcedureEntity> page = new Page<>(current, size, inspectControllerEntities.size());
        page.setRecords(PageUtil.startPage(craftProcedureEntities, current, size));

        List<Integer> craftIds = craftProcedureEntities.stream().map(CraftProcedureEntity::getCraftId).distinct().collect(Collectors.toList());
        Map<Integer, CraftEntity> craftMap = craftService.listByIds(craftIds).stream().collect(Collectors.toMap(CraftEntity::getCraftId, o -> o));
        craftProcedureEntities.forEach(o -> {
            o.setCraftCode(craftMap.get(o.getCraftId()).getCraftCode());
            o.setCraftName(craftMap.get(o.getCraftId()).getName());
            o.setMaterialCode(craftMap.get(o.getCraftId()).getMaterialCode());
        });
        return ResponseData.success(page);
    }

    @Override
    public ResponseData sortCraftProceduresLine(List<com.yelink.dfscommon.entity.dfs.CraftProcedureEntity> craftProcedures) {
        List<CraftProcedureEntity> list = JacksonUtil.convertArray(craftProcedures, CraftProcedureEntity.class);
        return ResponseData.success(craftProcedureService.sortCraftProceduresLine(list));
    }

    @Override
    public ResponseData getCraftProcedureByCraftIds(List<Integer> craftIds) {
        if(CollectionUtils.isEmpty(craftIds)) {
            return ResponseData.success(Collections.emptyList());
        }
        return ResponseData.success(craftProcedureService.lambdaQuery().in(CraftProcedureEntity::getCraftId, craftIds).list());
    }
}
