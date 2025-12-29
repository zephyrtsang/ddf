package com.yelink.dfscommon.utils;

import com.aspose.cells.Cell;
import com.aspose.cells.Cells;
import com.aspose.cells.DateTime;
import com.aspose.cells.License;
import com.aspose.cells.PdfCompliance;
import com.aspose.cells.PdfSaveOptions;
import com.aspose.cells.Workbook;
import com.aspose.cells.Worksheet;
import com.aspose.cells.WorksheetCollection;
import com.itextpdf.awt.geom.Rectangle2D;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.PdfStamper;
import com.itextpdf.text.pdf.parser.ImageRenderInfo;
import com.itextpdf.text.pdf.parser.PdfReaderContentParser;
import com.itextpdf.text.pdf.parser.RenderListener;
import com.itextpdf.text.pdf.parser.TextRenderInfo;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ResponseException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.pdfbox.io.MemoryUsageSetting;
import org.apache.pdfbox.multipdf.PDFMergerUtility;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * @author sunwu
 * @Date 2022/10/8 14:36
 */
@Slf4j
public class PdfUtil {
    /**
     * 将多个pdf合并为一个pdf
     *
     * @param pdfFileList 要合并的pdf列表
     * @param targetPath 合并完成的pdf存放目录,示例： /root/data/temp/合并.pdf
     * @return 合并文件
     */
    public static File mergePdfsToSinglePdf(List<File> pdfFileList, String targetPath) {
        try {
            // 多个pdf合为一个pdf
            PDFMergerUtility mergePdf = new PDFMergerUtility();
            for (File pdf : pdfFileList) {
                if(pdf.exists() && pdf.isFile()){
                    // 循环添加要合并的pdf
                    mergePdf.addSource(pdf);
                }
            }
            // 设置合并生成pdf文件名称
            mergePdf.setDestinationFileName(targetPath);
            // 合并pdf
            mergePdf.mergeDocuments(MemoryUsageSetting.setupMainMemoryOnly());
            return new File(targetPath);
        } catch (IOException e) {
            log.error("多个pdf合并为一个pdf失败,{}", e.getMessage());
            throw new ResponseException("多个pdf合并为一个pdf失败");
        }
    }

    /**
     * excel转pdf
     *
     * @param excelFile        excel文件流
     * @param pdfDirectoryPath 目标文件存储路径
     * @param num   从第几行开始删除行
     */
    public static void excelToPdf(File excelFile, String pdfDirectoryPath, int num) {
        ExcelManageUtils.authrolizeLicense();
        if (!getLicense()) {
            // 验证License 若不验证则转化出的pdf文档会有水印产生
            return;
        }
        FileOutputStream fileOutputStream = null;
        String targetAddress= pdfDirectoryPath + Instant.now().toEpochMilli() + Constant.PDF;
        try {
            // 输出路径
            File pdfFile = new File(targetAddress);
            // 原始excel路径
            Workbook wb = new Workbook(excelFile.getPath());
            PdfSaveOptions pdfSaveOptions = new PdfSaveOptions();
            //设置合规性类型
            pdfSaveOptions.setCompliance(PdfCompliance.PDF_A_1_B);
            pdfSaveOptions.setCreatedTime(DateTime.getNow());
            //设置每个sheet的所有列打印到一个页面
            pdfSaveOptions.setAllColumnsInOnePagePerSheet(true);
            //将Excel内容展示在同一页
            //pdfSaveOptions.setOnePagePerSheet(true);
            PdfUtil.deleteWorkbookEmptyRow(wb,num);
            fileOutputStream = new FileOutputStream(pdfFile);
            wb.save(fileOutputStream,pdfSaveOptions);
            wb.dispose();
            replaceStr(targetAddress,pdfDirectoryPath + Instant.now().toEpochMilli() + Constant.PDF,"Evaluation Only. Created with Aspose.Cells for Java.Copyright 2003 - 2020 Aspose Pty Ltd.");
        } catch (Exception e) {
            log.error("excel转pdf文件失败",e);
        }finally {
            IOUtils.closeQuietly(fileOutputStream);
            FileUtils.deleteQuietly(new File(targetAddress));
        }
    }


    /**
     * excel转pdf
     * @param excelFile excel文件流
     * @param pdfDirectoryPath 目标文件存储路径
     */
    public static void excelToPdf(File excelFile, String pdfDirectoryPath) {
        ExcelManageUtils.authrolizeLicense();
        if (!getLicense()) {
            // 验证License 若不验证则转化出的pdf文档会有水印产生
            return;
        }
        FileOutputStream fileOutputStream = null;
        String targetAddress= pdfDirectoryPath + UUID.randomUUID() + Constant.PDF;
        try {
            // 输出路径
            File pdfFile = new File(targetAddress);
            // 原始excel路径
            Workbook wb = new Workbook(excelFile.getPath());
            wb.calculateFormula();
            //wb.getWorksheets().get(0).autoFitRows(true);
            //wb.getWorksheets().get(1).autoFitRows();
            PdfSaveOptions pdfSaveOptions = new PdfSaveOptions();
            //设置合规性类型
            pdfSaveOptions.setCompliance(PdfCompliance.PDF_A_1_B);
            pdfSaveOptions.setCreatedTime(DateTime.getNow());
            //设置每个sheet的所有列打印到一个页面
            pdfSaveOptions.setAllColumnsInOnePagePerSheet(true);
            //将Excel内容展示在同一页
            pdfSaveOptions.setOnePagePerSheet(true);
            fileOutputStream = new FileOutputStream(pdfFile);
            wb.save(fileOutputStream,pdfSaveOptions);
            wb.dispose();
            replaceStr(targetAddress,pdfDirectoryPath + UUID.randomUUID() + Constant.PDF,"Evaluation Only. Created with Aspose.Cells for Java.Copyright 2003 - 2020 Aspose Pty Ltd.");
        } catch (Exception e) {
            log.error("excel转pdf文件失败",e);
        }finally {
            IOUtils.closeQuietly(fileOutputStream);
            FileUtils.deleteQuietly(new File(targetAddress));
        }
    }

    /**
     * excel转pdf
     * @param excelFile excel文件流
     * @param pdfDirectoryPath 目标文件存储路径
     * @param startDelete 需要删除的sheet开始下标 闭
     * @param endDelete  需要删除的sheet结束下标  开
     *                   比如删除下标为1和2的sheet  那么需要传startDelete = 1 endDelete = 3
     * @param isDeleteEmptyRow 是否删除excel sheet页中的空白行
     *                         num  删除空白页指定从哪行开始删除，若num为-1则处理整个excel
     */
    public static void excelToPdf(File excelFile, String pdfDirectoryPath, int startDelete, int endDelete, boolean isDeleteEmptyRow) {
        ExcelManageUtils.authrolizeLicense();
        if (!getLicense()) {
            // 验证License 若不验证则转化出的pdf文档会有水印产生
            return;
        }
        FileOutputStream fileOutputStream = null;
        pdfDirectoryPath = pdfDirectoryPath.endsWith(File.separator) ? pdfDirectoryPath : pdfDirectoryPath + File.separator;
        String targetAddress = pdfDirectoryPath + UUID.randomUUID() + Constants.PDF;
        try {
            File pdfFile = new File(targetAddress);
            // 原始excel路径
            log.info("转换excel文件路径" + excelFile.getPath());
            Workbook wb = new Workbook(excelFile.getPath());
            wb.calculateFormula();
            //移除剩下的excel
            int index = startDelete;
            while (startDelete < endDelete){
                wb.getWorksheets().removeAt(index);
                startDelete ++;
            }
            // 删除空白页
            if (isDeleteEmptyRow) {
                deleteWorkbookEmptyRow(wb);
            }
            PdfSaveOptions pdfSaveOptions = new PdfSaveOptions();
            //设置合规性类型
            pdfSaveOptions.setCompliance(PdfCompliance.PDF_A_1_B);
            pdfSaveOptions.setCreatedTime(DateTime.getNow());
            //设置每个sheet的所有列打印到一个页面
            pdfSaveOptions.setAllColumnsInOnePagePerSheet(true);
            fileOutputStream = new FileOutputStream(pdfFile);
            wb.save(fileOutputStream,pdfSaveOptions);
            wb.dispose();
            replaceStr(targetAddress,pdfDirectoryPath + UUID.randomUUID() + Constants.PDF,"Evaluation Only. Created with Aspose.Cells for Java.Copyright 2003 - 2020 Aspose Pty Ltd.");
        } catch (Exception e) {
            log.error("excel转pdf文件失败",e);
        }finally {
            IOUtils.closeQuietly(fileOutputStream);
            FileUtils.deleteQuietly(new File(targetAddress));
        }
    }

    /**
     * 替换指定文字为白色的遮罩层
     * @param src 需要被转换的带全路径文件名
     * @param dest 转换之后pdf的带全路径文件名
     * @param replaceStr 指定转换的文字(水印的文字)
     */
    public static void replaceStr(String src, String dest, String replaceStr) {
        ExcelManageUtils.authrolizeLicense();
        try(InputStream srcInputStream = new FileInputStream(src);
            OutputStream fileOutputStream = new FileOutputStream(dest);) {
            List<String> resultList = new ArrayList<>();
            //不能直接把文件路径作为参数实例化PdfReader, 就算最后close了,PdfReader还是会被占用
            PdfReader reader = new PdfReader(srcInputStream);
            //获取指定文字的坐标(就是上一步生成的pdf水印)
            getKeyWords(reader,replaceStr,resultList);
            PdfStamper stamper = new PdfStamper(reader, fileOutputStream);
            for (int i = 1; i <= resultList.size(); i++) {
                String xy = resultList.get(i - 1);
                PdfContentByte canvas = stamper.getOverContent(i);
                canvas.saveState();
                //设置颜色
                canvas.setColorFill(BaseColor.WHITE);
                //解析坐标
                double x = Double.parseDouble(xy.split("--")[0]);
                double y = Double.parseDouble(xy.split("--")[1]) - 10;
                //后面2个参数分别是宽高
                canvas.rectangle(x, y, 450, 100);
                canvas.fill();
                canvas.restoreState();
            }
            stamper.close();
            reader.close();
        } catch (Exception e) {
            log.error("替换指定文字为白色的遮罩层错误",e);
        }
    }
    /**
     * 获取指定文字的坐标
     * @param pdfReader
     * @param replaceStr
     * @param resultList
     */
    private static void getKeyWords(PdfReader pdfReader, String replaceStr,List<String> resultList ) {
        try {
            int pageNum = pdfReader.getNumberOfPages();
            PdfReaderContentParser pdfReaderContentParser = new PdfReaderContentParser(
                    pdfReader);
            for (int i = 1; i <= pageNum; i++) {
                pdfReaderContentParser.processContent(i, new RenderListener() {
                    @Override
                    public void renderText(TextRenderInfo textRenderInfo) {
                        String text = textRenderInfo.getText(); // 整页内容
                        if (null != text && text.contains(replaceStr)) {
                            Rectangle2D.Float boundingRectange = textRenderInfo
                                    .getBaseline().getBoundingRectange();
                            String xy = boundingRectange.x + "--" + boundingRectange.y;
                            resultList.add(xy);
                        }
                    }

                    @Override
                    public void renderImage(ImageRenderInfo arg0) {
                        // TODO Auto-generated method stub
                    }

                    @Override
                    public void endTextBlock() {
                        // TODO Auto-generated method stub
                    }

                    @Override
                    public void beginTextBlock() {
                        // TODO Auto-generated method stub
                    }
                });
            }
        } catch (IOException e) {
            log.error("获取指定文字的坐标错误",e);
        }
    }
    public static boolean getLicense() {
        boolean result = false;
        InputStream is= null;
        try {
            is = ExcelTemplateImportUtil.class.getClassLoader().getResourceAsStream("excel-license.xml");
            // license.xml应放在..\WebRoot\WEB-INF\classes路径下
            License aposeLic = new License();
            aposeLic.setLicense(is);

            result = true;
        } catch (Exception e) {
            log.error("获取excel-license.xml文件失败",e);
        }finally {
            IOUtils.closeQuietly(is);
        }
        return result;
    }

    /**
     * 去除excel中每个sheet页中的空白行
     * 注意：如果要去除 .xlsm文件中通过公式计算得到的 sheet中的空白行,需要在调用改方法前计算公式
     */
    public static void deleteWorkbookEmptyRow(Workbook wb) {
        ExcelManageUtils.authrolizeLicense();
        WorksheetCollection worksheets = wb.getWorksheets();
        int count = worksheets.getCount();
        for (int i = 0; i < count; i++) {
            Worksheet worksheet = worksheets.get(i);
            Cells cells = worksheet.getCells();
            int firstRow = cells.getFirstCell().getRow();
            int lastRow = cells.getLastCell().getRow();

            for (int rowIndex = firstRow ; rowIndex <= lastRow ; rowIndex++) {
                com.aspose.cells.Row row = cells.getRows().get(rowIndex);
                if (isEmptyRow(row)) {
                    cells.deleteRows(rowIndex, 1, true);
                    // 重新赋值最后那一行的索引
                    lastRow = cells.getLastCell().getRow();
                    // 如果删除行或列，则内容会向上或向左移动。
                    rowIndex --;
                }
            }
        }
    }
    /**
     * 去除excel中每个sheet页中的空白行,从第NUM行开始
     * 注意：如果要去除 .xlsm文件中通过公式计算得到的 sheet中的空白行,需要在调用改方法前计算公式
     */
    public static void deleteWorkbookEmptyRow(Workbook wb,int num) {
        ExcelManageUtils.authrolizeLicense();
        WorksheetCollection worksheets = wb.getWorksheets();
        int count = worksheets.getCount();
        for (int i = 0; i < count; i++) {
            Worksheet worksheet = worksheets.get(i);
            Cells cells = worksheet.getCells();
            int lastRow = cells.getLastCell().getRow();
            for (int rowIndex = num ; rowIndex <= lastRow ; rowIndex++) {
                com.aspose.cells.Row row = cells.getRows().get(rowIndex);
                if (isEmptyRow(row)) {
                    cells.deleteRows(rowIndex, 1, true);
                    // 重新赋值最后那一行的索引
                    lastRow = cells.getLastCell().getRow();
                    // 如果删除行或列，则内容会向上或向左移动。
                    rowIndex --;
                }
            }
        }
    }
    /**
     * 判断excel该行是否为空行
     */
    private static boolean isEmptyRow(com.aspose.cells.Row row) {
        // 判断这一行是否都为空
        boolean isEmpty = true;
        if (!row.isBlank()) {
            int firstColumn = row.getFirstCell().getColumn();
            int lastColumn = row.getLastCell().getColumn();
            for (int columnIndex = firstColumn; columnIndex <= lastColumn ; columnIndex ++) {
                Cell cell = row.get(columnIndex);
                if (StringUtils.isNotEmpty(cell.getStringValue().trim())) {
                    isEmpty = false;
                    break;
                }
            }
        }
        return isEmpty;
    }




    /**
     * 合并Excel
     *
     * @param files
     * @param directoryPath
     * @param startDelete
     * @param endDelete
     */
 /*   public static File mergerExcels(File[] files, String directoryPath, int startDelete, int endDelete) {
        Workbook workbook = null;
        try {
            if (files.length > 0) {
                //处理第一个excel
                workbook = new Workbook(files[0].getPath());
                //删除原始数据页、空白行、空白页
                //dealExcel(workbook, startDelete, endDelete);
                //循环合并其余的Excel
                for (int i = 1; i < Objects.requireNonNull(files).length; i++) {
                    Workbook workbook1 = new Workbook(files[i].getPath());
                    //删除原始数据页、空白行、空白页
                   // dealExcel(workbook1, startDelete, endDelete);
                    //合并excel
                    workbook.combine(workbook1);
                    workbook1.dispose();
                }
                workbook.save(directoryPath);
                int count = workbook.getWorksheets().getCount();
                workbook.dispose();
                //去除Excel公式
                ExcelDeleteRowUtils.deleteExcelFormula(directoryPath);
                //删除aspose生成的最后一个excel
                ExcelDeleteRowUtils.deleteSheet(directoryPath,count-1);
                return new File(directoryPath);
            }
        } catch (Exception e) {
            log.error("excel合并失败",e);
            throw new RuntimeException(e);
        }finally {
            workbook.dispose();
        }
        return null;
    }*/


    /**
     * 将文件夹中的pdf文件合并成一个pdf文件
     *
     * @param pdfDirectoryPath
     * @param path
     * @return
     */
    public static File mergePdf(String pdfDirectoryPath, String path) {
        ExcelManageUtils.authrolizeLicense();
        try {
            PDFMergerUtility mergePdf = new PDFMergerUtility();
            File[] files = new File(pdfDirectoryPath).listFiles();
            if (Objects.isNull(files)) {
                return null;
            }
            //确保顺序
            Arrays.sort(files, (file1, file2) -> file2.getName().compareTo(file1.getName()));
            // 设置合并生成pdf文件名称
            mergePdf.setDestinationFileName(path);
            for (File file : files) {
                mergePdf.addSource(file);
            }
            mergePdf.mergeDocuments(MemoryUsageSetting.setupTempFileOnly());
            return new File(path);
        } catch (IOException e) {
            log.error("多个pdf合并为一个pdf失败,");
            throw new ResponseException("多个pdf合并为一个pdf失败");
        }
    }
}
