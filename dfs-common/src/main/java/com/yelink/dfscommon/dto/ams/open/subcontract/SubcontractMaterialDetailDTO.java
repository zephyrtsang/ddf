package com.yelink.dfscommon.dto.ams.open.subcontract;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author
 * @Date 2021-12-20 20:01
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SubcontractMaterialDetailDTO {

    /**
     * 主键
     */
    @Schema(description = "主键")
    private Integer id;

    /**
     * 物料清单号id
     */
    @Schema(description = "物料清单号id")
    private Integer materialOrderId;

    /**
     * 物料清单号
     */
    @Schema(description = "物料清单号")
    private String materialOrderNumber;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 物料单位
     */
    @Schema(description = "物料单位")
    private String unit;

    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    private Double planQuantity;

    /**
     * 实际数量
     * 实际数量=生产领料出库单数量（取多次领料的加和）
     */
    @Schema(description = "实际数量 实际数量=生产领料出库单数量（取多次领料的加和）")
    private Double actualQuantity;

    /**
     * bom分子
     */
    @Schema(description = "bom分子")
    private Integer bomNumerator;

    /**
     * bom分母
     */
    @Schema(description = "bom分母")
    private Integer bomDenominator;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String updateBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

}
