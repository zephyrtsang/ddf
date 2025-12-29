package com.yelink.dfs.service.common.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.entity.common.UploadEntity;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.provider.FdfsClientWrapper;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfscommon.common.excel.CustomCellWriteHandler;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.EasyExcelDataDTO;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.JsonUtil;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.PathUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.fileupload.disk.DiskFileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * @description: 导入进度处理
 * @author: shenzm
 * @time: 2022/11/30
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImportProgressServiceImpl implements ImportProgressService {


    private final RedisTemplate<String, Object> redisTemplate;
    private final UploadService uploadService;
    private final FdfsClientWrapper fdfsClientWrapper;
    private final FastDfsClientService fastDfsClientService;

    @Override
    public void importProgressException(String importProcessKey, Exception e) {
        Object importObj = redisTemplate.opsForValue().get(importProcessKey);
        ImportProgressDTO build;
        if (importObj != null) {
            build = JSONObject.parseObject((String) importObj, ImportProgressDTO.class);
        } else {
            build = ImportProgressDTO.builder()
                    .progress(0.0).build();
        }
        build.setExecutionStatus(true);
        build.setExecutionDescription(e.getMessage());
        redisTemplate.opsForValue().set(importProcessKey, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
    }

    @Override
    public void importProgressException(String importProcessKey, Exception e, String dataName) {
        Object importObj = redisTemplate.opsForValue().get(importProcessKey);
        ImportProgressDTO build;
        if (importObj != null) {
            build = JSONObject.parseObject((String) importObj, ImportProgressDTO.class);
        } else {
            build = ImportProgressDTO.builder()
                    .progress(0.0).build();
        }
        build.setExecutionStatus(true);
        build.setExecutionDescription(dataName + e.getMessage());
        redisTemplate.opsForValue().set(importProcessKey, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
    }


    @Override
    public void initLockProgress(String lockKey, String importProcessKey) {
        initLockProgress(lockKey, importProcessKey, "");
    }

    @Override
    public void initLockProgress(String lockKey, String importProcessKey, String dataName) {
        //1、获取锁、初始化处理进度
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(lockKey, new Date(), 1, TimeUnit.HOURS);
        if (lockStatus == null || !lockStatus) {
            log.info("获取redis同步锁失败");
            ImportProgressDTO build = ImportProgressDTO.builder()
                    .progress(Double.valueOf(Constant.ZERO_VALUE))
                    .executionDescription(RespCodeEnum.IMPORT_OPREATION_NOT_RE.getMsgDes())
                    .executionStatus(true)
                    .build();
            redisTemplate.opsForValue().set(importProcessKey, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
            // 抛出异常,不在继续执行下去
            throw new ResponseException("其他用户正在导入数据，请稍后重试；");
        } else {
            ImportProgressDTO build = ImportProgressDTO.builder()
                    .progress(Double.valueOf(Constant.ZERO_VALUE))
                    .executionDescription(String.format("%s正在读取中...", dataName))
                    .executionStatus(false)
                    .build();
            redisTemplate.opsForValue().set(importProcessKey, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
        }
    }

    @Override
    public void initProgress(String importProcessKey) {
        ImportProgressDTO build = ImportProgressDTO.builder()
                .progress(Double.valueOf(Constant.ZERO_VALUE))
                .executionDescription("初始化导入中...")
                .executionStatus(false)
                .build();
        redisTemplate.opsForValue().set(importProcessKey, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
    }


    @Override
    public void releaseLock(String lockName) {
        redisTemplate.delete(lockName);
    }

    @Override
    public void updateProgress(String progressKey, String importUrl, int importTotal, int saveTotal, int saving) {
        updateProgress(progressKey, importUrl, importTotal, saveTotal, saving, "");
    }

    @Override
    public void updateProgress(String progressKey, String importUrl, int importTotal, int saveTotal, int saving, String dataName) {
        Double processPercent = MathUtil.divideDouble(saving, saveTotal, 2);
        ImportProgressDTO build = ImportProgressDTO.builder()
                .progress(processPercent)
                .executionDescription(processPercent.compareTo(1.0) == 0 ? String.format("%s导入完成：成功%s条；不可导入%s条", dataName, saveTotal, importTotal - saveTotal) : String.format("%s正在导入中，已完成%s条；", dataName, saving))
                .executionStatus(processPercent.compareTo(1.0) == 0)
                .importUrl(processPercent.compareTo(1.0) == 0 ? importUrl : null)
                .successNumber(saveTotal)
                .failNumber(importTotal - saveTotal)
                .build();
        redisTemplate.opsForValue().set(progressKey, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
    }

    @Override
    public void updateProgress(String progressKey, boolean executionStatus, int total, int successCount, int failCount) {
        this.updateProgress(progressKey, executionStatus, total, successCount, failCount, "");
    }

    @Override
    public void updateProgress(String progressKey, boolean executionStatus, int total, int successCount, int failCount, String dataName) {
        Double processPercent = MathUtil.divideDouble(successCount + failCount, total, 2);
        // 没完成时，默认只会在 99% 的进度
        processPercent = processPercent.equals(1.0) && !executionStatus ? 0.99 : processPercent;
        ImportProgressDTO build = ImportProgressDTO.builder()
                .progress(executionStatus ? 1.0 : processPercent)
                .executionDescription(executionStatus ? String.format("%s导入完成：成功%s条；不可导入%s条", dataName, successCount, failCount) : String.format("%s正在导入中，已完成%s条；", dataName, successCount))
                .executionStatus(executionStatus)
                .successNumber(successCount)
                .failNumber(failCount)
                .build();
        redisTemplate.opsForValue().set(progressKey, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
    }

    @Override
    public void updateProgress(String progressKey, String importUrl, boolean executionStatus, int total, int successCount, int failCount) {
        Double processPercent = MathUtil.divideDouble(successCount + failCount, total, 2);
        // 直接根据 executionStatus 判断是否完成
        processPercent = executionStatus ? 1.0 : processPercent;
        ImportProgressDTO build = ImportProgressDTO.builder()
                .progress(processPercent)
                .executionDescription(executionStatus
                        ? String.format("导入完成：成功%s条；不可导入%s条", successCount, failCount)
                        : String.format("正在导入中，已完成%s条；", successCount))
                .executionStatus(executionStatus)
                .importUrl(importUrl)
                .successNumber(successCount)
                .failNumber(failCount)
                .build();
        redisTemplate.opsForValue().set(progressKey, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);

    }


    @Override
    public void updateProgress(String progressKey, ImportProgressDTO importProgressDTO) {
        redisTemplate.opsForValue().set(progressKey, JSONObject.toJSONString(importProgressDTO), 1, TimeUnit.HOURS);
    }

    @Override
    public void updateProgress(String progressKey, String message, Double percent, boolean executionStatus, String url) {
        ImportProgressDTO build = ImportProgressDTO.builder()
                .executionDescription(message)
                .progress(percent)
                .executionStatus(executionStatus)
                .importUrl(url)
                .build();
        updateProgress(progressKey, build);
    }


    @Override
    public <T> String verifyResultToExcelUploadTo(List<T> easyExcelDatas, Class<T> headerClass, String opUserName) {
        String filePath = PathUtils.getAbsolutePath(this.getClass()) + "/temp/" + UUID.randomUUID() + ExcelUtil.XLSX;
        File file = new File(filePath);
        try {
            File parentFile = file.getParentFile();
            if(!parentFile.exists()){
                parentFile.mkdirs();
            }
            EasyExcelFactory.write(filePath)
                    .head(headerClass)
                    .sheet("导入结果")
                    .doWrite(easyExcelDatas);
            return verifyResultToExcelUploadTo(file, opUserName);
        } finally {
            FileUtils.deleteQuietly(file);
        }
    }

    /**
     * 将导入结果二进制内容上传到文件服务器，返回文件访问地址。
     * 主要用于已由调用方自行生成 Excel 文件内容的场景（例如日计划导入）。
     */
    @Override
    public String uploadImportResult(byte[] bytes, String fileName) {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        try {
            // 使用 MockMultipartFile 封装字节数组，复用 UploadInterface 能力
            MultipartFile multipartFile = new MockMultipartFile(
                    "file",
                    fileName,
                    MediaType.APPLICATION_OCTET_STREAM_VALUE,
                    bytes
            );
            String fileUuid = String.valueOf(UUID.randomUUID());
            UploadEntity uploadEntity = fastDfsClientService.uploadFile(multipartFile, null, fileUuid);
            return uploadEntity.getUrl();
        } catch (Exception e) {
            log.error("导入结果上传文件服务器失败", e);
        }
        return null;
    }

    @Override
    public String verifyResultToExcelUploadTo(List<EasyExcelDataDTO> excelDatas, String opUserName) {
        String filePath = PathUtils.getAbsolutePath(this.getClass()) + "/temp/" + UUID.randomUUID() + ExcelUtil.XLSX;
        File file = new File(filePath);
        try {
            File parentFile = file.getParentFile();
            if (!parentFile.exists()) {
                parentFile.mkdirs();
            }
            try (ExcelWriter excelWriter = EasyExcel.write(filePath).registerWriteHandler(new CustomCellWriteHandler()).build()) {
                for (EasyExcelDataDTO excelData : excelDatas) {
                    WriteSheet writeSheet = EasyExcel.writerSheet(excelData.getSheetName()).head(excelData.getHeaderClass()).build();
                    excelWriter.write(excelData.getExcelDataList(), writeSheet);
                }
            }
            return verifyResultToExcelUploadTo(file, opUserName);
        } finally {
            FileUtils.deleteQuietly(file);
        }
    }

    @Override
    public ImportProgressDTO importProgress(String importProgressKey) {
        Object obj = redisTemplate.opsForValue().get(importProgressKey);
        return JSONObject.parseObject((String) obj, ImportProgressDTO.class);
    }

    @Override
    public byte[] downloadImportRecordFile(String url) {
        return fdfsClientWrapper.download(url);
    }

    @Override
    public String verifyResultToExcelUploadTo(File file, String opUserName) {
        InputStream input = null;
        OutputStream os = null;
        try {
            DiskFileItem fileItem = (DiskFileItem) new DiskFileItemFactory().createItem("file",
                    MediaType.TEXT_PLAIN_VALUE, true, file.getName());
            input = new FileInputStream(file);
            os = fileItem.getOutputStream();
            IOUtils.copy(input, os);
//            MultipartFile multipartFile = new CommonsMultipartFile(fileItem);
            MultipartFile multipartFile;
            try (InputStream fileInputStream = new FileInputStream(file)) {
                multipartFile = new MockMultipartFile(
                        "file",
                        file.getName(),
                        MediaType.TEXT_PLAIN_VALUE,
                        fileInputStream
                );
            }
            //上传导入校验记录到文件服务器
            UploadEntity uploadEntity = uploadService.uploadReferencedFile(multipartFile, opUserName);
            return uploadEntity.getUrl();
        } catch (Exception e) {
            log.error("验证结果上传文件服务器失败", e);
        } finally {
            IOUtils.closeQuietly(os);
            IOUtils.closeQuietly(input);
        }
        return null;
    }


}
