package com.yelink.dfscommon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-03-26 18:33
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReportCountDTO {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    private Integer id;

    /**
     * report-报工 auto-自动记录
     */
    private String type;

    /**
     * 产线id
     */
    private Integer lineId;

    private Integer teamId;

    private Integer deviceId;

    /**
     * 工单号
     */
    private String workOrder;

    /**
     * 完成数量
     */
    private Double finishCount;

    /**
     * 不合格数量
     */
    private Double unqualified;

    /**
     * 账号
     */
    private String userName;

    /**
     * 上报人姓名
     */
    private String userNickname;

    /**
     * 报工日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date reportDate;

    /**
     * 报工时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportTime;

    /**
     * 报工结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportEndTime;

    /**
     * 记录显示采集器采集数量的时间点
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date autoCountRecordTime;

    /**
     * 采集器采集数量(上个采集时间点到当前时间)
     */
    private Double autoCount;

    /**
     * 批次
     */
    private String batch;

    /**
     * 批次备注
     */
    private String batchRemark;

    /**
     * 班次id
     */
    private Integer shiftId;

    /**
     * 班次
     */
    private String shiftType;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 有效工时
     */
    private Double effectiveHours;

    /**
     * 计数类型 0-普通次数 1-小计 2-汇总
     */
    private Integer countType = 0;


    /**
     * 载具号
     */
    private String vehicleCode;

    /**
     * 操作员
     */
    private String operator;

    /**
     * 操作员
     */
    private String operatorName;

    /**
     * 图片地址
     */
    private String[] picUrls;

    /**
     * 不良描述
     */
    private String defectDesc;

    /**
     * 人员数量
     */
    private Integer crewSize;

    /**
     * 损耗数量
     */
    private Double lossQuantity;

    /**
     * 关联资源-设备编号 (旧版本就是这样的)
     */
    private String deviceCode;

    /**
     * 关联资源-设备编号
     */
    private String resourceDeviceCode;

    /**
     * 关联资源-班组code
     */
    private String resourceTeamCode;


    /**
     * 关联资源-产线Code
     */
    private String resourceLineCode;


    /**
     * 批量假数据的判断
     */
    private Boolean hasNext;


    /**
     * 质量等级
     */
    private String qualityLevel;

    /**
     * 单重
     */
    private Double scaleFactor;
    /**
     * 总重
     */
    private Double totalScale;
    /**
     * 报工扩展字段1
     */
    private Object reportFieldOne;
    /**
     * 报工扩展字段2
     */
    private Object reportFieldTwo;
    /**
     * 报工扩展字段3
     */
    private Object reportFieldThree;
    /**
     * 报工扩展字段4
     */
    private Object reportFieldFour;
    /**
     * 报工扩展字段5
     */
    private Object reportFieldFive;
    /**
     * 工单上报类型：普通，委外 common--正常报工  subcontract--委外报工
     */
    private String orderReportType;
    /**
     * 委外供应商编码
     */
    private String supplierCode;
    /**
     * 委外供应商名称
     */
    private String supplierName;

    /**
     * 工装号列表
     */
    private List<String> processAssemblyList;

    /**
     * 报工次数
     */
    private Integer reportCount;

    /**
     * 工艺工序id
     */
    private Integer craftProcedureId;

    private Integer skuId;

    private Boolean isInner;
}
