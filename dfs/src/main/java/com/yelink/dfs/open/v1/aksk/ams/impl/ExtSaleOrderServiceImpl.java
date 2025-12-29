package com.yelink.dfs.open.v1.aksk.ams.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.yelink.dfs.entity.common.ExtApiConfig;
import com.yelink.dfs.entity.common.ExtRequestReq;
import com.yelink.dfs.open.v1.aksk.ams.ExtSaleOrderInterface;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfs.utils.ExtApiUtil;
import com.yelink.dfscommon.constant.ams.AmsOpenApiEnum;
import com.yelink.dfscommon.dto.ams.open.order.SaleOrderDetailDTO;
import com.yelink.dfscommon.dto.ams.open.order.SaleOrderSelectOpenDTO;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.entity.ams.dto.SaleOrderVO;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 对外调用AMS的 销售订单 接口
 *
 * @author zhuangwq
 */
@Slf4j
@Service
@AllArgsConstructor
public class ExtSaleOrderServiceImpl implements ExtSaleOrderInterface {

    private OpenApiConfigService openApiConfigService;

    @Override
    public PageResult<SaleOrderVO> getPage(SaleOrderSelectOpenDTO saleOrderSelectDTO) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, AmsOpenApiEnum.SALE_ORDER_LIST_BY_CONDITION.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, AmsOpenApiEnum.SALE_ORDER_LIST_BY_CONDITION.getInterfaceCode())
                .one();
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(saleOrderSelectDTO).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<PageResult<SaleOrderVO>>>() {
        })) : new PageResult<>();
    }

    @Override
    public SaleOrderEntity selectSaleOrderById(Integer orderId) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, AmsOpenApiEnum.SALE_ORDER_DETAIL_BY_SALE_ORDER_ID.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, AmsOpenApiEnum.SALE_ORDER_DETAIL_BY_SALE_ORDER_ID.getInterfaceCode())
                .one();
        extApiConfig.setPath(String.format(extApiConfig.getPath(), orderId));
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<SaleOrderEntity>>() {
        })) : null;
    }

    @Override
    public SaleOrderEntity selectSaleOrderByNumber(SaleOrderDetailDTO dto) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, AmsOpenApiEnum.SALE_ORDER_DETAIL_BY_SALE_ORDER_NUMBER.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, AmsOpenApiEnum.SALE_ORDER_DETAIL_BY_SALE_ORDER_NUMBER.getInterfaceCode())
                .one();
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(dto).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<SaleOrderEntity>>() {
        })) : null;
    }
}
