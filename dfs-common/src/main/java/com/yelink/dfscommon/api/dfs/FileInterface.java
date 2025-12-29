package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;


/**
 * 通用文件
 * @author shiqidi
 */
@FeignClient(value = "dfs", path = "/api")
public interface FileInterface {

    /**
     * 导入项配置列表
     * @return 列表
     */
    @PostMapping(value = "/inner/fileImport/config")
    ResponseData fileImportConfigList();


    /**
     * bom导入
     * @param file 文件
     */
    @PostMapping(value = "/inner/bom/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    void bomImportData(@RequestPart("file") MultipartFile file);
    /**
     * bom导入进度
     * @return double值
     */
    @PostMapping(value = "/inner/bom/importProgress")
    ResponseData bomImportProgress();




    /**
     * 物料导入
     * @param file 文件
     */
    @PostMapping(value = "/inner/material/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    void materialImportData(@RequestPart("file") MultipartFile file);
    /**
     * 物料导入进度
     * @return double值
     */
    @PostMapping(value = "/inner/material/importProgress")
    ResponseData materialImportProgress();




    /**
     * 工艺定义导入
     * @param file 文件
     */
    @PostMapping(value = "/inner/craftDefine/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    void craftDefineImportData(@RequestPart("file") MultipartFile file);
    /**
     * 工艺定义进度
     * @return double值
     */
    @PostMapping(value = "/inner/craftDefine/importProgress")
    ResponseData craftDefineImportProgress();




    /**
     * 工艺定义导入
     * @param file 文件
     */
    @PostMapping(value = "/inner/craftParam/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    void craftParamImportData(@RequestPart("file") MultipartFile file);
    /**
     * 工艺定义进度
     * @return double值
     */
    @PostMapping(value = "/inner/craftParam/importProgress")
    ResponseData craftParamImportProgress();


    /**
     * 客户档案导入
     * @param file 文件
     */
    @PostMapping(value = "/inner/customer/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    void customerImportData(@RequestPart("file") MultipartFile file) throws IOException;
    /**
     * 客户档案进度
     * @return double值
     */
    @PostMapping(value = "/inner/customer/importProgress")
    ResponseData customerImportProgress();


    /**
     * 客户物料清单导入
     * @param file 文件
     */
    @PostMapping(value = "/inner/customerMaterialList/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    void customerMaterialListImportData(@RequestPart("file") MultipartFile file);
    /**
     * 客户物料清单进度
     * @return double值
     */
    @PostMapping(value = "/inner/customerMaterialList/importProgress")
    ResponseData customerMaterialListImportProgress();



    /**
     * 供应商档案导入
     * @param file 文件
     */
    @PostMapping(value = "/inner/supplier/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    void supplierImportData(@RequestPart("file") MultipartFile file);
    /**
     * 供应商档案进度
     * @return double值
     */
    @PostMapping(value = "/inner/supplier/importProgress")
    ResponseData supplierImportProgress();


    /**
     * 供应商物料清单导入
     * @param file 文件
     * @throws Exception 异常
     */
    @PostMapping(value = "/inner/supplierMaterialList/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    void supplierMaterialListImportData(@RequestPart("file") MultipartFile file) throws Exception;
    /**
     * 供应商物料清单进度
     * @return double值
     */
    @PostMapping(value = "/inner/supplierMaterialList/importProgress")
    ResponseData supplierMaterialListImportProgress();

    /**
     * 工序定义导入
     * @param file 文件
     * @throws Exception 异常
     */
    @PostMapping(value = "/inner/procedure/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    void procedureImportData(@RequestPart("file") MultipartFile file) throws Exception;
    /**
     * 工序定义进度
     * @return double值
     */
    @PostMapping(value = "/inner/procedure/importProgress")
    ResponseData procedureImportProgress();
}

