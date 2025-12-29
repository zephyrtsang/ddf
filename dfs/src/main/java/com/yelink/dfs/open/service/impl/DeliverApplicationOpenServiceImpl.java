package com.yelink.dfs.open.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.order.DeliveryApplicationStateEnum;
import com.yelink.dfs.entity.stock.DeliveryApplicationEntity;
import com.yelink.dfs.entity.stock.DeliveryApplicationMaterialEntity;
import com.yelink.dfs.mapper.stock.DeliveryApplicationMapper;
import com.yelink.dfs.open.service.DeliverApplicationOpenService;
import com.yelink.dfs.open.v2.order.dto.BatchDeleteOrderDTO;
import com.yelink.dfs.open.v2.order.dto.BatchDeleteOrderMaterialDTO;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationAddDTO;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationAddReturnVO;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationMaterialAddDTO;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationMaterialUpdateDTO;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationMaterialVO;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationQueryDTO;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationV2SelectDTO;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationV2UpdateDTO;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationVO;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.stock.DeliveryApplicationMaterialService;
import com.yelink.dfs.service.stock.DeliveryApplicationService;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.api.ams.SaleOrderInterface;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.order.OrderStateEnum;
import com.yelink.dfscommon.dto.MyPage;
import com.yelink.dfscommon.dto.ams.open.order.SaleOrderParamDTO;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.entity.ams.SaleOrderMaterialEntity;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author zhuang
 * @description 销售订单对外接口实现类
 * @Date 2022/12/2
 */
@Service
@Slf4j
@AllArgsConstructor
public class DeliverApplicationOpenServiceImpl implements DeliverApplicationOpenService {

    private DeliveryApplicationService deliveryApplicationService;
    private DeliveryApplicationMaterialService deliveryApplicationMaterialService;
    private MaterialService materialService;
    private SaleOrderInterface saleOrderInterface;
    private MessagePushToKafkaService messagePushToKafkaService;
    private DeliveryApplicationMapper deliveryApplicationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<String> batchAdd(List<DeliveryApplicationAddDTO> orderAddLists) {
        List<String> orderNumberList = orderAddLists.stream().map(DeliveryApplicationAddDTO::getApplicationNum).distinct().collect(Collectors.toList());
        //校验是否存在相同单据编号
        if (orderNumberList.size() != orderAddLists.size()) {
            throw new ResponseException(RespCodeEnum.DFS_0014);
        }
        //校验是否存在系统中
        List<DeliveryApplicationEntity> purchaseRequestEntities = deliveryApplicationService.getListByCodes(orderNumberList);
        if (!CollectionUtils.isEmpty(purchaseRequestEntities)) {
            throw new ResponseException(RespCodeEnum.DFS_0015);
        }
        List<DeliveryApplicationEntity> deliveryApplicationEntities = JacksonUtil.convertArray(orderAddLists, DeliveryApplicationEntity.class);
        deliveryApplicationEntities.forEach(deliveryApplicationEntity -> {
            checkMaterial(deliveryApplicationEntity);
            deliveryApplicationEntity.setCreateTime(Objects.nonNull(deliveryApplicationEntity.getCreateTime()) ? deliveryApplicationEntity.getCreateTime() : new Date());
            deliveryApplicationEntity.setState(Objects.isNull(DeliveryApplicationStateEnum.getNameByCode(deliveryApplicationEntity.getState())) ? DeliveryApplicationStateEnum.CREATED.getCode() : deliveryApplicationEntity.getState());
            if (OrderStateEnum.CREATED.getCode() == deliveryApplicationEntity.getState()) {
                deliveryApplicationService.createDeliveryApplication(deliveryApplicationEntity);
            } else {
                deliveryApplicationService.createReleasedDeliveryApplication(deliveryApplicationEntity);
            }
        });
        return orderNumberList;
    }

    private void checkMaterial(DeliveryApplicationEntity deliveryApplicationEntity) {
        SaleOrderEntity saleOrderEntity = JacksonUtil.getResponseObject(saleOrderInterface.selectSaleOrderByNumber(SaleOrderParamDTO.builder()
                .saleOrderNumber(deliveryApplicationEntity.getSaleOrderNumber()).build()), SaleOrderEntity.class);
        if (Objects.isNull(saleOrderEntity)) {
            throw new ResponseException(RespCodeEnum.DFS_0019);
        }
        List<DeliveryApplicationMaterialEntity> materialEntities = deliveryApplicationEntity.getMaterialEntities();
        if (CollectionUtils.isEmpty(materialEntities)) {
            throw new ResponseException(RespCodeEnum.DFS_0020);
        }
        List<SaleOrderMaterialEntity> saleOrderMaterials = saleOrderEntity.getSaleOrderMaterials();
        Map<Integer, SaleOrderMaterialEntity> collect = saleOrderMaterials.stream().collect(Collectors.toMap(SaleOrderMaterialEntity::getId, o -> o));
        materialEntities.forEach(deliveryApplicationMaterialEntity -> {
            SaleOrderMaterialEntity saleOrderMaterialEntity = collect.get(deliveryApplicationMaterialEntity.getRelateOrderMaterialId());
            if (Objects.isNull(saleOrderMaterialEntity)) {
                throw new ResponseException(RespCodeEnum.DFS_0021);
            }
            deliveryApplicationMaterialEntity.setMaterialCode(saleOrderMaterialEntity.getMaterialCode());
            deliveryApplicationMaterialEntity.setSalesQuantity(saleOrderMaterialEntity.getSalesQuantity());
            deliveryApplicationMaterialEntity.setSkuId(saleOrderMaterialEntity.getSkuId());
            deliveryApplicationMaterialEntity.setDeliveryApplicationNum(deliveryApplicationEntity.getApplicationNum());
        });
        deliveryApplicationEntity.setCustomerCode(saleOrderEntity.getCustomerCode());
        deliveryApplicationEntity.setCustomerName(saleOrderEntity.getCustomerName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Integer> materialsBatchAdd(List<DeliveryApplicationMaterialAddDTO> orderMaterialAddDTOS) {
        List<String> collect = orderMaterialAddDTOS.stream().map(DeliveryApplicationMaterialAddDTO::getDeliveryApplicationNum).distinct().collect(Collectors.toList());
        List<DeliveryApplicationEntity> purchaseRequestEntities = deliveryApplicationService.getListByCodes(collect);
        //物料行关联单据编号是否存在系统中
        if (collect.size() != purchaseRequestEntities.size()) {
            throw new ResponseException(RespCodeEnum.DFS_0015);
        }
        /*//只有创建状态才能新增物料
        long count = saleOrderEntities.stream().filter(o -> OrderStateEnum.CREATED.getCode() != o.getState()).count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.AMS_10);
        }*/
        List<DeliveryApplicationMaterialEntity> purchaseRequestMaterialEntities = JacksonUtil.convertArray(orderMaterialAddDTOS, DeliveryApplicationMaterialEntity.class);
        Map<String, DeliveryApplicationEntity> saleOrderEntityMap = purchaseRequestEntities.stream().collect(Collectors.toMap(DeliveryApplicationEntity::getApplicationNum, o -> o));
        Map<String, List<DeliveryApplicationMaterialEntity>> deliveryApplicationMaterialMap = purchaseRequestMaterialEntities.stream().collect(Collectors.groupingBy(DeliveryApplicationMaterialEntity::getDeliveryApplicationNum));
        Set<String> strings = deliveryApplicationMaterialMap.keySet();
        //查询已存在的物料信息
        List<DeliveryApplicationMaterialEntity> deliveryApplicationMaterialEntityList = deliveryApplicationMaterialService.getMaterialsByCodes(collect);
        Map<String, List<DeliveryApplicationMaterialEntity>> listMap = deliveryApplicationMaterialEntityList.stream().collect(Collectors.groupingBy(DeliveryApplicationMaterialEntity::getDeliveryApplicationNum));
        List<DeliveryApplicationMaterialEntity> materialEntities = new ArrayList<>();
        for (String s : strings) {
            DeliveryApplicationEntity purchaseRequestEntity = saleOrderEntityMap.get(s);
            List<DeliveryApplicationMaterialEntity> deliveryApplicationMaterialEntityList1 = deliveryApplicationMaterialMap.get(s);
            purchaseRequestEntity.setMaterialEntities(deliveryApplicationMaterialEntityList1);
            checkMaterial(purchaseRequestEntity);
            materialEntities.addAll(purchaseRequestEntity.getMaterialEntities());
            List<DeliveryApplicationMaterialEntity> deliveryApplicationMaterialEntityList2 = listMap.get(s);
            materialEntities.addAll(deliveryApplicationMaterialEntityList2);
            purchaseRequestEntity.setMaterialEntities(materialEntities);
            deliveryApplicationService.checkStateBeforeUpdate(purchaseRequestEntity);
        }
        List<DeliveryApplicationMaterialEntity> serviceMaterialsByCodes = deliveryApplicationMaterialService.getMaterialsByCodes(collect);
        List<Integer> collect1 = serviceMaterialsByCodes.stream().map(DeliveryApplicationMaterialEntity::getId).collect(Collectors.toList());
        List<Integer> collect2 = deliveryApplicationMaterialEntityList.stream().map(DeliveryApplicationMaterialEntity::getId).collect(Collectors.toList());

        collect1.removeAll(collect2);
        return collect1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdate(List<DeliveryApplicationV2UpdateDTO> orderUpdates) {
        List<String> collect = orderUpdates.stream().map(DeliveryApplicationV2UpdateDTO::getApplicationNum).distinct().collect(Collectors.toList());
        List<DeliveryApplicationEntity> purchaseRequestEntities = deliveryApplicationService.getListByCodes(collect);
        //判断单据是否存在系统中
        if (collect.size() != purchaseRequestEntities.size()) {
            throw new ResponseException(RespCodeEnum.DFS_0016);
        }
        Map<String, Integer> stringIntegerMap = purchaseRequestEntities.stream().collect(Collectors.toMap(DeliveryApplicationEntity::getApplicationNum, DeliveryApplicationEntity::getId));
        List<DeliveryApplicationEntity> deliveryApplicationEntities = JacksonUtil.convertArray(orderUpdates, DeliveryApplicationEntity.class);
        deliveryApplicationEntities.forEach(deliveryApplication-> {
            deliveryApplication.setId(stringIntegerMap.get(deliveryApplication.getApplicationNum()));
            deliveryApplicationService.checkStateBeforeUpdate(deliveryApplication);
        });

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(BatchDeleteOrderDTO batchDeleteOrderDTO) {
        List<String> deleteOrderNumberLists = batchDeleteOrderDTO.getDeleteOrderNumberList();
        if (CollectionUtils.isEmpty(deleteOrderNumberLists)) {
            throw new ResponseException(RespCodeEnum.DFS_0017);
        }
        List<DeliveryApplicationEntity> listBySaleOrderCodes = deliveryApplicationService.getListByCodes(deleteOrderNumberLists);
        /*long count = listBySaleOrderCodes.stream().filter(o -> OrderStateEnum.CREATED.getCode() != o.getState()).count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.AMS_7);
        }*/
        listBySaleOrderCodes.forEach(purchaseRequestEntity -> {
            deliveryApplicationService.deleteDeliveryApplication(purchaseRequestEntity.getId());
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void materialsBatchUpdate(List<DeliveryApplicationMaterialUpdateDTO> orderMaterialUpdateDTOS) {
        List<DeliveryApplicationMaterialEntity> materialEntities = JacksonUtil.convertArray(orderMaterialUpdateDTOS, DeliveryApplicationMaterialEntity.class);
        List<Integer> integers = orderMaterialUpdateDTOS.stream().map(DeliveryApplicationMaterialUpdateDTO::getId).collect(Collectors.toList());
        List<DeliveryApplicationMaterialEntity> deliveryApplicationMaterialEntities = deliveryApplicationMaterialService.listByIds(integers);
        if (CollectionUtils.isEmpty(deliveryApplicationMaterialEntities)) {
            return;
        }
        List<String> collect = deliveryApplicationMaterialEntities.stream().map(DeliveryApplicationMaterialEntity::getDeliveryApplicationNum).collect(Collectors.toList());
        //直接更新物料行信息
        deliveryApplicationMaterialService.updateBatchById(materialEntities);
        List<DeliveryApplicationEntity> deliveryApplicationEntities = deliveryApplicationService.getListByCodes(collect);
        //发送kafka消息
        sendKafkaMessage(collect, deliveryApplicationEntities);
    }

    @Override
    public DeliveryApplicationEntity detail(DeliveryApplicationV2SelectDTO orderDetailSelectDTO) {
        if (StringUtils.isEmpty(orderDetailSelectDTO.getOrderNumber()) && Objects.isNull(orderDetailSelectDTO.getOrderId())) {
            throw new ResponseException(RespCodeEnum.DFS_0022);
        }
        DeliveryApplicationEntity deliveryApplication = deliveryApplicationService.lambdaQuery()
                .eq(!StringUtils.isEmpty(orderDetailSelectDTO.getOrderNumber()),DeliveryApplicationEntity::getApplicationNum, orderDetailSelectDTO.getOrderNumber())
                .eq(!Objects.isNull(orderDetailSelectDTO.getOrderId()),DeliveryApplicationEntity::getId, orderDetailSelectDTO.getOrderId())
                .one();
        if (Objects.isNull(deliveryApplication)) {
            throw new ResponseException(RespCodeEnum.DFS_0016);
        }
        setAdditionInfo(Collections.singletonList(deliveryApplication), orderDetailSelectDTO.getQueryAddition());
        return deliveryApplication;
    }

    private void setAdditionInfo(List<DeliveryApplicationEntity> purchaseRequestEntities, List<String> getQueryAddition) {
        if (CollectionUtils.isEmpty(purchaseRequestEntities)) {
            return;
        }
        deliveryApplicationService.setNameForList(purchaseRequestEntities);
        for (DeliveryApplicationEntity deliveryApplication : purchaseRequestEntities) {
            if (getQueryAddition.contains("deliveryApplicationMaterialEntity")) {
                //查询对应的物料信息
                List<DeliveryApplicationMaterialEntity> materialList = deliveryApplicationMaterialService.getMaterialsByCodes(Collections.singletonList(deliveryApplication.getApplicationNum()));
                if (!CollectionUtils.isEmpty(materialList)) {
                    materialList.forEach(deliveryApplicationMaterialEntity -> {
                        deliveryApplicationMaterialEntity.setMaterialFields(materialService.getEntityByCodeAndSkuId(deliveryApplicationMaterialEntity.getMaterialCode(), deliveryApplicationMaterialEntity.getSkuId()));
                    });
                }
                deliveryApplication.setMaterialEntities(materialList);
            }
        }
    }

    @Override
    public void materialsBatchDelete(List<BatchDeleteOrderMaterialDTO> batchDeleteOrderMaterialDTOS) {
        List<Integer> collect1 = batchDeleteOrderMaterialDTOS.stream().map(BatchDeleteOrderMaterialDTO::getDeleteLineMaterialId).collect(Collectors.toList());
        List<String> collect2 = batchDeleteOrderMaterialDTOS.stream().map(BatchDeleteOrderMaterialDTO::getDeleteOrderNumber).collect(Collectors.toList());

        for (BatchDeleteOrderMaterialDTO batchDeleteOrderMaterialDTO : batchDeleteOrderMaterialDTOS) {
            if (!deliveryApplicationMaterialService.lambdaQuery().eq(DeliveryApplicationMaterialEntity::getDeliveryApplicationNum, batchDeleteOrderMaterialDTO.getDeleteOrderNumber())
                    .eq(DeliveryApplicationMaterialEntity::getId, batchDeleteOrderMaterialDTO.getDeleteLineMaterialId())
                    .exists()) {
                throw new ResponseException(RespCodeEnum.DFS_0018);
            }
        }
        List<DeliveryApplicationEntity> deliveryApplicationEntities = deliveryApplicationService.getListByCodes(collect2);
        /*long count = saleOrderEntities.stream().filter(o -> OrderStateEnum.CREATED.getCode() != o.getState()).count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.AMS_8);
        }*/
        //直接删除
        deliveryApplicationMaterialService.removeByIds(collect1);
        //发送kafka消息
        sendKafkaMessage(collect2, deliveryApplicationEntities);
    }

    @Override
    public MyPage<DeliveryApplicationEntity> getList(DeliveryApplicationQueryDTO queryDTO) {
        String sql = SqlUtil.getSql(queryDTO);
        Page<DeliveryApplicationEntity> page = deliveryApplicationMapper.getList(sql, queryDTO.getPage());
        setAdditionInfo(page.getRecords(), queryDTO.getQueryAddition());
        //给前端展示状态名称、创建人真实名字、审核人名字、批准人名字
        deliveryApplicationService.setNameForList(page.getRecords());
        MyPage<DeliveryApplicationEntity> myPage = new MyPage<>(page.getCurrent(), page.getSize(), page.getTotal());
        myPage.setRecords(page.getRecords());
        return myPage;
    }

    @Override
    public MyPage<DeliveryApplicationMaterialVO> materialsList(DeliveryApplicationQueryDTO queryDTO) {
        String sql = SqlUtil.getSql(queryDTO);
        Page<DeliveryApplicationMaterialVO> page = deliveryApplicationMapper.materialsList(sql, queryDTO.getPage());
        setMaterialInfo(page.getRecords(), queryDTO.getQueryAddition());
        MyPage<DeliveryApplicationMaterialVO> myPage = new MyPage<>(page.getCurrent(), page.getSize(), page.getTotal());
        myPage.setRecords(page.getRecords());
        return myPage;
    }

    private void setMaterialInfo(List<DeliveryApplicationMaterialVO> records, List<String> queryAddition) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        Map<Integer, DeliveryApplicationVO> saleOrderEntityMap = new HashMap<>();
        if (queryAddition.contains("deliveryApplicationEntity")) {
            List<Integer> collect = records.stream().map(DeliveryApplicationMaterialVO::getDeliveryApplicationId).collect(Collectors.toList());
            List<DeliveryApplicationEntity> deliveryApplicationEntities = deliveryApplicationService.listByIds(collect);
            deliveryApplicationService.setNameForList(deliveryApplicationEntities);
            List<DeliveryApplicationVO> deliveryApplicationVOS = JacksonUtil.convertArray(deliveryApplicationEntities, DeliveryApplicationVO.class);
            saleOrderEntityMap = deliveryApplicationVOS.stream().collect(Collectors.toMap(DeliveryApplicationVO::getId, o -> o));
        }
        for (DeliveryApplicationMaterialVO record : records) {
            record.setMaterialFields(materialService.getEntityByCodeAndSkuId(record.getMaterialCode(), record.getSkuId()));
            record.setDeliveryApplicationVO(saleOrderEntityMap.get(record.getDeliveryApplicationId()));
        }
    }

    @Override
    public void upsert(List<DeliveryApplicationAddDTO> orderAdds) {
        List<String> saleOrderNumberList = orderAdds.stream().map(DeliveryApplicationAddDTO::getApplicationNum).distinct().collect(Collectors.toList());
        //校验是否存在相同单据编号
        if (saleOrderNumberList.size() != orderAdds.size()) {
            throw new ResponseException(RespCodeEnum.DFS_0015);
        }
        List<DeliveryApplicationEntity> deliveryApplicationEntityList = JacksonUtil.convertArray(orderAdds, DeliveryApplicationEntity.class);
        //校验是否存在系统中
        List<DeliveryApplicationEntity> deliveryApplicationEntities = deliveryApplicationService.getListByCodes(saleOrderNumberList);
        Map<String, DeliveryApplicationEntity> deliveryApplicationEntityMap = deliveryApplicationEntities.stream().collect(Collectors.toMap(DeliveryApplicationEntity::getApplicationNum, o -> o));
        deliveryApplicationEntityList.forEach(deliveryApplicationEntity -> {
            DeliveryApplicationEntity deliveryApplication = deliveryApplicationEntityMap.get(deliveryApplicationEntity.getApplicationNum());
            if (Objects.isNull(deliveryApplication)) {
                //新增
                deliveryApplicationEntity.setCreateTime(Objects.nonNull(deliveryApplicationEntity.getCreateTime()) ? deliveryApplicationEntity.getCreateTime() : new Date());
                deliveryApplicationEntity.setState(Objects.isNull(DeliveryApplicationStateEnum.getNameByCode(deliveryApplicationEntity.getState())) ? DeliveryApplicationStateEnum.CREATED.getCode() : deliveryApplicationEntity.getState());
                checkMaterial(deliveryApplicationEntity);
                if (OrderStateEnum.CREATED.getCode() == deliveryApplicationEntity.getState()) {
                    deliveryApplicationService.createDeliveryApplication(deliveryApplicationEntity);
                } else {
                    deliveryApplicationService.createReleasedDeliveryApplication(deliveryApplicationEntity);
                }
            }else {
                deliveryApplicationEntity.setUpdateTime(new Date());
                deliveryApplicationEntity.setId(deliveryApplication.getId());
                deliveryApplicationEntity.setState(Objects.isNull(DeliveryApplicationStateEnum.getNameByCode(deliveryApplicationEntity.getState())) ? deliveryApplication.getState() : deliveryApplicationEntity.getState());
                deliveryApplicationService.checkStateBeforeUpdate(deliveryApplicationEntity);
            }
        });
    }

    @Override
    public List<DeliveryApplicationAddReturnVO> getAddInfo(List<String> strings) {
        List<DeliveryApplicationMaterialEntity> deliveryApplicationMaterialEntities = deliveryApplicationMaterialService.lambdaQuery()
                .in(DeliveryApplicationMaterialEntity::getDeliveryApplicationNum, strings)
                .list();
        Map<String, List<DeliveryApplicationMaterialEntity>> collect = deliveryApplicationMaterialEntities.stream().collect(Collectors.groupingBy(DeliveryApplicationMaterialEntity::getDeliveryApplicationNum));
        List<DeliveryApplicationAddReturnVO> deliveryApplicationAddReturnVOS = new ArrayList<>();
        strings.forEach(s -> {
            List<DeliveryApplicationMaterialEntity> saleReturnMaterialEntityList = collect.get(s);
            List<Integer> collect1 = saleReturnMaterialEntityList.stream().map(DeliveryApplicationMaterialEntity::getId).collect(Collectors.toList());
            deliveryApplicationAddReturnVOS.add(DeliveryApplicationAddReturnVO.builder()
                    .applicationNum(s)
                    .deliveryApplicationMaterialIds(collect1)
                    .build());
        });
        return deliveryApplicationAddReturnVOS;
    }

    private void sendKafkaMessage(List<String> collect, List<DeliveryApplicationEntity> deliveryApplicationEntities) {
        List<DeliveryApplicationMaterialEntity> deliveryApplicationMaterialEntities = deliveryApplicationMaterialService.getMaterialsByCodes(collect);
        Map<String, List<DeliveryApplicationMaterialEntity>> saleMaterialMap = deliveryApplicationMaterialEntities.stream().collect(Collectors.groupingBy(DeliveryApplicationMaterialEntity::getDeliveryApplicationNum));
        Map<String, DeliveryApplicationEntity> saleMap = deliveryApplicationEntities.stream().collect(Collectors.toMap(DeliveryApplicationEntity::getApplicationNum, e -> e));
        for (String integer : collect) {
            DeliveryApplicationEntity purchaseRequestEntity = saleMap.get(integer);
            purchaseRequestEntity.setMaterialEntities(saleMaterialMap.get(integer));
            messagePushToKafkaService.pushNewMessage(purchaseRequestEntity, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.DELIVERY_APPLICATION_UPDATE_MESSAGE);
            //注册任务中心
            deliveryApplicationService.pushToTask(true, purchaseRequestEntity);
        }
    }


}
