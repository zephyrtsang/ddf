package com.yelink.dfscommon.utils;

import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.write.builder.ExcelWriterBuilder;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.fill.FillConfig;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.asyncexcel.core.dto.FormFieldNameDTO;
import com.asyncexcel.core.exporter.DynamicExcelPropertyHandler;
import com.asyncexcel.core.inner.HeaderRgbWriteHandler;
import com.asyncexcel.core.inner.WidthCellWriteHandler;
import com.yelink.dfscommon.api.dfs.FormFieldInterface;
import com.yelink.dfscommon.common.excel.CustomCellWriteHandler;
import com.yelink.dfscommon.common.excel.HeaderRgbHandler;
import com.yelink.dfscommon.common.excel.ImportExcelDTO;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.SheetExportDataDTO;
import com.yelink.dfscommon.dto.common.config.FullRouteCodeDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author xiong
 * @Date 2021/9/9 18:04
 */
@Slf4j
@Component
public class EasyExcelUtil {

    /**
     * 导出Excel
     * 可根据表单配置动态获取自定义名称导出
     *
     * @param response     HTTP响应
     * @param data         数据列表
     * @param fileName     文件名
     * @param clazz        数据类型
     * @param fullPathCode 表单配置的配置路径
     */
    public static <T> void export(HttpServletResponse response, String fileName, String sheetName,
                                  List<T> data, Class<T> clazz, String fullPathCode) throws IOException {
        // 处理动态属性
        DynamicExcelPropertyHandler excelPropertyHandler = SpringUtil.getBean(DynamicExcelPropertyHandler.class);
        FormFieldInterface formFieldInterface = SpringUtil.getBean(FormFieldInterface.class);
        List<FormFieldNameDTO> dtos = JacksonUtil.getResponseArray(formFieldInterface.detailRuleByFullPathCode(FullRouteCodeDTO.builder().fullPathCode(fullPathCode).build()), FormFieldNameDTO.class);
        excelPropertyHandler.processDynamicExcelProperties(clazz, dtos);
        EasyExcelUtil.export(response, fileName, sheetName, data, clazz);
    }

    /**
     * 导出一个excel
     * 导出excel所有数据
     *
     * @param response
     * @param fileName  文件名 最好为英文，不要后缀名
     * @param sheetName sheet名
     * @param data      要写出的数据
     * @param clazz     要写出数据类的Class类型对象
     * @param <T>       要写出的数据类型
     */
    public static <T> void export(HttpServletResponse response, String fileName, String sheetName, List<T> data, Class<T> clazz) throws IOException{
        export(response, null, fileName, sheetName, data, clazz);
    }

    /**
     * 按照指定的属性名进行写出一个excel
     *
     * @param response
     * @param attrName  指定的属性名 必须与数据类型的属性名一致
     * @param fileName  文件名 最好为英文，不要后缀名
     * @param sheetName sheet名
     * @param data      要写出的数据
     * @param clazz     要写出数据类的Class类型对象
     * @param <T>       要写出的数据类型
     */
    public static <T> void export(HttpServletResponse response, Set<String> attrName, String fileName, String sheetName, List<T> data, Class<T> clazz) throws IOException{
        fileName = StringUtils.isBlank(fileName) ? "test" : fileName;
        sheetName = StringUtils.isBlank(sheetName) ? "sheet0" : sheetName;
        try (OutputStream os = response.getOutputStream()) {
            response.setContentType("application/vnd.ms-excel;charset=utf-8");
            fileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name());
            response.setHeader("Content-disposition", "attachment;filename=\"" + fileName + ExcelUtil.XLSX +"\"; filename*=utf-8'zh_cn'"+fileName + ExcelUtil.XLSX );
            write(os, attrName, sheetName, data, clazz);
        } catch (IOException e) {
            response.reset();
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(JSONObject.toJSONString(ResponseData.fail()));
            log.error("解析异常", e);
        }
    }


    /**
     * 读取excel文件数据
     * @param multipartFile
     * @param clazz
     * @param <T>
     * @return
     */
    public static <T>  List<T> analysisExcel(MultipartFile multipartFile, Class<T> clazz) {
        try (InputStream inputStream = multipartFile.getInputStream()) {
            List<T> data = new LinkedList<>();
            BatchPageReadListener<T> readListener = new BatchPageReadListener<>(data::addAll);
            EasyExcelFactory.read(inputStream, clazz, readListener).autoTrim(true).sheet().doRead();
            return data;
        } catch (IOException e) {
            log.error("解析异常", e);
        }
        return new ArrayList<>();
    }


    /**
     *
     * @param os
     * @param attrName
     * @param sheetName
     * @param data
     * @param clazz
     * @param <T>
     */
    private static <T> void write(OutputStream os, Set<String> attrName, String sheetName, List<T> data, Class<T> clazz) {
        ExcelWriterBuilder write = EasyExcelFactory.write(os, clazz);
        // 如果没有指定要写出那些属性数据，则写出全部
        if (!CollectionUtils.isEmpty(attrName)) {
            write.includeColumnFiledNames(attrName);
        }
        write
                .registerWriteHandler(new HeaderRgbWriteHandler())
                .registerWriteHandler(new WidthCellWriteHandler())
                .sheet(sheetName)
                .doWrite(data);
    }


    /**
     * 读取excel表格内的对象
     * @param in
     * @param clazz
     * @param sheetNo  为空读取全部数据，编号从0开始
     * @param <T>
     * @return
     */
    public static <T> List<T> read(InputStream in, Class<T> clazz,Integer sheetNo) {
        List<T> list = new ArrayList<>();
        EasyExcelFactory.read(in, clazz, new AnalysisEventListener<T>() {
            @Override
            public void invoke(T data, AnalysisContext context) {
                list.add(data);
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
                log.info("excel数据读取完成");
            }
        }).sheet(sheetNo).autoTrim(true).doRead();
        return list;
    }


    /**
     * 读取excel表格内的对象
     * 注意：读取完，InputStream 会关闭
     *
     * @param in
     * @param clazz
     * @param sheetNo  为空读取全部数据，编号从0开始
     * @param headRowNumber 从第几行开始读 编号从0开始
     * @param <T>
     * @return
     */
    public static <T> List<T> read(InputStream in, Class<T> clazz,Integer sheetNo,Integer headRowNumber) {
        List<T> list = new ArrayList<>();
        EasyExcelFactory.read(in, clazz, new AnalysisEventListener<T>() {
            @Override
            public void onException(Exception exception, AnalysisContext context) throws Exception {
                if(ImportExcelDTO.class.isAssignableFrom(clazz)) {
                    T t = clazz.newInstance();
                    ImportExcelDTO temp = (ImportExcelDTO)t;
                    temp.setImportResult(exception.getMessage() + exception.getCause().getMessage());
                    list.add(t);
                }else {
                    super.onException(exception, context);
                }
            }

            @Override
            public void invoke(T data, AnalysisContext context) {
                if (!isLineNullValue(data)) {
                    list.add(data);
                }
            }
            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
                log.info("excel数据读取完成");
            }
        }).sheet(sheetNo).autoTrim(true).headRowNumber(headRowNumber).doRead();
        return list;
    }



    private static <T> boolean isLineNullValue(T data) {
        if (data instanceof String) {
            return StringUtils.isEmpty((String) data);
        }
        try {
            List<Field> fields = Arrays.stream(data.getClass().getDeclaredFields())
                    .filter(f -> f.isAnnotationPresent(ExcelProperty.class))
                    .collect(Collectors.toList());
            for (Field field : fields) {
                field.setAccessible(true);
                if (field.get(data) != null) {
                    return false;
                }
            }
            return true;
        } catch (IllegalAccessException e) {
            log.error("读取数据行[{}]解析失败", data, e);
        }
        return true;
    }

    /**
     * 通过模板写入数据并导出
     *
     * @param <T>
     * @param response
     * @param data                        需要写入数据
     * @param bis                         模板输出流
     * @param fileName                    文件名称
     * @param
     */
    public static <T> void exportExcel(HttpServletResponse response, List<T> data, InputStream bis, String fileName, Class<T> tClass,Integer sheetNo) {
        try {
            fileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name());
            response.setHeader("Content-disposition", "attachment;filename=\"" + fileName+ "\"; filename*=utf-8'zh_cn'" + fileName);
            response.setContentType("application/vnd.ms-excel;charset=UTF-8");
            ExcelWriter excelWriter = EasyExcelFactory.write(response.getOutputStream()).withTemplate(bis).build();
            Workbook workbook = excelWriter.writeContext().writeWorkbookHolder().getWorkbook();
            Sheet sheetAt = workbook.getSheetAt(sheetNo);
            WriteSheet sheet = EasyExcelFactory.writerSheet(sheetAt.getSheetName()).build();
            excelWriter.write(data, sheet);
            //设置强制计算公式
            workbook.setForceFormulaRecalculation(true);
            excelWriter.finish();
        } catch (IOException e) {
            log.error("",e);
            throw new ResponseException("导出excel数据失败");
        }finally {
            IOUtils.closeQuietly(bis);
        }
    }

    /**
     * 导出或下载模板文件使用
     * @param response
     * @param bytes
     * @param templateName  需要包含文件后缀
     */
    public static void responseToClient(HttpServletResponse response, byte[] bytes, String templateName) throws IOException{
        responseToClient(response, new ByteArrayInputStream(bytes),templateName);
    }

    /**
     * 导出或下载模板文件使用 :该方法会关闭输入的流参数
     * @param response
     * @param inputStream 下载的文件流
     * @param templateName  需要包含文件后缀
     */
    public static void responseToClient(HttpServletResponse response, InputStream inputStream, String templateName) throws IOException{
        try {
            templateName = URLEncoder.encode(templateName, StandardCharsets.UTF_8.name());
            response.setHeader("Content-disposition", "attachment;filename=\"" + templateName +"\"; filename*=utf-8'zh_cn'"+templateName );
            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            OutputStream outputStream = response.getOutputStream();
            //设置缓冲区
            int len;
            byte[] by = new byte[1024];
            //将input流写到缓冲区，然后经过outputStream返回客户端
            while ((len = inputStream.read(by)) != -1) {
                outputStream.write(by, 0, len);
            }
            outputStream.flush();
            outputStream.close();
            inputStream.close();
            return;
        }catch (IOException e){
            log.error("客户端取消下载或连接断开",e);
        }catch (Exception e){
            log.error("导出/下载文件错误",e);
        }
        response.reset();
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(JSON.toJSONString(ResponseData.fail()));
    }

    /**
     * 通过模板写入数据并导出 (保留模板原来格式)
     * @param response
     * @param data
     * @param fileName
     * @param templateBytes
     * @param clazz
     * @param <T>
     * @throws IOException
     */
    public static <T> void writeToExcelTemplate(HttpServletResponse response, List<T> data, String sheetName, String fileName, byte[] templateBytes, Class<T> clazz, String fullPathCode) throws IOException{
        DynamicExcelPropertyHandler excelPropertyHandler = SpringUtil.getBean(DynamicExcelPropertyHandler.class);
        FormFieldInterface formFieldInterface = SpringUtil.getBean(FormFieldInterface.class);
        List<FormFieldNameDTO> dtos = JacksonUtil.getResponseArray(formFieldInterface.detailRuleByFullPathCode(FullRouteCodeDTO.builder().fullPathCode(fullPathCode).build()), FormFieldNameDTO.class);
        excelPropertyHandler.processDynamicExcelProperties(clazz, dtos);
        writeToExcelTemplate(response, data, sheetName, fileName, templateBytes, clazz);
    }

    /**
     * 通过模板写入数据并导出 (保留模板原来格式)
     * @param response
     * @param data
     * @param fileName
     * @param templateBytes
     * @param tClass
     * @param <T>
     * @throws IOException
     */
    public static <T> void writeToExcelTemplate(HttpServletResponse response, List<T> data,String sheetName, String fileName,byte[] templateBytes, Class<T> tClass) throws IOException{
        InputStream inputStream = new ByteArrayInputStream(templateBytes);
        try {
            fileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name());
            response.setHeader("Content-disposition", "attachment;filename=\"" + fileName+ "\"; filename*=utf-8'zh_cn'" + fileName);
            response.setContentType("application/vnd.ms-excel;charset=UTF-8");
            ExcelWriter excelWriter = EasyExcelFactory.write(response.getOutputStream()).withTemplate(inputStream)
                    .registerWriteHandler(new HeaderRgbWriteHandler())
                    .registerWriteHandler(new WidthCellWriteHandler())
                    .autoCloseStream(true)
                    .build();
            Workbook workbook = excelWriter.writeContext().writeWorkbookHolder().getWorkbook();
            WriteSheet sheet;
            if (workbook.getSheetIndex(sheetName) < 0) {
                // 不存在该sheet
            } else {
                //存在删除再写防止原始数据有数据导致从第n行开始写
                workbook.removeSheetAt(workbook.getSheetIndex(sheetName));
            }
            workbook.createSheet(sheetName);
            sheet = EasyExcelFactory.writerSheet(sheetName).head(tClass).build();
            excelWriter.write(data, sheet);
            //设置强制计算公式
            workbook.setForceFormulaRecalculation(true);
            excelWriter.finish();
            workbook.close();
        }finally {
            IOUtils.closeQuietly(inputStream);
        }
    }

    /**
     * 多个sheet 批量写入数据导出
     * @param response
     * @param fileName
     * @param templateBytes
     * @param sheetExportDataList
     * @param <T>
     */
    public static <T> void writeToExcelTemplate(HttpServletResponse response, String fileName, byte[] templateBytes, List<SheetExportDataDTO> sheetExportDataList) {
        InputStream inputStream = new ByteArrayInputStream(templateBytes);
        try {
            fileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name());
            response.setHeader("Content-disposition", "attachment;filename=\"" + fileName+ "\"; filename*=utf-8'zh_cn'" + fileName);
            response.setContentType("application/vnd.ms-excel;charset=UTF-8");
            ExcelWriter excelWriter = EasyExcelFactory.write(response.getOutputStream()).withTemplate(inputStream)
                    .registerWriteHandler(new CustomCellWriteHandler())
                    .registerWriteHandler(new HeaderRgbHandler())
                    .autoCloseStream(true)
                    .build();
            Workbook workbook = excelWriter.writeContext().writeWorkbookHolder().getWorkbook();

            for (SheetExportDataDTO exportDataDTO : sheetExportDataList) {
                String sheetName = exportDataDTO.getSheetName();
                WriteSheet sheet;
                if (workbook.getSheetIndex(sheetName) < 0) {
                    // 不存在该sheet
                    workbook.createSheet(sheetName);
                    sheet = EasyExcelFactory.writerSheet(sheetName).head(exportDataDTO.getTClass()).build();
                } else {
                    sheet = EasyExcelFactory.writerSheet(sheetName).build();
                }
                excelWriter.write(exportDataDTO.getData(), sheet);
            }
            //设置强制计算公式
            workbook.setForceFormulaRecalculation(true);
            excelWriter.finish();
            workbook.close();
        } catch (IOException e) {
            log.error("",e);
            throw new ResponseException("导出excel数据失败");
        } finally {
            IOUtils.closeQuietly(inputStream);
        }
    }

    /**
     * 获取只有加注解 @ExcelProperty 的字段
     * @param clazz 目标类型
     * @return 字段名称集合
     */
    public static <T> Set<String> getMarkFields(Class<T> clazz) {
        return Arrays.stream(clazz.getDeclaredFields())
                .filter(field -> !Objects.isNull(field.getAnnotation(ExcelProperty.class)))
                .map(Field::getName)
                .collect(Collectors.toSet());
    }

    /**
     * 读取excel表格内的对象, 支持动态列
     */
    public static <T> List<T> dynamicColumnRead(InputStream in, Class<T> clazz, Integer sheetNo, Integer headRowNumber) {
        DynamicColumnNameReadListener<T> excelListener = new DynamicColumnNameReadListener<>(clazz);
        EasyExcel.read(in, excelListener)
                .sheet(sheetNo).autoTrim(true).headRowNumber(headRowNumber).doRead();
        return excelListener.getDataList();
    }

    /**
     * 清空excel指定sheet并转成byte数据
     * @param file
     * @param sheetName
     * @return
     * @throws IOException
     */
    public static byte[] clearAndConvertToBytes(MultipartFile file, String sheetName) throws IOException {
        // 校验文件后缀
        if (!isValidExcelFile(file)) {
            throw new IllegalArgumentException("Invalid Excel file");
        }

        // 创建临时文件
        File tempFile = File.createTempFile("temp", ".xlsx");

        // 读取原始Excel文件并清空指定Sheet内容
        clearSheet(file.getInputStream(), tempFile, sheetName);

        // 读取临时文件，并将其转换为字节数组
        byte[] fileBytes = readFileToByteArray(tempFile);
        tempFile.delete(); // 删除临时文件

        // 创建MultipartFile对象
        return fileBytes;
    }

    public static boolean isValidExcelFile(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if(StringUtils.isBlank(fileName) || !fileName.toLowerCase().endsWith(".xlsx")){
            throw new ResponseException("只能上传xlsx类型的模板文件");
        }
        return true;
    }

    private static void clearSheet(InputStream inputStream, File outputFile, String sheetName) throws IOException {
        try (OutputStream outputStream = new FileOutputStream(outputFile)) {
            // 清空指定Sheet的内容
            EasyExcelFactory.write(outputStream)
                    .withTemplate(inputStream)
                    .sheet(sheetName)
                    .doFill(new ArrayList<>(), new FillConfig());
        }
    }

    private static byte[] readFileToByteArray(File file) throws IOException {
        try (InputStream inputStream = new FileInputStream(file);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            return outputStream.toByteArray();
        }
    }

    public static void writeToExcelTemplate(HttpServletResponse response, String fileName, List<SheetExportDataDTO> sheetExportDataList) {
        try {
            // 设置文件名和响应头
            fileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name());
            response.setHeader("Content-disposition", "attachment;filename=\"" + fileName + "\"; filename*=utf-8'zh_cn'" + fileName);
            response.setContentType("application/vnd.ms-excel;charset=UTF-8");

            // 创建 ExcelWriter，直接输出到 HTTP 响应流
            ExcelWriter excelWriter = EasyExcelFactory.write(response.getOutputStream())
                    .autoCloseStream(true)
                    .build();

            // 遍历 sheetExportDataList，动态创建每个 Sheet
            for (SheetExportDataDTO exportDataDTO : sheetExportDataList) {
                String sheetName = exportDataDTO.getSheetName();
                DynamicExcelPropertyHandler excelPropertyHandler = SpringUtil.getBean(DynamicExcelPropertyHandler.class);
                FormFieldInterface formFieldInterface = SpringUtil.getBean(FormFieldInterface.class);
                List<FormFieldNameDTO> dtos = JacksonUtil.getResponseArray(formFieldInterface.detailRuleByFullPathCode(FullRouteCodeDTO.builder().fullPathCode(exportDataDTO.getFullPathCode()).build()), FormFieldNameDTO.class);
                excelPropertyHandler.processDynamicExcelProperties(exportDataDTO.getTClass(), dtos);
                // 创建并写入数据
                WriteSheet sheet = EasyExcelFactory.writerSheet(sheetName)
                        .head(exportDataDTO.getTClass()) // 设置表头
                        .build();
                excelWriter.write(exportDataDTO.getData(), sheet); // 写入数据
            }
            // 强制公式重新计算
            excelWriter.finish();
        } catch (IOException e) {
            log.error("导出Excel数据失败", e);
            throw new ResponseException("导出excel数据失败");
        }
    }

    /**
     * 按sheet名称读取excel表格内的对象
     *
     * @param in 输入流
     * @param clazz 数据类型
     * @param sheetName sheet名称
     * @param headRowNumber 从第几行开始读 编号从0开始
     * @param <T> 数据类型
     * @return 数据列表
     */
    public static <T> List<T> readBySheetName(InputStream in, Class<T> clazz, String sheetName, Integer headRowNumber) {
        List<T> list = new ArrayList<>();
        EasyExcelFactory.read(in, clazz, new AnalysisEventListener<T>() {
            @Override
            public void invoke(T data, AnalysisContext context) {
                if (!isLineNullValue(data)) {
                    list.add(data);
                }
            }
            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
                log.info("excel数据读取完成");
            }
        }).sheet(sheetName).autoTrim(true).headRowNumber(headRowNumber).doRead();
        return list;
    }
}
