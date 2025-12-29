package com.yelink.dfs.service.impl.product.export;

import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.DictTypeEnum;
import com.yelink.dfs.constant.product.InspectComparatorEnum;
import com.yelink.dfs.constant.product.InspectDefectJudgeEnum;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.defect.BaseTypeService;
import com.yelink.dfs.service.impl.product.dto.CraftProcedureExportDTO;
import com.yelink.dfs.service.impl.product.dto.CraftProcedureInspectExportDTO;
import com.yelink.dfs.service.product.ProcedureInspectionConfigService;
import com.yelink.dfscommon.constant.WhetherEnum;
import com.yelink.dfscommon.constant.dfs.code.DataTypeEnum;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author idea
 */
@Slf4j
@ExcelHandle
public class CraftProcedureInspectExportHandler implements ExportHandler<CraftProcedureInspectExportDTO> {
    @Resource
    private BaseTypeService baseTypeService;
    @Resource
    private ProcedureInspectionConfigService procedureInspectionConfigService;
    @Resource
    private DictService dictService;

    private static final String SHEET_NAME = "工序检验配置";

    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        //此处的sheetNo会被覆盖，为了兼容一个文件多sheet导出
        WriteSheet sheet = EasyExcelFactory.writerSheet(1, SHEET_NAME).head(CraftProcedureInspectExportDTO.class).build();
        context.setWriteSheet(sheet);
    }
    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("【{}】导出完成. {}", SHEET_NAME, StringUtils.isNotBlank(context.getFailMessage())? context.getFailMessage() : "");
    }

    @SuppressWarnings("unchecked")
    @Override
    public ExportPage<CraftProcedureInspectExportDTO> exportData(int startPage, int limit, DataExportParam param) {
        ExportPage<CraftProcedureInspectExportDTO> result = new ExportPage<>();
        try {
            List<CraftProcedureInspectExportDTO> excels = new ArrayList<>();
            List<CraftProcedureExportDTO> exports = (List<CraftProcedureExportDTO>)param.getParameters().get("craftProcedures");
            if(!CollectionUtils.isEmpty(exports)){
                List<TypeEnumDTO> types = baseTypeService.getTypeList(DictTypeEnum.PROCEDURE_INSPECTION_ITEM_TYPE.getType(), null);
                Map<String, String> typeCodeNameMap = types.stream().filter(e -> StringUtils.isNotBlank(e.getName()) && StringUtils.isNotBlank(e.getCode()))
                        .collect(Collectors.toMap(TypeEnumDTO::getCode, TypeEnumDTO::getName, (v1, v2) -> v1));
                // 检验项目组
                List<TypeEnumDTO> groupList = baseTypeService.getTypeList(DictTypeEnum.PROCEDURE_INSPECTION_GROUP.getType(), null);
                Map<String, String> groupNameMap = groupList.stream().filter(e -> StringUtils.isNotBlank(e.getName()) && StringUtils.isNotBlank(e.getCode()))
                        .collect(Collectors.toMap(TypeEnumDTO::getCode, TypeEnumDTO::getName, (v1, v2) -> v1));
                //
                List<Integer> craftProcedureIds = exports.stream().map(CraftProcedureExportDTO::getCraftProcedureId).distinct().toList();
                List<ProcedureInspectionConfigEntity> allOriginData = procedureInspectionConfigService.lambdaQuery().in(ProcedureInspectionConfigEntity::getCraftProcedureId, craftProcedureIds).list();

                // 批量查询单位名称
                Map<Integer, String> unitIdNameMap = getUnitNameMap(allOriginData);

                Map<Integer, List<ProcedureInspectionConfigEntity>> procedureProcessGroup = allOriginData.stream().collect(Collectors.groupingBy(ProcedureInspectionConfigEntity::getCraftProcedureId));
                // 构造数据
                for (CraftProcedureExportDTO craftProcedure : exports) {
                    List<ProcedureInspectionConfigEntity> originData = procedureProcessGroup.getOrDefault(craftProcedure.getCraftProcedureId(), Collections.emptyList());
                    if (!CollectionUtils.isEmpty(originData)) {
                        for (ProcedureInspectionConfigEntity temp : originData) {
                            if (StringUtils.isNotBlank(temp.getInspectType())) {
                                String[] inspectTypeCodes = temp.getInspectType().split(Constant.SEP);
                                String inspectTypeNames = Arrays.stream(inspectTypeCodes).map(typeCodeNameMap::get).collect(Collectors.joining(Constant.SEP));
                                temp.setInspectTypeName(inspectTypeNames);
                            }
                            // 获取单位名称
                            String unitName = getUnitName(temp.getUnit(), unitIdNameMap);

                            excels.add(CraftProcedureInspectExportDTO.builder()
                                    .craftCode(craftProcedure.getCraftCode())
                                    .originCode(craftProcedure.getOriginCode())
                                    .craftProcedureName(craftProcedure.getProcedureName())
                                    .inspectionCode(temp.getInspectionCode())
                                    .inspectionName(temp.getInspectionName())
                                    .inspectionStandard(temp.getInspectionStandard())
                                    .description(temp.getDescription())
                                    .dataType(DataTypeEnum.getNameByCode(temp.getDataType()))
                                    .comparatorName(InspectComparatorEnum.getNameByCode(temp.getComparator()))
                                    .standardValue(temp.getStandardValue())
                                    .upperLimit(temp.getUpperLimit())
                                    .downLimit(temp.getDownLimit())
                                    .defaultValue(temp.getDefaultValue())
                                    .inspectTypeNames(temp.getInspectTypeName())
                                    .ngControllerStr(WhetherEnum.getNameByCode(temp.getNgController()))
                                    .valueCheckStr(WhetherEnum.getNameByCode(temp.getValueCheck()))
                                    .resultUpdateStr(getResultUpdateStr(temp.getResultUpdate()))
                                    .isDefectStr(WhetherEnum.getNameByCode(temp.getIsDefect()))
                                    .defectJudgeTypeStr(InspectDefectJudgeEnum.getNameByCode(temp.getDefectJudgeType()))
                                    .unit(unitName)
                                    .inspectionInstrument(temp.getInspectionInstrument())
                                    .groupName(groupNameMap.get(temp.getGroupCode()))
                                    .build());
                        }
                    }
                }
            }
            result.setTotal((long) excels.size());
            result.setCurrent((long) startPage);
            result.setSize((long) limit);
            result.setRecords(excels);
        } catch (Exception e) {
            log.error("【{}】导出异常", SHEET_NAME, e);
        }
        return result;
    }

    /**
     * 批量查询单位ID对应的单位名称
     * @param allOriginData 所有检验配置数据
     * @return 单位ID到单位名称的映射
     */
    private Map<Integer, String> getUnitNameMap(List<ProcedureInspectionConfigEntity> allOriginData) {
        // 收集所有的单位ID
        Set<Integer> unitIds = allOriginData.stream()
                .map(ProcedureInspectionConfigEntity::getUnit)
                .filter(StringUtils::isNotBlank)
                .map(unitStr -> {
                    try {
                        return Integer.parseInt(unitStr);
                    } catch (NumberFormatException e) {
                        log.warn("单位ID格式错误: {}", unitStr);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (CollectionUtils.isEmpty(unitIds)) {
            return Collections.emptyMap();
        }

        // 批量查询单位信息
        List<DictEntity> dictEntities = dictService.lambdaQuery()
                .in(DictEntity::getId, unitIds)
                .list();

        // 构建ID到名称的映射
        return dictEntities.stream()
                .collect(Collectors.toMap(DictEntity::getId, DictEntity::getName, (v1, v2) -> v1));
    }

    /**
     * 根据单位ID获取单位名称
     * @param unitId 单位ID（String类型）
     * @param unitIdNameMap 单位ID到名称的映射
     * @return 单位名称，如果找不到则返回原ID
     */
    private String getUnitName(String unitId, Map<Integer, String> unitIdNameMap) {
        if (StringUtils.isBlank(unitId)) {
            return null;
        }

        try {
            Integer id = Integer.parseInt(unitId);
            return unitIdNameMap.getOrDefault(id, unitId);
        } catch (NumberFormatException e) {
            log.warn("单位ID格式错误: {}", unitId);
            return unitId;
        }
    }

    public String getResultUpdateStr(Boolean resultUpdate) {
        if(resultUpdate == null) {
            return null;
        }
        return resultUpdate? Constant.ARTIFICIAL_JUDGE : Constant.AUTO_JUDGE;
    }
}
