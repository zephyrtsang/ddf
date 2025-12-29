package com.yelink.dfs.inner;

import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.service.order.StaffPieceWorkTimeService;
import com.yelink.dfscommon.api.dfs.StaffPieceWorkTimeInterface;
import com.yelink.dfscommon.dto.ReportCountDTO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Chen
 * @description: Shift接口
 * @time 2021/7/9 12:01
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerStaffPieceWorkTimeController implements StaffPieceWorkTimeInterface {

    private final StaffPieceWorkTimeService staffPieceWorkTimeService;

    /**
     * 新增人员计时计件记录
     *
     * @param reportCountDTO
     * @param workOrderNumber
     * @param operationOrderNumber
     */
    @Override
    public void setStaffTimePiece(ReportCountDTO reportCountDTO, String workOrderNumber, String operationOrderNumber) {
        ReportLineEntity reportLineEntity = ReportLineEntity.builder()
                .id(reportCountDTO.getId())
                .operator(reportCountDTO.getOperator())
                .operatorName(reportCountDTO.getOperatorName())
                .reportDate(reportCountDTO.getReportDate())
                .shiftType(reportCountDTO.getShiftType())
                .finishCount(reportCountDTO.getFinishCount())
                .effectiveHours(reportCountDTO.getEffectiveHours())
                .reportTime(reportCountDTO.getReportTime())
                .build();
        staffPieceWorkTimeService.setStaffTimingPiece(reportLineEntity, workOrderNumber, operationOrderNumber);
    }

    @Override
    public void updateStaffTimePiece(ReportCountDTO reportCountDTO, String workOrderNumber, String operationOrderNumber) {
        ReportLineEntity reportLineEntity = ReportLineEntity.builder()
                .id(reportCountDTO.getId())
                .operator(reportCountDTO.getOperator())
                .operatorName(reportCountDTO.getOperatorName())
                .reportDate(reportCountDTO.getReportDate())
                .shiftType(reportCountDTO.getShiftType())
                .finishCount(reportCountDTO.getFinishCount())
                .effectiveHours(reportCountDTO.getEffectiveHours())
                .reportTime(reportCountDTO.getReportTime())
                .build();
        staffPieceWorkTimeService.updateStaffTimingPiece(reportLineEntity, workOrderNumber, operationOrderNumber);
    }
}
