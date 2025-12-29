package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.CommSupplierSelectDTO;
import com.yelink.dfscommon.entity.dfs.supplier.SupplierMaterialSelectDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;


/**
 * @author
 * @description: 调用dfs供应商接口
 * @time 2021/3/6 11:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface SupplierInterface {

    /**
     * 通过供应商编号获取供应商
     *
     * @param supplierCode
     * @return
     */
    @RequestMapping("/inner/supplier/select/code")
    ResponseData selectByCode(@RequestParam(value = "supplierCode") String supplierCode);

    /**
     * 通过供应商名称获取供应商
     *
     * @param supplierName
     * @return
     */
    @RequestMapping("/inner/supplier/select/name")
    ResponseData selectByName(@RequestParam(value = "supplierName") String supplierName);

    /**
     * 批量获取供应商
     *
     * @param supplierCodes
     * @return
     */
    @RequestMapping(value = "/inner/supplier/list", method = RequestMethod.POST)
    ResponseData getSuppliersByCodes(@RequestBody List<String> supplierCodes);

    /**
     * 供应商查询条件
     *
     * @param supplierSelectDTO
     * @return
     */
    @RequestMapping(value = "/inner/supplier/list/by/condition", method = RequestMethod.POST)
    ResponseData listCodesByCondition(@RequestBody CommSupplierSelectDTO supplierSelectDTO);

    /**
     * 通过供应商物料编码 / 物料id  获取供应商物料
     *
     * @return
     */
    @RequestMapping(value = "/inner/supplier/material/list")
    ResponseData getSupplierMaterialByCondition(@RequestBody SupplierMaterialSelectDTO supplierMaterialSelectDTO);


}
