package com.yelink.dfs.inner;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.screen.vo.WorkOrderDataStatisticsVO;
import com.yelink.dfs.entity.screen.vo.WorkOrderEntityVO;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfscommon.api.dfs.GridInterface;
import com.yelink.dfscommon.dto.DeviceReqDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;


/**
 * @author xiong
 * @Date 2022/1/7 12:01
 */
@AllArgsConstructor
@RestController
public class InnerGridController implements GridInterface {
    private GridService gridService;
    private WorkOrderService workOrderService;

    /**
     * 获取车间entity
     * @param gridId
     * @return
     */
    @Override
    public ResponseData getSimpleEntity(Integer gridId) {
        GridEntity entity = gridService.getById(gridId);
        return ResponseData.success(entity);
    }

    @Override
    public ResponseData getSimpleEntityByCode(String gridCode) {
        GridEntity entity = gridService.getDetailByCode(gridCode);
        return ResponseData.success(entity);
    }

    @Override
    public ResponseData workOrderByPage(Integer gridId, Integer current, Integer size) {

        Page<WorkOrderEntityVO> page = workOrderService.workOrderByPage( current,  size,  gridId);
        return ResponseData.success(page);
    }

    @Override
    public ResponseData statusClassification(Integer gridId) {
        //* 统计设备下的生产工单数量情况：生产中、已完成、待生产
        //     * 统计条件如下：
        //     * 1. 生产工单状态为生效、投产、挂起；
        //     * 2. 生产工单状态为完成，完成时间为当天(0-24);
        int produced = workOrderService.producedTotal(gridId);
        int producing = workOrderService.producingTotal(gridId);
        int completed = workOrderService.completedTotal(gridId);

        WorkOrderDataStatisticsVO workOrderDataStatisticsVO = WorkOrderDataStatisticsVO.builder()
                .produced(produced)
                .producing(producing)
                .completed(completed)
                .build();
        return ResponseData.success(workOrderDataStatisticsVO);

    }

    @Override
    public ResponseData gridByAid(DeviceReqDTO dto) {
        return ResponseData.success(gridService.gridByAid(dto.getAid(), dto.getCurrent(), dto.getSize()));
    }

    @Override
    public ResponseData listGridByCodes(List<String> gridCodes) {
        List<GridEntity> grids = new ArrayList<>();
        if (!CollectionUtils.isEmpty(gridCodes)) {
            grids = gridService.lambdaQuery()
                    .in(GridEntity::getGcode, gridCodes)
                    .list();
        }
        return ResponseData.success(grids);
    }

    @Override
    public ResponseData getAllGridList() {
        return ResponseData.success(gridService.list());
    }

    @Override
    public ResponseData getGridByName(String gridName) {
        GridEntity gird = gridService.lambdaQuery()
                .eq(GridEntity::getGname, gridName)
                .one();
        return ResponseData.success(gird);
    }

    @Override
    public ResponseData listGridByNames(List<String> gridNames) {
        List<GridEntity> grids = new ArrayList<>();
        if (!CollectionUtils.isEmpty(gridNames)) {
            grids = gridService.lambdaQuery()
                    .in(GridEntity::getGname, gridNames)
                    .list();
        }
        return ResponseData.success(grids);
    }

}
