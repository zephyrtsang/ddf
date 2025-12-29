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
import com.yelink.dfs.entity.product.ProcedureRelationWorkHoursEntity;
import com.yelink.dfs.service.impl.product.dto.CraftProcedureWorkHourExportDTO;
import com.yelink.dfs.service.impl.product.dto.CraftProcedureExportDTO;
import com.yelink.dfs.service.product.ProcedureRelationWorkHoursService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author idea
 */
@Slf4j
@ExcelHandle
public class CraftProcedureWorkHourExportHandler implements ExportHandler<CraftProcedureWorkHourExportDTO> {
    @Resource
    private ProcedureRelationWorkHoursService procedureRelationWorkHoursService;

    private static final String SHEET_NAME = "工序工时配置";

    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        //此处的sheetNo会被覆盖，为了兼容一个文件多sheet导出
        WriteSheet sheet = EasyExcelFactory.writerSheet(1, SHEET_NAME).head(CraftProcedureWorkHourExportDTO.class).build();
        context.setWriteSheet(sheet);
    }
    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("【{}】导出完成. {}", SHEET_NAME, StringUtils.isNotBlank(context.getFailMessage())? context.getFailMessage() : "");
    }

    @SuppressWarnings("unchecked")
    @Override
    public ExportPage<CraftProcedureWorkHourExportDTO> exportData(int startPage, int limit, DataExportParam param) {
        ExportPage<CraftProcedureWorkHourExportDTO> result = new ExportPage<>();
        try {
            List<CraftProcedureWorkHourExportDTO> excels = new ArrayList<>();
            List<CraftProcedureExportDTO> exports = (List<CraftProcedureExportDTO>)param.getParameters().get("craftProcedures");
            if(!CollectionUtils.isEmpty(exports)){
                //
                List<Integer> craftProcedureIds = exports.stream().map(CraftProcedureExportDTO::getCraftProcedureId).distinct().toList();
                List<ProcedureRelationWorkHoursEntity> allOriginData = procedureRelationWorkHoursService.lambdaQuery().in(ProcedureRelationWorkHoursEntity::getProcedureId, craftProcedureIds).list();
                Map<Integer, List<ProcedureRelationWorkHoursEntity>> procedureProcessGroup = allOriginData.stream().collect(Collectors.groupingBy(ProcedureRelationWorkHoursEntity::getProcedureId));
                // 构造数据
                for (CraftProcedureExportDTO craftProcedure : exports) {
                    List<ProcedureRelationWorkHoursEntity> originData = procedureProcessGroup.getOrDefault(craftProcedure.getCraftProcedureId(), Collections.emptyList());
                    if (!CollectionUtils.isEmpty(originData)) {
                        for (ProcedureRelationWorkHoursEntity temp : originData) {
                            excels.add(CraftProcedureWorkHourExportDTO.builder()
                                    .craftCode(craftProcedure.getCraftCode())
                                    .originCode(craftProcedure.getOriginCode())
                                    .craftProcedureName(craftProcedure.getProcedureName())
                                    .preparationTime(temp.getPreparationTime())
                                    .preparationTimeUnit(temp.getPreparationTimeUnit())
                                    .processingHours(temp.getProcessingHours())
                                    .processingHoursUnit(temp.getProcessingHoursUnit())
                                    .defaultTime(temp.getDefaultTime())
                                    .defaultTimeUnit(temp.getDefaultTimeUnit())
                                    .degreeOfDifficulty(temp.getDegreeOfDifficulty())
                                    .isCalculateStr(temp.getIsByWork() ? "是" : "否")
                                    .inputNum(temp.getInputNum())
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
