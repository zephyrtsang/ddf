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
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.product.ProcessParameterConfigEntity;
import com.yelink.dfs.service.impl.product.dto.CraftProcedureExportDTO;
import com.yelink.dfs.service.impl.product.dto.CraftProcedureParameterExportDTO;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.product.ProcessParameterConfigService;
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
public class CraftProcedureParamterExportHandler implements ExportHandler<CraftProcedureParameterExportDTO> {
    @Resource
    private ProcessParameterConfigService processParameterConfigService;
    @Resource
    private ModelService modelService;

    private static final String SHEET_NAME = "工序参数配置";

    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        //此处的sheetNo会被覆盖，为了兼容一个文件多sheet导出
        WriteSheet sheet = EasyExcelFactory.writerSheet(1, SHEET_NAME).head(CraftProcedureParameterExportDTO.class).build();
        context.setWriteSheet(sheet);
    }
    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("【{}】导出完成. {}", SHEET_NAME, StringUtils.isNotBlank(context.getFailMessage())? context.getFailMessage() : "");
    }

    @SuppressWarnings("unchecked")
    @Override
    public ExportPage<CraftProcedureParameterExportDTO> exportData(int startPage, int limit, DataExportParam param) {
        ExportPage<CraftProcedureParameterExportDTO> result = new ExportPage<>();
        try {
            List<CraftProcedureParameterExportDTO> excels = new ArrayList<>();
            List<CraftProcedureExportDTO> exports = (List<CraftProcedureExportDTO>)param.getParameters().get("craftProcedures");
            if(!CollectionUtils.isEmpty(exports)){
                //
                List<Integer> craftProcedureIds = exports.stream().map(CraftProcedureExportDTO::getCraftProcedureId).distinct().toList();
                List<ProcessParameterConfigEntity> allOriginData = processParameterConfigService.lambdaQuery().in(ProcessParameterConfigEntity::getCraftProcedureId, craftProcedureIds).list();
                //
                List<Integer> modelIds = allOriginData.stream().map(ProcessParameterConfigEntity::getDeviceModelId).distinct().toList();
                Map<Integer, ModelEntity> modelIdMap = modelService.getModelIdMap(modelIds);

                Map<Integer, List<ProcessParameterConfigEntity>> procedureProcessGroup = allOriginData.stream().collect(Collectors.groupingBy(ProcessParameterConfigEntity::getCraftProcedureId));
                // 构造数据
                for (CraftProcedureExportDTO craftProcedure : exports) {
                    List<ProcessParameterConfigEntity> originData = procedureProcessGroup.getOrDefault(craftProcedure.getCraftProcedureId(), Collections.emptyList());
                    if (!CollectionUtils.isEmpty(originData)) {
                        for (ProcessParameterConfigEntity temp : originData) {
                            ModelEntity deviceModel = modelIdMap.get(temp.getDeviceModelId());
                            excels.add(CraftProcedureParameterExportDTO.builder()
                                    .craftCode(craftProcedure.getCraftCode())
                                    .originCode(craftProcedure.getOriginCode())
                                    .craftProcedureName(craftProcedure.getProcedureName())
                                    .parameterCoding(temp.getParameterCoding())
                                    .parameterName(temp.getParameterName())
                                    .parameterValue(temp.getParameterValue())
                                    .unit(temp.getUnit())
                                    .remark(temp.getRemark())
                                    .referenceLower(temp.getReferenceLower())
                                    .referenceUpper(temp.getReferenceUpper())
                                    .deviceModelName(Optional.ofNullable(deviceModel).map(ModelEntity::getName).orElse(null))
                                    .build());
                        }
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
