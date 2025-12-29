package com.yelink.dfs.entity.intelligentcreation.production;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import com.yelink.dfs.entity.order.dto.OperationOrderDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author xiong
 * 生产订单进度--工序详情展示对象
 * @Date 2022/5/26 11:41
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcessDetailsVO {
    /**
     * 计划生产时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date planStartDate;
    /**
     * 计划完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date planEndDate;
    /**
     * 工单号
     */
    private String workOrderNumber;

    /**
     * 工艺工序名称
     */
    private String craftProcedureName;
    /**
     * 产线类型名称
     */
    private String lineModelName;

    /**
     * 进度
     */
    private Double progress;
    /**
     * 计划数量
     */
    private Double plannedQuantity;
    /**
     * 完成数量
     */
    private Double finishQuantity;
    /**
     * 不良数
     */
    private Double unqualifiedQuantity;
    /**
     * 上报记录
     */
    private List<RecordWorkOrderDayCountEntity> reportList;

    /**
     * 作业工单列表
     */
    private List<OperationOrderDTO> operationOrderList;


}
