package com.yelink.dfs.open.v1.aksk.ams.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.yelink.dfs.constant.order.OrderStateEnum;
import com.yelink.dfs.constant.task.TaskStateEnum;
import com.yelink.dfs.entity.common.ExtApiConfig;
import com.yelink.dfs.entity.common.ExtRequestReq;
import com.yelink.dfs.entity.task.dto.ProductOrderTaskDTO;
import com.yelink.dfs.entity.task.dto.TaskUpsertDTO;
import com.yelink.dfs.entity.task.vo.TaskUserVO;
import com.yelink.dfs.open.v1.aksk.ams.ExtProductOrderInterface;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfs.utils.ExtApiUtil;
import com.yelink.dfscommon.constant.ams.AmsOpenApiEnum;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderDetailDTO;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderSelectOpenDTO;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.entity.ams.ProductOrderMaterialEntity;
import com.yelink.dfscommon.entity.ams.ProductOrderReportRemarkEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.NullableDouble;
import com.yelink.inner.service.impl.kafka.task.TaskRegisterServiceImpl;
import com.yelink.sdk.task.constant.OrderCategoryEnum;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 对外调用AMS的 生产订单 接口
 *
 * @author zhuangwq
 */
@Slf4j
@Service
@AllArgsConstructor
public class ExtProductOrderServiceImpl implements ExtProductOrderInterface {

    private OpenApiConfigService openApiConfigService;
    private TaskRegisterServiceImpl taskRegister;

    @Override
    public ProductOrderEntity selectProductOrderById(Integer orderId) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, AmsOpenApiEnum.PRODUCT_ORDER_DETAIL_BY_PRODUCT_ORDER_ID.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, AmsOpenApiEnum.PRODUCT_ORDER_DETAIL_BY_PRODUCT_ORDER_ID.getInterfaceCode())
                .one();
        extApiConfig.setPath(String.format(extApiConfig.getPath(), orderId));
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<ProductOrderEntity>>() {
        })) : null;
    }

    @Override
    public ProductOrderEntity selectProductOrderByNumber(ProductOrderDetailDTO dto) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, AmsOpenApiEnum.PRODUCT_ORDER_DETAIL_BY_PRODUCT_ORDER_NUMBER.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, AmsOpenApiEnum.PRODUCT_ORDER_DETAIL_BY_PRODUCT_ORDER_NUMBER.getInterfaceCode())
                .one();
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(dto).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<ProductOrderEntity>>() {
        })) : null;
    }

    @Override
    public PageResult<ProductOrderEntity> getPage(ProductOrderSelectOpenDTO productOrderSelectDTO) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, AmsOpenApiEnum.PRODUCT_ORDER_LIST_BY_CONDITION.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, AmsOpenApiEnum.PRODUCT_ORDER_LIST_BY_CONDITION.getInterfaceCode())
                .one();
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(productOrderSelectDTO).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<PageResult<ProductOrderEntity>>>() {
        })) : new PageResult<>();
    }

    @Override
    public List<ProductOrderReportRemarkEntity> getReportRemarkListByProductOrderNumber(ProductOrderDetailDTO dto) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, AmsOpenApiEnum.REPORT_REMARK_LIST_BY_PRODUCT_ORDER_NUMBER.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, AmsOpenApiEnum.REPORT_REMARK_LIST_BY_PRODUCT_ORDER_NUMBER.getInterfaceCode())
                .one();
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(dto).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<List<ProductOrderReportRemarkEntity>>>() {
        })) : new ArrayList<>();
    }

    @Override
    public List<ProductOrderEntity> getListByProductOrderNumbers(List<String> productOrderNumbers) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, AmsOpenApiEnum.PRODUCT_ORDER_LIST_BY_PRODUCT_ORDER_NUMBERS.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, AmsOpenApiEnum.PRODUCT_ORDER_LIST_BY_PRODUCT_ORDER_NUMBERS.getInterfaceCode())
                .one();
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(productOrderNumbers).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<List<ProductOrderEntity>>>() {
        })) : new ArrayList<>();
    }

    @Override
    public void pushToTask(ProductOrderTaskDTO taskDTO) {
        ProductOrderEntity productOrderEntity = selectProductOrderByNumber(ProductOrderDetailDTO.builder().productOrderNumber(taskDTO.getProductOrderNumber()).build());
        if (Objects.isNull(productOrderEntity)) {
            return;
        }
        OrderStateEnum stateEnum = OrderStateEnum.getByCode(productOrderEntity.getState());
        // 组转参与人
        List<TaskUserVO.UserVO> players = new ArrayList<>();
        if (StringUtils.isNotBlank(taskDTO.getBarCodeCreateBy())) {
            players.add(TaskUserVO.UserVO.builder().username(taskDTO.getBarCodeCreateBy()).build());
        }
        if (StringUtils.isNotBlank(taskDTO.getFlowCodeCreateBy())) {
            players.add(TaskUserVO.UserVO.builder().username(taskDTO.getFlowCodeCreateBy()).build());
        }
        TaskUpsertDTO task = TaskUpsertDTO.builder()
                .orderCategory(OrderCategoryEnum.PRODUCT_ORDER.getCode())
                .orderNumber(taskDTO.getProductOrderNumber())
                .upstreamOrderCategory(productOrderEntity.getProductOrderMaterial().getSaleOrderCode() == null ? null : OrderCategoryEnum.SALE_ORDER.getCode())
                .upstreamOrderNumber(productOrderEntity.getProductOrderMaterial().getSaleOrderCode())
                .taskProgress(progress(productOrderEntity.getProductOrderMaterials().get(0)))
                .userVO(TaskUserVO.builder().players(players).build())
                .materialCode(productOrderEntity.getProductOrderMaterials().get(0).getMaterialCode())
                .operator(Optional.ofNullable(productOrderEntity.getUpdateBy()).orElse(productOrderEntity.getCreateBy()))
                .build();
        if(stateEnum != null) {
            task.setOrderState(String.valueOf(stateEnum.getCode()));
            task.setOrderStateName(stateEnum.getName());
            switch (stateEnum) {
                case CREATED:
                case RELEASED:
                    task.setTaskState(TaskStateEnum.IN_PROGRESS.getCode());
                    break;
                case FINISHED:
                case CLOSED:
                case CANCELED:
                    task.setTaskState(TaskStateEnum.COMPLETE.getCode());
                    break;
            }
        }
        taskRegister.upsertTask(task);
    }

    private double progress(ProductOrderMaterialEntity orderMaterialEntity) {
        if (orderMaterialEntity.getPlanQuantity() == 0) {
            return 0d;
        }
        return NullableDouble.of(orderMaterialEntity.getFinishCount()).div(orderMaterialEntity.getPlanQuantity()).scale(4).upper(1).cal(0);
    }



}
