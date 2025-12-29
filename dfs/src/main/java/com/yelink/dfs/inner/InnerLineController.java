package com.yelink.dfs.inner;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.constant.ReportType;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.target.record.RecordLineBeatService;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfscommon.api.dfs.LineInterface;
import com.yelink.dfscommon.dto.WorkOrderReqDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author xiong
 * @Date 2022/1/7 12:01
 */
@AllArgsConstructor
@RestController
public class InnerLineController implements LineInterface {
    private ProductionLineService lineService;
    private ReportLineService reportLineService;
    private RecordLineBeatService recordLineBeatService;

    @Override
    public ResponseData getLineDetail(Integer id) {
        ProductionLineEntity entity = lineService.detail(id);
        return ResponseData.success(entity);

    }

    @Override
    public ResponseData getLineList() {
        LambdaQueryWrapper<ProductionLineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(ProductionLineEntity::getProductionLineId,
                ProductionLineEntity::getProductionLineCode,
                ProductionLineEntity::getName);
        List<ProductionLineEntity> list = lineService.list(wrapper);
        return ResponseData.success(list);
    }

    /**
     * 康居人产线大屏
     * 获取产线entity
     *
     * @param lineId
     * @return
     */
    @Override
    public ResponseData getSimpleEntity(Integer lineId) {
        ProductionLineEntity entity = lineService.getById(lineId);
        return ResponseData.success(entity);
    }

    @Override
    public ResponseData getLineEntityByFid(Integer fid) {
        return ResponseData.success(lineService.getLineEntityByFid(fid));
    }

    @Override
    public ResponseData getByLineCode(String lineCode) {
        return ResponseData.success(lineService.getEntityByLineCode(lineCode));
    }

    @Override
    public ResponseData getLastReportLine(WorkOrderReqDTO dto) {
        return ResponseData.success(reportLineService.getLastByWorkOrderAndType(dto.getWorkOrderNumber(), ReportType.REPORT.getType()));
    }

    @Override
    public ResponseData getLastLineBeat(WorkOrderReqDTO dto) {
        return ResponseData.success(recordLineBeatService.getLastByLineId(dto.getLineId()));
    }

    /**
     * 获取产线列表
     *
     * @param lineIds
     * @return
     */
    @Override
    public ResponseData listByIds(List<Integer> lineIds) {
        List<ProductionLineEntity> lineEntities = lineService.listByIds(lineIds);
        return ResponseData.success(lineEntities);
    }

    /**
     * 模糊查询产线
     *
     * @param lineName
     * @return
     */
    @Override
    public ResponseData listIdsByName(String lineName) {
        if (StringUtils.isBlank(lineName)){
            return ResponseData.success(new ArrayList<>());
        }
        List<ProductionLineEntity> list = lineService.lambdaQuery()
                .select(ProductionLineEntity::getProductionLineId)
                .like(ProductionLineEntity::getName, lineName)
                .list();
        List<Integer> ids = list.stream().map(ProductionLineEntity::getProductionLineId).collect(Collectors.toList());
        return ResponseData.success(ids);
    }

    /**
     * 获取产线列表
     *
     * @param lineCodes
     */
    @Override
    public ResponseData listByCodes(List<String> lineCodes) {
        if (CollectionUtils.isEmpty(lineCodes)) {
            return ResponseData.success();
        }
        List<ProductionLineEntity> lineEntities = lineService.lambdaQuery()
                .in(ProductionLineEntity::getProductionLineCode, lineCodes)
                .list();
        return ResponseData.success(lineEntities);
    }

    @Override
    public ResponseData listByWorkCenterId(Integer workCenterId) {
        List<ProductionLineEntity> lines = lineService.getByWorkCenter(workCenterId);
        return ResponseData.success(lines);
    }
}
