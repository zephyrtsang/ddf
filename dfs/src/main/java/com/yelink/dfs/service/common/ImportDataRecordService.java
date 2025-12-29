package com.yelink.dfs.service.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.common.ImportDataRecordVO;
import com.yelink.dfs.entity.common.ImportDataSelectDTO;


/**
 * Service
 *
 * @author xiong
 * @Date 2022-03-15 16:21
 */
public interface ImportDataRecordService extends IService<ImportDataRecordEntity> {

    /**
     * 导入日志数据写入到fastdfs中并返回地址
     *
     * @param message
     * @param username
     * @param importFileName 导入文件名称
     * @param importType     导入类型
     * @param successNumber  成功数量
     * @param failNumber     失败数量
     */
    String writeLogData(String message, String username, String importFileName, String importType, Integer successNumber, Integer failNumber);

    /**
     * 获取列表
     *
     * @param importType
     * @param fileName
     * @param startTime
     * @param endTime
     * @param current
     * @param size
     * @return
     */
    Page<ImportDataRecordEntity> getList(String importType, String fileName, String startTime, String endTime, Integer current, Integer size);

    /**
     * 通过导入类型获取最新的导入日志文件
     *
     * @param importType
     * @param url
     * @return
     */
    byte[] getTheLatestLogFileByUrl(String importType, String url);

    /**
     * 获取导入进度
     *
     * @param
     * @return
     */
    void addImportProgress(String redisKey, String message, Double percent, boolean executionStatus, String url);

    Page<ImportDataRecordVO> getPage(ImportDataSelectDTO dto);
}
