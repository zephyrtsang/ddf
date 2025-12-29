package com.yelink.dfs.inner;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.screen.ProductionService;
import com.yelink.dfscommon.api.dfs.RecordWorkOrderUnqualifiedInterface;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.dto.WorkOrderReqDTO;
import com.yelink.dfscommon.dto.dfs.DefectRecordDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author xiong
 * @Date 2022/1/7 12:01
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerWorkOrderUnqualifiedController implements RecordWorkOrderUnqualifiedInterface {

    private final RecordWorkOrderUnqualifiedService workOrderUnqualifiedService;
    private final FacilitiesService facilitiesService;
    private final DictService dictService;
    private final ProductionService productionService;
    private final WorkOrderService workOrderService;


    /**
     * 获取本月车间不良类型数据
     *
     * @param gridId
     * @param dateAfter
     * @return
     */
    @Override
    public ResponseData getUnqualifiedAfterDate(Integer gridId, Long dateAfter) {
        if (dateAfter == null) {
            return ResponseData.success(new ArrayList<>());
        }
        List<Integer> fids = new ArrayList<>();
        if (gridId != null) {
            List<FacilitiesEntity> facilities = facilitiesService.lambdaQuery().eq(FacilitiesEntity::getGid, gridId).list();
            if (CollectionUtils.isEmpty(facilities)) {
                return ResponseData.success(new ArrayList<>());
            }
            fids = facilities.stream().map(FacilitiesEntity::getFid).collect(Collectors.toList());
        }
        //获取指定日期的记录时间
        Date date = dictService.getRecordDate(new Date(dateAfter));
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        String dateStr = format.format(date);
        LambdaQueryWrapper<RecordWorkOrderUnqualifiedEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(RecordWorkOrderUnqualifiedEntity::getRecordDate, dateStr);
        wrapper.in(!CollectionUtils.isEmpty(fids), RecordWorkOrderUnqualifiedEntity::getFid, fids);
        List<RecordWorkOrderUnqualifiedEntity> list = workOrderUnqualifiedService.list(wrapper);
        return ResponseData.success(list);

    }

    @Override
    public ResponseData getUnqualifiedByFidAndWorkOrders(WorkOrderReqDTO dto) {
        Integer fid = dto.getFid();
        List<String> workOrderNumbers = dto.getWorkOrderNumbers();
        FacilitiesEntity entity = facilitiesService.lambdaQuery().eq(FacilitiesEntity::getFid, fid).one();
        //该工位不作为不合格检测设备
        if (entity == null || !entity.getIsDefective()) {
            throw new ResponseException("该工位不作为不合格检测设备");
        }
        if (CollectionUtils.isEmpty(workOrderNumbers)) {
            workOrderNumbers = new ArrayList<>();
            Integer lineId = entity.getProductionLineId();
            //查询当前工单
            WorkOrderEntity currentWorkOrder = productionService.getWorkOrderOneInWork(lineId);
            if (currentWorkOrder != null && currentWorkOrder.getWorkOrderNumber() != null) {
                workOrderNumbers.add(currentWorkOrder.getWorkOrderNumber());
            }
            //当前产线最近已完成的6个工单
            List<String> collect = workOrderService.lambdaQuery()
                    .select(WorkOrderEntity::getWorkOrderNumber)
                    .eq(WorkOrderEntity::getLineId, lineId)
                    .eq(WorkOrderEntity::getState, WorkOrderStateEnum.FINISHED.getCode())
                    .orderByDesc(WorkOrderEntity::getActualEndDate)
                    .orderByDesc(WorkOrderEntity::getWorkOrderId).last("limit 6")
                    .list()
                    .stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
            workOrderNumbers.addAll(collect);
        }
        List<RecordWorkOrderUnqualifiedEntity> list = workOrderUnqualifiedService.getUnqualifiedByFidAndWorkOrders(workOrderNumbers, fid);
        return ResponseData.success(list);
    }

    @Override
    public ResponseData saveRecord(DefectRecordDTO dto, String username) {
        workOrderUnqualifiedService.saveRecord(dto, username);
        return ResponseData.success();
    }
}
