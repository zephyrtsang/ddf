package com.yelink.dfs.inner;

import com.yelink.dfs.entity.supplier.SupplierEntity;
import com.yelink.dfs.entity.supplier.SupplierMaterialEntity;
import com.yelink.dfs.service.supplier.SupplierMaterialService;
import com.yelink.dfs.service.supplier.SupplierService;
import com.yelink.dfscommon.api.dfs.SupplierInterface;
import com.yelink.dfscommon.dto.CommSupplierSelectDTO;
import com.yelink.dfscommon.entity.dfs.supplier.SupplierMaterialSelectDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Chen
 * @description: Shift接口
 * @time 2021/7/9 12:01
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerSupplierController implements SupplierInterface {

    private SupplierService supplierService;
    private SupplierMaterialService supplierMaterialService;

    @Override
    public ResponseData selectByCode(String supplierCode) {
        if (StringUtils.isBlank(supplierCode)) {
            return ResponseData.success();
        }
        SupplierEntity entity = supplierService.lambdaQuery().eq(SupplierEntity::getCode, supplierCode).last("limit 1").one();
        return ResponseData.success(entity);
    }

    @Override
    public ResponseData selectByName(String supplierName) {
        if (StringUtils.isBlank(supplierName)) {
            return ResponseData.success();
        }
        SupplierEntity entity = supplierService.lambdaQuery().eq(SupplierEntity::getName, supplierName).last("limit 1").one();
        return ResponseData.success(entity);
    }

    /**
     * 获取供应商
     *
     * @param supplierCodes
     * @return
     */
    @Override
    public ResponseData getSuppliersByCodes(List<String> supplierCodes) {
        if (CollectionUtils.isEmpty(supplierCodes)) {
            return ResponseData.success(new ArrayList<>());
        }
        List<SupplierEntity> list = supplierService.lambdaQuery().in(SupplierEntity::getCode, supplierCodes)
                .list();
        return ResponseData.success(list);
    }

    /**
     * 供应商查询条件
     *
     * @param supplierSelectDTO
     * @return
     */
    @Override
    public ResponseData listCodesByCondition(CommSupplierSelectDTO supplierSelectDTO) {
        if (supplierSelectDTO == null) {
            return ResponseData.success();
        }
        String supplier = supplierSelectDTO.getSupplier();
        String supplierName = supplierSelectDTO.getSupplierName();
        String supplierAddr = supplierSelectDTO.getSupplierAddr();

        List<SupplierEntity> list = supplierService.lambdaQuery()
                .like(StringUtils.isNotBlank(supplier), SupplierEntity::getCode, supplier)
                .like(StringUtils.isNotBlank(supplierName), SupplierEntity::getName, supplierName)
                .like(StringUtils.isNotBlank(supplierAddr), SupplierEntity::getAddr, supplierAddr)
                .list();
        List<String> codes = list.stream().map(SupplierEntity::getCode).collect(Collectors.toList());
        return ResponseData.success(codes);
    }

    @Override
    public ResponseData getSupplierMaterialByCondition(SupplierMaterialSelectDTO selectDTO) {
        List<SupplierMaterialEntity> supplierMaterialEntities = supplierMaterialService.lambdaQuery()
                .eq(StringUtils.isNotBlank(selectDTO.getSupplierMaterialCode()), SupplierMaterialEntity::getSupplierMaterialCode, selectDTO.getSupplierMaterialCode())
                .eq(!ObjectUtils.isEmpty(selectDTO.getMaterialId()), SupplierMaterialEntity::getMaterialId, selectDTO.getMaterialId())
                .eq(!ObjectUtils.isEmpty(selectDTO.getSupplierId()), SupplierMaterialEntity::getSupplierId, selectDTO.getSupplierId())
                .eq(StringUtils.isNotEmpty(selectDTO.getSupplierCode()), SupplierMaterialEntity::getSupplierCode, selectDTO.getSupplierCode())
                .list();
        return ResponseData.success(supplierMaterialEntities);
    }

}
