package com.yelink.dfs.service.impl.sys;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.spire.xls.FileFormat;
import com.spire.xls.Workbook;
import com.spire.xls.collections.WorksheetsCollection;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.product.MaterialTypeService;
import com.yelink.dfs.service.product.MaterialUnitService;
import com.yelink.dfs.service.sys.InitDataService;
import com.yelink.dfscommon.utils.PathUtils;
import com.yelink.dfscommon.common.service.ImportDataService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.utils.ExcelManageUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @description: 初始化数据服务接口实现
 * @author: shuang
 * @time: 2023/2/22
 */
@RequiredArgsConstructor
@Service
@Slf4j
public class InitDataServiceImpl implements InitDataService {

    private final ImportProgressService importProgressService;
    private final ImportDataRecordService importDataRecordService;
    private final MaterialTypeService materialTypeService;
    private final MaterialUnitService materialUnitService;
    private final Map<String,ImportDataService> sycImportServiceList =new LinkedHashMap<>();

    @PostConstruct
    public void initSycImportService(){
        //添加顺序代表着顺序执行的顺序  key是指的sheet名字。
        sycImportServiceList.put("物料类型",materialTypeService);
        sycImportServiceList.put("物料单位",materialUnitService);
    }


    @Async
    @Override
    public void sycImportData(String fileName, InputStream inputStream, String operationUsername, String importProgressKey) {
        importProgressService.initLockProgress(RedisKeyPrefix.BASE_DATA_BATCH_IMPORT_LOCK,RedisKeyPrefix.BASE_DATA_BATCH_IMPORT_PROGRESS);
        //新建一个目录
        String dirPath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + "temp" +  File.separator + UUID.randomUUID() +  File.separator;
        try {
            File dirFile = new File(dirPath);
            if (!dirFile.exists()) {
                // 不存在目录
                boolean isMkdir = dirFile.mkdirs();
            }
            //将一个excel的多个sheet拆分成多个excel
            List<String> sheetNames = splitExcelFile(inputStream, dirPath,Constant.XLSX);
            //判断模板sheet数量和名称是否正确
            List<String> collect = sheetNames.stream().map(s -> s.replace(Constant.XLSX,"")).collect(Collectors.toList());
            if(new HashSet<>(collect).containsAll(sycImportServiceList.keySet())){
               importData(dirPath,operationUsername,fileName,importProgressKey);
               return;
            }
            importProgressService.importProgressException(RedisKeyPrefix.BASE_DATA_BATCH_IMPORT_PROGRESS,new ResponseException(RespCodeEnum.IMPORT_FAIL_TEMPLATE));
            log.error("导入数据模板错误，不执行数据导入");
        } catch (Exception e){
            importProgressService.importProgressException(RedisKeyPrefix.BASE_DATA_BATCH_IMPORT_PROGRESS,e);
            log.error("excel导入数据错误", e);
        } finally {
            FileUtils.deleteQuietly(new File(dirPath));
            importProgressService.releaseLock(RedisKeyPrefix.BASE_DATA_BATCH_IMPORT_LOCK);
            IOUtils.closeQuietly(inputStream);
        }
    }

    /**
     * 文件夹内的数据导入
     * @param dirPath
     * @param operationUsername
     * @param sourceFileName
     * @throws FileNotFoundException
     */
    private void importData(String dirPath, String operationUsername, String sourceFileName, String importProgressKey) throws Exception {
        String recordFilePath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + "temp" +  File.separator + UUID.randomUUID() +  File.separator;
        try {
            ImportProgressDTO importProgressDTO = null;
            one:for (String sheetName : sycImportServiceList.keySet()) {
                InputStream inputStream = Files.newInputStream(Paths.get(dirPath + sheetName + Constant.XLSX));
                sycImportServiceList.get(sheetName).sycImportData(sheetName + Constant.XLSX, inputStream, operationUsername, importProgressKey);
                while (true) {
                    Thread.sleep(1000);
                    importProgressDTO = sycImportServiceList.get(sheetName).importProgress();
                    //线程还没有执行，重复获取执行过程数据
                    if (importProgressDTO == null) {
                        continue;
                    }
                    //1、设置进度
                    ImportProgressDTO build = ImportProgressDTO.builder().build();
                    BeanUtils.copyProperties(importProgressDTO, build);
                    build.setExecutionStatus(false);
                    build.setImportUrl(null);
                    importProgressService.updateProgress(RedisKeyPrefix.BASE_DATA_BATCH_IMPORT_PROGRESS, build);
                    //2、获取执行过程数据成功  如果状态是执行完成
                    if (Boolean.TRUE.equals(importProgressDTO.getExecutionStatus())) {
                        //进度是100% 则是完成，跳出循环执行下一个线程
                        if (importProgressDTO.getProgress().compareTo(1.0) == 0) {
                            log.info("{}数据导入线程执行完成", sheetName);
                            //保存导入记录文件到临时文件夹
                            saveRecordFile(recordFilePath, importProgressDTO.getImportUrl(),sheetName + Constant.XLSX);
                            break;
                        }
                        //进度不是100%  执行下一个sheet数据导入
                        break one;
                    }
                }
            }
            ImportProgressDTO build = ImportProgressDTO.builder().build();
            assert importProgressDTO != null;
            BeanUtils.copyProperties(importProgressDTO, build);
            String url = getRecordFile(recordFilePath,sourceFileName,operationUsername);
            build.setExecutionDescription("基础数据导入全部处理完成");
            build.setImportUrl(url);
            build.setExecutionStatus(true);
            build.setProgress(0d);
            importProgressService.updateProgress(RedisKeyPrefix.BASE_DATA_BATCH_IMPORT_PROGRESS, build);
        }finally {
            FileUtils.deleteQuietly(new File(recordFilePath));
        }
    }

    /**
     * //2、合并日志记录文件夹 recordFilePath 中的文件并上传，记录导入日志
     * @return
     */
    private String getRecordFile(String recordFilePath,String sourceFileName,String operationUsername) throws Exception {
        File[] excelfiles = new File(recordFilePath).listFiles();
        if(excelfiles == null || excelfiles.length == 0){
           return null;
        }else{
            File targetFile = ExcelManageUtils.mergerExcels(excelfiles,recordFilePath + sourceFileName);
            String url = importProgressService.verifyResultToExcelUploadTo(targetFile, operationUsername);
            importDataRecordService.save(ImportDataRecordEntity.builder()
                    .importFileName(sourceFileName)
                    .importType(ImportTypeEnum.BASE_DATA_BATCH_IMPORT.getType())
                    .importTypeName(ImportTypeEnum.BASE_DATA_BATCH_IMPORT.getTypeName())
                    .createBy(operationUsername)
                    .createTime(new Date())
                    .importTime(new Date())
                    .logUrl(url)
                    .operator(operationUsername).build());
           return url;
        }
    }


    /**
     * 下载并保存文件到指定目录
     * @param recordFilePath
     * @param fileUrl
     * @param fileName
     */
    private void saveRecordFile(String recordFilePath, String fileUrl,String fileName) throws IOException{
        InputStream inputStream = null;
        try {
            File dirFile = new File(recordFilePath);
            if (!dirFile.exists()) {
                // 不存在目录
                dirFile.mkdirs();
            }
            byte[] bytes = importProgressService.downloadImportRecordFile(fileUrl);
            inputStream = new ByteArrayInputStream(bytes);
            File file = new File(recordFilePath + fileName);
            if (file.exists()) {
                //如果文件存在，则删除文件
                file.delete();
            }
            Files.copy(inputStream, Paths.get(recordFilePath + fileName));
        }finally {
            IOUtils.closeQuietly(inputStream);
        }
    }


    /**
     * 将excel文件根据sheet数量拆分成多个excel
     * @param sourceInputStream 需要拆分的excel文件流
     * @param targetFolder 拆分后excel保存的文件夹
     * @param fileSuffix 文件后缀 Constant.XLSX  Constant.XLS
     * @return 文件名称列表
     */
    public static List<String> splitExcelFile(InputStream sourceInputStream, String targetFolder,String fileSuffix){
        List<String> fileNames = new ArrayList<>();
        //加载Excel文档
        Workbook wb = new Workbook();
        wb.loadFromStream(sourceInputStream);
        WorksheetsCollection worksheets = wb.getWorksheets();
        //遍历所有工作表
        for (int i = 0; i < worksheets.getCount(); i++) {
            //创建一个新的Excel工作簿，并删除默认生成的空白工作表
            Workbook newWb = new Workbook();
            newWb.getWorksheets().clear();
            //将源文档中的工作表复制到新的Workbbok
            newWb.getWorksheets().addCopy(worksheets.get(i));
            //获取源文档中的工作表名
            String sheetName = worksheets.get(i).getName();
            //保存新的Excel工作簿
            newWb.saveToFile( targetFolder + sheetName + fileSuffix, FileFormat.Version2013);
            fileNames.add(sheetName + fileSuffix);
        }
        return fileNames;
    }

    @Override
    public ImportProgressDTO importProgress() {
        return importProgressService.importProgress(RedisKeyPrefix.BASE_DATA_BATCH_IMPORT_PROGRESS);
    }

    @Override
    public Page<ImportDataRecordEntity> recordList(Integer current, Integer size, String fileName, String startTime, String endTime) {
        return importDataRecordService.getList(ImportTypeEnum.BASE_DATA_BATCH_IMPORT.getType(), fileName, startTime, endTime, current, size);
    }




}
