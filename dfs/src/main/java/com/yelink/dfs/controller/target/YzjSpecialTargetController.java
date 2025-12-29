package com.yelink.dfs.controller.target;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.model.ModelIdEnum;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.record.YzjSpecialTargetReferenceEntity;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.record.RecordYzjSpecialTargetService;
import com.yelink.dfs.service.target.record.YzjSpecialTargetReferenceService;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author huangxiaocheng
 * @description: 扬子江特殊指标接口
 * @time 2021/6/22 20:05
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/specialTarget")
public class YzjSpecialTargetController extends BaseController {
    private YzjSpecialTargetReferenceService yzjSpecialTargetReferenceService;
    private RecordYzjSpecialTargetService recordYzjSpecialTargetService;
    private ProductionLineService productionLineService;
    private WorkOrderService workOrderService;
    private ModelService modelService;

    /**
     * 修改指标参考配置
     *
     * @param yzjSpecialTargetReferenceEntity
     * @return
     */
    @PutMapping("/reference/edit")
    public ResponseData editReference(@RequestBody YzjSpecialTargetReferenceEntity yzjSpecialTargetReferenceEntity) {
        String userName = getUsername();
        yzjSpecialTargetReferenceEntity.setUpdateBy(userName);
        yzjSpecialTargetReferenceEntity.setUpdateTime(new Date());
        return ResponseData.success(yzjSpecialTargetReferenceService.updateById(yzjSpecialTargetReferenceEntity));
    }


    /**
     * 获取批次列表
     *
     * @return
     */
    @RequestMapping("/batch/list")
    public ResponseData getBatchList() {
        //找到所有状态不为"创建"的工单
        LambdaQueryWrapper<WorkOrderEntity> wrapper = new LambdaQueryWrapper<>();
        List<WorkOrderEntity> workOrderEntities = workOrderService.list(wrapper);
        //筛除状态为"创建"的工单
        workOrderEntities.stream().filter(u -> u.getState() != WorkOrderStateEnum.CREATED.getCode());
        return success(workOrderEntities);
    }

    /**
     * 获取灯检页面的批次列表
     *
     * @return
     */
    @RequestMapping("/batch/lamp/list")
    public ResponseData getBatchLampList() {
        //拿到灯检的modelId
        List<WorkOrderEntity> resultList = getWorkOrderListByModel(ModelIdEnum.AFTER_LINE_LAMPEXAM);
        return success(resultList);
    }

    /**
     * 获取所有状态的批次列表
     *
     * @param
     * @return
     */
    @GetMapping("/batch/sterilization/list")
    public ResponseData getBatchSterilizationList() {
        List<WorkOrderEntity> resultList = getWorkOrderListByModel(ModelIdEnum.FRONT_LINE);
        return success(resultList);
    }

    private List<WorkOrderEntity> getWorkOrderListByModel(ModelIdEnum sterilizationLine) {
        //拿到灯检的modelId
        LambdaQueryWrapper<ModelEntity> modelWrapper = new LambdaQueryWrapper<>();
        modelWrapper.eq(ModelEntity::getCode, sterilizationLine.getCode());
        ModelEntity modelEntity = modelService.getOne(modelWrapper);
        //找到属于灯检的产线
        LambdaQueryWrapper<ProductionLineEntity> lineLambdaQueryWrapper = new LambdaQueryWrapper<>();
        lineLambdaQueryWrapper.eq(ProductionLineEntity::getModelId, modelEntity.getId());
        List<ProductionLineEntity> lineList = productionLineService.list(lineLambdaQueryWrapper);
        if (CollectionUtils.isEmpty(lineList)) {
            return null;
        }
        List<WorkOrderEntity> resultList = new ArrayList<>();
        for (int i = 0; i < lineList.size(); i++) {
            LambdaQueryWrapper<WorkOrderEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(WorkOrderEntity::getLineId, lineList.get(i).getProductionLineId());
            List<WorkOrderEntity> workOrderEntities = workOrderService.list(wrapper);
            //筛除状态为"创建"的工单
            List<WorkOrderEntity> collect = workOrderEntities.stream().filter(u -> u.getState() != WorkOrderStateEnum.CREATED.getCode()).collect(Collectors.toList());
            resultList.addAll(collect);
        }
        return resultList;
    }
}
