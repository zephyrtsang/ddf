package com.yelink.dfs.inner;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.product.MaterialStateEnum;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.api.dfs.WorkOrderRecordInterface;
import com.yelink.dfscommon.dto.ReporterRecordDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 通过作业工单查询条件dto找到生产工单列表
 *
 * @author liangyurong
 * @date 2022-08-30 10:33
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerWorkOrderRecordController implements WorkOrderRecordInterface {

    private MaterialService materialService;

    private WorkOrderService workOrderService;

    private WorkOrderProcedureRelationService workOrderProcedureRelationService;


    @Override
    public ResponseData getMaterialListByDto(ReporterRecordDTO dto) {
        // 物料表 - 模糊查询物料名称
        List<MaterialEntity> materialList = getMaterialList(dto);
        // 为空直接返回
        if (CollectionUtils.isEmpty(materialList)) {
            return ResponseData.success(new ArrayList<>());
        } else {
            return ResponseData.success(materialList);
        }
    }

    @Override
    public ResponseData getWorkOrderListByDto(ReporterRecordDTO dto) {
        // 物料表
//        List<MaterialEntity> materialList = getMaterialList(dto);
//        if (CollectionUtils.isEmpty(materialList)) {
//            return ResponseData.success(new ArrayList<>());
//        }
//        Map<String, MaterialEntity> materialMap = materialList.stream().collect(Collectors.toMap(MaterialEntity::getCode, o -> o));
        // 工单表
        LambdaQueryWrapper<WorkOrderEntity> woeWrapper = new LambdaQueryWrapper<>();
        woeWrapper.orderByDesc(WorkOrderEntity::getCreateDate)
                .orderByDesc(WorkOrderEntity::getWorkOrderId);
        WrapperUtil.like(woeWrapper, WorkOrderEntity::getWorkOrderNumber, dto.getWorkOrderNumber());
        if (!StringUtils.isEmpty(dto.getState())) {
            List<String> states = Arrays.asList(dto.getState().split(Constant.SEP));
            woeWrapper.in(WorkOrderEntity::getState, states);
        }
        woeWrapper.eq(!StringUtils.isEmpty(dto.getFullOrderNumber()), WorkOrderEntity::getProductOrderNumber, dto.getFullOrderNumber());
        WrapperUtil.like(woeWrapper, WorkOrderEntity::getMaterialCode, dto.getMaterialCode());
//        WrapperUtil.like(woeWrapper, WorkOrderEntity::getCraftName, dto.getCraftName());
//        WrapperUtil.like(woeWrapper, WorkOrderEntity::getLineModelName, dto.getLineModelName());
//        WrapperUtil.like(woeWrapper, WorkOrderEntity::getLineName, dto.getLineName());
        WrapperUtil.like(woeWrapper, WorkOrderEntity::getProductOrderNumber, dto.getOrderNumber());
        WrapperUtil.like(woeWrapper, WorkOrderEntity::getSaleOrderNumber, dto.getSaleOrderNumber());
//        WrapperUtil.between(woeWrapper,WorkOrderEntity::getStartDate, dto.getStartDateStart(), dto.getStartDateEnd());
//        WrapperUtil.between(woeWrapper,WorkOrderEntity::getActualStartDate, dto.getActualStartDateStart(), dto.getActualStartDateEnd());
//        WrapperUtil.between(woeWrapper,WorkOrderEntity::getActualEndDate, dto.getActualEndDateStart(), dto.getActualEndDateEnd());
        // 根据物料表去筛选
//        woeWrapper.in(WorkOrderEntity::getMaterialCode, materialMap.keySet());
        if (!StringUtils.isEmpty(dto.getMaterialName())) {
            //  物料名称模糊搜索优化
            LambdaQueryWrapper<MaterialEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.like(MaterialEntity::getName, dto.getMaterialName());
            queryWrapper.eq(MaterialEntity::getState, MaterialStateEnum.RELEASE.getCode());
            List<MaterialEntity> list = materialService.list(queryWrapper);
            if (CollectionUtils.isEmpty(list)) {
                return ResponseData.success(new ArrayList<>());
            }
            List<String> materialCodes = list.stream().map(MaterialEntity::getCode).collect(Collectors.toList());
            woeWrapper.in(WorkOrderEntity::getMaterialCode, materialCodes);
        }
        List<WorkOrderEntity> orderEntityList = workOrderService.list(woeWrapper);
        // 如果查询为空，则直接返回
        if (CollectionUtils.isEmpty(orderEntityList)) {
            return ResponseData.success(new ArrayList<>());
        }
        return ResponseData.success(orderEntityList);
    }

    /**
     * 模糊查询物料名称
     *
     * @param dto
     * @return
     */
    private List<MaterialEntity> getMaterialList(ReporterRecordDTO dto) {
        LambdaQueryWrapper<MaterialEntity> mWrapper = new LambdaQueryWrapper<>();
        if (dto == null) {
            return materialService.list();
        } else {
            WrapperUtil.like(mWrapper, MaterialEntity::getName, dto.getMaterialName());
            return materialService.list(mWrapper);
        }
    }

    @Override
    public ResponseData getRelationEntities(List<Integer> wordIds) {
        List<WorkOrderProcedureRelationEntity> relationEntities = workOrderProcedureRelationService.lambdaQuery()
                .in(WorkOrderProcedureRelationEntity::getWorkOrderId, wordIds)
                .list();
        return ResponseData.success(relationEntities);
    }

}

