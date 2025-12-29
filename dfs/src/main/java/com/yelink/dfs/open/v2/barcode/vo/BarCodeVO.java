package com.yelink.dfs.open.v2.barcode.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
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
public class BarCodeVO {

    @Schema(description = "批次id")
    private Integer barCodeId;

    @Schema(description = "批次号")
    private String barCode;

    @Schema(description = "关联单据类型")
    private String ruleType;

    @Schema(description = "关联单据号")
    private String relateNumber;

    @Schema(description = "关联单据物料行id")
    private Integer relateMaterialId;

    @Schema(description = "物料编号")
    private String materialCode;

    @Schema(description = "状态")
    private Integer state;

    @Schema(description = "状态名称")
    private String stateName;

    @Schema(description = "默认数量")
    private Double count;

    @Schema(description = "打印时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date printTime;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "创建人名称")
    private String createByNickName;

    @Schema(description = "修改人")
    private String updateBy;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @Schema(description = "供应商批号")
    private String supplierBatch;

    @Schema(description = "供应商")
    private String supplier;

    @Schema(description = "自增字段")
    private Integer seq;

    @Schema(description = "备注")
    private String remarks;

    @Schema(description = "扩展字段")
    private String extendFields;

    @Schema(description = "等级")
    private String grade;

    @Schema(description = "物料字段")
    private MaterialFieldVO materialFields;

    @Schema(description = "特征参数skuId")
    private Integer skuId;

    @Schema(description = "生产数量")
    private Double finishCount;

    @Schema(description = "不良数量")
    private Double unqualified;

    @Schema(description = "是否已打印")
    private Boolean isPrint;

    @Schema(description = "生产时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date productionTime;

    @Schema(description = "批次扩展属性")
    private Map<String, String> extendMap;

}
