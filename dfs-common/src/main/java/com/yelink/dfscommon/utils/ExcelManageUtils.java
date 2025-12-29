package com.yelink.dfscommon.utils;

import com.aspose.cells.License;
import com.aspose.cells.SaveFormat;
import com.aspose.cells.Workbook;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.yelink.dfscommon.entity.common.ExcelExportTemplateSetDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.BaseFormulaEvaluator;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.util.IOUtils;
import org.apache.poi.util.Units;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.util.FileCopyUtils;
import org.springframework.util.ObjectUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * 设置EXCEL行高、合并多个EXCEL
 *
 * @author shenzm
 * @Date 2022-12-18 12:01
 */
@Slf4j
public class ExcelManageUtils {


    public static boolean authrolizeLicense() {
        boolean result = false;
        InputStream is = null;
        try {
            is = License.class.getResourceAsStream("/com.aspose.cells.lic_2999.xml");
            if (is != null) {
                License asposeLicense = new License();
                asposeLicense.setLicense(is);
                result = true;
            } else {
                log.warn("Aspose license file not found: /com.aspose.cells.lic_2999.xml");
            }
        } catch (Exception e) {
            log.error("Failed to authorize Aspose license", e);
        } finally {
            if (is != null) {
                try {
                    is.close();
                } catch (Exception e) {
                    log.error("Failed to close license input stream", e);
                }
            }
        }
        return result;
    }
    /**
     * 删除原始数据页、空白行
     *
     * @param excelPath
     * @param startDelete
     * @param endDelete
     * @param bool  是否删除空行
     */
    public static void dealExcelByPath(String excelPath, int startDelete, int endDelete, boolean bool) throws Exception {
        authrolizeLicense();
        Workbook workbook = null;
        try {
            workbook = new Workbook(excelPath);
            //执行公式
            workbook.calculateFormula();
            //移除剩下的excel
            int index1 = startDelete;
            while (index1 < endDelete) {
                workbook.getWorksheets().removeAt(startDelete);
                index1++;
            }
            if (bool) {
                // 删除空白行
                PdfUtil.deleteWorkbookEmptyRow(workbook);
            }
            int count = workbook.getWorksheets().getCount();
            workbook.save(excelPath);
            //删除aspose生成的最后一个excel(save一次就会生成一个带水印的sheet)
            ExcelDeleteRowUtils.deleteSheet(excelPath, count);
        } finally {
            workbook.dispose();
        }

    }

    /**
     * 删除原始数据页、空白行
     *
     * @param excelFiles
     * @param startDelete
     * @param endDelete
     * @param bool  是否删除空行
     */
    public static void dealExcel(File[] excelFiles, int startDelete, int endDelete, boolean bool) throws Exception {
        authrolizeLicense();
        Workbook workbook = null;
        try {
            for (int i = 0; i < excelFiles.length; i++) {
                workbook = new Workbook(excelFiles[i].getPath());
                //执行公式
                workbook.calculateFormula();
                //移除剩下的excel
                int index1 = startDelete;
                while (index1 < endDelete) {
                    workbook.getWorksheets().removeAt(startDelete);
                    index1++;
                }
                if (bool) {
                    // 删除空白行
                    PdfUtil.deleteWorkbookEmptyRow(workbook);
                }
                int beforeCount = workbook.getWorksheets().getCount();
                workbook.save(excelFiles[i].getPath());
                int count = workbook.getWorksheets().getCount();
                workbook.dispose();
                //删除aspose生成的最后一个excel，正版包不会生成不需要删除
                if (count != beforeCount) {
                    ExcelDeleteRowUtils.deleteSheet(excelFiles[i].getPath(),count-1);
                }
            }
        } finally {
            if (workbook != null) {
                workbook.dispose();
            }
        }

    }
    /**
     * 合并excel
     * @param excelFiles
     * @param targetPath
     * @return
     * @throws Exception
     */
    public static File mergerExcelsAndDeleteRow(File[] excelFiles, String targetPath,int num,boolean bool) throws Exception{
        authrolizeLicense();
        Workbook workbook = null;
        try {
            if (excelFiles.length > 0) {
                workbook = new Workbook(excelFiles[0].getPath());
                for (int i = 1; i < Objects.requireNonNull(excelFiles).length; i++) {
                    Workbook workbook1 = new Workbook(excelFiles[i].getPath());
                    workbook.combine(workbook1);
                    workbook1.dispose();
                }
                if (bool) {
                    PdfUtil.deleteWorkbookEmptyRow(workbook,num);
                }
                workbook.save(targetPath);
                int count = workbook.getWorksheets().getCount();
                workbook.dispose();
                //去除Excel公式
                ExcelDeleteRowUtils.deleteExcelFormula(targetPath);
                //删除aspose生成的最后一个excel，正版包不会生成不需要删除
                if (count != excelFiles.length) {
                    ExcelDeleteRowUtils.deleteSheet(targetPath,count-1);
                }
                return new File(targetPath);
            }
        }finally{
            if(workbook != null){
                workbook.dispose();
            }
        }
        return null;
    }

    /**
     * 合并excel
     * @param excelFiles
     * @param targetPath
     * @return
     * @throws Exception
     */
    public static File mergerExcels(File[] excelFiles, String targetPath) throws Exception{
        authrolizeLicense();
        Workbook workbook = null;
        try {
            if (excelFiles.length > 0) {
                workbook = new Workbook(excelFiles[0].getPath());
                for (int i = 1; i < Objects.requireNonNull(excelFiles).length; i++) {
                    Workbook workbook1 = new Workbook(excelFiles[i].getPath());
                    workbook.combine(workbook1);
                    workbook1.dispose();
                }
                workbook.save(targetPath);
                int count = workbook.getWorksheets().getCount();
                workbook.dispose();
                //去除Excel公式
                ExcelDeleteRowUtils.deleteExcelFormula(targetPath);
                //删除aspose生成的最后一个excel，正版包不会生成不需要删除
                if (count != excelFiles.length) {
                    ExcelDeleteRowUtils.deleteSheet(targetPath,count-1);
                }
                return new File(targetPath);
            }
        }finally{
            if(workbook != null){
                workbook.dispose();
            }
        }
        return null;
    }





    /**
     * 调整Excel行高
     * @param excelUrl   文件路径
     * @throws IOException
     */
    public static void changeExcelHeight(String excelUrl) {
        authrolizeLicense();
        FileInputStream fileInputStream = null;
        XSSFWorkbook workbook = null;
        OutputStream os = null;
        try {
            fileInputStream = new FileInputStream(excelUrl);
            workbook = new XSSFWorkbook(fileInputStream);
            Iterator<Sheet> iterator = workbook.iterator();
            while (iterator.hasNext()) {
                XSSFSheet sheet = (XSSFSheet) iterator.next();
                int lastRowNum = sheet.getLastRowNum();
                for(int x=0;x<lastRowNum;x++){
                    XSSFRow row = sheet.getRow(x);
                    if(row!=null &&  row.getPhysicalNumberOfCells()!=0){
                        ExcelManageUtils.calcAndSetRowHeigt(sheet.getRow(x));
                    }
                }
            }
            os = new BufferedOutputStream(new FileOutputStream(excelUrl));
            workbook.write(os);
            os.flush();
        } catch (Exception e) {
            log.error("Excel行高调整失败",e);
        }finally {
            IOUtils.closeQuietly(fileInputStream);
            IOUtils.closeQuietly(os);
            IOUtils.closeQuietly(workbook);
        }
    }

    /**
     * 一行一行调整
     * @param sourceRow
     * @throws UnsupportedEncodingException
     */
    public static void calcAndSetRowHeigt(XSSFRow sourceRow)  {
        authrolizeLicense();
        for (int cellIndex = sourceRow.getFirstCellNum();
             cellIndex < sourceRow.getPhysicalNumberOfCells(); cellIndex++) {
            //行高
            double maxHeight = sourceRow.getHeight();
            XSSFCell sourceCell = sourceRow.getCell(cellIndex);
            //单元格的内容
            String cellContent = getCellContentAsString(sourceCell);
            if (null == cellContent || "".equals(cellContent)) {
                continue;
            }
            //单元格的宽高及单元格信息
            Map<String, Object> cellInfoMap = getCellInfo(sourceCell);
            Integer cellWidth = (Integer) cellInfoMap.get("width");
            Integer cellHeight = (Integer) cellInfoMap.get("height");
            if (cellHeight > maxHeight) {
                maxHeight = cellHeight;
            }
            XSSFCellStyle cellStyle = sourceCell.getCellStyle();
            XSSFFont font = cellStyle.getFont();
            //字体的高度
            short fontHeight = font.getFontHeight();
            // cell内容字符串总宽度     256为单个字符所占的宽度       200 上下留的间隔自定义
            double cellContentWidth =( cellContent.getBytes().length  ) * fontHeight;
            double zifu =( cellContent.length()  ) * fontHeight;
            List<String> contentList = Arrays.asList(cellContent.split("\n"));
            //重新计算 宽度
            if (contentList.size() > 1) {
                cellContentWidth = 0.0;
                for (String content : contentList) {
                    double tempCountWidth = 0.0;
                    double tempWidth =( content.getBytes().length  ) * fontHeight;
                    double num =  tempWidth / cellWidth;
                    if (num > 1.0) {
                        tempCountWidth =( (int)num +1) * cellWidth;
                    }else {
                        tempCountWidth =  cellWidth;
                    }
                    cellContentWidth += tempCountWidth;
                }
            }
            //字符串需要的行数 不做四舍五入之类的操作
            double stringNeedsRows = (double) cellContentWidth / cellWidth;
            //小于一行补足一行
            if (stringNeedsRows < 1.0) {
                stringNeedsRows = 1.0;
            }
            //需要的高度    额外新增256的高度
            double stringNeedsHeight = (double) fontHeight * stringNeedsRows+200;
            //需要重设行高
            if (stringNeedsHeight > maxHeight) {
                maxHeight = stringNeedsHeight;
                //最后取天花板防止高度不够
                maxHeight = Math.ceil(maxHeight);
                //重新设置行高 同时处理多行合并单元格的情况
                Boolean isPartOfRowsRegion = (Boolean) cellInfoMap.get("isPartOfRowsRegion");
                if (isPartOfRowsRegion) {
                    Integer firstRow = (Integer) cellInfoMap.get("firstRow");

                    Integer lastRow = (Integer) cellInfoMap.get("lastRow");
                    //平均每行需要增加的行高
                    double addHeight = (maxHeight - cellHeight) / (lastRow - firstRow + 1);

                    for (int i = firstRow; i <= lastRow; i++) {
                        double rowsRegionHeight = sourceRow.getSheet().getRow(i).getHeight() + addHeight;
                        sourceRow.getSheet().getRow(i).setHeight((short) rowsRegionHeight);
                    }

                } else {
                    sourceRow.setHeight((short) maxHeight);
                }
            }
        }
    }

    /**
     * 解析一个单元格得到数据
     */
    private static String getCellContentAsString(XSSFCell cell) {
        if (null == cell) {
            return "";
        }
        String result = "";
        switch (cell.getCellType()) {
            case NUMERIC:
                String s = String.valueOf(cell.getNumericCellValue());
                if (s != null) {
                    if (s.endsWith(".0")) {
                        s = s.substring(0, s.length() - 2);
                    }
                }
                result = s;
                break;
            case STRING:
                result = cell.getStringCellValue() == null ? "" : cell.getStringCellValue().trim();
                break;
            case BLANK:
                break;
            case BOOLEAN:
                result = String.valueOf(cell.getBooleanCellValue());
                break;
            case ERROR:
                break;
            default:
                break;
        }
        return result;
    }

    /**
     * 获取单元格及合并单元格的宽度
     */
    private static Map<String, Object> getCellInfo(XSSFCell cell) {
        XSSFSheet sheet = cell.getSheet();
        int rowIndex = cell.getRowIndex();
        int columnIndex = cell.getColumnIndex();
        boolean isPartOfRegion = false;
        int firstColumn = 0;
        int lastColumn = 0;
        int firstRow = 0;
        int lastRow = 0;
        int sheetMergeCount = sheet.getNumMergedRegions();
        for (int i = 0; i < sheetMergeCount; i++) {
            CellRangeAddress ca = sheet.getMergedRegion(i);
            firstColumn = ca.getFirstColumn();
            lastColumn = ca.getLastColumn();
            firstRow = ca.getFirstRow();
            lastRow = ca.getLastRow();
            if (rowIndex >= firstRow && rowIndex <= lastRow) {
                if (columnIndex >= firstColumn && columnIndex <= lastColumn) {
                    isPartOfRegion = true;
                    break;
                }
            }
        }
        Map<String, Object> map = new HashMap<String, Object>();
        Integer width = 0;
        Integer height = 0;
        boolean isPartOfRowsRegion = false;
        if (isPartOfRegion) {
            for (int i = firstColumn; i <= lastColumn; i++) {
                width += sheet.getColumnWidth(i);
            }
            for (int i = firstRow; i <= lastRow; i++) {
                height += sheet.getRow(i).getHeight();
            }
            if (lastRow > firstRow) {
                isPartOfRowsRegion = true;
            }
        } else {
            width = sheet.getColumnWidth(columnIndex);
            height += cell.getRow().getHeight();
        }
        map.put("isPartOfRowsRegion", isPartOfRowsRegion);
        map.put("firstRow", firstRow);
        map.put("lastRow", lastRow);
        map.put("width", width);
        map.put("height", height);
        return map;
    }


    /**
     * 将表格指定sheet的指定格子数据转成二维码
     * @param workbook  当前excel
     * @param sheetIndex 指定的sheet下标、从0开始
     * @param excelExportTemplateSetDTO 编码参数
     * @param format 编码格式类型
     */
    public static void createCode(org.apache.poi.ss.usermodel.Workbook workbook, Integer sheetIndex, ExcelExportTemplateSetDTO excelExportTemplateSetDTO, BarcodeFormat format) {
        authrolizeLicense();
        ByteArrayOutputStream outputStream = null;
        try {
            Sheet sheet = workbook.getSheetAt(sheetIndex);
            //配置的二维码的X,Y轴不在sheet内的直接return
            if (sheet.getPhysicalNumberOfRows() < excelExportTemplateSetDTO.getY1() || sheet.getPhysicalNumberOfRows() < excelExportTemplateSetDTO.getY2()) {
                return;
            }
            Cell valueCell = sheet.getRow(excelExportTemplateSetDTO.getY1()).getCell(excelExportTemplateSetDTO.getX1(), Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
            if(null == valueCell){
                return;
            }
            ExcelDeleteRowUtils.clearExcelFormal(valueCell);
            String stringCellValue = valueCell.getStringCellValue();
            if (ObjectUtils.isEmpty(stringCellValue)) {
                return;
            }
            valueCell.setCellValue("");
            // 生成二维码图像
            BufferedImage qrCode = new BufferedImage(excelExportTemplateSetDTO.getWeight(), excelExportTemplateSetDTO.getHigh(), BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = qrCode.createGraphics();
            graphics.drawImage(qrCode,0,0,excelExportTemplateSetDTO.getWeight(), excelExportTemplateSetDTO.getHigh(),null);
            // 配置生成二维码的参数
            //MultiFormatWriter writer = new MultiFormatWriter();
            Map<EncodeHintType,Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8"); // 设置字符集
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H); // 设置纠错级别
            hints.put(EncodeHintType.MARGIN, 2); // 设置边距
            BitMatrix bitMatrix = new MultiFormatWriter().encode(stringCellValue, format, excelExportTemplateSetDTO.getWeight(), excelExportTemplateSetDTO.getHigh(),hints);
            for (int x = 0; x < excelExportTemplateSetDTO.getWeight(); x++) {
                for (int y = 0; y < excelExportTemplateSetDTO.getHigh(); y++) {
                    graphics.setColor(bitMatrix.get(x, y) ? java.awt.Color.BLACK : java.awt.Color.WHITE);
                    graphics.fillRect(x, y, 1, 1);
                }
            }
            // 将图像转换为字节数组
            outputStream = new ByteArrayOutputStream();
            ImageIO.write(qrCode, "png", outputStream);
            byte[] imageBytes = outputStream.toByteArray();
            // 将二维码图片插入到单元格中
            int pictureIdx = workbook.addPicture(imageBytes, org.apache.poi.ss.usermodel.Workbook.PICTURE_TYPE_PNG);
            Drawing<?> drawing = sheet.createDrawingPatriarch();
            //设置边距
            int margin = 6;
            int marginEmu = margin* Units.EMU_PER_PIXEL;
            XSSFClientAnchor anchor = new XSSFClientAnchor(marginEmu, marginEmu, -marginEmu, -marginEmu, excelExportTemplateSetDTO.getX1(), excelExportTemplateSetDTO.getY1()
                    , excelExportTemplateSetDTO.getX2(), excelExportTemplateSetDTO.getY2());
            drawing.createPicture(anchor, pictureIdx);
            // 把对应的生成的条码写入
            workbook.write(outputStream);
        }catch (IOException | WriterException e){
            log.error("二维码生成错误",e);
        }finally {
            IOUtils.closeQuietly(outputStream);
        }
    }


    /**
     * 指定单元格生成二维码
     *
     * @param outputStream
     * @param stringCellValue
     * @param workbook
     * @param sheet
     * @param excelExportTemplateSetDTO
     * @param format
     * @throws Exception
     */
    public static void createCode(ByteArrayOutputStream outputStream, String stringCellValue, org.apache.poi.ss.usermodel.Workbook workbook,
                                  Sheet sheet, ExcelExportTemplateSetDTO excelExportTemplateSetDTO, BarcodeFormat format) throws Exception {
        authrolizeLicense();
        // 生成二维码图像
        BufferedImage qrCode = new BufferedImage(excelExportTemplateSetDTO.getWeight(), excelExportTemplateSetDTO.getHigh(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = qrCode.createGraphics();
        graphics.drawImage(qrCode,0,0,excelExportTemplateSetDTO.getWeight(), excelExportTemplateSetDTO.getHigh(),null);
        BitMatrix bitMatrix = new MultiFormatWriter().encode(stringCellValue, format, excelExportTemplateSetDTO.getWeight(), excelExportTemplateSetDTO.getHigh());
        for (int x = 0; x < excelExportTemplateSetDTO.getWeight(); x++) {
            for (int y = 0; y < excelExportTemplateSetDTO.getHigh(); y++) {
                graphics.setColor(bitMatrix.get(x, y) ? java.awt.Color.BLACK : java.awt.Color.WHITE);
                graphics.fillRect(x, y, 1, 1);
            }
        }
        // 将图像转换为字节数组
        ImageIO.write(qrCode, "png", outputStream);
        byte[] imageBytes = outputStream.toByteArray();
        // 将二维码图片插入到单元格中
        int pictureIdx = workbook.addPicture(imageBytes, org.apache.poi.ss.usermodel.Workbook.PICTURE_TYPE_PNG);
        Drawing drawing = sheet.createDrawingPatriarch();
        XSSFClientAnchor anchor = new XSSFClientAnchor(0, 0, 0, 0, excelExportTemplateSetDTO.getX1(), excelExportTemplateSetDTO.getY1()
                , excelExportTemplateSetDTO.getX2(), excelExportTemplateSetDTO.getY2());
        drawing.createPicture(anchor, pictureIdx);
    }

    /**
     * 将inputStream转换成excel并执行公式输出对应的流
     * @param inputStream
     * @return
     */
    public static ByteArrayInputStream executeExcelFormula(InputStream inputStream) throws IOException {
        authrolizeLicense();
        //因为使用 PipedInputStream，所以可能导致inputStream不完整，所以为了避免inputStream不完整导致Workbook读取报错，添加以下代码
        byte[] excelData = FileCopyUtils.copyToByteArray(inputStream);
        Workbook workbook = null;
        try (ByteArrayInputStream bais = new ByteArrayInputStream(excelData);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()){
            workbook = new Workbook(bais);
            //执行公式
            workbook.calculateFormula();
            //保存到输出流
            workbook.save(outputStream, SaveFormat.XLSX);
            return new ByteArrayInputStream(outputStream.toByteArray());
        } catch (Exception e) {
            log.error("执行excel公式错误:", e);
        } finally {
            if (workbook != null) {
                workbook.dispose();
            }
        }
        return null;
    }
}
