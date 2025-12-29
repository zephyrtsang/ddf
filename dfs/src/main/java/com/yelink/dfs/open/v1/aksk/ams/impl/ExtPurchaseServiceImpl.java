package com.yelink.dfs.open.v1.aksk.ams.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.yelink.dfs.entity.common.ExtApiConfig;
import com.yelink.dfs.entity.common.ExtRequestReq;
import com.yelink.dfs.open.v1.aksk.ams.ExtPurchaseInterface;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfs.utils.ExtApiUtil;
import com.yelink.dfscommon.constant.ams.AmsOpenApiEnum;
import com.yelink.dfscommon.dto.ams.purchase.PurchaseOpenSelectDTO;
import com.yelink.dfscommon.entity.ams.PurchaseEntity;
import com.yelink.dfscommon.entity.ams.dto.PurchaseDetailDTO;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 对外调用AMS的 采购订单 接口
 *
 * @author zhuangwq
 */
@Slf4j
@Service
@AllArgsConstructor
public class ExtPurchaseServiceImpl implements ExtPurchaseInterface {

    private OpenApiConfigService openApiConfigService;

    @Override
    public PurchaseEntity getPurchaseByCode(PurchaseDetailDTO dto) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, AmsOpenApiEnum.PURCHASE_DETAIL_BY_PURCHASE_CODE.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, AmsOpenApiEnum.PURCHASE_DETAIL_BY_PURCHASE_CODE.getInterfaceCode())
                .one();
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(dto).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<PurchaseEntity>>() {
        })) : null;
    }

    @Override
    public PageResult<PurchaseEntity> getPage(PurchaseOpenSelectDTO purchaseOpenSelectDTO) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, AmsOpenApiEnum.PURCHASE_LIST_BY_CONDITION.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, AmsOpenApiEnum.PURCHASE_LIST_BY_CONDITION.getInterfaceCode())
                .one();
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(purchaseOpenSelectDTO).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<PageResult<PurchaseEntity>>>() {
        })) : new PageResult<>();

    }
}
