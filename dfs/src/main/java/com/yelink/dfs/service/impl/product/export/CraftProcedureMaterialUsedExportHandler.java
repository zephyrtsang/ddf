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
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.ProcedureMaterialUsedEntity;
import com.yelink.dfs.service.common.config.FormFieldRuleConfigService;
import com.yelink.dfs.service.impl.product.dto.CraftProcedureExportDTO;
import com.yelink.dfs.service.impl.product.dto.CraftProcedureMaterialUsedExportDTO;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.ProcedureMaterialUsedService;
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
public class CraftProcedureMaterialUsedExportHandler implements ExportHandler<CraftProcedureMaterialUsedExportDTO> {
    @Resource
    private ProcedureMaterialUsedService procedureMaterialUsedService;
    @Resource
    private CraftProcedureService craftProcedureService;

    private static final String SHEET_NAME = "工序用料配置";

    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        //此处的sheetNo会被覆盖，为了兼容一个文件多sheet导出
        WriteSheet sheet = EasyExcelFactory.writerSheet(1, SHEET_NAME).head(CraftProcedureMaterialUsedExportDTO.class).build();
        context.setWriteSheet(sheet);
    }
    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("【{}】导出完成. {}", SHEET_NAME, StringUtils.isNotBlank(context.getFailMessage())? context.getFailMessage() : "");
    }

    @SuppressWarnings("unchecked")
    @Override
    public ExportPage<CraftProcedureMaterialUsedExportDTO> exportData(int startPage, int limit, DataExportParam param) {
        ExportPage<CraftProcedureMaterialUsedExportDTO> result = new ExportPage<>();
        try {
            List<CraftProcedureMaterialUsedExportDTO> excels = new ArrayList<>();
            List<CraftProcedureExportDTO> exports = (List<CraftProcedureExportDTO>)param.getParameters().get("craftProcedures");
            if(!CollectionUtils.isEmpty(exports)){
                //
                List<Integer> craftProcedureIds = exports.stream().map(CraftProcedureExportDTO::getCraftProcedureId).distinct().toList();
                List<ProcedureMaterialUsedEntity> allOriginData = procedureMaterialUsedService.lambdaQuery().in(ProcedureMaterialUsedEntity::getProcedureId, craftProcedureIds).list();
                craftProcedureService.showMaterialUsedInfo(allOriginData);
                Map<Integer, List<ProcedureMaterialUsedEntity>> procedureProcessGroup = allOriginData.stream().collect(Collectors.groupingBy(ProcedureMaterialUsedEntity::getProcedureId));
                //构造数据
                for (CraftProcedureExportDTO craftProcedure : exports) {
                    List<ProcedureMaterialUsedEntity> originData = procedureProcessGroup.getOrDefault(craftProcedure.getCraftProcedureId(), Collections.emptyList());
                    if (!CollectionUtils.isEmpty(originData)) {
                        for (ProcedureMaterialUsedEntity temp : originData) {
                            excels.add(CraftProcedureMaterialUsedExportDTO.builder()
                                    .craftCode(craftProcedure.getCraftCode())
                                    .originCode(craftProcedure.getOriginCode())
                                    .craftProcedureName(craftProcedure.getProcedureName())
                                    .materialCode(temp.getMaterialCode())
                                    .materialName(temp.getMaterialName())
                                    .number(temp.getNumber())
                                    .unit(temp.getUnit())
                                    .materialStandard(temp.getMaterialStandard())
                                    .materialTypeName(temp.getMaterialTypeName())
                                    .materialRemark(temp.getMaterialRemark())
                                    .materialLevel(temp.getMaterialLevel())
                                    .extend(temp.getExtendName())
                                    .extend2(temp.getExtend2Name())
                                    .extend3(temp.getExtend3Name())
                                    .extend4(temp.getExtend4Name())
                                    .extend5(temp.getExtend5Name())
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
