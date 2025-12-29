package com.yelink.dfs.service.impl.code;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.code.CodeReportEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.ShowExtraNameDTO;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.reporter.dto.CodeReportAccessDTO;
import com.yelink.dfs.entity.reporter.dto.CodeReportGroupVO;
import com.yelink.dfs.mapper.code.CodeReportMapper;
import com.yelink.dfs.service.code.CodeReportService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.user.SysUserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
@Slf4j
@Service
public class CodeReportServiceImpl extends ServiceImpl<CodeReportMapper, CodeReportEntity> implements CodeReportService {

    @Lazy
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private SysUserService sysUserService;
    @Lazy
    @Resource
    private CraftProcedureService craftProcedureService;
    @Lazy
    @Resource
    private ProductionLineService productionLineService;
    @Resource
    private FacilitiesService facilitiesService;

    @Override
    public Map<String, Integer> accessQuantityMap(List<String> relationNumbers) {
        if(CollUtil.isEmpty(relationNumbers)) {
            return Collections.emptyMap();
        }
        List<CodeReportGroupVO> vos = this.baseMapper.accessQuantityMap(
                CodeReportAccessDTO.builder()
                        .relationNumbers(relationNumbers)
                        .isFirstUnqualified(false)
                        .build()
        );
        return vos.stream().collect(Collectors.toMap(CodeReportGroupVO::getRelationNumber, CodeReportGroupVO::getTotal));
    }

    @Override
    public Map<String, Integer> accessQuantityMap(CodeReportAccessDTO dto) {
        if(CollUtil.isEmpty(dto.getRelationNumbers())) {
            return Collections.emptyMap();
        }
        List<CodeReportGroupVO> vos = this.baseMapper.accessQuantityMap(dto);
        return vos.stream().collect(Collectors.toMap(CodeReportGroupVO::getRelationNumber, CodeReportGroupVO::getTotal));
    }

    @Override
    public void setAdditionInfo(List<CodeReportEntity> records, List<String> queryAddition) {
        if (CollectionUtils.isEmpty(records) || CollectionUtils.isEmpty(queryAddition)) {
            return;
        }
        // 工艺工序
        Map<Integer, CraftProcedureEntity> craftProcedureMap = new HashMap<>();
        List<Integer> reportProdureIds = records.stream().map(CodeReportEntity::getReportProdureId).filter(Objects::nonNull).distinct().toList();
        if (CollectionUtils.isNotEmpty(reportProdureIds)) {
            craftProcedureMap = craftProcedureService.listByIds(reportProdureIds)
                    .stream().collect(Collectors.toMap(CraftProcedureEntity::getId, o -> o));
        }
        // 操作员
        Set<String> userNames = records.stream().map(CodeReportEntity::getReportBy).filter(Objects::nonNull).collect(Collectors.toSet());
        userNames.addAll(records.stream().map(CodeReportEntity::getUnqualifiedBy).filter(Objects::nonNull).collect(Collectors.toSet()));
        Map<String, String> userNickMap = sysUserService.getUserNameNickMap2(userNames);
        // 制作单元
        Map<Integer, ProductionLineEntity> lineMap = new HashMap<>();
        List<Integer> lineIds = records.stream().map(CodeReportEntity::getLineId).filter(Objects::nonNull).distinct().toList();
        if (CollectionUtils.isNotEmpty(lineIds)) {
            lineMap = productionLineService.listByIds(lineIds)
                    .stream().collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, o -> o));
        }
        // 工位
        Map<Integer, FacilitiesEntity> facMap = new HashMap<>();
        List<Integer> reportFacIds = records.stream().map(CodeReportEntity::getReportFacId).filter(Objects::nonNull).distinct().toList();
        if (CollectionUtils.isNotEmpty(reportFacIds)) {
            facMap = facilitiesService.listByIds(reportFacIds)
                    .stream().collect(Collectors.toMap(FacilitiesEntity::getFid, o -> o));
        }
        Map<String, WorkOrderEntity> workOrderMap = new HashMap<>();
        // 工单
        if (queryAddition.contains("workOrderEntity")) {
            Set<String> workOrderNumbers = records.stream().map(CodeReportEntity::getRelationNumber).collect(Collectors.toSet());
            List<WorkOrderEntity> workOrderEntities = workOrderService.simpleList(workOrderNumbers);
            ShowExtraNameDTO showExtraNameDTO = ShowExtraNameDTO.builder().workCenterType(true).build();
            if (queryAddition.contains("materialFields")) {
                showExtraNameDTO.setMaterial(true);
            }
            workOrderService.showWorkOrdersExtraName(workOrderEntities, showExtraNameDTO);
            workOrderMap = workOrderEntities.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, o -> o));
        }

        for (CodeReportEntity record : records) {
            record.setCraftProcedureName(craftProcedureMap.get(record.getReportProdureId()) == null ? null : craftProcedureMap.get(record.getReportProdureId()).getProcedureName());
            record.setReportByName(userNickMap.get(record.getReportBy()));
            record.setUnqualifiedByName(userNickMap.get(record.getUnqualifiedBy()));
            record.setProductionBasicUnitName(lineMap.get(record.getLineId()) == null ? null : lineMap.get(record.getLineId()).getName());
            record.setFname(facMap.get(record.getReportFacId()) == null ? null : facMap.get(record.getReportFacId()).getFname());
            record.setWorkOrderEntity(workOrderMap.get(record.getRelationNumber()));
        }
    }
}
