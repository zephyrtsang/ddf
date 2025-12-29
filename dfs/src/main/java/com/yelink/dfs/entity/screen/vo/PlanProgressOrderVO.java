package com.yelink.dfs.entity.screen.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 生产订单生产计划与进度
 *
 * @author sunwu
 * @Date 2022/6/27 17:48
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PlanProgressOrderVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 是否是委外订单
     */
    private Boolean isSubcontractOrder;

    /**
     * 生产订单id
     */
    private Integer orderId;

    /**
     * 生产订单号
     */
    private String orderNumber;


    /**
     * 产品编码
     */
    private String productionCode;
    /**
     * 产品名称
     */
    private String productionName;

    /**
     * 图号*
     */
    private String drawingNumber;
    private String standard;

    /**
     * 状态
     */
    private Integer state;

    /**
     * 交期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date plannedDeliveryDate;

    /**
     * 计划数量
     */
    private Double planQuantity;

    /**
     * 合格率
     */
    private Double passRate;

    /**
     * 完成率
     */
    private Double completedRate;

    /**
     * 工序进度
     */
    private Double procedureProcess;


    // -- 新增
    /**
     * 工序名称列表
     */
    private  List<String>  procedureNameList;

    /**
     * 流转状态
     */
    private Integer flowStatus;

    /**
     * 最早的实际生产开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date productionStartTime;

    /**
     * 计划总工时
     */
    private Double totalPlannedHours;
    /**
     * 生产总工时
     */
    private Double totalProductionHours;

    /**
     * 关联父订单（不用展示，只方便用于父子订单的分级）
     * 备注：生产订单有父订单则放进去，否则为null
     */
    private String relatedOrderNum;

    /**
     * 计划生产开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date planProductStartTime;

    /**
     * 计划生产完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date planProductEndTime;

    /**
     * 实际开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date actualProductStartTime;

    /**
     * 实际结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date actualProductEndTime;

    /**
     * 订单备注
     */
    private String remark;


    /**
     * 完成数
     */
    private Double finishCount;


}
