package com.yelink.dfs.service.impl.valuation;

import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.valuation.ValuationCalMethodEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigTypeEnum;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.valuation.dto.ValuationConfigExcelDTO;
import com.yelink.dfs.entity.valuation.dto.ValuationConfigInsertDTO;
import com.yelink.dfs.entity.valuation.vo.ValuationExcelLogVO;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfs.service.valuation.ValuationConfigService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.IOUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author idea
 */
@Service
@Slf4j
public class ValuationConfigImportService {
    @Resource
    private CraftProcedureService craftProcedureService;
    @Resource
    private CraftService craftService;
    @Resource
    private ValuationConfigService valuationConfigService;
    @Resource
    private UserAuthenService userAuthenService;

    @Resource
    private ImportProgressService importProgressService;
    @Resource
    private ImportDataRecordService importDataRecordService;



    @Async
    public void importExcel(String originalFilename, InputStream inputStream) {
        final String lockKey = RedisKeyPrefix.VALUATION_CONFIG_IMPORT_LOCK, importProgressKey = RedisKeyPrefix.VALUATION_CONFIG_IMPORT_PROGRESS;
        //初始化锁 + 进度
        importProgressService.initLockProgress(lockKey, importProgressKey);
        String username = userAuthenService.getUsername();
        try {
            ValuationExcelLogVO vo = new ValuationExcelLogVO();
            List<ValuationConfigExcelDTO> excels = EasyExcelUtil.read(inputStream, ValuationConfigExcelDTO.class, 0, 2);

            for (int i=0; i < excels.size(); i++) {
                ValuationConfigExcelDTO excel = excels.get(i);
                try{
                    // 校验导入数据
                    checkExcel(excel);
                    excel.setCreateTime(Objects.nonNull(excel.getCreateTime()) ? excel.getCreateTime() : new Date());
                    ValuationConfigInsertDTO dto = JacksonUtil.convertObject(excel, ValuationConfigInsertDTO.class);
                    // 特殊值赋予
                    dto.setCraftProcedureId(excel.getCraftProcedureId());
                    // 插入
                    valuationConfigService.add(dto);
                    vo.addSuccess();
                    excel.setVerifyPass(true);
                }catch (Exception e) {
                    String msg = "第" + (i+1) + "个记录异常, msg:" + e.getMessage();
                    vo.append(msg).append(";\n");
                    vo.addFail();
                    excel.setVerifyPass(false);
                    excel.setImportResult(msg);
                }
                importProgressService.updateProgress(importProgressKey, false, excels.size(), vo.getSuccessCount(),  vo.getFailCount());
            }
            // 验证结果上传文件服务器
            String importUrl = importProgressService.verifyResultToExcelUploadTo(excels, ValuationConfigExcelDTO.class, username);
            // 保存导入记录
            importDataRecordService.save(ImportDataRecordEntity.builder()
                    .importFileName(originalFilename)
                    .importType(ImportTypeEnum.VALUATION_CONFIG_IMPORT.getType())
                    .importTypeName(ImportTypeEnum.VALUATION_CONFIG_IMPORT.getTypeName())
                    .createBy(username)
                    .createTime(new Date())
                    .failNumber(vo.getFailCount())
                    .successNumber(vo.getSuccessCount())
                    .importTime(new Date())
                    .logUrl(importUrl)
                    .operator(username).build());
            importProgressService.updateProgress(importProgressKey, importUrl, true, excels.size(), vo.getSuccessCount(),  vo.getFailCount());
        } catch (Exception e) {
            throw new ResponseException(String.format("excel导入数据错误: %s", e.getMessage()));
        } finally {
            importProgressService.releaseLock(lockKey);
            IOUtils.closeQuietly(inputStream);
        }
    }

    public ImportProgressDTO importProgress() {
        return importProgressService.importProgress(RedisKeyPrefix.VALUATION_CONFIG_IMPORT_PROGRESS);
    }

    private void checkExcel(ValuationConfigExcelDTO excel) {
        if(ValuationConfigTypeEnum.PROCEDURE.getCode().equals(excel.getValuationType())) {
            CraftEntity craft = craftService.lambdaQuery().eq(CraftEntity::getCraftCode, excel.getCraftCode()).last("limit 1").one();
            if(craft == null) {
                throw new ResponseException("工艺编号：" + excel.getCraftCode() + " 未找到");
            }
            CraftProcedureEntity craftProcedure = craftProcedureService.lambdaQuery()
                    .eq(CraftProcedureEntity::getCraftId, craft.getCraftId())
                    .eq(CraftProcedureEntity::getProcedureName, excel.getProcedureName())
                    .last("limit 1").one();
            if(craftProcedure == null) {
                throw new ResponseException("工艺编号：" + excel.getCraftCode() +"下的工序:" + excel.getProcedureName() + " 未找到");
            }
            excel.setCraftProcedureId(craftProcedure.getId());
        }
        ValuationCalMethodEnum calMethod = ValuationCalMethodEnum.fromCode(excel.getCalMethodStr());
        if(calMethod == null) {
            throw new ResponseException("计算方式：" + excel.getCalMethodStr() + " 有误");
        }
        excel.setCalMethod(calMethod);
    }
}
