package com.yelink.dfs.service.excel;

import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.io.InputStream;
import java.lang.reflect.ParameterizedType;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author idea
 */
@Slf4j
public abstract class AbstractExcelImport<T extends BaseExcelImportDTO> {

    @Resource
    private ImportProgressService importProgressService;
    @Resource
    private ImportDataRecordService importDataRecordService;
    @Resource
    protected UserAuthenService userAuthenService;

    /**
     * 导入的锁
     * @return 唯一
     */
    protected abstract String lockKey();
    /**
     * 导入的进度
     * @return 唯一
     */
    protected abstract String progressKey();

    /**
     * 导入类型
     * @return 枚举
     */
    protected abstract ImportTypeEnum importType();

    protected final Class<T> tClass;

    @SuppressWarnings("unchecked")
    public AbstractExcelImport() {
        this.tClass = (Class<T>) ((ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0];
    }

    public void asyncImport(MultipartFile file) {
        InputStream is = null;
        try {
            // 0. 初始数据准备
            is = file.getInputStream();
            String filename = file.getOriginalFilename();
            String username = userAuthenService.getUsername();
            importProgressService.initLockProgress(lockKey(), progressKey());
            Date now = new Date();
            // 1. 读取excel
            List<T> allRecords = readIs(is);
            // 2. 校验数据 + 格式化
            verifyFormat(allRecords);
            // 初审通过
            allRecords.forEach(e -> e.setVerifyPass(StringUtils.isEmpty(e.getImportResult())));
            // 3. 保存数据
            List<T> canRecords = allRecords.stream().filter(T::getVerifyPass).collect(Collectors.toList());
            int allCount = allRecords.size(), successCount = 0, failCount = allCount - canRecords.size();
            for (T canRecord : canRecords) {
                try {
                    save(canRecord);
                    successCount++;
                    canRecord.setImportResult("数据校验通过");
                }catch (Exception e) {
                    failCount++;
                    log.error(Arrays.toString(e.getStackTrace()));
                    canRecord.setImportResult(canRecord.getImportResult() + e.getMessage());
                    canRecord.setVerifyPass(false);
                }
                importProgressService.updateProgress(progressKey(), false, allCount, successCount, failCount, filename);
            }
            // 4. 验证结果上传文件服务器
            String importUrl = importProgressService.verifyResultToExcelUploadTo(allRecords, tClass, username);
            // 完成
            importProgressService.updateProgress(progressKey(), importUrl, true, allCount, successCount, failCount);
            // 5. 保存导入记录
            importDataRecordService.save(ImportDataRecordEntity.builder()
                    .importFileName(filename)
                    .importType(importType().getType())
                    .importTypeName(importType().getTypeName())
                    .createBy(username)
                    .createTime(now)
                    .importTime(now)
                    .successNumber(successCount)
                    .failNumber(failCount)
                    .logUrl(importUrl)
                    .operator(username)
                    .build()
            );
        } catch (Exception e) {
            importProgressService.importProgressException(progressKey(), e);
            log.warn("excel导入数据错误", e);
        } finally {
            // 释放锁
            if(is != null) {
                IOUtils.closeQuietly(is);
            }
            importProgressService.releaseLock(lockKey());
        }
    }

    /**
     * 默认杜第一个sheet: 对应no=0
     * 默认第二行作为表头：对应row=2（第一行为注释）
     * 不满意自己重写
     */
    public List<T> readIs(InputStream is)  {
        return EasyExcelUtil.read(is, tClass, 0, 2);
    }

    /**
     * 校验 + 格式化 数据
     * 对 verifyPass, importResult 赋值
     * @param allRecord 所有的行
     */
    protected abstract void verifyFormat(List<T> allRecord);

    /**
     * 保存
     * @param record 记录
     */
    protected abstract void save(T record);

    public ImportProgressDTO importProgress() {
        return importProgressService.importProgress(this.progressKey());
    }

}
