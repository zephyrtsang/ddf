package com.yelink.dfs.service.impl.target.record;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.ReportType;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.record.ReportDayCountEntity;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.mapper.target.record.ReportDayCountMapper;
import com.yelink.dfs.mapper.target.record.ReportLineMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.target.record.ReportDayCountService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-26 18:33
 */
@Slf4j
@Service
@AllArgsConstructor
public class ReportDayCountServiceImpl extends ServiceImpl<ReportDayCountMapper, ReportDayCountEntity> implements ReportDayCountService {

    private DictService dictService;
    private ReportLineMapper reportLineMapper;

    @Override
    public void addCount(WorkOrderEntity workOrder, double count, Date recordDate) {
        Date now = new Date();
        //查询该工单今日的未归属的自动报工记录
        LambdaUpdateWrapper<ReportDayCountEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ReportDayCountEntity::getWorkOrder, workOrder.getWorkOrderNumber())
                .eq(ReportDayCountEntity::getReportLineId, -1)
                .eq(ReportDayCountEntity::getReportDate, recordDate);
        ReportDayCountEntity one = getOne(wrapper);
        if (one == null) {
            save(
                    ReportDayCountEntity.builder()
                            .lineId(workOrder.getLineId())
                            .lineName(workOrder.getLineName())
                            .workOrder(workOrder.getWorkOrderNumber())
                            .autoCount(count)
                            .finishCount(count)
                            .reportDate(recordDate)
                            .reportLineId(-1)
                            .createTime(now)
                            .updateTime(now)
                            .build()
            );
            return;
        }
        //条件改成id,避免死锁
        this.lambdaUpdate()
                .eq(ReportDayCountEntity::getId, one.getId())
                .set(ReportDayCountEntity::getAutoCount, one.getAutoCount() + count)
                .set(ReportDayCountEntity::getFinishCount, one.getAutoCount() + count)
                .set(ReportDayCountEntity::getUpdateTime, now)
                .update();
    }


    @Override
    public List<ReportDayCountEntity> getReportDayCountEntities(WorkOrderEntity workOrder, Integer reportLineId) {

        //更新时回显
        if (reportLineId != null) {
            List<ReportDayCountEntity> list = this.lambdaQuery().eq(ReportDayCountEntity::getReportLineId, reportLineId).list();
            list.sort(Comparator.comparing(ReportDayCountEntity::getReportDate));
            return list;
        }

        Date now = new Date();
        List<ReportDayCountEntity> list = this.lambdaQuery().eq(ReportDayCountEntity::getWorkOrder, workOrder.getWorkOrderNumber())
                .eq(ReportDayCountEntity::getReportLineId, -1).list();

        //补全日期
        LambdaQueryWrapper<ReportLineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReportLineEntity::getWorkOrder, workOrder.getWorkOrderNumber()).eq(ReportLineEntity::getType, ReportType.REPORT.getType())
                .orderByDesc(ReportLineEntity::getReportDate).orderByDesc(ReportLineEntity::getId).last("limit 1");
        ReportLineEntity reportLineEntity = reportLineMapper.selectOne(wrapper);
        Date start;
        if (reportLineEntity != null) {
            start = reportLineEntity.getReportDate();
        } else {
            start = dictService.getRecordDate(workOrder.getActualStartDate());
        }
        Date recordDate = dictService.getRecordDate(now);
        Date dateToAdd = start;
        List<Long> dates = new ArrayList<>();
        while (!dateToAdd.after(recordDate)) {
            dates.add(dateToAdd.getTime());
            dateToAdd = DateUtil.addDate(dateToAdd, 1);
        }

        List<Long> collect = list.stream().map(o -> o.getReportDate().getTime()).collect(Collectors.toList());

        for (Long date : dates) {
            if (!collect.contains(date)) {
                ReportDayCountEntity build = ReportDayCountEntity.builder()
                        .lineId(workOrder.getLineId())
                        .lineName(workOrder.getLineName())
                        .workOrder(workOrder.getWorkOrderNumber())
                        .finishCount(0.0)
                        .autoCount(0.0)
                        .reportDate(new Date(date))
                        .reportLineId(-1)
                        .createTime(now)
                        .updateTime(now)
                        .build();
                list.add(build);


            }
        }
        //按日期排序
        list.sort(Comparator.comparing(ReportDayCountEntity::getReportDate));
        return list;
    }

    /**
     * 根据总数计算每日完成数
     *
     * @param entities
     * @param total
     * @return
     */
    @Override
    public List<ReportDayCountEntity> calReportDayCount(List<ReportDayCountEntity> entities, Double total) {
        //历史数据避免报错
        if (CollectionUtils.isEmpty(entities)) {
            return new ArrayList<>();
        }

        entities.sort(Comparator.comparing(ReportDayCountEntity::getReportDate));

        Double sum = entities.stream().mapToDouble(ReportDayCountEntity::getFinishCount).sum();
        if (sum.equals(total)) {
            return entities;
        }
        //总数大于每日数量，则在最后一天加上超出部分
        if (total > sum) {
            Double finishCount = entities.get(entities.size() - 1).getFinishCount();
            entities.get(entities.size() - 1).setFinishCount(finishCount + total - sum);
            return entities;
        }
        //总数调小则需要遍历每日完成数从最新的日期往后减
        Double minus = sum - total;
        for (int i = entities.size() - 1; i >= 0; i--) {
            Double finishCount = entities.get(i).getFinishCount();
            if (finishCount < minus) {
                entities.get(i).setFinishCount(0.0);
                minus -= finishCount;
            } else {
                entities.get(i).setFinishCount(finishCount - minus);
                break;
            }
        }
        return entities;
    }

    @Override
    public void saveOrUpdateReportDayCount(List<ReportDayCountEntity> reportDayCountList, Date now, Integer reportLineId, Double finishCount) {
        //计算每日工单数
        reportDayCountList = calReportDayCount(reportDayCountList, finishCount);

        for (ReportDayCountEntity dayCountEntity : reportDayCountList) {
            //设置报工id
            dayCountEntity.setReportLineId(reportLineId);
            dayCountEntity.setUpdateTime(now);

            if (dayCountEntity.getId() != null) {
                this.updateById(dayCountEntity);
            } else {
                dayCountEntity.setCreateTime(now);
                this.save(dayCountEntity);
            }
        }
    }
}
