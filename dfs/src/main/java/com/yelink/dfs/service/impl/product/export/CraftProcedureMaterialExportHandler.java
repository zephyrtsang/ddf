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
import com.yelink.dfs.entity.product.ProcedureMaterialEntity;
import com.yelink.dfs.service.common.config.FormFieldRuleConfigService;
import com.yelink.dfs.service.impl.product.dto.CraftProcedureExportDTO;
import com.yelink.dfs.service.impl.product.dto.CraftProcedureMaterialExportDTO;
import com.yelink.dfs.service.product.ProcedureMaterialService;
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
public class CraftProcedureMaterialExportHandler implements ExportHandler<CraftProcedureMaterialExportDTO> {

    @Resource
    private ProcedureMaterialService procedureMaterialService;
    @Resource
    private FormFieldRuleConfigService formFieldRuleConfigService;

    private static final String SHEET_NAME = "工序物料配置";

    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        //此处的sheetNo会被覆盖，为了兼容一个文件多sheet导出
        WriteSheet sheet = EasyExcelFactory.writerSheet(1, SHEET_NAME).head(CraftProcedureMaterialExportDTO.class).build();
        context.setWriteSheet(sheet);
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("【{}】导出完成. {}", SHEET_NAME, StringUtils.isNotBlank(context.getFailMessage()) ? context.getFailMessage() : "");
    }

    @SuppressWarnings("unchecked")
    @Override
    public ExportPage<CraftProcedureMaterialExportDTO> exportData(int startPage, int limit, DataExportParam param) {
        ExportPage<CraftProcedureMaterialExportDTO> result = new ExportPage<>();
        try {
            List<CraftProcedureMaterialExportDTO> excels = new ArrayList<>();
            List<CraftProcedureExportDTO> exports = (List<CraftProcedureExportDTO>) param.getParameters().get("craftProcedures");
            if (!CollectionUtils.isEmpty(exports)) {
                //
                List<Integer> craftProcedureIds = exports.stream().map(CraftProcedureExportDTO::getCraftProcedureId).distinct().toList();
                List<ProcedureMaterialEntity> allOriginData = procedureMaterialService.lambdaQuery().in(ProcedureMaterialEntity::getProcedureId, craftProcedureIds).list();
                Map<String, String> fieldRuleConfMap = formFieldRuleConfigService.getExtendFieldNameMap("craftProcedureMaterial.list");
                Map<Integer, List<ProcedureMaterialEntity>> procedureProcessGroup = allOriginData.stream().collect(Collectors.groupingBy(ProcedureMaterialEntity::getProcedureId));
                //构造数据
                for (CraftProcedureExportDTO craftProcedure : exports) {
                    List<ProcedureMaterialEntity> originData = procedureProcessGroup.getOrDefault(craftProcedure.getCraftProcedureId(), Collections.emptyList());
                    if (!CollectionUtils.isEmpty(originData)) {
                        for (ProcedureMaterialEntity temp : originData) {
                            setExtendFieldName(fieldRuleConfMap, temp);
                            excels.add(CraftProcedureMaterialExportDTO.builder()
                                    .craftCode(craftProcedure.getCraftCode())
                                    .originCode(craftProcedure.getOriginCode())
                                    .craftProcedureName(craftProcedure.getProcedureName())
                                    .materialCode(temp.getMaterialCode())
                                    .materialName(temp.getMaterialName())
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
        } catch (Exception e) {
            log.error("【{}】导出异常", SHEET_NAME, e);
        }
        return result;
    }


    private void setExtendFieldName(Map<String, String> fieldRuleConfMap, ProcedureMaterialEntity entity) {
        entity.setExtendName(fieldRuleConfMap.getOrDefault("extend" + entity.getExtend(), entity.getExtend()));
        entity.setExtend2Name(fieldRuleConfMap.getOrDefault("extend2" + entity.getExtend2(), entity.getExtend2()));
        entity.setExtend3Name(fieldRuleConfMap.getOrDefault("extend3" + entity.getExtend3(), entity.getExtend3()));
        entity.setExtend4Name(fieldRuleConfMap.getOrDefault("extend4" + entity.getExtend4(), entity.getExtend4()));
        entity.setExtend5Name(fieldRuleConfMap.getOrDefault("extend5" + entity.getExtend5(), entity.getExtend5()));
    }
}
