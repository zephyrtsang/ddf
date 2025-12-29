package com.yelink.dfs.entity.attendance.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.common.sort.BaseLimitCountPageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * 获取打卡记录入参
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceRecordDTO extends BaseLimitCountPageDTO {

    private Integer current;
    private Integer size;

    /**
     * 工单号
     */
    private String workOrderNumber;

    /**
     * 生产订单号
     */
    private String productOrderNumber;

    /**
     * 销售订单号
     */
    private String saleOrderNumber;

    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * 物料名称
     */
    private String materialName;

    private Integer userId;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Collection<Date> recordDates;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date startRecordDate;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date endRecordDate;


    private List<String> workOrderNumbers;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 用户名
     */
    private List<String> userNames;

    /**
     * 用户名姓名
     */
    private String nickName;

    /**
     * 提交人姓名
     */
    private String submitterName;

    /**
     * 提交人姓名
     */
    private List<String> submitterNames;

    /**
     * 工作中心id
     */
    private String workCenterId;

    /**
     * 工序名称
     */
    private String procedureName;

    /**
     * 工艺工序名称
     */
    private String craftProcedureName;

    /**
     * 基本生产单元名称
     */
    private String productionBasicUnitName;

    /**
     * 上机开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date startRecordStartTime;

    /**
     * 上机结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date startRecordEndTime;

    /**
     * 下机开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date endRecordStartTime;

    /**
     * 下机结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date endRecordEndTime;

    /**
     * 提交开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private String submitStartTime;

    /**
     * 提交结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date submitEndTime;

    /**
     * 简单的，不展示额外信息
     */
    private Boolean simple;

    /**
     * 智能计算
     */
    private Boolean smartCal;

    /**
     * 记录id列表
     */
    private List<Integer> ids;

}
