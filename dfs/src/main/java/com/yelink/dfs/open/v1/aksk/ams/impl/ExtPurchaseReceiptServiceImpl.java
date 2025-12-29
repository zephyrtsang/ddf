package com.yelink.dfs.open.v1.aksk.ams.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.yelink.dfs.entity.common.ExtApiConfig;
import com.yelink.dfs.entity.common.ExtRequestReq;
import com.yelink.dfs.open.v1.aksk.ams.ExtPurchaseReceiptInterface;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfs.utils.ExtApiUtil;
import com.yelink.dfscommon.constant.ams.AmsOpenApiEnum;
import com.yelink.dfscommon.dto.ams.open.purchase.PurchaseReceiptDetailDTO;
import com.yelink.dfscommon.dto.ams.open.purchase.PurchaseReceiptStackAmountDTO;
import com.yelink.dfscommon.dto.ams.purchase.PurchaseReceiptSelectDTO;
import com.yelink.dfscommon.entity.ams.PurchaseReceiptEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 对外调用AMS的 采购收货 接口
 *
 * @author zhuangwq
 */
@Slf4j
@Service
@AllArgsConstructor
public class ExtPurchaseReceiptServiceImpl implements ExtPurchaseReceiptInterface {

    private OpenApiConfigService openApiConfigService;

    @Override
    public PageResult<PurchaseReceiptEntity> getPage(PurchaseReceiptSelectDTO dto) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, AmsOpenApiEnum.PURCHASE_RECEIPT_LIST_BY_CONDITION.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, AmsOpenApiEnum.PURCHASE_RECEIPT_LIST_BY_CONDITION.getInterfaceCode())
                .one();
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(dto).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<PageResult<PurchaseReceiptEntity>>>() {
        })) : new PageResult<>();

    }

    @Override
    public PurchaseReceiptEntity getDetailByCode(PurchaseReceiptDetailDTO dto) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, AmsOpenApiEnum.PURCHASE_RECEIPT_DETAIL_BY_PURCHASE_RECEIPT_NUMBER.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, AmsOpenApiEnum.PURCHASE_RECEIPT_DETAIL_BY_PURCHASE_RECEIPT_NUMBER.getInterfaceCode())
                .one();
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(dto).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<PurchaseReceiptEntity>>() {
        })) : null;
    }

    @Override
    public Double getPurchaseReceiptMaterialStackAmount(PurchaseReceiptStackAmountDTO dto) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, AmsOpenApiEnum.PURCHASE_RECEIPT_MATERIAL_TOTAL_STACK_AMOUNT.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, AmsOpenApiEnum.PURCHASE_RECEIPT_MATERIAL_TOTAL_STACK_AMOUNT.getInterfaceCode())
                .one();
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(dto).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<Double>>() {
        })) : 0.0;

    }
}
