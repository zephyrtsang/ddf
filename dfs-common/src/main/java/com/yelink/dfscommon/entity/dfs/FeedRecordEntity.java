package com.yelink.dfscommon.entity.dfs;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author yangyang
 * @Description 上料记录表
 * @Date 2022/3/29 17:56
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FeedRecordEntity {

    private static final long serialVersionUID = 1L;

    /**
     * feedRecordId
     */
    @Schema(description = "feedRecordId")
    private Integer feedRecordId;

    /**
     * 产线id
     */
    @Schema(description = "产线id")
    private Integer lineId;

    /**
     * 产线名称
     */
    @Schema(description = "产线名称")
    private String lineName;

    /**
     * 工位id
     */
    @Schema(description = "工位id")
    private Integer facId;

    /**
     * 工位名称
     */
    @Schema(description = "工位名称")
    private String facName;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    private String workOrderNum;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 物料数量
     */
    @Schema(description = "物料数量")
    private Double materialNum;


    /**
     * 批次号
     */
    @Schema(description = "批次号")
    private String batchNumber;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    private String supplierName;

    /**
     * 上料时间
     */
    @Schema(description = "上料时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date feedTime;

    /**
     * 上料人
     */
    @Schema(description = "上料人")
    private String feedBy;

    /**
     * 上料人
     */
    @Schema(description = "上料人")
    private String feedByName;

    /**
     * 扫码记录id
     */
    @Schema(description = "扫码记录id")
    private Integer codeRecordId;

    /**
     * 操作
     */
    @Schema(description = "操作")
    private String operation;

    /**
     * 关联物料
     */
    @Schema(description = "关联物料")
    private String relevanceMaterialCode;
}
