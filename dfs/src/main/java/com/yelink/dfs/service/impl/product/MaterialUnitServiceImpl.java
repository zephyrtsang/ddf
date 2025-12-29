package com.yelink.dfs.service.impl.product;

import com.yelink.dfs.constant.DictTypeEnum;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.product.dto.MaterialUnitImportDTO;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.product.MaterialUnitService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @description: 物料单位业务实现类
 * @author: shuang
 * @time: 2023/2/23
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class MaterialUnitServiceImpl implements MaterialUnitService {

    private final ImportProgressService importProgressService;
    private final ImportDataRecordService importDataRecordService;
    private final DictService dictService;



    @Async
    @Override
    public void sycImportData(String fileName, InputStream inputStream, String operationUsername, String importProgressKey) {
        importProgressService.initLockProgress(RedisKeyPrefix.MATERIAL_UNIT_LOCK, RedisKeyPrefix.MATERIAL_UNIT_PROGRESS,"物料单位数据");
        try {
            //1、读取excel第二个sheet,从第3行开始读的数据
            List<MaterialUnitImportDTO> materialUnitImportDTOS = EasyExcelUtil.read(inputStream, MaterialUnitImportDTO.class, 0, 2);
            List<DictEntity> dictEntities = this.verifyFormat(materialUnitImportDTOS);
            //校验结果保存成记录
            String importUrl = importProgressService.verifyResultToExcelUploadTo(materialUnitImportDTOS, MaterialUnitImportDTO.class, operationUsername);
            //校验通过
            List<MaterialUnitImportDTO> materialUnitImportDTOList = materialUnitImportDTOS.stream().filter(MaterialUnitImportDTO::getVerifyPass).collect(Collectors.toList());
            //4、保存导入记录
            importDataRecordService.save(ImportDataRecordEntity.builder()
                    .importFileName(fileName)
                    .importType(ImportTypeEnum.MATERIAL_UNIT_IMPORT.getType())
                    .importTypeName(ImportTypeEnum.MATERIAL_UNIT_IMPORT.getTypeName())
                    .createBy(operationUsername)
                    .createTime(new Date())
                    .failNumber(materialUnitImportDTOS.size() - materialUnitImportDTOList.size())
                    .successNumber(materialUnitImportDTOList.size())
                    .importTime(new Date())
                    .logUrl(importUrl)
                    .operator(operationUsername).build());
            int rowTotal = dictEntities.size();
            if (rowTotal > 0) {
                for (int i = 0; i < rowTotal; i++) {
                    DictEntity dictEntity = dictEntities.get(i);
                    dictEntity.setCreateBy(operationUsername);
                    dictEntity.setCreateTime(Objects.nonNull(dictEntity.getCreateTime()) ? dictEntity.getCreateTime() : new Date());
                    dictEntity.setType(DictTypeEnum.UNIT.getType());
                    dictService.save(dictEntity);
                    importProgressService.updateProgress(RedisKeyPrefix.MATERIAL_UNIT_PROGRESS, importUrl, materialUnitImportDTOS.size(), rowTotal,i + 1,"物料单位数据");
                }
            } else {
                importProgressService.updateProgress(RedisKeyPrefix.MATERIAL_UNIT_PROGRESS, importUrl, materialUnitImportDTOS.size(), 0, 0,"物料单位数据");
            }
        }catch (Exception e){
            importProgressService.importProgressException(RedisKeyPrefix.MATERIAL_UNIT_PROGRESS,e,"物料单位数据");
            log.error("excel导入数据错误", e);
        }finally {
            // 释放锁
            importProgressService.releaseLock(RedisKeyPrefix.MATERIAL_UNIT_LOCK);
            IOUtils.closeQuietly(inputStream);
        }
    }

    /**
     * 校验数据
     * @param materialUnitImportDTOS
     * @return
     */
    private List<DictEntity> verifyFormat(List<MaterialUnitImportDTO> materialUnitImportDTOS) {
        List<DictEntity> list = new ArrayList<>();
        boolean temp;
        StringBuilder verifyInfo;
        for (MaterialUnitImportDTO materialUnitImportDTO : materialUnitImportDTOS) {
            temp = true;verifyInfo = new StringBuilder();
            if (StringUtils.isBlank(materialUnitImportDTO.getCode())) {
                verifyInfo.append("单位编码不能为空；");
                temp = false;
            }else if(!materialUnitImportDTO.getCode().matches("^[\\w.-]+$")){
                verifyInfo.append("单位编码只能包含字母,数字,下划线_,短划线-,点.;");
                temp = false;
            }else{
                Long count = dictService.lambdaQuery()
                        .eq(DictEntity::getType, DictTypeEnum.UNIT.getType())
                        .eq(DictEntity::getCode,materialUnitImportDTO.getCode())
                        .count();
                boolean codeReStatus = list.stream().anyMatch(dictEntity -> dictEntity.getCode().equals(materialUnitImportDTO.getCode()));
                if(count > 0 || codeReStatus ){
                    verifyInfo.append("单位编码在系统中已存在；");
                    temp = false;
                }
            }
            if (StringUtils.isBlank(materialUnitImportDTO.getName())) {
                verifyInfo.append("单位名称不能为空；");
                temp = false;
            }else if(!materialUnitImportDTO.getName().matches(Constant.NAME_REX_FIFTY)){
                verifyInfo.append("单位名称只能包含汉字、英文字母、空格、英文点号、中划线、下划线、左右括号、井号、星号和斜杠、长度最大为120，不分顺序；");
                temp = false;
            }else{
                Long count = dictService.lambdaQuery()
                        .eq(DictEntity::getType, DictTypeEnum.UNIT.getType())
                        .eq(DictEntity::getName,materialUnitImportDTO.getName())
                        .count();
                boolean nameReStatus = list.stream().anyMatch(dictEntity -> dictEntity.getName().equals(materialUnitImportDTO.getName()));
                if(count > 0 || nameReStatus ){
                    verifyInfo.append("单位名称在系统中已存在；");
                    temp = false;
                }
            }
            if(StringUtils.isNotBlank(materialUnitImportDTO.getDesc()) && materialUnitImportDTO.getDesc().length() > 100){
                verifyInfo.append("单位描述不能超过100");
                temp = false;
            }
            materialUnitImportDTO.setVerifyPass(temp);
            if(temp){
                list.add(DictEntity.builder().code(materialUnitImportDTO.getCode())
                        .name(materialUnitImportDTO.getName())
                        .des(materialUnitImportDTO.getDesc())
                        .createTime(Objects.nonNull(materialUnitImportDTO.getCreateTime()) ? materialUnitImportDTO.getCreateTime() : new Date())
                        .build());
                materialUnitImportDTO.setImportResult("数据校验通过");
            }else{
                materialUnitImportDTO.setImportResult(verifyInfo.toString());
            }
        }

        return list;
    }

    @Override
    public ImportProgressDTO importProgress() {
        return importProgressService.importProgress(RedisKeyPrefix.MATERIAL_UNIT_PROGRESS);
    }


}
