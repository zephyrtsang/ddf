package com.yelink.dfs.service.model.excel;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSONObject;
import com.aspose.cells.SaveFormat;
import com.aspose.cells.Workbook;
import com.aspose.cells.Worksheet;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.model.vo.FileDetailVO;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import com.yelink.dfscommon.common.excel.CustomCellWriteHandler;
import com.yelink.dfscommon.common.excel.HeaderRgbHandler;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.EasyExcelDataDTO;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author idea
 */
@Slf4j
@Component
public class CommonModelExcel {
    private static final ThreadLocal<Integer> SHEET_INDEX = new ThreadLocal<>();
    public static final ThreadLocal<String> USER_NAME = new ThreadLocal<>();
    public static final ThreadLocal<String> PROGRESS_KEY = new ThreadLocal<>();


    @Resource
    private ImportProgressService importProgressService;
    @Resource
    private ImportDataRecordService importDataRecordService;
    private Map<String, ModelExcelService> excelServiceMap;
    /**
     * 导出及日志的顺序列表
     */
    private List<ModelExcelService> excelServices;


    @PostConstruct
    public void init(){
        Map<String, ModelExcelService> originMap = SpringUtil.getBeansOfType(ModelExcelService.class);
        excelServiceMap = originMap.values().stream().filter(ModelExcelService::enable).collect(Collectors.toMap(ModelExcelService::sheetName, Function.identity()));
        excelServices = originMap.values().stream().filter(ModelExcelService::enable).sorted(Comparator.comparing(ModelExcelService::sort)).collect(Collectors.toList());
    }


    @Async
    public void importExcel(Workbook wb, FileDetailVO fileDetail, String username, String progressKey) throws IOException {
        int sheetCount = wb.getWorksheets().getCount();
        Map<String, Worksheet> sheetNameMap = new HashMap<>(8);
        for (int i = 0; i < sheetCount; i++) {
            // 名称校验
            Worksheet worksheet = wb.getWorksheets().get(i);
            String sheetName = worksheet.getName();
            if(!excelServiceMap.containsKey(sheetName)) {
                continue;
            }
            sheetNameMap.put(sheetName, worksheet);
        }
        // 按优先级分组
        Map<Integer, Set<String>> originPriorSheetsMap = sheetNameMap.keySet().stream().collect(Collectors.groupingBy(key -> excelServiceMap.get(key).prior(), Collectors.toSet()));
        // 排序从小到大（优先级从高到低）
        Map<Integer, Set<String>> priorSheetsMap = originPriorSheetsMap.entrySet().stream()
                .sorted(Comparator.comparingInt(Map.Entry::getKey))
                .collect(LinkedHashMap::new, (map, e) -> map.put(e.getKey(), e.getValue()), Map::putAll);

        List<ExcelLogVO> allLogs = new ArrayList<>();
        USER_NAME.set(username);
        SHEET_INDEX.set(0);
        PROGRESS_KEY.set(progressKey);
        importProgressService.initProgress(PROGRESS_KEY.get());
        for (Map.Entry<Integer, Set<String>> entry : priorSheetsMap.entrySet()) {
            // 过滤出每一个优先级的sheetMap
            Map<String, Worksheet> innerSheetNameMap = sheetNameMap.entrySet().stream()
                    .filter(e -> entry.getValue().contains(e.getKey()))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            List<ExcelLogVO> logs = doPrior(fileDetail, innerSheetNameMap, sheetCount);
            allLogs.addAll(logs);
        }
        uploadLogFile(allLogs, fileDetail.getOriginalFilename());
        SHEET_INDEX.remove();
        USER_NAME.remove();
        PROGRESS_KEY.remove();
    }
    private List<ExcelLogVO> doPrior(FileDetailVO fileDetail, Map<String, Worksheet> sheetNameMap, int sheetCount) {
        List<ExcelLogVO> logs = new ArrayList<>();
        if(CollUtil.isNotEmpty(sheetNameMap)) {
            for (Map.Entry<String, Worksheet> sheetEntry : sheetNameMap.entrySet()) {
                String sheetName = sheetEntry.getKey();
                Worksheet worksheet = sheetEntry.getValue();
                //创建一个新的Excel工作簿，并删除默认生成的空白工作表
                Workbook newWb = new Workbook();
                newWb.getWorksheets().clear();
                //将源文档中的工作表复制到新的workbook
                newWb.getWorksheets().add();
                try {
                    newWb.getWorksheets().get(0).copy(worksheet);
                    newWb.getWorksheets().get(0).setName(sheetName);
                }catch (Exception e){
                    log.error("{} 复制sheet页失败", sheetName, e);
                    continue;
                }
                //获取源文档中的工作表名
                String newFileName = sheetName + Constants.UNDER_LINE + fileDetail.getOriginalFilename();
                // 生成新的请求体
                byte[] bytes = toByteArray(newWb);
                MultipartFile multipartFile = new MockMultipartFile(newFileName, newFileName, fileDetail.getContentType(), bytes);
                // 执行
                ModelExcelService modelExcelService = excelServiceMap.get(sheetName);
                ExcelLogVO excelLog;
                try {
                    excelLog = modelExcelService.importData(multipartFile);
                }catch (Exception e) {
                    excelLog = ExcelLogVO.init();
                    try {
                        log.error(modelExcelService.sheetName() + "导入失败, msg:{}", e);
                        BaseExcelImportDTO o = modelExcelService.logClass().newInstance();
                        o.setImportResult(e.getMessage());
                        excelLog.setImportData(Collections.singletonList(o));
                    } catch (Exception ex) {
                        log.error("logClass实例化失败", ex);
                    }
                }
                excelLog.setModelName(modelExcelService.sheetName());
                excelLog.setClazz(modelExcelService.logClass());
                logs.add(excelLog);
                // 保存日志
                SHEET_INDEX.set(SHEET_INDEX.get() + 1);
                importProgressService.updateProgress(PROGRESS_KEY.get(), "处理" + sheetName + "数据中...",
                        BigDecimal.valueOf(SHEET_INDEX.get()).divide(BigDecimal.valueOf(sheetCount),2, RoundingMode.HALF_UP).doubleValue(), false, null);
            }
        }
        return logs;
    }
    private byte[] toByteArray (Workbook wb) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            wb.save(bos, SaveFormat.XLSX);
            return bos.toByteArray();
        } catch (Exception e) {
            throw new ResponseException("workbook转换成字节流异常");
        }finally {
            IOUtils.closeQuietly(bos);
        }
    }

    public void exportExcel(HttpServletResponse response, boolean isTemplate) throws IOException {

        try (OutputStream os = response.getOutputStream()) {
            response.setContentType("application/vnd.ms-excel;charset=utf-8");
            String fileName = URLEncoder.encode(isTemplate? "工厂建模导入模板": "工厂建模导出", StandardCharsets.UTF_8.name());
            response.setHeader("Content-disposition", "attachment;filename=\"" + fileName + ExcelUtil.XLSX +"\"; filename*=utf-8'zh_cn'"+fileName + ExcelUtil.XLSX );
            ExcelWriter excelWriter = EasyExcel.write(os).registerWriteHandler(new CustomCellWriteHandler()).registerWriteHandler(new HeaderRgbHandler()).build();
            for (int i=0; i<excelServices.size(); i++) {
                ModelExcelService modelExcelService = excelServices.get(i);
                WriteSheet writeSheet = EasyExcel.writerSheet(i, modelExcelService.sheetName()).head(modelExcelService.exportClass()).build();
                List<?> objects;
                try {
                    objects = isTemplate? modelExcelService.exportTemplate() : modelExcelService.exportList();
                }catch (Exception e) {
                    log.error("[{}]页导出时遇到异常, msg:{}", modelExcelService.sheetName(), e.getMessage());
                    objects = Collections.emptyList();
                }
                excelWriter.write(objects, writeSheet);
            }
            excelWriter.finish();
            response.flushBuffer();

        } catch (IOException e) {
            response.reset();
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(JSONObject.toJSONString(ResponseData.fail()));
            log.error("IO解析异常", e);
        }
    }

    private void uploadLogFile(List<ExcelLogVO> vos, String fileName) {
        String username = USER_NAME.get();
        Map<String, ExcelLogVO> voMap = vos.stream().collect(Collectors.toMap(ExcelLogVO::getModelName, Function.identity()));
        // 返回一个有序的
        List<EasyExcelDataDTO> excelList = excelServices.stream().filter(e -> voMap.containsKey(e.sheetName())).map(e -> {
            ExcelLogVO vo = voMap.get(e.sheetName());
            Class<?> logClass = vo.getClazz();
            List<?> importData = vo.getImportData();
            // 有些logClass与导入的class是一样的，这时不需要转换
            List<?> excelDataList = CollUtil.isNotEmpty(importData) && !importData.get(0).getClass().equals(logClass)?
                    JacksonUtil.convertArray(importData, logClass) : importData;
            return EasyExcelDataDTO.builder().excelDataList(excelDataList).headerClass(logClass).sheetName(vo.getModelName()).build();
        }).collect(Collectors.toList());

        Integer successNumber = vos.stream().map(ExcelLogVO::getSuccessCount).filter(Objects::nonNull).reduce(Integer::sum).orElse(0);
        Integer failNumber = vos.stream().map(ExcelLogVO::getFailCount).filter(Objects::nonNull).reduce(Integer::sum).orElse(0);
        String importUrl = importProgressService.verifyResultToExcelUploadTo(excelList, username);
        importProgressService.updateProgress(PROGRESS_KEY.get(), "成功" + successNumber + "条，" + "失败" + failNumber + "条。", 1.0, true, importUrl);
        importDataRecordService.save(ImportDataRecordEntity.builder()
                .importFileName(fileName)
                .importType(ImportTypeEnum.BASE_MODEL_IMPORT.getType())
                .importTypeName(ImportTypeEnum.BASE_MODEL_IMPORT.getTypeName())
                .createBy(username)
                .createTime(new Date())
                .successNumber(successNumber)
                .failNumber(failNumber)
                .importTime(new Date())
                .logUrl(importUrl)
                .operator(username).build());
    }

    public ImportProgressDTO importProgress(String key) {
        return importProgressService.importProgress(key);
    }
}
