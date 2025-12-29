package com.yelink.dfscommon.utils;

import com.alibaba.excel.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 删除EXCEL空行、sheet、单元格公式
 *
 * @author shenzm
 * @Date 2022-10-18 12:01
 */
@Slf4j
public class ExcelDeleteRowUtils {


    /**
     * 删除Excel公式
     * @param excelUrl
     * @throws IOException
     */
    public static void deleteExcelFormula(String excelUrl) throws IOException {
        FileInputStream fileInputStream = new FileInputStream(excelUrl);
        XSSFWorkbook workbook = new XSSFWorkbook(fileInputStream);
        Iterator<Sheet> iterator = workbook.iterator();
        //遍历sheet
        while (iterator.hasNext()) {
            XSSFSheet sheet = (XSSFSheet) iterator.next();
            int lastRowNum = sheet.getLastRowNum();
            for(int x=0;x<lastRowNum;x++){
                XSSFRow row = sheet.getRow(x);
                if(row!=null){
                    for (int cellIndex = row.getFirstCellNum(); cellIndex < row.getLastCellNum(); cellIndex++) {
                        XSSFCell cell = row.getCell(cellIndex);
                        if (cell != null) {
                            //当单元格存在公式时，删除公式
                            clearExcelFormal(cell);
                        }
                    }
                }
            }
        }
        OutputStream os = new BufferedOutputStream(new FileOutputStream(excelUrl));
        workbook.write(os);
        fileInputStream.close();
        os.flush();
        os.close();
    }

    /**
     * 清除单元格公式
     * @param xssfCell
     */
    public static void clearExcelFormal(Cell xssfCell) {
        CellType cellTypeEnum = xssfCell.getCellType();
        if (cellTypeEnum.equals(CellType.FORMULA)) {
            String cellFormula = xssfCell.getCellFormula();
            if (!cellFormula.isEmpty()) {
                xssfCell.removeFormula();
            }
        }
    }

    /**
     * 删除excel页
     * @param targetFileName
     * @param num
     */
    public static void deleteSheet(String targetFileName, int num) {
        Workbook workbook = null;
        FileInputStream inputStream= null;
        try {
            inputStream= new FileInputStream(targetFileName);
            workbook = new XSSFWorkbook(inputStream);
            List<Sheet> allSheet = getAllSheet(workbook);
            //当删除页存在时才能删除
            if (allSheet.size() >= num + 1) {
                workbook.removeSheetAt(num);
                fileWrite(targetFileName,workbook);
            }
        } catch (IOException e) {
            log.error("删除excel的sheet页错误",e);
            throw new RuntimeException(e);
        }finally {
            IOUtils.closeQuietly(inputStream);
            IOUtils.closeQuietly(workbook);
        }
    }
    /**
     * 写隐藏/删除后的Excel文件
     * @param targetFile  目标文件
     * @param wb          Excel对象
     * @throws Exception
     */
    public static void fileWrite(String targetFile,Workbook wb){
        FileOutputStream fileOut = null;
        try {
            fileOut = new FileOutputStream(targetFile);
            wb.write(fileOut);
            fileOut.flush();
            fileOut.close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }finally {
            IOUtils.closeQuietly(fileOut);
        }
    }

    /**
     * 判断Excel是否为空
     * @param row
     * @return
     */
    public static  boolean isEmptyRow(Row row) {
        //行不存在
        if (row == null) {
            return true;
        }
        //第一个列位置
        int firstCellNum = row.getFirstCellNum();
        //最后一列位置
        int lastCellNum = row.getLastCellNum();
        //空列数量
        int nullCellNum = 0;
        for (int c = firstCellNum; c < lastCellNum; c++) {
            Cell cell = row.getCell(c);
            if (null == cell || CellType.BLANK == cell.getCellType()) {
                nullCellNum++;
                continue;
            }
            if (cell.getCellType() == CellType.STRING) {
                String cellValue = cell.getStringCellValue().trim();
                if (StringUtils.isEmpty(cellValue)) {
                    nullCellNum++;
                }
            }
            if (cell.getCellType() == CellType.NUMERIC) {
                String cellValue = String.valueOf(cell.getNumericCellValue());
                if (StringUtils.isEmpty(cellValue)) {
                    nullCellNum++;
                }
            }


        }
        //所有列都为空
        if (nullCellNum == (lastCellNum - firstCellNum)) {
            return true;
        }
        return false;
    }

    /**
     * 删除sheet中空行
     * @param sheet
     */
    public static void removeEmptyRows(Sheet sheet) {
        int maxRow = sheet.getLastRowNum();
        for (int r = 0; r < maxRow; r++) {
            Row row = sheet.getRow(r);
            if (isEmptyRow(row)) {
                removeMergedRegionInEmptyRow(sheet, r);
            }
        }
        // 刪除空行
        for (int r = 1; r < maxRow; r++) {
            Row row = sheet.getRow(r);
            if (isEmptyRow(row)) {
                removeRow(sheet, r, maxRow);
            }
        }
    }
    /**
     * 删除sheet中空行
     * @param sheet
     */
    public static void removeEmptyRows(Sheet sheet,int num) {
        int maxRow = sheet.getLastRowNum();
        for (int r = num; r < maxRow; r++) {
            Row row = sheet.getRow(r);
            if (isEmptyRow(row)) {
                removeMergedRegionInEmptyRow(sheet, r);
            }
        }
        // 刪除空行
        for (int r = num; r < maxRow; r++) {
            Row row = sheet.getRow(r);
            if (isEmptyRow(row)) {
                removeRow(sheet, r, maxRow);
            }
        }
    }


        /**
         * 移除空行
         *
         * @param sheet
         * @param rowIndex
         * @param maxRow   此参数不能动态从sheet获取
         */
        public static  void removeRow(Sheet sheet, int rowIndex, int maxRow) {
            int moveLines = -1;
            // 对下一行判空 寻找移动起点行
            while (rowIndex < maxRow && isEmptyRow(sheet.getRow(rowIndex + 1))) {
                rowIndex++;
                moveLines--;
            }
            int lastRowNum = sheet.getLastRowNum();
            if (rowIndex >= 0 && rowIndex < lastRowNum) {
                //将行号为rowIndex+1到最后一个单元格全部上移moveLines行，以便删除空行
                sheet.shiftRows(rowIndex+1, lastRowNum, moveLines,true,true);
            }
            // 最后判断最后一行是否为空 删除无用数据
            if (rowIndex == lastRowNum) {
                Row removingRow = sheet.getRow(rowIndex);
                if (removingRow != null) {
                    sheet.removeRow(removingRow);
                }
            }
        }


    /**
     * @param sheet
     * @param row    删除该行所有合并单元格
     */
    public static  void removeMergedRegionInEmptyRow(Sheet sheet, int row) {
        int sheetMergeCount = sheet.getNumMergedRegions();//获取所有的单元格
        //用于保存要移除的那个单元格序号
        List<Integer> indexs = new ArrayList<>();
        for (int i = 0; i < sheetMergeCount; i++) {
            CellRangeAddress ca = sheet.getMergedRegion(i); //获取第i个单元格
            int firstRow = ca.getFirstRow();
            int lastRow = ca.getLastRow();
            if (row == firstRow || row == lastRow) {
                indexs.add(i);
            }
        }
        // 删除该行所有合并单元格
        sheet.removeMergedRegions(indexs);
    }


    /**
     * 刪除excel文件中的空行
     * @param targetFileName 必須是excel文件
     */
    public static void deleteExcelEmptyRows(File targetFileName) {
        InputStream inp = null;
        Workbook workbook = null;
        OutputStream fileOut = null;
        try {
            inp = Files.newInputStream(targetFileName.toPath());
            workbook = WorkbookFactory.create(inp);
            //获取需要删除的Sheet
            List<Sheet> allSheet = getAllSheet(workbook);
            for (Sheet sheet : allSheet) {
                ExcelDeleteRowUtils.removeEmptyRows(sheet);
            }
            fileOut = Files.newOutputStream(targetFileName.toPath());
            workbook.write(fileOut);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            IOUtils.closeQuietly(inp);
            ExcelUtil.closeWorkBook(workbook);
            IOUtils.closeQuietly(fileOut);
        }
    }

    /**
     * 刪除excel文件中的空行
     *
     * @param path 必須是excel文件
     */
    public static void deleteExcelEmptyRows(String path,int num) {
        ExcelManageUtils.authrolizeLicense();
        com.aspose.cells.Workbook wb = null;
        try {
            wb = new com.aspose.cells.Workbook(path);
            PdfUtil.deleteWorkbookEmptyRow(wb, num);
            int beforeCount = wb.getWorksheets().getCount();
            wb.save(path);
            int count = wb.getWorksheets().getCount();
            wb.dispose();
            //非正版包save后会生成一个带水印的sheet需要删除
            if (beforeCount < count) {
                ExcelDeleteRowUtils.deleteSheet(path,count-1);
            }
        } catch (Exception e) {
            log.error("删除EXCEL行出错");
        } finally {
            wb.dispose();
        }

    }

    /**
     * 获取EXCEL中含有多少sheet
     * @param workbook
     * @return
     */
    public static List<Sheet> getAllSheet(Workbook workbook) {
        Iterator<Sheet> iterator = workbook.sheetIterator();
        List<Sheet> sheets = new ArrayList<>();
        while (iterator.hasNext()) {
            sheets.add(iterator.next());
        }
        return sheets;
    }
}
