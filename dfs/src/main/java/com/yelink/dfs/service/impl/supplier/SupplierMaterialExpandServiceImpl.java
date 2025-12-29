package com.yelink.dfs.service.impl.supplier;

import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.supplier.SupplierMaterialStateEnum;
import com.yelink.dfs.constant.supplier.SupplierStateEnum;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.supplier.SupplierEntity;
import com.yelink.dfs.entity.supplier.SupplierMaterialEntity;
import com.yelink.dfs.entity.supplier.dto.SupplierMaterialImportEntity;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.supplier.SupplierMaterialExpandService;
import com.yelink.dfs.service.supplier.SupplierMaterialService;
import com.yelink.dfs.service.supplier.SupplierService;
import com.yelink.dfscommon.constant.MaterialStateEnum;
import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 供应商物料导入功能：避免循环依赖
 *
 * @author shenzm
 * @Date 2022-12-26 11；11:11
 */
@Slf4j
@Service
@AllArgsConstructor
public class SupplierMaterialExpandServiceImpl implements SupplierMaterialExpandService {

    private ImportProgressService importProgressService;
    private ImportDataRecordService importRecordService;
    private SupplierService supplierService;
    private MaterialService materialService;
    private SupplierMaterialService supplierMaterialService;


    /**
     * 供应商物料导入功能
     *
     * @param fileName
     * @param inputStream
     * @param operationUsername
     */
    @Override
    public void sycImportData(String fileName, InputStream inputStream, String operationUsername, String importProgressKey) {
        importProgressService.initLockProgress(RedisKeyPrefix.SUPPLIER_MATERIAL_IMPORT_LOCK, RedisKeyPrefix.SUPPLIER_MATERIAL_IMPORT_PROGRESS);
        try {
            //1、读取excel第二个sheet,从第3行开始读的数据
            List<SupplierMaterialImportEntity> supplierMaterialImportEntities = EasyExcelUtil.read(inputStream, SupplierMaterialImportEntity.class, 1, 2);
            //2、校验并转换数据
            List<SupplierMaterialEntity> supplierMaterialEntities = this.verifyFormat(supplierMaterialImportEntities);
            //3、验证结果上传文件服务器
            String importUrl = importProgressService.verifyResultToExcelUploadTo(supplierMaterialImportEntities, SupplierMaterialImportEntity.class, operationUsername);
            //4、保存导入记录
            importRecordService.save(ImportDataRecordEntity.builder()
                    .importFileName(fileName)
                    .importType(ImportTypeEnum.SUPPLIER_MATERIAL_IMPORT.getType())
                    .importTypeName(ImportTypeEnum.SUPPLIER_MATERIAL_IMPORT.getTypeName())
                    .createBy(operationUsername)
                    .createTime(new Date())
                    .failNumber(supplierMaterialImportEntities.size() - supplierMaterialEntities.size())
                    .successNumber(supplierMaterialEntities.size())
                    .importTime(new Date())
                    .logUrl(importUrl)
                    .operator(operationUsername).build());
            //4、保存数据
            int rowTotal = supplierMaterialEntities.size();
            if (rowTotal > 0) {
                for (int i = 0; i < rowTotal; i++) {
                    SupplierMaterialEntity supplierMaterialEntity = supplierMaterialEntities.get(i);
                    supplierMaterialService.saveOrUpdate(supplierMaterialEntity);
                    importProgressService.updateProgress(RedisKeyPrefix.SUPPLIER_MATERIAL_IMPORT_PROGRESS, importUrl, supplierMaterialImportEntities.size(), rowTotal, i + 1);
                }
            } else {
                importProgressService.updateProgress(RedisKeyPrefix.SUPPLIER_MATERIAL_IMPORT_PROGRESS, importUrl, supplierMaterialImportEntities.size(), 0, 0);
            }
        } catch (Exception e) {
            importProgressService.importProgressException(RedisKeyPrefix.SUPPLIER_MATERIAL_IMPORT_PROGRESS, e);
            log.error("excel导入数据错误", e);
        } finally {
            // 释放锁
            importProgressService.releaseLock(RedisKeyPrefix.SUPPLIER_MATERIAL_IMPORT_LOCK);
            IOUtils.closeQuietly(inputStream);
        }
    }

    private List<SupplierMaterialEntity> verifyFormat(List<SupplierMaterialImportEntity> supplierMaterialImportEntities) {
        List<SupplierMaterialEntity> supplierMaterialEntities = new ArrayList<>();
        supplierMaterialImportEntities.forEach(supplierMaterialImportEntity -> {
            boolean flag = true;
            //记录导入结果
            StringBuilder importResult = new StringBuilder();
            //校验供应商编码
            String supplierCode = supplierMaterialImportEntity.getSupplierCode();
            SupplierEntity supplierEntity = new SupplierEntity();
            if (StringUtils.isBlank(supplierCode)) {
                flag = false;
                importResult.append("供应商编码不能为空;");
            } else {
                supplierEntity = supplierService.lambdaQuery().eq(SupplierEntity::getCode, supplierCode).eq(SupplierEntity::getState, SupplierStateEnum.TAKE_EFFECT.getCode()).one();
                if (supplierEntity == null) {
                    flag = false;
                    importResult.append("供应商编码不存在或不是生效状态;");
                }
            }
            //校验物料编码
            String materialCode = supplierMaterialImportEntity.getMaterialCode();
            MaterialEntity materialEntity = new MaterialEntity();
            if (StringUtils.isBlank(materialCode)) {
                flag = false;
                importResult.append("物料编码不能为空;");
            } else {
                materialEntity = materialService.lambdaQuery().eq(MaterialEntity::getCode, materialCode).eq(MaterialEntity::getState, MaterialStateEnum.RELEASE.getCode()).one();
                if (materialEntity == null) {
                    flag = false;
                    importResult.append("物料编码不存在或不是生效状态;");
                }
            }
            //校验供应商物料表是否已存在
            Integer id = null;
            if (supplierEntity != null && materialEntity != null) {
                SupplierMaterialEntity entity = supplierMaterialService.lambdaQuery().select(SupplierMaterialEntity::getId)
                        .eq(SupplierMaterialEntity::getSupplierId, supplierEntity.getId())
                        .eq(SupplierMaterialEntity::getMaterialId, materialEntity.getId())
                        .one();
                if (entity != null) {
                    id = entity.getId();
                }
            }
            //校验供应商物料编码
            String supplierMaterialCode = supplierMaterialImportEntity.getSupplierMaterialCode();
//            if (StringUtils.isBlank(supplierMaterialCode)) {
//                flag = false;
//                importResult.append("供应商物料编码不能为空;");
//            }
            if (flag) {
                SupplierMaterialEntity supplierMaterialEntity = SupplierMaterialEntity.builder()
                        .id(id)
                        .supplierId(supplierEntity.getId())
                        .supplierCode(supplierEntity.getCode())
                        .state(SupplierMaterialStateEnum.getCodeByName(supplierMaterialImportEntity.getStateName()))
                        .materialId(materialEntity.getId())
                        .materialCode(materialEntity.getCode())
                        .supplierMaterialCode(supplierMaterialCode)
                        .supplierMaterialName(supplierMaterialImportEntity.getSupplierMaterialName())
                        .supplierMaterialStandard(supplierMaterialImportEntity.getSupplierMaterialStandard())
                        .supplierMaterialExtendFieldOne(supplierMaterialImportEntity.getSupplierMaterialExtendFieldOne())
                        .supplierMaterialExtendFieldTwo(supplierMaterialImportEntity.getSupplierMaterialExtendFieldTwo())
                        .supplierMaterialExtendFieldThree(supplierMaterialImportEntity.getSupplierMaterialExtendFieldThree())
                        .supplierMaterialExtendFieldFour(supplierMaterialImportEntity.getSupplierMaterialExtendFieldFour())
                        .supplierMaterialExtendFieldFive(supplierMaterialImportEntity.getSupplierMaterialExtendFieldFive())
                        .supplierMaterialExtendFieldSix(supplierMaterialImportEntity.getSupplierMaterialExtendFieldSix())
                        .supplierMaterialExtendFieldSeven(supplierMaterialImportEntity.getSupplierMaterialExtendFieldSeven())
                        .supplierMaterialExtendFieldEight(supplierMaterialImportEntity.getSupplierMaterialExtendFieldEight())
                        .supplierMaterialExtendFieldNine(supplierMaterialImportEntity.getSupplierMaterialExtendFieldNine())
                        .supplierMaterialExtendFieldTen(supplierMaterialImportEntity.getSupplierMaterialExtendFieldTen())
                        .build();
                supplierMaterialEntities.add(supplierMaterialEntity);
                supplierMaterialImportEntity.setImportResult("导入成功");
            } else {
                supplierMaterialImportEntity.setImportResult(String.valueOf(importResult));
            }
        });
        return supplierMaterialEntities;
    }

    /***
     * 查询导入进度
     * @return
     */
    @Override
    public ImportProgressDTO importProgress() {
        return importProgressService.importProgress(RedisKeyPrefix.SUPPLIER_MATERIAL_IMPORT_PROGRESS);
    }
}
