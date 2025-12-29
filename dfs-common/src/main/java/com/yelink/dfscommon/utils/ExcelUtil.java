package com.yelink.dfscommon.utils;

import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.asyncexcel.core.inner.HeaderRgbWriteHandler;
import com.asyncexcel.core.inner.WidthCellWriteHandler;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.ExcelTemplateSetDTO;
import com.yelink.dfscommon.utils.converter.AdaptiveColumnWidthStrategy;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.ss.formula.BaseFormulaEvaluator;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.CellValue;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Description: excel导出工具类
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
@Slf4j
public class ExcelUtil {

    public static final String SHEET_NAME = "sheet1";

    public static final String XLS = ".xls";

    public static final String XLSX = ".xlsx";

    public static final String XLSM = ".xlsm";

    /**
     * excel文件允许导入的格式
     */
    public static final List<String> EXCEL_PATTERNS = Arrays.asList("xlsx", "xls", "xlsm");

    /**
     * 设值
     *
     * @param row
     * @param titles
     * @param style
     */
    public static void setValue(XSSFRow row, String[] titles, XSSFCellStyle style) {
        int i = 0;
        for (String title : titles) {
            XSSFCell cell = row.createCell(i);
            cell.setCellValue(title);
            cell.setCellStyle(style);
            i++;
        }
    }

    /**
     * 设置单元格边框
     */
    public static void setBoarder(XSSFCellStyle style) {
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
    }

    /**
     * Excel模板导出
     *
     * @param content
     * @param response
     * @throws Exception
     */
    public static void exportWithContent(List<List<String>> content, HttpServletResponse response) throws IOException {
        // 添加空集合检查
        if (CollectionUtils.isEmpty(content)) {
            throw new ResponseException(RespCodeEnum.IMPORT_FILE_FORMAT_WRONG);
        }

        ServletOutputStream out = null;
        XSSFWorkbook workbook = null;
        try {
            out = response.getOutputStream();
            String fileName = URLEncoder.encode(SHEET_NAME, StandardCharsets.UTF_8.name());
            response.setHeader("Content-disposition", "attachment;filename=\"" + fileName + XLSX + "\"; filename*=utf-8'zh_cn'" + fileName + XLSX);
            response.setContentType("application/octet-stream;charset=UTF-8");

            workbook = new XSSFWorkbook();
            XSSFSheet sheet = workbook.createSheet(SHEET_NAME);

            // 创建一个单元格样式
            XSSFCellStyle style = workbook.createCellStyle();
            // 填充色
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 226, (byte) 239, (byte) 218}, null));

            setBoarder(style);
            style.setAlignment(HorizontalAlignment.CENTER);

            //内容样式
            XSSFCellStyle contentStyle = workbook.createCellStyle();
            contentStyle.cloneStyleFrom(style);
            contentStyle.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 255, (byte) 255, (byte) 255}, null));

            //设置列宽
            for (int i = 0; i < content.get(0).size(); i++) {
                sheet.setColumnWidth(i, 7 * 2 * 256);
            }
            for (int i = 0; i < content.size(); i++) {
                XSSFRow row = sheet.createRow(i);
                //表格
                List<String> strings = content.get(i);
                for (int j = 0; j < strings.size(); j++) {
                    String s = strings.get(j);
                    XSSFCell cell = row.createCell(j);
                    cell.setCellValue(s);
                    cell.setCellStyle(style);
                }
            }
            // 第七步，将文件输出到客户端浏览器
            workbook.write(out);
            out.flush();
        } catch (Exception e) {
            log.error("excel导出异常", e);
            throw new ResponseException(RespCodeEnum.FILE_EXPORT_FAILED);
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                    log.error("关闭输出流异常", e);
                }
            }
            if (workbook != null) {
                try {
                    workbook.close();
                } catch (IOException e) {
                    log.error("关闭工作簿异常", e);
                }
            }
        }

    }

    /**
     * Excel模板导入
     *
     * @param file
     * @return
     */
    public static List<List<String>> excelImport(MultipartFile file) {
        List<List<String>> stringList = new ArrayList<>();
        String fileName = file.getOriginalFilename();
        if (file.isEmpty() || StringUtils.isEmpty(fileName)) {
            return stringList;
        }
        Workbook workbook;
        try {
            if (fileName.endsWith(".xls")) {
                workbook = new HSSFWorkbook(file.getInputStream());
            } else {
                workbook = new XSSFWorkbook(file.getInputStream());
            }
        } catch (Exception e) {
            throw new ResponseException(RespCodeEnum.IMPORT_FILE_FORMAT_WRONG);
        }
        Sheet modelSheet = workbook.getSheet(SHEET_NAME);
        short lastCellNum = modelSheet.getRow(0).getLastCellNum();
        //遍历行数据
        for (int i = 0; i < modelSheet.getPhysicalNumberOfRows(); i++) {
            Row row = modelSheet.getRow(i);
            if (row == null) {
                continue;
            }
            List<String> strings = new ArrayList<>();
            //遍历单元格
            for (int j = 0; j < lastCellNum; j++) {
                if (row.getCell(j) == null) {
                    strings.add("");
                } else {
                    row.getCell(j).setCellType(CellType.STRING);
                    strings.add(row.getCell(j).getStringCellValue().trim());
                }
            }
            stringList.add(strings);
        }
        return stringList;
    }

    /**
     * 通过exce判断文件是不是excel
     *
     * @param fileName
     * @return
     */
    public static boolean isExcelFile(String fileName) {
        if (StringUtils.isBlank(fileName)) {
            return false;
        }
        return EXCEL_PATTERNS.contains(FileUtil.getExtensionName(fileName));
    }

    /**
     * 解析文件返回workbook
     *
     * @param file 不能为空
     * @return
     */
    public static Workbook getWorkbook(File file) {
        try {
            return WorkbookFactory.create(file);
        } catch (Exception e) {
            log.error("解析excel文件错误", e);
            throw new ResponseException(RespCodeEnum.IMPORT_FILE_FORMAT_WRONG);
        }
    }


    /**
     * 解析文件流返回workbook
     *
     * @param inputStream 不能为空
     * @return
     */
    public static Workbook getWorkbook(InputStream inputStream) {
        try {
            return WorkbookFactory.create(inputStream);
        } catch (Exception e) {
            log.error("解析excel文件错误", e);
            throw new ResponseException(RespCodeEnum.IMPORT_FILE_FORMAT_WRONG);
        }
    }

    /**
     * 以字符串格式获取一个单元格的数据
     *
     * @param cell
     * @return
     */
    public static String getCellStringValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        cell.setCellType(CellType.STRING);
        return cell.getStringCellValue().trim();
    }

    /**
     * 以数字格式获取一个单元格的数据
     *
     * @param cell
     * @return
     */
    public static Double getSimpleNumericCellValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        Double value = null;
        try {
            value = cell.getNumericCellValue();
        } catch (Exception e) {
            String str = null;
            if (CellType.FORMULA.equals(cell.getCellType())) {
                str = cell.getCellFormula();
            }
            log.error("单元格获取数字内容异常,行标:{},列标:{},公式内容:{}", cell.getRowIndex(), cell.getColumnIndex(), str, e);
        }
        return value;
    }


    /**
     * 判断行是否为空
     *
     * @param row
     * @return
     */
    public static boolean isRowEmpty(Row row) {
        if (row == null) {
            return true;
        }
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && !cell.getCellType().equals(CellType.BLANK)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 清除sheet得所有数据
     *
     * @param sheet
     */
    public static void clearSheet(Sheet sheet) {
        for (Row r : sheet) {
            for (Cell c : r) {
                c.setBlank();
            }
        }
    }


    public static void checkImportExcelFile(MultipartFile file) {
        if (file == null) {
            throw new ResponseException(RespCodeEnum.IMPORT_FILE_FORMAT_WRONG);
        }
        String filename = file.getOriginalFilename();
        if (StringUtils.isBlank(filename)) {
            throw new ResponseException(RespCodeEnum.IMPORT_FILE_FORMAT_WRONG);
        }
        if (!EXCEL_PATTERNS.contains(filename.substring(filename.lastIndexOf(".") + 1))) {
            throw new ResponseException(RespCodeEnum.IMPORT_FILE_FORMAT_WRONG);
        }
    }

    public static String getStringCellValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        if (cell.getCellType().equals(CellType.STRING)) {
            return cell.getStringCellValue().trim();
        } else if (cell.getCellType().equals(CellType.NUMERIC)) {
            //获取到科学计数值
            return BigDecimal.valueOf(cell.getNumericCellValue()).toPlainString().trim();
        }
        return null;
    }

    public static String getStringCellValue(Cell cell, FormulaEvaluator formulaEvaluator) {
        if (cell == null) {
            return null;
        }
        if (cell.getCellType().equals(CellType.STRING)) {
            return cell.getStringCellValue().trim();
        } else if (cell.getCellType().equals(CellType.NUMERIC)) {
            //获取到科学计数值
            return BigDecimal.valueOf(cell.getNumericCellValue()).toPlainString().trim();
        } else if (cell.getCellType().equals(CellType.FORMULA)) {
            CellValue evaluate = formulaEvaluator.evaluate(cell);
            if (evaluate.getCellType().equals(CellType.NUMERIC)) {
                return BigDecimal.valueOf(cell.getNumericCellValue()).toPlainString().trim();
            }
            return evaluate.formatAsString().replace("\"", "").trim();
        }
        return null;
    }

    public static Date getDateCellValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
            double value = cell.getNumericCellValue();
            return org.apache.poi.ss.usermodel.DateUtil.getJavaDate(value);
        }
        return null;
    }

    public static Date getDateCellValue(Cell cell, FormulaEvaluator formulaEvaluator) {
        if (cell == null) {
            return null;
        }
        if (formulaEvaluator.evaluateFormulaCell(cell).equals(CellType.BLANK) || formulaEvaluator.evaluateFormulaCell(cell).equals(CellType.ERROR)) {
            return null;
        }
        if (!formulaEvaluator.evaluateFormulaCell(cell).equals(CellType.STRING) && org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
            double value = cell.getNumericCellValue();
            return org.apache.poi.ss.usermodel.DateUtil.getJavaDate(value);
        }
        return null;
    }

    /**
     * 获取整形数据
     *
     * @param cell
     * @param formulaEvaluator
     * @return
     */
    public static Integer getNumericCellValue(Cell cell, FormulaEvaluator formulaEvaluator) {
        if (cell == null) {
            return null;
        }
        if (cell.getCellType().equals(CellType.NUMERIC)
                || formulaEvaluator.evaluateFormulaCell(cell).equals(CellType.NUMERIC)) {
            //获取到科学计数值
            return BigDecimal.valueOf(cell.getNumericCellValue()).intValue();
        } else if (cell.getCellType().equals(CellType.FORMULA)) {
            CellValue evaluate = formulaEvaluator.evaluate(cell);
            if (evaluate.getCellType().equals(CellType.NUMERIC)) {
                return BigDecimal.valueOf(cell.getNumericCellValue()).intValue();
            }
            if (evaluate.getCellType().equals(CellType.STRING) && !StringUtils.isBlank(cell.getStringCellValue())) {
                if (NumberUtils.isCreatable(cell.getStringCellValue())) {
                    return BigDecimal.valueOf(Double.parseDouble(cell.getStringCellValue())).intValue();
                }
            }
        }
        return null;
    }

    /**
     * 获取整形数据
     *
     * @param cell
     * @return
     */
    public static Integer getNumericCellValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        if (cell.getCellType().equals(CellType.NUMERIC)) {
            //获取到科学计数值
            return BigDecimal.valueOf(cell.getNumericCellValue()).intValue();
        } else if (cell.getCellType().equals(CellType.FORMULA)) {
            if (!StringUtils.isBlank(cell.getStringCellValue())) {
                if (NumberUtils.isCreatable(cell.getStringCellValue())) {
                    return BigDecimal.valueOf(Double.parseDouble(cell.getStringCellValue())).intValue();
                }
            }
        }
        return null;
    }


    /**
     * 获取double类型数据
     *
     * @param cell
     * @param formulaEvaluator
     * @return
     */
    public static Double getNumericCellValue1(Cell cell, FormulaEvaluator formulaEvaluator) {
        if (cell == null) {
            return null;
        }
        if (cell.getCellType().equals(CellType.NUMERIC)
                || formulaEvaluator.evaluateFormulaCell(cell).equals(CellType.NUMERIC)) {
            //获取到科学计数值
            return BigDecimal.valueOf(cell.getNumericCellValue()).doubleValue();
        } else if (cell.getCellType().equals(CellType.FORMULA)) {
            CellValue evaluate = formulaEvaluator.evaluate(cell);
            if (evaluate.getCellType().equals(CellType.NUMERIC)) {
                return BigDecimal.valueOf(cell.getNumericCellValue()).doubleValue();
            }
            if (evaluate.getCellType().equals(CellType.STRING) && !StringUtils.isBlank(cell.getStringCellValue())) {
                if (NumberUtils.isCreatable(cell.getStringCellValue())) {
                    return BigDecimal.valueOf(Double.parseDouble(cell.getStringCellValue())).doubleValue();
                }
            }
        }
        return null;
    }


    /**
     * 关闭表格
     *
     * @param workbook
     */
    public static void closeWorkBook(Workbook workbook) {
        if (workbook != null) {
            try {
                workbook.close();
            } catch (IOException e) {
                log.error("", e);
            }
        }
    }

    /**
     * 存在公式空行判断
     *
     * @param row
     * @param formulaEvaluator
     * @return
     */
    public static boolean isRowEmpty(XSSFRow row, FormulaEvaluator formulaEvaluator) {
        if (isRowEmpty(row)) {
            return true;
        }
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && !cell.getCellType().equals(CellType.BLANK)) {
                if (cell.getCellType().equals(CellType.FORMULA)) {
                    CellValue evaluate = formulaEvaluator.evaluate(cell);
                    if (StringUtils.isNotBlank(evaluate.formatAsString().replace("\"", ""))) {
                        return false;
                    }
                }
            }
        }
        return true;

    }


    /**
     * 校验excel文件sheet数量
     *
     * @param file
     * @param expectedCount 期望的sheet数量
     */
    public static void checkSheetCount(MultipartFile file, int expectedCount) {
        Workbook workbook = null;
        try {
            workbook = WorkbookFactory.create(file.getInputStream());
            if (workbook.getNumberOfSheets() != expectedCount) {
                throw new ResponseException(RespCodeEnum.IMPORT_FILE_FORMAT_WRONG);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ResponseException(RespCodeEnum.IMPORT_FILE_FORMAT_WRONG);
        } finally {
            closeWorkBook(workbook);
        }
    }


    /**
     * 复制单元格
     *
     * @param sourceCell
     * @param targetCell
     */
    public static void copyCell(Cell sourceCell, Cell targetCell) {
        if (sourceCell == null) {
            return;
        }
        try {
            // 不同数据类型处理
            CellType cellTypeEnum = sourceCell.getCellType();
            switch (cellTypeEnum) {
                case STRING:
                    targetCell.setCellValue(sourceCell.getStringCellValue());
                    break;
                case NUMERIC:
                    targetCell.setCellValue(sourceCell.getNumericCellValue());
                    break;
                case FORMULA:
                    targetCell.setCellFormula(sourceCell.getCellFormula());
                    break;
                case BOOLEAN:
                    targetCell.setCellValue(sourceCell.getBooleanCellValue());
                    break;
                case ERROR:
                    targetCell.setCellValue(sourceCell.getErrorCellValue());
                    break;
                default:
                    targetCell.setBlank();
                    break;
            }
        } catch (Exception e) {
            log.error("复制单元格数据发生错误", e);
        }

    }

    /**
     * 清空excel指定的行数 * 列数范围
     *
     * @param templateResourceSheet
     * @param rowNum
     * @param columnNum
     */
    public static void clearSheet(Sheet templateResourceSheet, Integer rowNum, Integer columnNum) {
        for (int i = 0; i < rowNum; i++) {
            for (int j = 0; j < columnNum; j++) {
                Row row = templateResourceSheet.getRow(i);
                if (row != null) {
                    Cell cell = row.getCell(j);
                    if (cell != null) {
                        cell.setBlank();
                    }
                }
            }
        }
    }

    /**
     * 清空excel指定的行数 * 列数范围
     *
     * @param templateResourceSheet
     * @param rowNumStart
     * @param rowNumEnd
     * @param columnNumStart
     * @param columnNumEnd
     */
    public static void clearSheet(Sheet templateResourceSheet, Integer rowNumStart, Integer rowNumEnd, Integer columnNumStart, Integer columnNumEnd) {
        for (int i = rowNumStart; i < rowNumEnd; i++) {
            Row row = templateResourceSheet.getRow(i);
            if (row == null) {
                continue;
            }
            for (int j = columnNumStart; j < columnNumEnd; j++) {
                Cell cell = row.getCell(j);
                if (cell != null) {
                    cell.setBlank();
                }
            }
        }
    }

    ///**
    // * 导入excel前的数据校验
    // * @param
    // * @return
    // */
    //public static InputStream verifyBeforeImport(MultipartFile file) {
    //    String filename = file.getOriginalFilename();
    //    if (!ExcelUtil.isExcelFile(filename)) {
    //        throw new ResponseException(RespCodeEnum.PARSING_DATA_IS_EMPTY);
    //    }
    //    InputStream inputStream;
    //    try {
    //        inputStream = file.getInputStream();
    //    } catch (IOException e) {
    //        log.error("IO异常", e);
    //        throw new ResponseException(RespCodeEnum.IMPORT_FILE_FORMAT_WRONG);
    //    }
    //    return inputStream;
    //}

    /**
     * 获取excel文件
     *
     * @param
     * @return
     */
    public static byte[] exportDefaultExcel(String templatePath) {
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource resource = resolver.getResource(templatePath);
        if (!resource.exists()) {
            throw new ResponseException(RespCodeEnum.TEMPLATE_NOT_EXIST);
        }
        InputStream bis = null;
        try {
            bis = new BufferedInputStream(resource.getInputStream());
            byte[] buffer = new byte[bis.available()];
            bis.read(buffer);
            return buffer;
        } catch (IOException ex) {
            log.error("文件获取失败", ex);
            throw new ResponseException(RespCodeEnum.FILE_DOWNLOAD_FAILED);
        } finally {
            IOUtils.closeQuietly(bis);
        }
    }


    /**
     * 通过sheet名称,清空sheet中的内容
     *
     * @param sheetName sheet名称
     */
    public static void cleanSheet(ExcelWriter excelWriter, String sheetName) {
        if (Objects.isNull(excelWriter) || StringUtils.isEmpty(sheetName)) {
            return;
        }
        Workbook workbook = excelWriter.writeContext().writeWorkbookHolder().getWorkbook();
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet != null) {
            // 清空sheet中的内容
            WriteSheet writeSheet = EasyExcelFactory.writerSheet(sheetName)
                    .registerWriteHandler(new AdaptiveColumnWidthStrategy())
                    .build();
            excelWriter.write(new ArrayList<>(), writeSheet);
        }
    }

    /**
     * 根据sheet名称,新增sheet页
     * 根据名称查询到sheet页，如果已存在则不做任何改动，如果不存在则新增对应sheet页
     *
     * @param sheetName sheet名称
     * @param head      表头 （任传一个就行）
     * @param clazz     表头的类 （任传一个就行）
     */
    public static void addSheet(ExcelWriter excelWriter, String sheetName, List<List<String>> head, Class<?> clazz) {
        if (Objects.isNull(excelWriter) || StringUtils.isEmpty(sheetName)) {
            return;
        }
        Workbook workbook = excelWriter.writeContext().writeWorkbookHolder().getWorkbook();
        Sheet sheet = workbook.getSheet(sheetName);
        if (Objects.isNull(sheet)) {
            // 新增sheet页
            WriteSheet writeSheet = EasyExcelFactory.writerSheet(sheetName)
                    .registerWriteHandler(new AdaptiveColumnWidthStrategy())
                    .registerWriteHandler(new HeaderRgbWriteHandler())
                    .registerWriteHandler(new WidthCellWriteHandler())
                    .build();
            if (!CollectionUtils.isEmpty(head)) {
                writeSheet.setHead(head);
            } else {
                writeSheet.setClazz(clazz);
            }
            excelWriter.write(new ArrayList<>(), writeSheet);
        }
    }

    /**
     * 清空excel指定sheet并转成byte数据
     */
    public static InputStream clearSheet(InputStream templateInputStream, String sheetNames) {
        File tempFile = null;
        try {
            ZipSecureFile.setMinInflateRatio(-1.0d);
            Workbook workbook = WorkbookFactory.create(templateInputStream);
            String[] split = sheetNames.split(Constants.SEP);
            for (String sheetName : split) {
                Sheet sheet = workbook.getSheet(sheetName);
                if (Objects.nonNull(sheet)) {
                    int lastRowNum = sheet.getLastRowNum();
                    for (int i = 1; i <= lastRowNum; i++) {
                        Row row = sheet.getRow(i);
                        if (Objects.nonNull(row)) {
                            sheet.removeRow(row);
                        }
                    }
                }
            }
            // 创建临时文件
            tempFile = File.createTempFile("temp", ".xlsx");
            //设置打开后自动执行公式
            workbook.setForceFormulaRecalculation(true);
            workbook.write(new FileOutputStream(tempFile));
            workbook.close();
            return new FileInputStream(tempFile);
        } catch (Exception e) {
            log.warn("装换文件异常,{}", e.getMessage());
            throw new ResponseException("装换文件异常");
        } finally {
            if (Objects.nonNull(tempFile)) {
                // 删除临时文件
                tempFile.delete();
            }
        }
    }

    /**
     * 处理单据模式导入数据，判断导入数据 统计导入结果
     *
     * @param importWorkbook
     * @param templateFile
     * @param excelTemplateSetDTO
     * @return
     */
    public static <T> List<T> executeDataToTarget(Workbook importWorkbook, File templateFile, ExcelTemplateSetDTO excelTemplateSetDTO, Class<T> classes) throws IOException {
        List<T> list = new ArrayList<>();
        Sheet importSheet = importWorkbook.getSheetAt(0);
        int rowTotal = importSheet.getLastRowNum();
        Workbook templateWorkbook = WorkbookFactory.create(templateFile);
        // 起始行数，默认为第3行, 但程序中行数是从0开始,所以减1
        int startLine = excelTemplateSetDTO.getStartLine() - 1;
        try {
            Sheet templateResourceSheet = templateWorkbook.getSheetAt(2);
            for (int i = startLine; i <= rowTotal; i++) {
                if (importSheet.getRow(i) == null) {
                    continue;
                }
                ExcelUtil.clearSheet(templateResourceSheet, startLine + 1, excelTemplateSetDTO.getColumnNum());
                Row templateResourceSheetRow = templateResourceSheet.getRow(startLine);
                if (templateResourceSheetRow == null) {
                    templateResourceSheetRow = templateResourceSheet.createRow(startLine);
                }
                for (int k = 0; k < excelTemplateSetDTO.getColumnNum(); k++) {
                    Row row = importSheet.getRow(i);
                    if (row == null) {
                        continue;
                    }
                    Cell xssfCell = row.getCell(k);
                    if (xssfCell != null) {
                        // 复制之前清除公式
                        ExcelDeleteRowUtils.clearExcelFormal(xssfCell);
                        ExcelUtil.copyCell(xssfCell, templateResourceSheetRow.createCell(k));
                    }
                }
                // 打开工作簿时应用程序是否应执行完全重新计算。
                templateWorkbook.setForceFormulaRecalculation(true);
                // 强行刷新单元格公式 计算公式保存结果，但不改变公式
                BaseFormulaEvaluator.evaluateAllFormulaCells(templateWorkbook);
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                templateWorkbook.write(outputStream);
                ByteArrayInputStream byteStream = new ByteArrayInputStream(outputStream.toByteArray());
                IOUtils.closeQuietly(outputStream);
                List<T> read = EasyExcelUtil.dynamicColumnRead(byteStream, classes, 1, 2);
                if (!CollectionUtils.isEmpty(read)) {
                    T saleOrderImportDTO = read.get(0);
                    list.add(saleOrderImportDTO);
                }
                log.info("读取" + i + "条数据");
            }
            return list;
        } finally {
            ExcelUtil.closeWorkBook(templateWorkbook);
            ExcelUtil.closeWorkBook(importWorkbook);
        }
    }

}

