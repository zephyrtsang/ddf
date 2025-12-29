package com.yelink.dfs.entity.order.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 生产大屏返回前端的工单实体
 *
 * @author huangxiaocheng
 * @Date 2021-11-01 11:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderLineDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 工单id
     */
    private Integer workOrderId;

    /**
     * 工单号
     */
    private String workOrderNumber;

    /**
     * 工单名称
     */
    private String workOrderName;


    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startDate;

    /**
     * 截止时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endDate;

    /**
     * 实际开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date actualStartDate;

    /**
     * 实际结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date actualEndDate;

    /**
     * 状态
     * 1-创建、2-发放、3-投入、4-挂起、5-完成、6-关闭、7-取消
     */
    private Integer state;

    /**
     * 物料编号
     */
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 物料名称
     */
    private String materialName;
    /**
     * 产线编号
     */
    private String lineCode;

    /**
     * 产线名称
     */
    private String lineName;

    /**
     * 产线id
     */
    private Integer lineId;
    /**
     * 产线id
     */
    private String lineIds;

    /**
     * 计划数量
     */
    private Double planQuantity;


    /**
     * 不合格量
     */
    private Double unqualified;


    /**
     * 进度（完成率）
     */
    private Double progress;


    /**
     * 已完成数量
     */
    private Double finishCount;


    /**
     * 工单状态名称 0-创建 1-发放 2-完成 3-关闭 4-取消
     */
    private String stateName;


    /**
     * 产线类型名称（大屏用）
     */
    private String lineModelName;

    /**
     * 生产时间段
     * <p>
     * [
     * {"startDate": "2021-11-11 13:28:33:00","endDate": "2021-11-11 13:33:04:00"}
     * {"startDate": "2021-11-11 13:28:33:00","endDate": "2021-11-11 13:33:04:00"}
     * {"startDate": "2021-11-11 13:28:33:00","endDate": "2021-11-11 13:33:04:00"}
     * ]
     */
    private List<Map> produceRange;


    /**
     * 客户编号
     */
    private String customerCode;

    /**
     * 工序名称
     */
    private String procedureName;
    /**
     * 作业工单当日完成数量
     */
    private Double dayFinishCount;

    /**
     * 作业工单当日计划数量
     */
    private Double dayPlanCount;

    public interface Insert {
    }

    public interface Update {
    }
}
