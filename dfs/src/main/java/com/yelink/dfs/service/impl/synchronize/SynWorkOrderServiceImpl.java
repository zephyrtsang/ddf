package com.yelink.dfs.service.impl.synchronize;

import com.alibaba.fastjson.JSONArray;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.open.v1.aksk.ams.ExtSaleOrderInterface;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.impl.synchronize.common.TableSynService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.SynTableConstant;
import com.yelink.dfscommon.dto.ams.open.order.SaleOrderDetailDTO;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Huangxiaochneg
 * @description: 工单同步逻辑
 * @time 2021/8/26 11:23
 */
@Slf4j
@AllArgsConstructor
@Service(SynTableConstant.WORK_ORDER)
public class SynWorkOrderServiceImpl implements TableSynService {
    private WorkOrderService workOrderService;
    private ProductionLineService productionLineService;
    private CraftService craftService;
    private CraftProcedureService craftProcedureService;
    private MaterialService materialService;
    private WorkPropertise workPropertise;
    private WorkCenterService workCenterService;
    private ExtSaleOrderInterface extSaleOrderInterface;

    @Override
    public void deal(String data) {
        JSONArray jsonArray = JSONArray.parseArray(data);
        if (jsonArray == null) {
            return;
        }
        List<WorkOrderEntity> list = jsonArray.toJavaList(WorkOrderEntity.class);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }

        for (WorkOrderEntity workOrderEntity : list) {
            //制造单元信息
            if (workOrderEntity.getLineId() == null && StringUtils.isNotBlank(workOrderEntity.getLineCode())) {
                ProductionLineEntity productionLineEntity = productionLineService.getEntityByLineCode(workOrderEntity.getLineCode());
                if (productionLineEntity == null) {
                    throw new ResponseException("找不到对应code为" + workOrderEntity.getLineCode() + "的制造单元信息");
                }
                workOrderEntity.setLineId(productionLineEntity.getProductionLineId());
                workOrderEntity.setLineName(productionLineEntity.getName());
            } else if (workOrderEntity.getLineId() == null && workOrderEntity.getLineName() != null) {
                ProductionLineEntity productionLineEntity = productionLineService.getEntityByLineName(workOrderEntity.getLineName());
                if (productionLineEntity == null) {
                    throw new ResponseException("找不到对应name为" + workOrderEntity.getLineName() + "的制造单元信息");
                }
                workOrderEntity.setLineId(productionLineEntity.getProductionLineId());
                workOrderEntity.setLineCode(productionLineEntity.getProductionLineCode());
            }
            //物料名称
            if (StringUtils.isNotBlank(workOrderEntity.getMaterialCode())) {
                MaterialEntity materialEntity = materialService.getSimpleMaterialByCode(workOrderEntity.getMaterialCode());
                if (materialEntity == null) {
                    throw new ResponseException("无" + workOrderEntity.getMaterialCode() + "物料信息");
                }
            }
            //制造单元模型
            if (workOrderEntity.getWorkCenterId() == null && StringUtils.isNotBlank(workOrderEntity.getWorkCenterName())) {
                WorkCenterEntity workCenterEntity = workCenterService.getCenterByName(workOrderEntity.getWorkCenterName());
                if (workCenterEntity == null) {
                    throw new ResponseException("找不到对应name为" + workOrderEntity.getWorkCenterName() + "的工作中心信息");
                }
                workOrderEntity.setWorkCenterId(workCenterEntity.getId());
            }
            //关联销售订单
            if (StringUtils.isNotBlank(workOrderEntity.getSaleOrderNumber())) {
                String[] saleOrders = workOrderEntity.getSaleOrderNumber().split(Constant.SEP);
                List<SaleOrderEntity> orderEntityList = new ArrayList<>();
                for (String saleOrder : saleOrders) {
                    SaleOrderEntity orderEntity = extSaleOrderInterface.selectSaleOrderByNumber(SaleOrderDetailDTO.builder().saleOrderNumber(saleOrder).build());
                    if (orderEntity == null) {
                        throw new ResponseException("找不到" + saleOrder + "对应销售订单");
                    }
                    orderEntityList.add(orderEntity);
                }
                workOrderEntity.setSaleOrderList(orderEntityList);
            }
            //关联工序
            List<CraftProcedureEntity> craftProcedureEntityList = new ArrayList<>();
            if (!StringUtils.isEmpty(workOrderEntity.getProcedureName())) {
                String[] procedures = workOrderEntity.getProcedureName().split(Constant.SEP);
                for (String procedure : procedures) {
                    CraftEntity craftEntity = craftService.getCraftByMaterialCode(workOrderEntity.getMaterialCode());
                    if (craftEntity == null) {
                        throw new ResponseException("无" + workOrderEntity.getMaterialCode() + ":" + workOrderEntity.getProcedureName() + "对应工艺工序");
                    }
                    CraftProcedureEntity craftProcedureEntity = craftProcedureService.getEntityByCraftIdAndProcedureName(craftEntity.getCraftId(), procedure);
                    if (craftProcedureEntity == null) {
                        throw new ResponseException("无" + workOrderEntity.getMaterialCode() + ":" + workOrderEntity.getProcedureName() + "对应工艺工序");
                    }
                    craftProcedureEntityList.add(craftProcedureEntity);
                }
            }
            workOrderEntity.setCraftProcedureEntities(craftProcedureEntityList);
            WorkOrderEntity workOrderEntityTemp = workOrderService.getWorkOrderByNumber(workOrderEntity.getWorkOrderNumber());
            if (workOrderEntityTemp != null) {
                Integer state=workOrderEntityTemp.getState();
                workOrderEntityTemp.setState(workOrderEntity.getState());
                //至美不允许更改状态
                if(Constant.ZHIMEI.equals(workPropertise.getFactory())&&WorkOrderStateEnum.CANCELED.getCode()!=state){
                    workOrderEntityTemp.setState(state);
                    log.info("至美工单{}状态修改为{}",workOrderEntityTemp.getWorkOrderNumber(),workOrderEntityTemp.getState());
                }
                workOrderEntityTemp.setStartDate(workOrderEntity.getStartDate());
                workOrderEntityTemp.setEndDate(workOrderEntity.getEndDate());
                workOrderEntityTemp.setPlanQuantity(workOrderEntity.getPlanQuantity());
                workOrderEntityTemp.setSaleOrderList(workOrderEntity.getSaleOrderList());
                workOrderEntityTemp.setCraftProcedureEntities(workOrderEntity.getCraftProcedureEntities());
                if(workOrderEntity.getActualStartDate()!=null){
                    workOrderEntityTemp.setActualStartDate(workOrderEntity.getActualStartDate());
                }
                if(workOrderEntity.getActualEndDate()!=null){
                    workOrderEntityTemp.setActualEndDate(workOrderEntity.getActualEndDate());
                }
                //只能修改固定信息
                workOrderService.updateByWorkId(workOrderEntityTemp, workOrderEntity.getUpdateBy());
            } else {
                Integer state = workOrderEntity.getState();
                //新增工单
                workOrderService.add(workOrderEntity);
                //工单附件保存
                if (!WorkOrderStateEnum.CREATED.getCode().equals(state) && state != null) {
                    workOrderEntity.setState(state);
                    workOrderService.updateByWorkId(workOrderEntity, workOrderEntity.getUpdateBy());
                }
            }
        }
    }
}
