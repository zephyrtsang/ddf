package com.yelink.dfs.service.impl.target.record;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.ReportFormConstant;
import com.yelink.dfs.constant.target.TargetConst;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.target.TargetThresholdEntity;
import com.yelink.dfs.entity.target.record.RecordLineDayUnionEntity;
import com.yelink.dfs.mapper.manufacture.ProductionLineMapper;
import com.yelink.dfs.mapper.target.record.RecordLineDayUnionMapper;
import com.yelink.dfs.service.target.TargetThresholdService;
import com.yelink.dfs.service.target.record.RecordLineDayUnionService;
import com.yelink.dfscommon.utils.PathUtils;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-26 10:56
 */
@Service
@AllArgsConstructor
public class RecordLineDayUnionServiceImpl extends ServiceImpl<RecordLineDayUnionMapper, RecordLineDayUnionEntity> implements RecordLineDayUnionService {

    private ProductionLineMapper lineMapper;
    private TargetThresholdService targetThresholdService;


    @Override
    public Page<RecordLineDayUnionEntity> getList(String start, String end, Integer current, Integer size) {

        LambdaQueryWrapper<RecordLineDayUnionEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(start) && StringUtils.isNotBlank(end)) {
            wrapper.between(RecordLineDayUnionEntity::getTime, start, end);
        }
        wrapper.orderByDesc(RecordLineDayUnionEntity::getTime)
                .orderByDesc(RecordLineDayUnionEntity::getId);
        Page<RecordLineDayUnionEntity> page = new Page<>();
        if (current == null || size == null) {
            List<RecordLineDayUnionEntity> list = this.list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(current, size), wrapper);
        }
        setNameByList(page.getRecords());
        return page;
    }

    private void setNameByList(List<RecordLineDayUnionEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<Integer> lineIds = list.stream().map(RecordLineDayUnionEntity::getProductionLineId).distinct().collect(Collectors.toList());
        LambdaQueryWrapper<ProductionLineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getName)
                .in(ProductionLineEntity::getProductionLineId, lineIds);
        List<ProductionLineEntity> entities = lineMapper.selectList(wrapper);
        Map<Integer, String> nameMap = entities.stream()
                .collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getName));

        LambdaQueryWrapper<TargetThresholdEntity> oeeWrapper = new LambdaQueryWrapper<>();
        oeeWrapper.select(TargetThresholdEntity::getInstanceId, TargetThresholdEntity::getReferenceValue)
                .eq(TargetThresholdEntity::getTargetName, TargetConst.LINE_OEE)
                .in(TargetThresholdEntity::getInstanceId, lineIds);
        List<TargetThresholdEntity> oeeList = targetThresholdService.list(oeeWrapper);
        Map<Integer, Double> oeeMap = getIntegerDoubleMap(oeeList);

        LambdaQueryWrapper<TargetThresholdEntity> yieldWrapper = new LambdaQueryWrapper<>();
        yieldWrapper.select(TargetThresholdEntity::getInstanceId, TargetThresholdEntity::getReferenceValue)
                .eq(TargetThresholdEntity::getTargetName, TargetConst.LINE_YIELD)
                .in(TargetThresholdEntity::getInstanceId, lineIds);
        List<TargetThresholdEntity> yieldList = targetThresholdService.list(yieldWrapper);
        Map<Integer, Double> yieldMap = getIntegerDoubleMap(yieldList);

        LambdaQueryWrapper<TargetThresholdEntity> finishRateWrapper = new LambdaQueryWrapper<>();
        finishRateWrapper.select(TargetThresholdEntity::getInstanceId, TargetThresholdEntity::getReferenceValue)
                .eq(TargetThresholdEntity::getTargetName, TargetConst.LINE_FINISH_RATE)
                .in(TargetThresholdEntity::getInstanceId, lineIds);
        List<TargetThresholdEntity> finishRateList = targetThresholdService.list(finishRateWrapper);
        Map<Integer, Double> finishRateMap = getIntegerDoubleMap(finishRateList);

        for (RecordLineDayUnionEntity entity : list) {
            Integer lineId = entity.getProductionLineId();
            if (nameMap.containsKey(lineId)) {
                entity.setLineName(nameMap.get(lineId));
            }
            if (oeeMap.containsKey(lineId)) {
                entity.setGoalOee(oeeMap.get(lineId));
            }
            if (yieldMap.containsKey(lineId)) {
                entity.setGoalYield(yieldMap.get(lineId));
            }
            if (finishRateMap.containsKey(lineId)) {
                entity.setGoalFinishRate(finishRateMap.get(lineId));
            }
        }
    }

    private Map<Integer, Double> getIntegerDoubleMap(List<TargetThresholdEntity> list) {
        Map<Integer, Double> map = new HashMap<>(16);
        if (!CollectionUtils.isEmpty(list)) {
            map = list.stream()
                    .filter(o -> o.getTargetModelId() != null && o.getReferenceValue() != null)
                    .collect(Collectors.toMap(TargetThresholdEntity::getInstanceId, TargetThresholdEntity::getReferenceValue));
        }
        return map;
    }

    /**
     * 返回生产日报表指标参数excel工作表对象
     *
     * @param yearAndMonth
     * @param file
     */
    @Override
    public Workbook exportListFile(String yearAndMonth, File file) {
        //1、查询产线生产数据
        List<String> dates = DateUtil.getDates(yearAndMonth);
        String[] times = yearAndMonth.split("-");
        //根据年月查询当月所有数据
        List<RecordLineDayUnionEntity> list = getRecordLineDayUnionEntitiesByYearAndMouth(times);
        //2、定义返回结果
        List<List<Object>> resultList = new ArrayList<>();
        //增加报表名称
        resultList.add(Collections.singletonList(ReportFormConstant.PRODUCT_DAY_REPORT_NAME));
        // 增加行名称
        List<Object> title = new ArrayList<>(Arrays.asList("序号", "产线指标", "产线名称"));
        title.addAll(dates);
        resultList.add(title);
        //3、计算出平均值、然后逐行添加数据,获取所有产线id对应的产线名称
        Map<Integer, RecordLineDayUnionEntity> nameMap = list.stream()
                .filter(recordLineDayUnionEntity -> recordLineDayUnionEntity.getLineName() != null && recordLineDayUnionEntity.getProductionLineId() != null)
                .collect(Collectors.toMap(RecordLineDayUnionEntity::getProductionLineId, o -> o, (o1, o2) -> o1));
        //按产线、每日 条件分组
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        LinkedHashMap<Integer, Map<String, RecordLineDayUnionEntity>> lineMap = list.stream().sorted(Comparator.comparing(RecordLineDayUnionEntity::getProductionLineId))
                .collect(Collectors.groupingBy(RecordLineDayUnionEntity::getProductionLineId, LinkedHashMap::new,
                        Collectors.toMap(o -> format.format(o.getTime()), o -> o, (o1, o2) -> o1)));
        //4填充良品率
        calculationYield(dates, resultList, nameMap, lineMap);
        //5填充产线OEE
        calculationOee(dates, resultList, nameMap, lineMap);
        //6填充工单达成率
        calculationFinish(dates, resultList, nameMap, lineMap);
        //7填充产量完成率
        calculationOutputCompletionRate(dates, resultList, nameMap, lineMap);
        //8，填充产线产量(单位1)
        calculationCount(dates, resultList, nameMap, lineMap);
        //填充产线产量(单位2)
        calculationConverCount(dates, resultList, nameMap, lineMap);
        //产线开工时长
        calculationProductLineWorkTime(dates, resultList, nameMap, lineMap);
        //每天计划产量(单位1)planQuantity
        calculationPlanQuantity(dates, resultList, nameMap, lineMap);
        //每天计划产量(单位2)
        calculationConvertPlanQuantity(dates, resultList, nameMap, lineMap);
        //9、读取模板中的其它sheet
        return formatWorkbook(file, resultList);
    }

    /**
     * 每天计划产量(单位2)
     *
     * @param dates
     * @param resultList
     * @param nameMap
     * @param lineMap
     */
    private void calculationConvertPlanQuantity(List<String> dates, List<List<Object>> resultList, Map<Integer, RecordLineDayUnionEntity> nameMap, LinkedHashMap<Integer, Map<String, RecordLineDayUnionEntity>> lineMap) {
        List<Object> temp;
        RecordLineDayUnionEntity recordLineDayUnionEntity;
        int index = 0;
        for (Integer productId : nameMap.keySet()) {
            temp = new ArrayList<>();
            if (StringUtils.isNotBlank(nameMap.get(productId).getUnit())) {
                index++;
                temp.add(index);
                temp.add(String.format(ReportFormConstant.PRODUCT_MODEL_YIELD_UNIT2_DAY_RATE, nameMap.get(productId).getUnit()));
                temp.add(nameMap.get(productId).getLineName());
                for (String date : dates) {
                    recordLineDayUnionEntity = lineMap.get(productId).get(date);
                    temp.add(recordLineDayUnionEntity != null ? String.valueOf(recordLineDayUnionEntity.getConvertPlanQuantity() != null ? recordLineDayUnionEntity.getConvertPlanQuantity() : 0.0) : "");
                }
                resultList.add(temp);
            }
        }
    }


    /**
     * 每天计划产量(单位1)
     *
     * @param dates
     * @param resultList
     * @param nameMap
     * @param lineMap
     */
    private void calculationPlanQuantity(List<String> dates, List<List<Object>> resultList, Map<Integer, RecordLineDayUnionEntity> nameMap, LinkedHashMap<Integer, Map<String, RecordLineDayUnionEntity>> lineMap) {
        List<Object> temp;
        RecordLineDayUnionEntity recordLineDayUnionEntity;
        int index = 0;
        for (Integer productId : nameMap.keySet()) {
            temp = new ArrayList<>();
            index++;
            temp.add(index);
            temp.add(String.format(ReportFormConstant.PRODUCT_MODEL_YIELD_UNIT2_DAY_RATE, nameMap.get(productId).getComp()));
            temp.add(nameMap.get(productId).getLineName());
            for (String date : dates) {
                recordLineDayUnionEntity = lineMap.get(productId).get(date);
                temp.add(recordLineDayUnionEntity != null ? String.valueOf(recordLineDayUnionEntity.getPlanQuantity() != null ? recordLineDayUnionEntity.getPlanQuantity() : 0.0) : "");
            }
            resultList.add(temp);
        }
    }

    /**
     * 产线开工时长
     *
     * @param dates
     * @param resultList
     * @param nameMap
     * @param lineMap
     */
    private void calculationProductLineWorkTime(List<String> dates, List<List<Object>> resultList, Map<Integer, RecordLineDayUnionEntity> nameMap, LinkedHashMap<Integer, Map<String, RecordLineDayUnionEntity>> lineMap) {
        List<Object> temp;
        RecordLineDayUnionEntity recordLineDayUnionEntity;
        int index = 0;
        for (Integer productId : nameMap.keySet()) {
            temp = new ArrayList<>();
            index++;
            temp.add(index);
            temp.add(ReportFormConstant.PRODUCT_MODEL_START_TIME);
            temp.add(nameMap.get(productId).getLineName());
            for (String date : dates) {
                recordLineDayUnionEntity = lineMap.get(productId).get(date);
                temp.add(recordLineDayUnionEntity != null ? String.valueOf(recordLineDayUnionEntity.getProductLineWorkTime() != null ? recordLineDayUnionEntity.getProductLineWorkTime() : 0.0) : "");
            }
            resultList.add(temp);
        }
    }

    /**
     * 填充产线产量(单位2)
     *
     * @param dates
     * @param resultList
     * @param nameMap
     * @param lineMap
     */
    private void calculationConverCount(List<String> dates, List<List<Object>> resultList, Map<Integer, RecordLineDayUnionEntity> nameMap, LinkedHashMap<Integer, Map<String, RecordLineDayUnionEntity>> lineMap) {
        List<Object> temp;
        RecordLineDayUnionEntity recordLineDayUnionEntity;
        int index = 0;
        for (Integer productId : nameMap.keySet()) {
            temp = new ArrayList<>();
            if (StringUtils.isNotBlank(nameMap.get(productId).getUnit())) {
                index++;
                temp.add(index);
                temp.add(String.format(ReportFormConstant.PRODUCT_MODEL_YIELD_UNIT_RATE, nameMap.get(productId).getUnit()));
                temp.add(nameMap.get(productId).getLineName());
                for (String date : dates) {
                    recordLineDayUnionEntity = lineMap.get(productId).get(date);
                    temp.add(recordLineDayUnionEntity != null ? String.valueOf(recordLineDayUnionEntity.getConvertCount() != null ? recordLineDayUnionEntity.getConvertCount() : 0.0) : "");
                }
                resultList.add(temp);
            }
        }
    }

    /**
     * 填充产线产量
     *
     * @param dates
     * @param resultList
     * @param nameMap
     * @param lineMap
     */
    private void calculationCount(List<String> dates, List<List<Object>> resultList, Map<Integer, RecordLineDayUnionEntity> nameMap, LinkedHashMap<Integer, Map<String, RecordLineDayUnionEntity>> lineMap) {
        List<Object> temp;
        RecordLineDayUnionEntity recordLineDayUnionEntity;
        int index = 0;
        for (Integer productId : nameMap.keySet()) {
            temp = new ArrayList<>();
            index++;
            temp.add(index);
            temp.add(String.format(ReportFormConstant.PRODUCT_MODEL_YIELD_UNIT_RATE, nameMap.get(productId).getComp()));
            temp.add(nameMap.get(productId).getLineName());
            for (String date : dates) {
                recordLineDayUnionEntity = lineMap.get(productId).get(date);
                temp.add(recordLineDayUnionEntity != null ? String.valueOf(recordLineDayUnionEntity.getCount() != null ? recordLineDayUnionEntity.getCount() : 0.0) : "");
            }
            resultList.add(temp);
        }
    }

    /**
     * 7填充产量完成率
     *
     * @param dates
     * @param resultList
     * @param nameMap
     * @param lineMap
     */
    private void calculationOutputCompletionRate(List<String> dates, List<List<Object>> resultList, Map<Integer, RecordLineDayUnionEntity> nameMap, LinkedHashMap<Integer, Map<String, RecordLineDayUnionEntity>> lineMap) {
        List<Object> temp;
        RecordLineDayUnionEntity recordLineDayUnionEntity;
        int index = 0;
        for (Integer productId : nameMap.keySet()) {
            temp = new ArrayList<>();
            index++;
            temp.add(index);
            temp.add(ReportFormConstant.PRODUCT_MODEL_COMPLETE_RATE);
            temp.add(nameMap.get(productId).getLineName());
            for (String date : dates) {
                recordLineDayUnionEntity = lineMap.get(productId).get(date);
                temp.add(recordLineDayUnionEntity != null ? String.valueOf(recordLineDayUnionEntity.getOutputCompletionRate() != null ? recordLineDayUnionEntity.getOutputCompletionRate() : 0.0) : "");
            }
            resultList.add(temp);
        }
    }

    /**
     * 6填充工单达成率
     *
     * @param dates
     * @param resultList
     * @param nameMap
     * @param lineMap
     */
    private void calculationFinish(List<String> dates, List<List<Object>> resultList, Map<Integer, RecordLineDayUnionEntity> nameMap, LinkedHashMap<Integer, Map<String, RecordLineDayUnionEntity>> lineMap) {
        int index = 0;
        List<Object> temp;
        RecordLineDayUnionEntity recordLineDayUnionEntity;
        for (Integer productId : nameMap.keySet()) {
            temp = new ArrayList<>();
            index++;
            temp.add(index);
            temp.add(ReportFormConstant.PRODUCT_MODEL_ACHIEVEMENT_RATE);
            temp.add(nameMap.get(productId).getLineName());
            for (String date : dates) {
                recordLineDayUnionEntity = lineMap.get(productId).get(date);
                temp.add(recordLineDayUnionEntity != null ? String.valueOf(recordLineDayUnionEntity.getFinishRate() != null ? recordLineDayUnionEntity.getFinishRate() : 0.0) : "");
            }
            resultList.add(temp);
        }
    }

    /**
     * 5填充产线OEE
     *
     * @param dates
     * @param resultList
     * @param nameMap
     * @param lineMap
     */
    private void calculationOee(List<String> dates, List<List<Object>> resultList, Map<Integer, RecordLineDayUnionEntity> nameMap, LinkedHashMap<Integer, Map<String, RecordLineDayUnionEntity>> lineMap) {
        List<Object> temp;
        RecordLineDayUnionEntity recordLineDayUnionEntity;
        int index = 0;
        for (Integer productId : nameMap.keySet()) {
            temp = new ArrayList<>();
            index++;
            temp.add(index);
            temp.add(ReportFormConstant.PRODUCT_MODEL_OEE);
            temp.add(nameMap.get(productId).getLineName());
            for (String date : dates) {
                recordLineDayUnionEntity = lineMap.get(productId).get(date);
                temp.add(recordLineDayUnionEntity != null ? String.valueOf(recordLineDayUnionEntity.getOee() != null ? recordLineDayUnionEntity.getOee() : 0.0) : "");
            }
            resultList.add(temp);
        }
    }

    /**
     * 4填充良品率
     *
     * @param dates
     * @param resultList
     * @param nameMap
     * @param lineMap
     */
    private void calculationYield(List<String> dates, List<List<Object>> resultList,
                                  Map<Integer, RecordLineDayUnionEntity> nameMap,
                                  LinkedHashMap<Integer, Map<String, RecordLineDayUnionEntity>> lineMap) {
        List<Object> temp;
        int index = 0;
        RecordLineDayUnionEntity recordLineDayUnionEntity;
        for (Integer productId : nameMap.keySet()) {
            temp = new ArrayList<>();
            index++;
            temp.add(index);
            temp.add(ReportFormConstant.PRODUCT_MODEL_GOOD_RATE);
            temp.add(nameMap.get(productId).getLineName());
            for (String date : dates) {
                recordLineDayUnionEntity = lineMap.get(productId).get(date);
                if (recordLineDayUnionEntity != null) {
                    temp.add(String.valueOf(recordLineDayUnionEntity.getYield() != null ? recordLineDayUnionEntity.getYield() : 0.0));
                } else {
                    temp.add("");
                }
            }
            resultList.add(temp);
        }
    }

    /**
     * 通过转成模板文件
     *
     * @param file
     * @param resultList
     * @return
     */
    private Workbook formatWorkbook(File file, List<List<Object>> resultList) {
        String fileName = file.getName();
        Workbook workbook;
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            if (fileName.endsWith(ExcelUtil.XLS)) {
                workbook = new HSSFWorkbook(fileInputStream);
            } else {
                workbook = new XSSFWorkbook(fileInputStream);
            }
        } catch (Exception e) {
            throw new ResponseException(RespCodeEnum.EXCEL_TEMPLATE_NOT_EXIST);
        }
        // TODO 模板内容
        Sheet sheet = workbook.getSheet("原始数据");
        for (int i = 0; i <= sheet.getLastRowNum(); i++) {
            sheet.removeRow(sheet.getRow(i + 1));
        }
        workbook.setForceFormulaRecalculation(true);
        CellStyle style = workbook.createCellStyle();
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setFillForegroundColor(IndexedColors.WHITE.getIndex());
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        for (int i = 0; i < resultList.size(); i++) {
            Row row = sheet.createRow(i);
            List<Object> strList = resultList.get(i);
            for (int j = 0; j < strList.size(); j++) {
                String s = String.valueOf(strList.get(j));
                Cell cell = row.createCell(j);
                cell.setCellStyle(style);
                if (i > 1 && j > 2 && StringUtils.isNotBlank(s)) {
                    cell.setCellValue(Double.parseDouble(s));
                } else {
                    cell.setCellValue(s);
                }
            }
        }
        return workbook;
    }


    /**
     * 根据年月查询当月所有产线指标数据
     *
     * @param times
     * @return
     */
    private List<RecordLineDayUnionEntity> getRecordLineDayUnionEntitiesByYearAndMouth(String[] times) {
        QueryWrapper<RecordLineDayUnionEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().last("where year(" + ColumnUtil.getField(RecordLineDayUnionEntity::getTime) + ")=" + times[0] +
                " and month(" + ColumnUtil.getField(RecordLineDayUnionEntity::getTime) + ")= " + times[1]);
        List<RecordLineDayUnionEntity> list = list(queryWrapper);
        setNameByList(list);
        return list;
    }

    /**
     * 找到要导出报表的模板
     *
     * @return
     */
    @Override
    public File existReportTemplate() {
        //1、必要条件验证
        //判断报表导出模板所在文件夹是否存在
        String docStorePath = PathUtils.getAbsolutePath(this.getClass()) + ReportFormConstant.TEMPLATE_DIRECTORY_NAME;
        File directory = new File(docStorePath);
        if (!directory.exists()) {
            return null;
        }
        //2、判断报表导出模板文件是否存在,如果存在，则找到文件新建File对象备用
        File[] files = directory.listFiles();
        if (files == null || files.length == 0) {
            return null;
        }
        //找出模板文件
        List<File> templateList = Stream.of(files).filter(file1 -> {
            if (file1.isFile()) {
                String fileName = file1.getName();
                fileName = fileName.split("\\.")[0];
                return fileName.equals(ReportFormConstant.PRODUCT_DAY_REPORT_TEMPLATE_NAME);
            }
            return false;
        }).collect(Collectors.toList());
        if (templateList.size() == 0) {
            return null;
        }
        return templateList.get(0);
    }


    /**
     * @param file
     */
    @Override
    public boolean importFile(MultipartFile file) {
        //文件后缀判断
        String originalFilename = file.getOriginalFilename();
        if (!ExcelUtil.isExcelFile(file.getOriginalFilename())) {
            throw new ResponseException(RespCodeEnum.PARSING_DATA_IS_EMPTY);
        }
        try {
            String docStorePath = PathUtils.getAbsolutePath(this.getClass()) + ReportFormConstant.TEMPLATE_DIRECTORY_NAME;
            File directory = new File(docStorePath);
            boolean exists = directory.exists();
            if (!exists) {
                exists = directory.mkdir();
            }
            if (exists) {
                file.transferTo(new File(docStorePath + File.separator + ReportFormConstant.PRODUCT_DAY_REPORT_TEMPLATE_NAME + originalFilename.substring(originalFilename.lastIndexOf("."))));
                return true;
            } else {
                log.error("导入的文件夹不存在且创建失败，请检查创建权限");
            }
        } catch (IOException e) {
            log.error("文件写入失败", e);
        }
        return false;
    }

    @Override
    public List<RecordLineDayUnionEntity> getByLineIds(List<Integer> lineIds) {
        LambdaQueryWrapper<RecordLineDayUnionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(RecordLineDayUnionEntity::getProductionLineId, lineIds);
        return list(wrapper);
    }


}
