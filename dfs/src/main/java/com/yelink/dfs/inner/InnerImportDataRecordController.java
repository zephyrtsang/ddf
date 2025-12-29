package com.yelink.dfs.inner;

import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfscommon.api.dfs.ImportDataRecordInterface;
import com.yelink.dfscommon.entity.dfs.LogDataDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2022/9/6 17:33
 */
@AllArgsConstructor
@RestController
public class InnerImportDataRecordController implements ImportDataRecordInterface {
    private final ImportDataRecordService importDataRecordService;

    @Override
    public ResponseData writeLogData(String message, String username, String importFileName, String importType, Integer successNumber, Integer failNumber) {
        String url = importDataRecordService.writeLogData(message, username, importFileName, importType, successNumber, failNumber);
        return ResponseData.success((Object) url);
    }

    @Override
    public ResponseData writeLogData(LogDataDTO logDataDTO) {
        String url = importDataRecordService.writeLogData(logDataDTO.getMessage(), logDataDTO.getUsername(), logDataDTO.getImportFileName(), logDataDTO.getImportType(), logDataDTO.getSuccessNumber(), logDataDTO.getFailNumber());
        return ResponseData.success((Object) url);
    }

    @Override
    public ResponseData writeLogDataByUrl(LogDataDTO logDataDTO) {
        Date now = new Date();
        importDataRecordService.save(ImportDataRecordEntity.builder()
                .importFileName(logDataDTO.getImportFileName())
                .importType(logDataDTO.getImportType())
                .successNumber(logDataDTO.getSuccessNumber())
                .failNumber(logDataDTO.getFailNumber())
                .logUrl(logDataDTO.getUrl())
                .importTime(now)
                .operator(logDataDTO.getUsername())
                .createBy(logDataDTO.getUsername())
                .createTime(now)
                .build());
        return ResponseData.success();
    }


    @Override
    public ResponseData writeLogDataByUrl(String url, String username, String importFileName, String importType, Integer successNumber, Integer failNumber) {
        Date now = new Date();
        importDataRecordService.save(ImportDataRecordEntity.builder()
                .importFileName(importFileName)
                .importType(importType)
                .successNumber(successNumber)
                .failNumber(failNumber)
                .logUrl(url)
                .importTime(now)
                .operator(username)
                .createBy(username)
                .createTime(now)
                .build());
        return ResponseData.success();
    }
}
