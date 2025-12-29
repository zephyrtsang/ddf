package com.yelink.dfscommon.entity.qms;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author 
 * @Description 送检单
 * @Date 2021-12-15 17:15
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InspectionSheetEntity {

    private static final long serialVersionUID = 1L;


    /**
     * InspectionSheetId
     */
    private Integer inspectionSheetId;

    /**
     * 送检单编码
     */

    private String inspectionSheetCode;

    /**
     * 送检类型
     */
    private Integer inspectionSheetType;

    /**
     * 送检人
     */
    private String inspectionPerson;

    /**
     * 工单编码
     */
    private String workOrderNumber;

    /**
     * 批次号
     */
    private String barCode;

    /**
     * 物料id
     */
    private Integer materialId;
    
    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * 产线id
     */
    private Integer lineId;

    /**
     * 完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date finishedTime;

    /**
     * 状态：创建 生效 完成
     */
    private Integer status;

    /**
     * 检验结论
     */
    private String conclusion;
    /**
     * 复核结果
     */
    private String reviewResult;
    
    /**
     * 检测人
     */
    private String inspector;

    /**
     * 备注
     */
    private String remark;

    /**
     * 检查方案Id
     */
    private Integer qualityInspectionSchemeId;

    /**
     * 检查结果id
     */
    private String resultIds;
    /**
     * CreateTime
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * CreateUser
     */
    private String createUser;

    /**
     * UpdateTime
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * UpdateUser
     */
    private String updateUser;

    /**
     * 单据类型
     */
    private Integer documentType;

    /**
     * 取样点
     */
    private String samplePoint;
    
    /**
     * 取样数量
     */
    private Integer sampQuantity;
    
    /**
     * 取样人
     */
    private String samplingPerson;

    /**
     * 生产日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date productTime;

    /**
     * 送检日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date inspectionTime;

    /**
     * 扩展字段
     */
    private String extend;
}
