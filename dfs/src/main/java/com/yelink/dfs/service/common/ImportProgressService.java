package com.yelink.dfs.service.common;

import com.yelink.dfscommon.dto.EasyExcelDataDTO;
import com.yelink.dfscommon.dto.ImportProgressDTO;

import java.io.File;
import java.util.List;

/**
 * @description:
 * @author: shenzm
 * @time: 2022/11/30
 */
public interface ImportProgressService {


    /**
     * 初始化进度，获取锁
     * @param importLock
     * @param importProcessKey
     */
    void initLockProgress(String importLock, String importProcessKey);


    /**
     * 初始化进度，获取锁
     * @param importLock
     * @param importProcessKey
     * @param dataName 导入数据名称
     */
    void initLockProgress(String importLock, String importProcessKey,String dataName);
    void initProgress(String importProcessKey);
    /**
     * 异常结果处理
     * @param importProcessKey
     * @param e
     */
    void importProgressException(String importProcessKey, Exception e);


    /**
     * 异常结果处理
     * @param importProcessKey
     * @param e
     * @param dataName 导入数据名称
     */
    void importProgressException(String importProcessKey, Exception e,String dataName);

    /**
     * 释放锁
     * @param lockName
     */
    void releaseLock(String lockName);

    /**
     * 更新导入保存进度
     *
     * @param progressKey
     * @param importUrl
     * @param importTotal
     * @param saveTotal
     * @param saving
     */
    void updateProgress(String progressKey, String importUrl, int importTotal, int saveTotal, int saving);

    /**
     * 更新导入保存进度
     * @param progressKey
     * @param importUrl
     * @param importTotal
     * @param saveTotal
     * @param saving
     * @param dataName 导入数据名称
     */
    void updateProgress(String progressKey, String importUrl, int importTotal, int saveTotal, int saving,String dataName);

    /**
     * 更新导入进度
     *
     * @param progressKey 缓存进度的可以
     * @param executionStatus 是否执行完成
     * @param total 总条数
     * @param successCount 导入成功条数
     * @param failCount 失败条数
     */
    void updateProgress(String progressKey, boolean executionStatus, int total, int successCount, int failCount);


    /**
     * 更新导入进度
     *
     * @param progressKey 缓存进度的可以
     * @param executionStatus 是否执行完成
     * @param total 总条数
     * @param successCount 导入成功条数
     * @param failCount 失败条数
     *  @param dataName 导入数据名称
     */
    void updateProgress(String progressKey, boolean executionStatus, int total, int successCount, int failCount,String dataName);


    /**
     * 更新导入进度
     *
     * @param progressKey 缓存进度的可以
     * @param importUrl 执行结果日志文件下载地址
     * @param executionStatus 是否执行完成
     * @param total 总条数
     * @param successCount 导入成功条数
     * @param failCount 失败条数
     */
    void updateProgress(String progressKey, String importUrl, boolean executionStatus, int total, int successCount, int failCount);


    /**
     * 验证结果上传文件服务器
     * @param easyExcelDatas
     * @param headerClass
     * @param opUserName
     * @return
     */
    <T> String verifyResultToExcelUploadTo(List<T> easyExcelDatas, Class<T> headerClass, String opUserName);

    String uploadImportResult(byte[] bytes, String fileName);

    /**
     * 验证结果上传文件服务器
     */
    String verifyResultToExcelUploadTo(List<EasyExcelDataDTO> excelDatas, String opUserName);

    /**
     * 上传验证文件
     * @param file
     * @param opUserName
     * @return
     */
    String verifyResultToExcelUploadTo(File file, String opUserName);

    /**
     * 导入进度获取
     * @param importProgressKey
     * @return
     */
    ImportProgressDTO importProgress(String importProgressKey);


    /**
     * 更新导入进度
     * @param progressKey
     * @param importProgressDTO
     */
    void updateProgress(String progressKey, ImportProgressDTO importProgressDTO);
    /**
     * 更新导入进度
     * @param progressKey
     * @param message
     * @param percent
     * @param executionStatus
     * @param url
     */
    void updateProgress(String progressKey, String message, Double percent, boolean executionStatus, String url);

    /**
     * 根据url下载日志记录文件
     * @param url
     * @return
     */
    byte[] downloadImportRecordFile(String url);
}
