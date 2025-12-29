package com.yelink.dfscommon.entity.qms;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author yangyang
 * @Description 检查项目
 * @Date 2021-12-15 16:45
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class InspectionItemEntity extends Model<InspectionItemEntity> {

    /**
     * 检查项目id
     */
    @Schema(description = "检查项目id")
    private Integer inspectionItemId;

    /**
     * 检查项目名称
     */
    @Schema(description = "检查项目名称")
    private String inspectionItemName;

    /**
     * 校验依据
     */
    @Schema(description = "校验依据")
    private String verificationBasis;

    /**
     * 校验方法
     */
    @Schema(description = "校验方法")
    private String verificationMethod;

    /**
     * 校验仪器
     */
    @Schema(description = "校验仪器")
    private String verificationInstrument;

    /**
     * 比较符
     */
    @Schema(description = "比较符")
    private String comparator;

    /**
     * 比较符名字
     */
    @Schema(description = "比较符名字")
    private String comparatorName;

    /**
     * 标准/参考值
     */
    @Schema(description = "标准/参考值")
    private String referenceValue;

    /**
     * 下限值
     */
    @Schema(description = "下限值")
    private String downLimitValue;

    /**
     * 上限值
     */
    @Schema(description = "上限值")
    private String upperLimitValue;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String updateBy;

    /**
     * 校验标准
     */
    @Schema(description = "校验标准")
    private String verificationStand;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    @LogTag(name = "批准人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    private String approver;

    /**
     * 审核人名字
     */
    @Schema(description = "审核人名字")
    private String approverName;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    @LogTag(name = "审批状态")
    private Integer approvalStatus;

    /**
     * 审批状态名称
     */
    @Schema(description = "审批状态名称")
    private String approvalStatusName;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    @LogTag(name = "审批建议")
    private String approvalSuggestion;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createByName;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String updateByName;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private String stateName;

    /**
     * 检验项目组ID
     */
    @Schema(description = "检验项目组ID")
    private Integer inspectionItemGroupId;

    /**
     * 检验项目组名称
     */
    @Schema(description = "检验项目组名称")
    private String inspectionItemGroupName;

    /**
     * 结果值
     */
    @Schema(description = "结果值")
    private String inspectionItemValue;

    /**
     * 检测方法判定
     */
    @Schema(description = "检测方法判定")
    private Integer determinationOfDetectionMethod;

    /**
     * 检测方法判定
     */
    @Schema(description = "检测方法判定")
    private String determinationOfDetectionMethodName;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    @LogTag(name = "审核人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    private String actualApprover;

    /**
     * 实际审批人名字
     */
    @Schema(description = "实际审批人名字")
    private String actualApproverName;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 是否需要出现在检验报告中
     */
    @Schema(description = "是否需要出现在检验报告中")
    private Integer isExport;

    /**
     * 检验项目备注
     */
    @Schema(description = "检验项目备注")
    private String remark;

    /**
     * md5值
     */
    @Schema(description = "md5值")
    private String md5Code;

    /**
     * 是否需要出现在检验报告中
     */
    @Schema(description = "是否需要出现在检验报告中")
    private String isExportName;

    /**
     * 检验时间
     */
    @Schema(description = "检验时间")
    private String inspectionTime;


    /**
     * 初始值
     */
    @Schema(description = "初始值")
    private String initValue;

    /**
     * 检验结果参考结论
     */
    @Schema(description = "检验结果参考结论")
    private String examineResult;

    /**
     * 检验结果单项结论
     */
    @Schema(description = "检验结果单项结论")
    private String standardResult;

    /**
     * 检验人
     */
    @Schema(description = "检验人")
    private String inspectionPerson;

}
