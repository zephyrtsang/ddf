package com.yelink.dfs.inner;

import cn.hutool.core.util.RandomUtil;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.controller.order.CustomerController;
import com.yelink.dfs.controller.product.ProcedureController;
import com.yelink.dfs.controller.supplier.SupplierController;
import com.yelink.dfs.service.common.FileImportConfigService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.api.dfs.FileInterface;
import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.DateUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;


/**
 * @author idea
 */
@Slf4j
@RestController
public class InnerFileController implements FileInterface {
    @Resource
    private UserAuthenService userAuthenService;
    @Resource
    private ImportProgressService importProgressService;
    @Resource
    private MaterialService materialService;
    @Resource
    private BomService bomService;
    @Resource
    private CraftProcedureService craftProcedureService;
    @Resource
    private CustomerController customerController;
    @Resource
    private SupplierController supplierController;
    @Resource
    private FileImportConfigService fileImportConfigService;
    @Resource
    private ProcedureController procedureController;

    @Override
    public ResponseData fileImportConfigList() {
        return ResponseData.success(fileImportConfigService.list());
    }

    @Override
    public void bomImportData(MultipartFile file) {
        try {
            String importProgressKey = RedisKeyPrefix.BOM_IMPORT_PROGRESS + DateUtil.format(new Date(), DateUtil.yyyyMMddHHmmss_FORMAT) + "_" + RandomUtil.randomString(2);
            bomService.sycImportData(file.getOriginalFilename(), file.getInputStream(), userAuthenService.getUsername(),importProgressKey);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    @Override
    public ResponseData bomImportProgress() {
        return ResponseData.success(bomService.importProgress());
    }



    @Override
    public void materialImportData(MultipartFile file) {
        try {
            String importProgressKey = RedisKeyPrefix.MATERIAL_IMPORT_PROGRESS + DateUtil.format(new Date(), DateUtil.yyyyMMddHHmmss_FORMAT) + "_" + RandomUtil.randomString(2);
            materialService.sycImportData(file.getOriginalFilename(), file.getInputStream(), userAuthenService.getUsername(),importProgressKey);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    @Override
    public ResponseData materialImportProgress() {
        return ResponseData.success(materialService.importProgress());
    }



    @Override
    public void craftDefineImportData(MultipartFile file) {
        try {
            craftProcedureService.importExcel(file.getInputStream(), userAuthenService.getUsername(), file.getOriginalFilename());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    @Override
    public ResponseData craftDefineImportProgress() {
        return ResponseData.success(importProgressService.importProgress(RedisKeyPrefix.CRAFT_IMPORT_PROGRESS));
    }



    @Override
    public void craftParamImportData(MultipartFile file) {
        try {
            craftProcedureService.importParameterExcel(file.getOriginalFilename(), file.getInputStream(), userAuthenService.getUsername());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    @Override
    public ResponseData craftParamImportProgress() {
        return ResponseData.success(importProgressService.importProgress(RedisKeyPrefix.CRAFT_PROCEDURE_PARAMETER_IMPORT_PROGRESS));
    }

    @Override
    public void customerMaterialListImportData(MultipartFile file) {
        customerController.uploadCustomerMaterialList(file);
    }

    @Override
    public ResponseData customerMaterialListImportProgress() {
        return ResponseData.success(importProgressService.importProgress(RedisKeyPrefix.CUSTOMER_MATERIAL_LIST_IMPORT_PROGRESS));
    }

    @Override
    public void customerImportData(MultipartFile file) throws IOException {
        customerController.importCustomerExcel(file);
    }

    @Override
    public ResponseData customerImportProgress() {
        return ResponseData.success(importProgressService.importProgress(RedisKeyPrefix.CUSTOMER_IMPORT_PROGRESS));
    }

    @Override
    public void supplierImportData(MultipartFile file) {
        supplierController.uploadSupplierList(file);
    }

    @Override
    public ResponseData supplierImportProgress() {
        return ResponseData.success(importProgressService.importProgress(RedisKeyPrefix.SUPPLIER_IMPORT_PROGRESS));
    }


    @Override
    public void supplierMaterialListImportData(MultipartFile file) throws Exception {
        supplierController.importSupplierMaterialData(file);
    }

    @Override
    public ResponseData supplierMaterialListImportProgress() {
        return ResponseData.success(importProgressService.importProgress(RedisKeyPrefix.SUPPLIER_MATERIAL_IMPORT_PROGRESS));
    }

    @Override
    public void procedureImportData(MultipartFile file) throws Exception {
        procedureController.importExcel(file);
    }

    @Override
    public ResponseData procedureImportProgress() {
        return ResponseData.success(importProgressService.importProgress(RedisKeyPrefix.PROCEDURE_IMPORT_PROGRESS));
    }
}
