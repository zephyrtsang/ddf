package com.yelink.dfs.utils;

import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.util.WorkBookUtil;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.ResponseException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFFormulaEvaluator;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbookType;
import org.springframework.http.MediaType;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 这个类在2.16版本废弃
 * 默认模板下载不要使用硬代码编写，需要使用excel表格文件下载
 * 因为默认模板中不包含报表或数据的映射关系，不符合需求
 *
 * @author sunwu
 * @Date 2023/3/28 16:04
 */
@Slf4j
@Deprecated
public class ExcelTemplateExportUtils {

    /**
     * 下载默认导出模板
     */
    public static <T> void downloadDefaultExportTemplate(HttpServletResponse response, String fileName, Class<T> exportClass) {
        downloadDefaultExportData(response, fileName, exportClass, new ArrayList<>());
    }

    /**
     * 默认导出模板 填充数据并导出
     */
    public static <T> void downloadDefaultExportData(HttpServletResponse response, String fileName, Class<T> exportClass, List<T> records) {
        File defaultExportFile = createDefaultExportFile();
        try(InputStream fileInputStream = new FileInputStream(defaultExportFile);) {
            downloadExportData(response, fileInputStream, fileName, exportClass, records);
        } catch (IOException e) {
            log.error("下载默认导出模板失败,", e);
            throw new ResponseException("下载默认导出模板失败");
        } finally {
            FileUtils.deleteQuietly(defaultExportFile);
        }
    }

    /**
     * 自定义导出模板 填充数据并导出
     */
    public static <T> void downloadExportData(HttpServletResponse response, InputStream templateInputStream, String fileName, Class<T> exportClass, List<T> records) {
        try(OutputStream os = response.getOutputStream();) {
            fileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name());
            response.setHeader("Content-disposition", "attachment;filename=\"" + fileName + "\"; filename*=utf-8'zh_cn'" + fileName);
            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());

            ExcelWriter excelWriter = EasyExcelFactory
                    .write(os)
                    .withTemplate(templateInputStream)
                    .build();
            Workbook workbook = excelWriter.writeContext().writeWorkbookHolder().getWorkbook();
            // 删除原始数据sheet页
            ExcelUtils.removeSheet(workbook, "原始数据");
            // 重新生成这个sheet并填充数据
            WriteSheet writeSheet = EasyExcelFactory.writerSheet("原始数据")
                    .head(exportClass)
                    .build();
            excelWriter.write(records, writeSheet);
            // 打开工作簿时应用程序是否应执行完全重新计算。
            workbook.setForceFormulaRecalculation(true);
            // 强行刷新单元格公式 计算公式保存结果，但不改变公式
            XSSFFormulaEvaluator.evaluateAllFormulaCells(workbook);
            excelWriter.finish();
        } catch (IOException e) {
            log.error("导出数据失败,", e);
            throw new ResponseException("导出数据失败");
        } finally {
            IOUtils.closeQuietly(templateInputStream);
        }
    }

    /**
     * 创建默认导出文件,注意:用完之后要删除
     */
    private static File createDefaultExportFile() {
        // 创建一个空白临时文件
        File temTemplateFile = FileUtil.createTempFile(UUID.randomUUID() + Constant.XLSX);
        try(FileOutputStream fileOutputStream = new FileOutputStream(temTemplateFile);
            Workbook workBook = new XSSFWorkbook(XSSFWorkbookType.XLSX);) {
            WorkBookUtil.createSheet(workBook, "原始数据");
            WorkBookUtil.createSheet(workBook, "目标数据");
            workBook.write(fileOutputStream);
            return temTemplateFile;
        } catch (IOException e) {
            FileUtils.deleteQuietly(temTemplateFile);
            log.error("创建默认导出模板文件失败,", e);
            throw new ResponseException("创建默认导出模板文件失败");
        }
    }

}
