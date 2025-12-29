package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.StaffPieceWorkTimeEntity;
import com.yelink.dfs.entity.order.dto.StaffPieceWorkTimeDTO;
import com.yelink.dfs.entity.target.record.ReportLineEntity;

/**
 * @author yangyang
 * @Date 2022/8/2 15:09
 */
public interface StaffPieceWorkTimeService extends IService<StaffPieceWorkTimeEntity> {
    /**
     * 列表
     *
     * @param size
     * @param current
     * @param startTime
     * @param endTime
     * @param staffName
     * @return
     */
    Page<StaffPieceWorkTimeDTO> getList(Integer size, Integer current, String startTime, String endTime, String staffName);

    /**
     * 新增人员计时计件
     *
     * @param reportLineEntity
     * @param workOrderNumber
     * @param operationOrderNumber
     */
    void setStaffTimingPiece(ReportLineEntity reportLineEntity, String workOrderNumber, String operationOrderNumber);

    /**
     * 列表明细查询
     * @param size
     * @param current
     * @param startTime
     * @param endTime
     * @param staffName
     * @return
     */
    Page<StaffPieceWorkTimeEntity> getDetailList(Integer size, Integer current, String startTime, String endTime, String staffName);

    /**
     * 更新人员计时计件
     * @param reportLineEntity
     * @param workOrderNum
     * @param operationNumber
     */
    void updateStaffTimingPiece(ReportLineEntity reportLineEntity, String workOrderNum, String operationNumber);

}
