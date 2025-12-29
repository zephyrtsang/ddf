package com.yelink.dfs.inner;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderLineDayCountEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.order.RecordWorkOrderDayCountService;
import com.yelink.dfs.service.order.RecordWorkOrderLineDayCountService;
import com.yelink.dfscommon.api.dfs.RecordWorkOrderDayCountInterface;
import com.yelink.dfscommon.dto.RecordWorkOrderDayCountDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.text.SimpleDateFormat;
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
public class InnerWorkOrderDayCountController implements RecordWorkOrderDayCountInterface {

    RecordWorkOrderDayCountService recordWorkOrderDayCountService;
    private final ProductionLineService lineService;
    private final DictService dictService;
    private RecordWorkOrderLineDayCountService recordWorkOrderLineDayCountService;

    @Override
    public void saveOrUpdateByTimeAndLine(RecordWorkOrderDayCountDTO build) {
        LambdaQueryWrapper<RecordWorkOrderDayCountEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordWorkOrderDayCountEntity::getTime, build.getTime())
                .eq(RecordWorkOrderDayCountEntity::getLineId, build.getLineId());
        RecordWorkOrderDayCountEntity entity = JSON.parseObject(JSON.toJSONString(build), RecordWorkOrderDayCountEntity.class);

        RecordWorkOrderDayCountEntity one = recordWorkOrderDayCountService.getOne(wrapper);
        if (one == null) {
            recordWorkOrderDayCountService.save(entity);
        } else {
            entity.setId(one.getId());
            recordWorkOrderDayCountService.updateById(entity);
        }

        // 更新工单每产线每日数量
        LambdaQueryWrapper<RecordWorkOrderLineDayCountEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(RecordWorkOrderLineDayCountEntity::getTime, build.getTime())
                .eq(RecordWorkOrderLineDayCountEntity::getLineId, build.getLineId());
        RecordWorkOrderLineDayCountEntity lineDayCountEntity = JSON.parseObject(JSON.toJSONString(build), RecordWorkOrderLineDayCountEntity.class);

        RecordWorkOrderLineDayCountEntity countServiceOne = recordWorkOrderLineDayCountService.getOne(qw);
        if (countServiceOne == null) {
            recordWorkOrderLineDayCountService.save(lineDayCountEntity);
        } else {
            lineDayCountEntity.setId(countServiceOne.getId());
            recordWorkOrderLineDayCountService.updateById(lineDayCountEntity);
        }

    }

    /**
     * 获取指定日期的记录
     *
     * @param date
     * @return
     */
    @Override
    public ResponseData getByDate(Long date) {
        if (date == null) {
            return ResponseData.success(null);
        }
        // 所有产线
        List<Integer> lineIds = lineService.lambdaQuery()
                .select(ProductionLineEntity::getProductionLineId)
                .list().stream().map(ProductionLineEntity::getProductionLineId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(lineIds)) {
            return ResponseData.success();
        }
        // 首班时间
        Date recordDate = dictService.getRecordDate(new Date(date));
        LambdaQueryWrapper<RecordWorkOrderLineDayCountEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(RecordWorkOrderLineDayCountEntity::getLineId, lineIds)
                .eq(RecordWorkOrderLineDayCountEntity::getTime, recordDate);
        List<RecordWorkOrderLineDayCountEntity> list = recordWorkOrderLineDayCountService.list(wrapper);
        return ResponseData.success(list);
    }

    /**
     * 获取指定日期之后的记录
     *
     * @param gridId
     * @param dateAfter
     * @return
     */
    @Override
    public ResponseData getByGridAndDate(Integer gridId, Long dateAfter) {
        if (dateAfter == null) {
            return ResponseData.success(null);
        }
        //首班时间
        Date recordDate = dictService.getRecordDate(new Date(dateAfter));
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATETIME_FORMAT);
        String start = format.format(recordDate);
        String end = format.format(new Date());
        List<RecordWorkOrderDayCountEntity> list = recordWorkOrderDayCountService.getDayCountByGridIdFilterParent(gridId, start, end);
        return ResponseData.success(list);
    }
}
