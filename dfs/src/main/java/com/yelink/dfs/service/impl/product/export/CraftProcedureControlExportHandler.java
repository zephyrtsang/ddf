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
import com.yelink.dfs.constant.product.ControlItemEnum;
import com.yelink.dfs.constant.product.TimeoutThresholdTypeEnum;
import com.yelink.dfs.entity.product.ProcedureControllerConfigEntity;
import com.yelink.dfs.service.impl.product.dto.CraftProcedureControlExportDTO;
import com.yelink.dfs.service.impl.product.dto.CraftProcedureExportDTO;
import com.yelink.dfs.service.product.ProcedureControllerConfigService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author idea
 */
@Slf4j
@ExcelHandle
public class CraftProcedureControlExportHandler implements ExportHandler<CraftProcedureControlExportDTO> {
    @Resource
    private ProcedureControllerConfigService procedureControllerConfigService;

    private static final String SHEET_NAME = "工序控制配置";

    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        //此处的sheetNo会被覆盖，为了兼容一个文件多sheet导出
        WriteSheet sheet = EasyExcelFactory.writerSheet(1, SHEET_NAME).head(CraftProcedureControlExportDTO.class).build();
        context.setWriteSheet(sheet);
    }
    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("【{}】导出完成. {}", SHEET_NAME, StringUtils.isNotBlank(context.getFailMessage())? context.getFailMessage() : "");
    }

    @SuppressWarnings("unchecked")
    @Override
    public ExportPage<CraftProcedureControlExportDTO> exportData(int startPage, int limit, DataExportParam param) {
        ExportPage<CraftProcedureControlExportDTO> result = new ExportPage<>();
        try {
            List<CraftProcedureControlExportDTO> excels = new ArrayList<>();
            List<CraftProcedureExportDTO> exports = (List<CraftProcedureExportDTO>)param.getParameters().get("craftProcedures");
            if(!CollectionUtils.isEmpty(exports)){
                //
                List<Integer> craftProcedureIds = exports.stream().map(CraftProcedureExportDTO::getCraftProcedureId).distinct().toList();
                List<ProcedureControllerConfigEntity> allOriginData = procedureControllerConfigService.lambdaQuery().in(ProcedureControllerConfigEntity::getCraftProcedureId, craftProcedureIds).list();
                Map<Integer, ProcedureControllerConfigEntity> procedureProcessMap = allOriginData.stream()
                        .collect(Collectors.toMap(ProcedureControllerConfigEntity::getCraftProcedureId, Function.identity(), (v1, v2) -> v1));
                // 构造数据
                for (CraftProcedureExportDTO craftProcedure : exports) {
                    ProcedureControllerConfigEntity temp = procedureProcessMap.get(craftProcedure.getCraftProcedureId());
                    if (temp != null) {
                        List<String> tempProcedureInspects = new ArrayList<>();
                        if (temp.getJumpStationCheck()) {
                            tempProcedureInspects.add(ControlItemEnum.JUMP_STATION_CHECK.getName());
                        }
                        if (temp.getReformCheck()) {
                            tempProcedureInspects.add(ControlItemEnum.REFORM_CHECK.getName());
                        }
                        if (temp.getMaterialCheck()) {
                            tempProcedureInspects.add(ControlItemEnum.MATERIAL_CHECK.getName());
                        }
                        if (temp.getProductionCheck()) {
                            tempProcedureInspects.add(ControlItemEnum.PRODUCTION_CHECK.getName());
                        }
                        excels.add(CraftProcedureControlExportDTO.builder()
                                .craftCode(craftProcedure.getCraftCode())
                                .originCode(craftProcedure.getOriginCode())
                                .craftProcedureName(craftProcedure.getProcedureName())
                                //.flowTimeoutThresholdConfUnitTypeName(TimeoutThresholdTypeEnum.getCodeByName(temp.getFlowTimeoutThresholdConfigurationUnitType()))
                                .flowTimeoutThresholdConfUnitTypeName(TimeoutThresholdTypeEnum.getNameByCode(temp.getFlowTimeoutThresholdConfigurationUnitType()))
                                .flowTimeoutThresholdConf(temp.getFlowTimeoutThresholdConfiguration())
                                //.productTimeoutThresholdConfUnitTypeName(TimeoutThresholdTypeEnum.getCodeByName(temp.getProductionTimeoutThresholdConfigurationUnit()))
                                .productTimeoutThresholdConfUnitTypeName(TimeoutThresholdTypeEnum.getNameByCode(temp.getProductionTimeoutThresholdConfigurationUnit()))
                                .productTimeoutThresholdConf(temp.getProductionTimeoutThresholdConfiguration())
                                .standardCirculationDurationTypeName(temp.getStandardCirculationDurationTypeName())
                                .standardCirculationDuration(temp.getStandardCirculationDuration())
                                .maxFailCount(temp.getMaxFailCount())
                                .conversionFactor(temp.getConversionFactor())
                                .procedureInspect(String.join(Constant.SEP, tempProcedureInspects))
                                .coefficient(temp.getCoefficient())
                                .build());
                    }
                }
            }
            result.setTotal((long) excels.size());
            result.setCurrent((long) startPage);
            result.setSize((long) limit);
            result.setRecords(excels);
        }catch (Exception e){
            log.error("【{}】导出异常", SHEET_NAME, e);
        }
        return result;
    }
}
