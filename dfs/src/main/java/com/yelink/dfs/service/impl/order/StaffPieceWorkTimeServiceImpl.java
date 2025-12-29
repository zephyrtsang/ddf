package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.StaffPieceWorkTimeEntity;
import com.yelink.dfs.entity.order.dto.StaffPieceWorkTimeDTO;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.mapper.order.StaffPieceWorkTimeMapper;
import com.yelink.dfs.service.order.StaffPieceWorkTimeService;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.PageUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author yangyang
 * @Date 2022/8/2 15:11
 */
@Service
@Slf4j
public class StaffPieceWorkTimeServiceImpl extends ServiceImpl<StaffPieceWorkTimeMapper, StaffPieceWorkTimeEntity> implements StaffPieceWorkTimeService {
    @Override
    public Page<StaffPieceWorkTimeDTO> getList(Integer size, Integer current, String startTime, String endTime, String staffName) {
        Page<StaffPieceWorkTimeDTO> staffPieceWorkTimeDTOPage;
        LambdaQueryWrapper<StaffPieceWorkTimeEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.like(wrapper, StaffPieceWorkTimeEntity::getStaffName, staffName);
        wrapper.between(StringUtils.isNotBlank(startTime) && StringUtils.isNotBlank(endTime), StaffPieceWorkTimeEntity::getProductRecord, startTime, endTime);
        //按照生产日期进行降序排列
        wrapper.orderByDesc(StaffPieceWorkTimeEntity::getProductRecord);
        List<StaffPieceWorkTimeEntity> list = this.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return current == null || size == null ? new Page<>() : new Page<>(current, size);
        }
        List<StaffPieceWorkTimeDTO> staffPieceWorkTimeDTOList = new ArrayList<>();
        //按照生产日期、员工姓名、班次、生产工单、作业工单进行分组
        List<StaffPieceWorkTimeDTO> workTimeDTOList = groupByConditions(list);
        if (CollectionUtils.isEmpty(workTimeDTOList)) {
            return current == null || size == null ? new Page<>() : new Page<>(current, size);
        }
        List<StaffPieceWorkTimeDTO> pieceWorkTimeDTOList;
        workTimeDTOList.sort((o1, o2) -> o2.getProductRecord().compareTo(o1.getProductRecord()));
        if (StringUtils.isNotBlank(staffName) || StringUtils.isNotBlank(startTime) || StringUtils.isNotBlank(endTime)) {
            //条件查询计算生产总计、工时总计
            //计算生产总计
            double productSum = workTimeDTOList.stream().filter(s -> s.getProductNum() != null).mapToDouble(StaffPieceWorkTimeDTO::getProductNum).sum();
            productSum = Double.compare(productSum,0.0) == 0 ? productSum : MathUtil.round(productSum, 2);
            //计算工时总计
            double hours = workTimeDTOList.stream().filter(s -> s.getHours() != null).mapToDouble(StaffPieceWorkTimeDTO::getHours).sum();
            hours =Double.compare(hours,0.0)== 0 ? hours : MathUtil.round(hours, 2);
            workTimeDTOList.get(0).setProductNumSum(productSum);
            workTimeDTOList.get(0).setHourSum(hours);
        }
        if (current == null || size == null) {
            staffPieceWorkTimeDTOPage = new Page<>(1, workTimeDTOList.size(), workTimeDTOList.size());
            pieceWorkTimeDTOList = workTimeDTOList;
        } else {
            staffPieceWorkTimeDTOPage = new Page<>(current, size, workTimeDTOList.size());
            pieceWorkTimeDTOList = PageUtil.startPage(workTimeDTOList, current, size);
        }
        staffPieceWorkTimeDTOPage.setRecords(pieceWorkTimeDTOList);
        return staffPieceWorkTimeDTOPage;
    }

    @Override
    public void setStaffTimingPiece(ReportLineEntity reportLineEntity, String workOrderNumber, String operationOrderNumber) {
        StaffPieceWorkTimeEntity build = StaffPieceWorkTimeEntity.builder()
                .reportId(reportLineEntity.getId())
                .staffCode(reportLineEntity.getOperator())
                .staffName(reportLineEntity.getOperatorName())
                .productRecord(reportLineEntity.getReportDate())
                .shift(reportLineEntity.getShiftType())
                .workOrderNumber(workOrderNumber)
                .assignmentNumber(operationOrderNumber)
                .productNum(reportLineEntity.getFinishCount())
                .reportTime(reportLineEntity.getReportTime())
                .hours(reportLineEntity.getEffectiveHours())
                .build();
        this.save(build);
    }

    @Override
    public Page<StaffPieceWorkTimeEntity> getDetailList(Integer size, Integer current, String startTime, String endTime, String staffName) {
        Page<StaffPieceWorkTimeEntity> staffPieceWorkTimeDTOPage = new Page<>();
        LambdaQueryWrapper<StaffPieceWorkTimeEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.like(wrapper, StaffPieceWorkTimeEntity::getStaffName, staffName);
        wrapper.between(StringUtils.isNotBlank(startTime) && StringUtils.isNotBlank(endTime), StaffPieceWorkTimeEntity::getReportTime, startTime, endTime);
        //按照上报时间降序排列
        wrapper.orderByDesc(StaffPieceWorkTimeEntity::getReportTime);
        List<StaffPieceWorkTimeEntity> list = this.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return staffPieceWorkTimeDTOPage;
        }
        list = list.stream().filter(s -> StringUtils.isNotBlank(s.getStaffName())).collect(Collectors.toList());
        List<StaffPieceWorkTimeEntity> staffPieceWorkTimeEntities;
        if (current == null || size == null) {
            staffPieceWorkTimeDTOPage = new Page<>(1, list.size(), list.size());
            staffPieceWorkTimeEntities = list;
        } else {
            staffPieceWorkTimeDTOPage = new Page<>(current, size, list.size());
            staffPieceWorkTimeEntities = PageUtil.startPage(list, current, size);
        }
        staffPieceWorkTimeDTOPage.setRecords(staffPieceWorkTimeEntities);
        return staffPieceWorkTimeDTOPage;
    }


    @Override
    public void updateStaffTimingPiece(ReportLineEntity reportLineEntity, String workOrderNum, String operationNumber) {

        LambdaUpdateWrapper<StaffPieceWorkTimeEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(StaffPieceWorkTimeEntity::getReportId, reportLineEntity.getId());
        updateWrapper.set(StaffPieceWorkTimeEntity::getStaffCode, reportLineEntity.getOperator());
        updateWrapper.set(StaffPieceWorkTimeEntity::getStaffName, reportLineEntity.getOperatorName());
        updateWrapper.set(StaffPieceWorkTimeEntity::getProductRecord, reportLineEntity.getReportDate());
        updateWrapper.set(StaffPieceWorkTimeEntity::getShift, reportLineEntity.getShiftType());
        updateWrapper.set(StaffPieceWorkTimeEntity::getWorkOrderNumber, workOrderNum);
        updateWrapper.set(StaffPieceWorkTimeEntity::getAssignmentNumber, operationNumber);
        updateWrapper.set(StaffPieceWorkTimeEntity::getProductNum, reportLineEntity.getFinishCount());
        updateWrapper.set(StaffPieceWorkTimeEntity::getReportTime, reportLineEntity.getReportTime());
        updateWrapper.set(StaffPieceWorkTimeEntity::getHours, reportLineEntity.getEffectiveHours());
        this.update(updateWrapper);
    }

    /**
     * 按照生产日期、员工姓名、班次、生产工单、作业工单进行分组
     * @param list
     */
    private List<StaffPieceWorkTimeDTO> groupByConditions(List<StaffPieceWorkTimeEntity> list) {
        List<StaffPieceWorkTimeDTO> staffPieceWorkTimeDTOLists = new ArrayList<>();
        //按照生产日期、员工姓名进行分组,员工姓名为空的不展示
        Map<String, Map<Date, List<StaffPieceWorkTimeEntity>>> staffMap = list.stream()
                .filter(s -> StringUtils.isNotBlank(s.getStaffName())).collect(
                        Collectors.groupingBy(StaffPieceWorkTimeEntity::getStaffName,
                                Collectors.groupingBy(StaffPieceWorkTimeEntity::getProductRecord)));
        //遍历员工姓名的map分组
        for (Map.Entry<String, Map<Date, List<StaffPieceWorkTimeEntity>>> entry : staffMap.entrySet()) {
            //员工姓名
            String name = entry.getKey();
            //key:员工姓名 value:按姓名分组后的列表数据
            Map<Date, List<StaffPieceWorkTimeEntity>> map1 = entry.getValue();
            //遍历生产日期的map分组
            for (Map.Entry<Date, List<StaffPieceWorkTimeEntity>> entry1 : map1.entrySet()) {
                //生产日期
                Date date = entry1.getKey();
                //key:生产日期 value:按员工姓名和生产日期分组后的列表数据
                List<StaffPieceWorkTimeEntity> staffPieceWorkTimeEntities = entry1.getValue();
                if (!CollectionUtils.isEmpty(staffPieceWorkTimeEntities)) {
                    //若按姓名和生产日期分组后的列表数据长度为1，直接保存计算
                    if (staffPieceWorkTimeEntities.size() == 1) {
                        //保存dto对象
                        saveStaffPieceWorkTimeDto(staffPieceWorkTimeDTOLists, name, date,
                                staffPieceWorkTimeEntities.get(0).getAssignmentNumber(), staffPieceWorkTimeEntities);
                    } else {
                        //按班次分组后的列表
                        List<StaffPieceWorkTimeEntity> entities = new ArrayList<>();
                        //若按姓名和生产日期分组后的列表数据长度大于1
                        //1.先按班次分组
                        //2.获取班次为空的数据
                        List<StaffPieceWorkTimeEntity> staffPieceWorkTimeEntities1 = staffPieceWorkTimeEntities.stream().filter(s -> StringUtils.isBlank(s.getShift())).collect(Collectors.toList());
                        if (CollectionUtils.isEmpty(staffPieceWorkTimeEntities1)) {
                            //3.若没有班次为空的数据,按班次进行分组
                            staffPieceWorkTimeDTOLists = groupByShift(staffPieceWorkTimeDTOLists, staffPieceWorkTimeEntities);
                        } else {
                            //获取班次不为空的数据
                            List<StaffPieceWorkTimeEntity> staffPieceWorkTimeEntities2 = staffPieceWorkTimeEntities.stream().filter(s -> StringUtils.isNotBlank(s.getShift())).collect(Collectors.toList());
                            if (!CollectionUtils.isEmpty(staffPieceWorkTimeEntities2)) {
                                //按班次进行分组
                                staffPieceWorkTimeDTOLists = groupByShift(staffPieceWorkTimeDTOLists, staffPieceWorkTimeEntities2);
                            }
                        }
                        if (!CollectionUtils.isEmpty(staffPieceWorkTimeEntities1)) {
                            //存在班次为空的数据，也要按工单分组
                            staffPieceWorkTimeDTOLists = groupByWorkOrder(staffPieceWorkTimeDTOLists, name, date, staffPieceWorkTimeEntities1);
                        }
                    }

                }
            }
        }
        return staffPieceWorkTimeDTOLists;
    }

    private List<StaffPieceWorkTimeDTO> groupByWorkOrder(List<StaffPieceWorkTimeDTO> staffPieceWorkTimeDTOLists, String name, Date date, List<StaffPieceWorkTimeEntity> entities) {
        //按照工单进行分组
        Map<String, List<StaffPieceWorkTimeEntity>> map = entities.stream()
                .collect(Collectors.groupingBy(StaffPieceWorkTimeEntity::getWorkOrderNumber));
        //遍历：key:工单 value:按工单分组后的list
        for (Map.Entry<String, List<StaffPieceWorkTimeEntity>> entry2 : map.entrySet()) {
            //工单
            String workOrderNumber = entry2.getKey();
            //按工单分组后的list
            List<StaffPieceWorkTimeEntity> staffPieceWorkTimeList1 = entry2.getValue();
            //获取作业工单为空的列表
            List<StaffPieceWorkTimeEntity> staffPieceWorkTimeEntities = staffPieceWorkTimeList1.stream().filter(s -> StringUtils.isBlank(s.getAssignmentNumber())).collect(Collectors.toList());
            //不按作业工单分组
            if (!CollectionUtils.isEmpty(staffPieceWorkTimeEntities)) {
                saveStaffPieceWorkTimeDto(staffPieceWorkTimeDTOLists, name, date, null, staffPieceWorkTimeEntities);
            }
            //按作业工单分组
            Map<String, List<StaffPieceWorkTimeEntity>> map2 = staffPieceWorkTimeList1.stream()
                    .filter(s -> StringUtils.isNotBlank(s.getAssignmentNumber()))
                    .collect(Collectors.groupingBy(StaffPieceWorkTimeEntity::getAssignmentNumber));
            //遍历：key:作业工单 value:按作业工单分组后的list
            for (Map.Entry<String, List<StaffPieceWorkTimeEntity>> entry3 : map2.entrySet()) {
                //作业工单
                String assignment = entry3.getKey();
                //按作业工单分组后的list
                List<StaffPieceWorkTimeEntity> staffPieceWorkTimeEntities2 = entry3.getValue();
                saveStaffPieceWorkTimeDto(staffPieceWorkTimeDTOLists, name, date, assignment, staffPieceWorkTimeEntities2);
            }
        }
        return staffPieceWorkTimeDTOLists;
    }

    /**
     * 保存dto对象
     *  @param staffPieceWorkTimeDTOLists
     * @param name
     * @param date
     * @param assignment
     * @param staffPieceWorkTimeEntities2
     */
    private void saveStaffPieceWorkTimeDto(List<StaffPieceWorkTimeDTO> staffPieceWorkTimeDTOLists, String name, Date date, String assignment,
                                           List<StaffPieceWorkTimeEntity> staffPieceWorkTimeEntities2) {
        //计算合并后的生产数量
        double productSum = staffPieceWorkTimeEntities2.stream().filter(s -> s.getProductNum() != null).mapToDouble(StaffPieceWorkTimeEntity::getProductNum).sum();
        productSum = productSum == 0.0 ? productSum : MathUtil.round(productSum, 2);
        //计算合并后的工时
        double hours = staffPieceWorkTimeEntities2.stream().filter(s -> s.getHours() != null).mapToDouble(StaffPieceWorkTimeEntity::getHours).sum();
        hours = hours == 0.0 ? hours : MathUtil.round(hours, 2);
        StaffPieceWorkTimeDTO staffPieceWorkTimeDTO = StaffPieceWorkTimeDTO.builder()
                .staffCode(staffPieceWorkTimeEntities2.get(0).getStaffCode())
                .staffName(name)
                .productRecord(date)
                .shift(staffPieceWorkTimeEntities2.get(0).getShift())
                .workOrderNumber(staffPieceWorkTimeEntities2.get(0).getWorkOrderNumber())
                .assignmentNumber(assignment)
                .productNum(productSum)
                .hours(hours).build();
        staffPieceWorkTimeDTOLists.add(staffPieceWorkTimeDTO);
    }

    /**
     * 通过班次进行分组
     *
     * @param staffPieceWorkTimeEntities
     */
    private List<StaffPieceWorkTimeDTO> groupByShift(List<StaffPieceWorkTimeDTO> staffPieceWorkTimeDTOLists, List<StaffPieceWorkTimeEntity> staffPieceWorkTimeEntities) {
        //按班次进行分组
        Map<String, List<StaffPieceWorkTimeEntity>> map = staffPieceWorkTimeEntities.stream()
                .collect(Collectors.groupingBy(StaffPieceWorkTimeEntity::getShift));
        //遍历，key:班次，value:按班次分组后的列表
        for (Map.Entry<String, List<StaffPieceWorkTimeEntity>> entry2 : map.entrySet()) {
            //班次
            String shift = entry2.getKey();
            //按班次分组后的列表
            List<StaffPieceWorkTimeEntity> staffPieceWorkTimeEntities1 = entry2.getValue();
            //按工单进行分组
            groupByWorkOrder(staffPieceWorkTimeDTOLists, staffPieceWorkTimeEntities1.get(0).getStaffName(),
                    staffPieceWorkTimeEntities1.get(0).getProductRecord(), staffPieceWorkTimeEntities1);
        }
        return staffPieceWorkTimeDTOLists;
    }

}
