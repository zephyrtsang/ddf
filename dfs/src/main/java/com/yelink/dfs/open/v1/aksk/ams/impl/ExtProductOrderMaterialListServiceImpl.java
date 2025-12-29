package com.yelink.dfs.open.v1.aksk.ams.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.yelink.dfs.entity.common.ExtApiConfig;
import com.yelink.dfs.entity.common.ExtRequestReq;
import com.yelink.dfs.open.v1.aksk.ams.ExtProductOrderMaterialListInterface;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfs.utils.ExtApiUtil;
import com.yelink.dfscommon.constant.ams.AmsOpenApiEnum;
import com.yelink.dfscommon.dto.ams.open.order.MaterialListCodeDetailDTO;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderMaterialListSelectOpenDTO;
import com.yelink.dfscommon.entity.ams.ProductOrderMaterialListEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 对外调用AMS的 生产订单用料清单 接口
 *
 * @author zhuangwq
 */
@Slf4j
@Service
@AllArgsConstructor
public class ExtProductOrderMaterialListServiceImpl implements ExtProductOrderMaterialListInterface {

    private OpenApiConfigService openApiConfigService;

    @Override
    public PageResult<ProductOrderMaterialListEntity> getProductOrderMaterialListList(ProductOrderMaterialListSelectOpenDTO materialListSelectDTO) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, AmsOpenApiEnum.PRODUCT_ORDER_MATERIAL_LIST_PAGE_BY_CONDITION.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, AmsOpenApiEnum.PRODUCT_ORDER_MATERIAL_LIST_PAGE_BY_CONDITION.getInterfaceCode())
                .one();
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(materialListSelectDTO).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<PageResult<ProductOrderMaterialListEntity>>>() {
        })) : new PageResult<>();
    }

    @Override
    public ProductOrderMaterialListEntity getProductOrderMaterialListDetailByCode(MaterialListCodeDetailDTO param) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, AmsOpenApiEnum.PRODUCT_ORDER_MATERIAL_LIST_VO_BY_MATERIAL_LIST_CODE.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, AmsOpenApiEnum.PRODUCT_ORDER_MATERIAL_LIST_VO_BY_MATERIAL_LIST_CODE.getInterfaceCode())
                .one();
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(param).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<ProductOrderMaterialListEntity>>() {
        })) : null;
    }
}
