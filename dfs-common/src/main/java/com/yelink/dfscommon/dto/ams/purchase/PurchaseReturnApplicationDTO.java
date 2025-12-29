package com.yelink.dfscommon.dto.ams.purchase;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author shiqidi
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseReturnApplicationDTO {


    @Schema(description = "id")
    private Integer id;


    @LogTag(name = "采购退料申请单号")
    @Schema(description = "采购退料申请单号")
    private String purchaseReturnNumber;


    @Schema(description = "供应商编码")
    private String supplierCode;


    @Schema(description = "供应商名称")
    private String supplierName;


    @Schema(description = "供应商联系方式")
    private String supplierPhone;


    @Schema(description = "供应商地址")
    private String supplierAddr;


    @Schema(description = "申请人")
    private String applicant;


    @Schema(description = "申请人")
    private String applicantName;


    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "申请时间")
    private Date applicantTime;


    @Schema(description = "状态（1-创建 2-生效 3-完成 4-关闭 5-取消）")
    private Integer state;


    @Schema(description = "状态名称")
    private String stateName;


    @Schema(description = "备注")
    private String remark;


    @Schema(description = "物料编码")
    private String materialCode;


    @Schema(description = "物料名称")
    private String materialName;


    @Schema(description = "物料规格")
    private String standard;


    @Schema(description = "申请退料数量")
    private Double returnCount;


    @Schema(description = "单位")
    private String unit;


    @Schema(description = "单据退料原因")
    private String orderReturnReason;


    @Schema(description = "物料退料原因")
    private String materialReturnReason;


    @Schema(description = "审批人")
    private String approver;


    @Schema(description = "审批人姓名")
    private String approverName;


    @Schema(description = "审批状态")
    private Integer approvalStatus;


    @Schema(description = "审批状态名称")
    private String approvalStatusName;


    @Schema(description = "审批建议")
    private String approvalSuggestion;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "审批时间")
    private Date approvalTime;


    @Schema(description = "创建人")
    private String createBy;


    @Schema(description = "创建人")
    private String creatorName;


    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "创建时间")
    private Date createTime;


    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "更新时间")
    private Date updateTime;


    @Schema(description = "物料扩展字段")
    private MaterialEntity materialFields;


    @Schema(description = "物料关联信息")
    private List<PurchaseReturnApplicationMaterialDTO> relationMaterialEntities;

}
