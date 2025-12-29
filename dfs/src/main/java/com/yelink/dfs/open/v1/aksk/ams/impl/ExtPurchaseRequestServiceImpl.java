package com.yelink.dfs.open.v1.aksk.ams.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.yelink.dfs.entity.common.ExtApiConfig;
import com.yelink.dfs.entity.common.ExtRequestReq;
import com.yelink.dfs.open.v1.aksk.ams.ExtPurchaseRequestInterface;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfs.utils.ExtApiUtil;
import com.yelink.dfscommon.constant.ams.AmsOpenApiEnum;
import com.yelink.dfscommon.dto.ams.open.purchase.PurchaseRequestDetailDTO;
import com.yelink.dfscommon.dto.ams.open.purchase.SaleOrderListByRequestDTO;
import com.yelink.dfscommon.dto.ams.purchase.PurchaseRequestOpenSelectDTO;
import com.yelink.dfscommon.entity.ams.PurchaseRequestEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 对外调用AMS的 采购需求 接口
 *
 * @author zhuangwq
 */
@Slf4j
@Service
@AllArgsConstructor
public class ExtPurchaseRequestServiceImpl implements ExtPurchaseRequestInterface {

    private OpenApiConfigService openApiConfigService;


    @Override
    public PageResult<PurchaseRequestEntity> getPage(PurchaseRequestOpenSelectDTO selectDTO) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, AmsOpenApiEnum.PURCHASE_REQUEST_LIST_BY_CONDITION.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, AmsOpenApiEnum.PURCHASE_REQUEST_LIST_BY_CONDITION.getInterfaceCode())
                .one();
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(selectDTO).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<PageResult<PurchaseRequestEntity>>>() {
        })) : new PageResult<>();
    }

    @Override
    public PurchaseRequestEntity detailById(Integer id) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, AmsOpenApiEnum.PURCHASE_REQUEST_DETAIL_BY_PURCHASE_REQUEST_ID.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, AmsOpenApiEnum.PURCHASE_REQUEST_DETAIL_BY_PURCHASE_REQUEST_ID.getInterfaceCode())
                .one();
        extApiConfig.setPath(String.format(extApiConfig.getPath(), id));
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<PurchaseRequestEntity>>() {
        })) : null;
    }

    @Override
    public PurchaseRequestEntity detailByCode(PurchaseRequestDetailDTO dto) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, AmsOpenApiEnum.PURCHASE_REQUEST_DETAIL_BY_PURCHASE_REQUEST_NUMBER.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, AmsOpenApiEnum.PURCHASE_REQUEST_DETAIL_BY_PURCHASE_REQUEST_NUMBER.getInterfaceCode())
                .one();
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(dto).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<PurchaseRequestEntity>>() {
        })) : null;

    }

    @Override
    public List<String> getOrderListByPurchaseRequest(SaleOrderListByRequestDTO dto) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, AmsOpenApiEnum.ORDER_NUMBER_LIST_BY_PURCHASE_REQUEST_NUMBER.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, AmsOpenApiEnum.ORDER_NUMBER_LIST_BY_PURCHASE_REQUEST_NUMBER.getInterfaceCode())
                .one();
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(dto).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<List<String>>>() {
        })) : new ArrayList<>();
    }
}
