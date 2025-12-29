package com.yelink.dfs.entity.quality.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author xiong
 * 质量分析
 * @Date 2021/7/27 15:20
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class QualityRecordsDTO {
    /**
     * 生产日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createDate;
    /**
     * 班别
     */
    private String shift;
    /**
     * 工单编号
     */
    private String workOrderNumber;

    /**
     * 生产线
     */
    private String lindName;

    /**
     * 工位名称
     */
    private String fname;
    /**
     * 生产型号
     */
    private String materialCode;
    /**
     * 投入数
     */
    private Integer inputTotal;
    /**
     * 良品数
     */
    private Integer qualifiedNumber;
    /**
     * 直通率
     */
    private Double directRate;
    /**
     * 不良总数
     */
    private Integer unQualifiedNumber;
    /**
     * 总不良率
     */
    private Double defectiveRate;
    /**
     * 返修良品数
     */
    private Integer repairQualifiedNumber;
    /**
     * 最终良品数
     */
    private Integer finalQualifiedNumber;
    /**
     * 最终良率
     */
    private Double finalQualifiedRate;

    /**
     * 记录表主键id
     */
    private Integer recordWorkOrderCountId;

    /**
     * 工位名称
     */
    private Integer fid;


}
