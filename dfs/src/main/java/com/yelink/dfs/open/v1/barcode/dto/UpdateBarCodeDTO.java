package com.yelink.dfs.open.v1.barcode.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.Map;

/**
 * @author zhuangweiqin
 * @Date 2021-08-05 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class UpdateBarCodeDTO {

    /**
     * 条码号/标签号
     */
    @Schema(description = "条码号/标签号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String barCode;

    /**
     * 关联单据类型
     */
    @Schema(description = "关联单据类型")
    private String ruleType;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    private String relateNumber;

    /**
     * 关联物料行Id,用于区分同一个单据中出现的相同物料
     */
    @Schema(description = "关联物料行Id")
    private Integer relateMaterialId;

    /**
     * 批次默认数量
     */
    @Schema(description = "批次默认数量")
    private Double count;

    /**
     * 等级
     */
    @Schema(description = "等级")
    private String grade;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String updateBy;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 批次扩展字段1
     */
    @Schema(description = "批次扩展字段1")
    private String barCodeExtendFieldOne;


    /**
     * 生产时间
     */
    @Schema(description = "生产时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date productionTime;

    /**
     * 批次扩展属性
     */
    @Schema(description = "批次扩展属性")
    private Map<String, String> extendMap;
}
