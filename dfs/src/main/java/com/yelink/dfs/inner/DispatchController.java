package com.yelink.dfs.inner;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yelink.dfs.constant.alarm.AlarmTypesEnum;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfscommon.api.dfs.DispatchInterface;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author huangxiaocheng
 * @description 调度模块调用统一接口
 * @Date 2021/7/22
 */
@Slf4j
@AllArgsConstructor
@RestController
public class DispatchController implements DispatchInterface {

    private GridService gridService;
    private ProductionLineService productionLineService;
    private FacilitiesService facilitiesService;
    private AlarmService alarmService;
    private ReportLineService reportLineService;

    /**
     * 获取工位的树状结构列表
     */
    @Override
    public ResponseData facTreeList() {
        //获取车间列表,带产线以及工位信息，树状结构
        List<GridEntity> gridList = gridService.list();
        for (GridEntity gridEntity : gridList) {
            QueryWrapper<ProductionLineEntity> queryWrapper = new QueryWrapper<>();
            LambdaQueryWrapper<ProductionLineEntity> lambda = queryWrapper.lambda();
            lambda.eq(ProductionLineEntity::getGid, gridEntity.getGid());
            List<ProductionLineEntity> productionLineList = productionLineService.list(lambda);
            for (ProductionLineEntity productionLineEntity : productionLineList) {
                productionLineEntity.setFacilities(facilitiesService.getByLineId(productionLineEntity.getProductionLineId()));
            }
            gridEntity.setProductionLines(productionLineList);
        }
        return ResponseData.success(gridList);
    }

    /**
     * 判断是否有库存,是否可以入库
     *
     * @return
     */
    @Override
    public ResponseData isInput() {
        LambdaQueryWrapper<AlarmEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(AlarmEntity::getAlarmDefinitionCode, "available_loc")
                .eq(AlarmEntity::getAlarmType, AlarmTypesEnum.FAULT_ALARM.getCode());
        List<AlarmEntity> list = alarmService.list(lambdaQueryWrapper);
        if (!CollectionUtils.isEmpty(list)) {
            throw new ResponseException(RespCodeEnum.AVAILABLE_LOC_ALARM);
        }
        return ResponseData.success();
    }


    /**
     * 修改报工记录的任务状态
     *
     * @param reportLineId
     * @param state
     * @return
     */
    @Override
    public ResponseData updateLineSate(Integer reportLineId, Integer state) {
        //修改产线报工的入库状态
        ReportLineEntity reportLineEntity = reportLineService.getById(reportLineId);
        reportLineEntity.setStoreState(state);
        reportLineService.updateById(reportLineEntity);
        return ResponseData.success();
    }
}
